package net.msrandom.witchery.mutations.entity.ai

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.Mob
import net.minecraft.world.level.PathNavigationRegion
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.pathfinder.*
import net.minecraft.world.level.pathfinder.Target
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.mutations.entity.WingedMonkey
import java.util.*
import kotlin.math.max


private const val SMALL_MOB_SIZE = 1f
private const val SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX = 1.1f
private const val MAX_START_NODE_CANDIDATES = 10

class WingedMonkeyNodeEvaluator : NodeEvaluator() {

    private val pathTypeByPosCache = Long2ObjectOpenHashMap<PathType>()
    private val collisionCache = Object2BooleanOpenHashMap<AABB>()
    private lateinit var monkey: WingedMonkey

    private val bounds: AABB get() = this.monkey.pathfindingBoundingBox
    private val position: Vec3 get() = Vec3(this.monkey.x, bounds.minY, this.monkey.z)
    private val blockPos: BlockPos get() = BlockPos.containing(this.monkey.x, bounds.minY, this.monkey.z)

    override fun prepare(level: PathNavigationRegion, mob: Mob) {
        this.monkey = mob as WingedMonkey
        super.prepare(level, mob)
        this.pathTypeByPosCache.clear()
    }

    override fun done() {
        this.pathTypeByPosCache.clear()
        this.collisionCache.clear()
        super.done()
    }

    override fun getStart(): Node {
        val position = this.position

        var startY: Int
        if (this.canFloat() && this.mob.isInWater) {
            val reusableBlockPos = this.blockPos.mutable()

            startY = reusableBlockPos.y

            var state = this.currentContext.getBlockState(reusableBlockPos)
            while (state.`is`(Blocks.WATER)) {
                reusableBlockPos.y = startY++
                state = this.currentContext.getBlockState(reusableBlockPos)
            }
        } else {
            startY = Mth.floor(position.y + 0.5)
        }

        val startPos = BlockPos.containing(position.x, startY.toDouble(), position.z)
        if (!this.canStartAt(startPos)) {
            for (testedPosition in this.iteratePathfindingStartNodeCandidatePositions(this.mob)) {
                if (this.canStartAt(testedPosition)) {
                    return this.getStartNode(testedPosition)
                }
            }
        }

        return this.getStartNode(startPos)
    }

    private fun getStartNode(pos: BlockPos): Node {
        val node = this.getNode(pos)
        node.type = this.getCachedPathType(node.x, node.y, node.z)
        node.costMalus = this.mob.getPathfindingMalus(node.type)
        return node
    }

    private fun canStartAt(pos: BlockPos): Boolean = this.mob.getPathfindingMalus(this.getCachedPathType(pos.x, pos.y, pos.z)) >= 0.0F
    override fun getTarget(x: Double, y: Double, z: Double): Target = this.getTargetNodeAt(x, y, z)
    override fun getNeighbors(neighbors: Array<Node?>, pos: Node): Int {
        var count = 0

        fun addNeighborIf(x: Int, y: Int, z: Int, predicate: () -> Boolean = { true }): Boolean {
            var neighbor: Node? = null
            val pathType = this.getCachedPathType(x, y, z)
            val pathCost = this.mob.getPathfindingMalus(pathType)
            if (pathCost >= 0.0f) {
                neighbor = this.getNode(x, y, z)
                neighbor.type = pathType
                neighbor.costMalus = max(neighbor.costMalus, pathCost)
                if (pathType == PathType.WALKABLE) {
                    neighbor.costMalus++
                }
            }

            if (neighbor != null && !neighbor.closed && predicate()) {
                neighbors[count++] = neighbor
            }
            return neighbor != null && neighbor.costMalus >= 0.0F
        }

        val south = addNeighborIf(pos.x, pos.y, pos.z + 1)
        val west = addNeighborIf(pos.x - 1, pos.y, pos.z)
        val east = addNeighborIf(pos.x + 1, pos.y, pos.z)
        val north = addNeighborIf(pos.x, pos.y, pos.z - 1)
        val up = addNeighborIf(pos.x, pos.y + 1, pos.z)
        val down = addNeighborIf(pos.x, pos.y - 1, pos.z)

        val southUp = addNeighborIf(pos.x, pos.y + 1, pos.z + 1) { south && up }
        val westUp = addNeighborIf(pos.x - 1, pos.y + 1, pos.z) { west && up }
        val eastUp = addNeighborIf(pos.x + 1, pos.y + 1, pos.z) { east && up }
        val northUp = addNeighborIf(pos.x, pos.y + 1, pos.z - 1) { north && up }
        val southDown = addNeighborIf(pos.x, pos.y - 1, pos.z + 1) { south && down }
        val westDown = addNeighborIf(pos.x - 1, pos.y - 1, pos.z) { west && down }
        val eastDown = addNeighborIf(pos.x + 1, pos.y - 1, pos.z) { east && down }
        val northDown = addNeighborIf(pos.x, pos.y - 1, pos.z - 1) { north && down }

        val northEast = addNeighborIf(pos.x + 1, pos.y, pos.z - 1) { north && east }
        val southEast = addNeighborIf(pos.x + 1, pos.y, pos.z + 1) { south && east }
        val northWest = addNeighborIf(pos.x - 1, pos.y, pos.z - 1) { north && west }
        val southWest = addNeighborIf(pos.x - 1, pos.y, pos.z + 1) { south && west }

        addNeighborIf(pos.x + 1, pos.y + 1, pos.z - 1) { northEast && north && east && up && northUp && eastUp }
        addNeighborIf(pos.x + 1, pos.y + 1, pos.z + 1) { southEast && south && east && up && southUp && eastUp }
        addNeighborIf(pos.x - 1, pos.y + 1, pos.z - 1) { northWest && north && west && up && northUp && westUp }
        addNeighborIf(pos.x - 1, pos.y + 1, pos.z + 1) { southWest && south && west && up && southUp && westUp }

        addNeighborIf(pos.x + 1, pos.y - 1, pos.z - 1) { northEast && north && east && down && northDown && eastDown }
        addNeighborIf(pos.x + 1, pos.y - 1, pos.z + 1) { southEast && south && east && down && southDown && eastDown }
        addNeighborIf(pos.x - 1, pos.y - 1, pos.z - 1) { northWest && north && west && down && northDown && westDown }
        addNeighborIf(pos.x - 1, pos.y - 1, pos.z + 1) { southWest && south && west && down && southDown && westDown }

        return count
    }

    private fun getCachedPathType(x: Int, y: Int, z: Int): PathType =
        this.pathTypeByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z)) { this.getPathTypeOfMob(this.currentContext, x, y, z, this.mob) }

    override fun getPathTypeOfMob(context: PathfindingContext, x: Int, y: Int, z: Int, mob: Mob): PathType {
        val set: MutableSet<PathType> = this.getPathTypeWithinMobBB(context, x, y, z)
        if (set.contains(PathType.FENCE)) {
            return PathType.FENCE
        } else if (set.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL
        } else {
            var pathtype = PathType.BLOCKED

            for (pathtype1 in set) {
                if (mob.getPathfindingMalus(pathtype1) < 0.0f) {
                    return pathtype1
                }

                if (mob.getPathfindingMalus(pathtype1) >= mob.getPathfindingMalus(pathtype)) {
                    pathtype = pathtype1
                }
            }

            return if (this.entityWidth <= 1 && pathtype != PathType.OPEN && mob.getPathfindingMalus(pathtype) == 0.0f && this.getPathType(
                    context,
                    x,
                    y,
                    z
                ) == PathType.OPEN
            )
                PathType.OPEN
            else
                pathtype
        }
    }

    fun getPathTypeWithinMobBB(context: PathfindingContext, x: Int, y: Int, z: Int): MutableSet<PathType> {
        val blockTypes = EnumSet.noneOf(PathType::class.java)
        val bounds = this.bounds

        for (dx in 0..<Mth.floor(bounds.xsize + 1f)) {
            for (dy in 0..<Mth.floor(bounds.ysize + 1f)) {
                for (dz in 0..<Mth.floor(bounds.zsize + 1f)) {

                    var pathtype = this.getPathType(context, dx + x, dy + y, dz + z)
                    val blockpos = this.blockPos

                    if (
                        pathtype == PathType.RAIL &&
                        this.getPathType(context, blockpos.x, blockpos.y, blockpos.z) != PathType.RAIL &&
                        this.getPathType(context, blockpos.x, blockpos.y - 1, blockpos.z) != PathType.RAIL
                    ) {
                        pathtype = PathType.UNPASSABLE_RAIL
                    }

                    blockTypes.add(pathtype)
                }
            }
        }

        return blockTypes
    }

    override fun getPathType(context: PathfindingContext, x: Int, y: Int, z: Int): PathType {
        var type = context.getPathTypeFromState(x, y, z)
        if (type == PathType.OPEN && y >= context.level().minBuildHeight + 1) {
            val belowPos = BlockPos(x, y - 1, z)
            val belowType = context.getPathTypeFromState(belowPos.x, belowPos.y, belowPos.z)
            if (belowType == PathType.DAMAGE_FIRE || belowType == PathType.LAVA) {
                type = PathType.DAMAGE_FIRE
            } else if (belowType == PathType.DAMAGE_OTHER) {
                type = PathType.DAMAGE_OTHER
            } else if (belowType == PathType.COCOA) {
                type = PathType.COCOA
            } else if (belowType == PathType.FENCE) {
                if (belowPos != context.mobPosition()) {
                    type = PathType.FENCE
                }
            } else {
                type =
                    if (belowType != PathType.WALKABLE && belowType != PathType.OPEN && belowType != PathType.WATER) PathType.WALKABLE else PathType.OPEN
            }
        }

        if (type == PathType.WALKABLE || type == PathType.OPEN) {
            type = WalkNodeEvaluator.checkNeighbourBlocks(context, x, y, z, type)
        }

        return type
    }

    private fun iteratePathfindingStartNodeCandidatePositions(mob: Mob): Iterable<BlockPos> {
        val boundingBox = this.bounds
        val isSmallMob = boundingBox.size < SMALL_MOB_SIZE
        if (!isSmallMob) {
            val position = this.blockPos
            return listOf(
                BlockPos.containing(boundingBox.minX, position.y.toDouble(), boundingBox.minZ),
                BlockPos.containing(boundingBox.minX, position.y.toDouble(), boundingBox.maxZ),
                BlockPos.containing(boundingBox.maxX, position.y.toDouble(), boundingBox.minZ),
                BlockPos.containing(boundingBox.maxX, position.y.toDouble(), boundingBox.maxZ)
            )
        }

        val zPadding = max(0.0, SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX - boundingBox.zsize)
        val xPadding = max(0.0, SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX - boundingBox.xsize)
        val yPadding = max(0.0, SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX - boundingBox.ysize)
        val inflatedBoundingBox = boundingBox.inflate(xPadding, yPadding, zPadding)
        return BlockPos.randomBetweenClosed(
            mob.getRandom(),
            MAX_START_NODE_CANDIDATES,
            Mth.floor(inflatedBoundingBox.minX),
            Mth.floor(inflatedBoundingBox.minY),
            Mth.floor(inflatedBoundingBox.minZ),
            Mth.floor(inflatedBoundingBox.maxX),
            Mth.floor(inflatedBoundingBox.maxY),
            Mth.floor(inflatedBoundingBox.maxZ)
        )
    }
}
