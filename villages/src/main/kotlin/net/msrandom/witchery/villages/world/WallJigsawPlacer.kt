package net.msrandom.witchery.villages.world

import com.mojang.logging.LogUtils
import net.minecraft.core.*
import net.minecraft.data.worldgen.Pools
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.util.SequencedPriorityIterator
import net.minecraft.world.level.LevelHeightAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.JigsawBlock
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.levelgen.RandomState
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.common.util.TriState
import org.slf4j.Logger
import java.util.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class WallJigsawPlacer private constructor(
    private val pools: Registry<StructureTemplatePool>,
    private val chunkGenerator: ChunkGenerator,
    private val structureTemplateManager: StructureTemplateManager,
    private val pieces: MutableList<in PoolElementStructurePiece>,
    private val random: RandomSource,
) {
    private val placing = SequencedPriorityIterator<PieceState>()
    private var usedSpace: VoxelShape = Shapes.empty()
    private var cornersTurned = 0

    private fun tryPlacingChildren(
        startPiece: PoolElementStructurePiece,
        sourcePiece: PoolElementStructurePiece,
        targetDirection: Direction,
        nextTargetDirection: Direction,
        structureBounds: BoundingBox,
        doExpansionHack: Boolean,
        heightAccessor: LevelHeightAccessor,
        randomState: RandomState,
        poolAliasLookup: PoolAliasLookup,
        liquidSettings: LiquidSettings,
    ): Boolean {
        val sourceProjection = sourcePiece.element.projection

        for (sourceJigsaw in sourcePiece.element.getShuffledJigsawBlocks(
            this.structureTemplateManager,
            sourcePiece.position,
            sourcePiece.rotation,
            this.random,
        )) {
            if (JigsawBlock.getFrontFacing(sourceJigsaw.state()) != targetDirection) {
                continue
            }

            val poolName = readPoolKey(sourceJigsaw, poolAliasLookup)
            val maybeTargetPool = this.pools.getHolder(poolName)

            if (maybeTargetPool.isEmpty) {
                LOGGER.warn("Empty or non-existent pool: {}", poolName.location())
                continue
            }

            val targetPool: Holder<StructureTemplatePool> = maybeTargetPool.get()
            if (targetPool.value().size() == 0 && !targetPool.`is`(Pools.EMPTY)) {
                LOGGER.warn("Empty or non-existent pool: {}", poolName.location())
                continue
            }

            val success = tryPlaceFromSource(
                sourceJigsaw,
                poolAliasLookup,
                targetPool,
                startPiece,
                sourcePiece,
                sourcePiece.groundLevelDelta,
                sourcePiece.boundingBox,
                nextTargetDirection,
                structureBounds,
                doExpansionHack,
                sourceProjection,
                heightAccessor,
                randomState,
                liquidSettings,
            )

            if (success == TriState.TRUE) {
                break
            }

            if (success == TriState.FALSE) {
                return false
            }
        }

        return true
    }

    private fun crossesCorner(step: Int, structureMin: Int, structureMax: Int, sourceMin: Int, sourceMax: Int, targetMin: Int, targetMax: Int): Boolean {
        val corner = if (step > 0) {
            structureMax
        } else {
            structureMin
        }

        return corner in min(sourceMin, targetMin)..max(sourceMax, targetMax)
    }

    private fun tryPlaceFromSource(
        sourceJigsaw: StructureTemplate.StructureBlockInfo,
        poolAliasLookup: PoolAliasLookup,
        targetPool: Holder<StructureTemplatePool>,
        startPiece: PoolElementStructurePiece,
        sourcePiece: PoolElementStructurePiece?,
        sourceGroundLevelDelta: Int,
        sourceBB: BoundingBox,
        nextTargetDirection: Direction,
        structureBounds: BoundingBox,
        doExpansionHack: Boolean,
        sourceProjection: StructureTemplatePool.Projection,
        heightAccessor: LevelHeightAccessor,
        randomState: RandomState,
        liquidSettings: LiquidSettings,
    ): TriState {
        val sourceRigid = sourceProjection == StructureTemplatePool.Projection.RIGID
        val sourceBoxY = sourceBB.minY()
        val sourceDirection = JigsawBlock.getFrontFacing(sourceJigsaw.state())
        val sourceJigsawPos = sourceJigsaw.pos()
        val targetJigsawPos = sourceJigsawPos.relative(sourceDirection)
        val sourceJigsawLocalY = sourceJigsawPos.y - sourceBoxY
        var sourceJigsawBaseHeight: Int = UNSET_HEIGHT

        val fallback = targetPool.value().fallback
        if (fallback.value().size() == 0 && !fallback.`is`(Pools.EMPTY)) {
            LOGGER.warn(
                "Empty or non-existent fallback pool: {}",
                fallback.unwrapKey()
                    .map { it.location().toString() }
                    .orElse("<unregistered>")
            )
            return TriState.DEFAULT
        }

        val targetPieces = mutableListOf<StructurePoolElement>()
        targetPieces.addAll(targetPool.value().getShuffledTemplates(this.random))
        targetPieces.addAll(fallback.value().getShuffledTemplates(this.random))

        val placementPriority =
            if (sourceJigsaw.nbt() != null) {
                sourceJigsaw.nbt()!!.getInt("placement_priority")
            } else {
                0
            }

        for (targetElement in targetPieces) {
            if (targetElement === EmptyPoolElement.INSTANCE) {
                break
            }

            for (targetRotation in Rotation.getShuffled(this.random)) {
                val targetJigsaws = targetElement.getShuffledJigsawBlocks(
                    this.structureTemplateManager,
                    BlockPos.ZERO,
                    targetRotation,
                    this.random
                )

                if (targetJigsaws.none {
                    readPoolKey(it, poolAliasLookup) != Pools.EMPTY && JigsawBlock.getFrontFacing(it.state()) == nextTargetDirection
                }) {
                    continue
                }

                val hackBox = targetElement.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, targetRotation)
                val expandTo: Int

                if (doExpansionHack && hackBox.ySpan <= 16) {
                    expandTo = targetJigsaws.stream()
                        .mapToInt { targetJigsaw ->
                            if (!hackBox.isInside(targetJigsaw.pos().relative(JigsawBlock.getFrontFacing(targetJigsaw.state())))) {
                                return@mapToInt 0
                            }

                            val childPoolName = readPoolKey(targetJigsaw, poolAliasLookup)
                            val childPool = pools.getHolder(childPoolName)

                            if (childPool.isEmpty) {
                                return@mapToInt 0
                            }

                            childPool.get().value().let {
                                max(it.getMaxSize(this.structureTemplateManager), it.fallback.value().getMaxSize(this.structureTemplateManager))
                            }
                        }
                        .max()
                        .orElse(0)
                } else {
                    expandTo = 0
                }

                for (targetJigsaw in targetJigsaws) {
                    if (!JigsawBlock.canAttach(sourceJigsaw, targetJigsaw)) {
                        continue
                    }

                    val targetJigsawLocalPos = targetJigsaw.pos()
                    val rawTargetBoxPos = targetJigsawPos.subtract(targetJigsawLocalPos)
                    val rawTargetBB = targetElement.getBoundingBox(this.structureTemplateManager, rawTargetBoxPos, targetRotation)

                    if (rawTargetBB.intersects(startPiece.boundingBox)) {
                        // Reached end
                        val potentialJigsaws = startPiece.element.getShuffledJigsawBlocks(this.structureTemplateManager, startPiece.position, startPiece.rotation, random)

                        if (sourcePiece != null) {
                            for (info in potentialJigsaws) {
                                if (!JigsawBlock.canAttach(sourceJigsaw, info)) {
                                    continue
                                }

                                val targetProjection = startPiece.element.projection
                                val targetRigid = targetProjection == StructureTemplatePool.Projection.RIGID

                                val deltaY = sourceJigsawLocalY - info.pos().y + JigsawBlock.getFrontFacing(sourceJigsaw.state()).stepY

                                val targetBoxY: Int
                                if (sourceRigid && targetRigid) {
                                    targetBoxY = sourceBoxY + deltaY
                                } else {
                                    if (sourceJigsawBaseHeight == UNSET_HEIGHT) {
                                        sourceJigsawBaseHeight = this.chunkGenerator
                                            .getFirstFreeHeight(
                                                sourceJigsawPos.x,
                                                sourceJigsawPos.z,
                                                Heightmap.Types.WORLD_SURFACE_WG,
                                                heightAccessor,
                                                randomState,
                                            )
                                    }

                                    targetBoxY = sourceJigsawBaseHeight - info.pos().y
                                }

                                val junctionY = if (sourceRigid) {
                                    sourceBoxY + sourceJigsawLocalY
                                } else if (targetRigid) {
                                    targetBoxY + info.pos().y
                                } else {
                                    sourceJigsawBaseHeight + deltaY / 2
                                }

                                startPiece.addJunction(
                                    JigsawJunction(
                                        sourceJigsawPos.x,
                                        junctionY - info.pos().y + startPiece.groundLevelDelta,
                                        sourceJigsawPos.z,
                                        -deltaY,
                                        sourceProjection,
                                    )
                                )

                                sourcePiece.addJunction(
                                    JigsawJunction(
                                        info.pos().x,
                                        junctionY - sourceJigsawLocalY + sourceGroundLevelDelta,
                                        info.pos().z,
                                        deltaY,
                                        targetProjection,
                                    )
                                )
                            }
                        }

                        return TriState.FALSE
                    }

                    val rawTargetY = rawTargetBB.minY()
                    val targetProjection = targetElement.projection
                    val targetRigid = targetProjection == StructureTemplatePool.Projection.RIGID

                    val targetJigsawLocalY = targetJigsawLocalPos.y

                    val deltaY = sourceJigsawLocalY - targetJigsawLocalY + JigsawBlock.getFrontFacing(sourceJigsaw.state()).stepY

                    val targetBoxY: Int
                    if (sourceRigid && targetRigid) {
                        targetBoxY = sourceBoxY + deltaY
                    } else {
                        if (sourceJigsawBaseHeight == UNSET_HEIGHT) {
                            sourceJigsawBaseHeight = this.chunkGenerator
                                .getFirstFreeHeight(
                                    sourceJigsawPos.x,
                                    sourceJigsawPos.z,
                                    Heightmap.Types.WORLD_SURFACE_WG,
                                    heightAccessor,
                                    randomState,
                                )
                        }

                        targetBoxY = sourceJigsawBaseHeight - targetJigsawLocalY
                    }

                    val yOffset = targetBoxY - rawTargetY
                    val targetBB = rawTargetBB.moved(0, yOffset, 0)

                    val targetBoxPosition = rawTargetBoxPos.offset(0, yOffset, 0)
                    if (expandTo > 0) {
                        val newSize = max(expandTo + 1, targetBB.maxY() - targetBB.minY())
                        targetBB.encapsulate(BlockPos(targetBB.minX(), targetBB.minY() + newSize, targetBB.minZ()))
                    }

                    val collisionShape = Shapes.create(AABB.of(targetBB).deflate(0.25))

/*                    if (Shapes.joinIsNotEmpty(usedSpace, collisionShape, BooleanOp.AND)) {
                        continue
                    }*/

                    usedSpace = Shapes.joinUnoptimized(
                        usedSpace,
                        Shapes.create(AABB.of(targetBB)),
                        BooleanOp.OR,
                    )

                    val otherDir = Rotation.COUNTERCLOCKWISE_90.rotate(nextTargetDirection)

                    val turn = if (nextTargetDirection.axis == Direction.Axis.X) {
                        crossesCorner(
                            otherDir.stepX + nextTargetDirection.stepX,
                            structureBounds.minX(),
                            structureBounds.maxX(),
                            sourceBB.minX(),
                            sourceBB.maxX(),
                            targetBB.minX(),
                            targetBB.maxX(),
                        )
                    } else {
                        crossesCorner(
                            otherDir.stepZ + nextTargetDirection.stepZ,
                            structureBounds.minZ(),
                            structureBounds.maxZ(),
                            sourceBB.minZ(),
                            sourceBB.maxZ(),
                            targetBB.minZ(),
                            targetBB.maxZ(),
                        )
                    }

                    val newDirection: Direction
                    if (turn) {
                        if (cornersTurned >= 4) {
                            return TriState.FALSE
                        }

                        ++cornersTurned

                        newDirection = otherDir.opposite
                    } else {
                        newDirection = nextTargetDirection
                    }

                    val targetGroundLevelDelta = if (targetRigid) {
                        sourceGroundLevelDelta - deltaY
                    } else {
                        targetElement.groundLevelDelta
                    }

                    val targetPiece = PoolElementStructurePiece(
                        this.structureTemplateManager,
                        targetElement,
                        targetBoxPosition,
                        targetGroundLevelDelta,
                        targetRotation,
                        targetBB,
                        liquidSettings,
                    )

                    val junctionY = if (sourceRigid) {
                        sourceBoxY + sourceJigsawLocalY
                    } else if (targetRigid) {
                        targetBoxY + targetJigsawLocalY
                    } else {
                        sourceJigsawBaseHeight + deltaY / 2
                    }

                    if (sourcePiece != null) {
                        sourcePiece.addJunction(
                            JigsawJunction(
                                targetJigsawPos.x,
                                junctionY - sourceJigsawLocalY + sourceGroundLevelDelta,
                                targetJigsawPos.z,
                                deltaY,
                                targetProjection
                            )
                        )

                        targetPiece.addJunction(
                            JigsawJunction(
                                sourceJigsawPos.x,
                                junctionY - targetJigsawLocalY + targetGroundLevelDelta,
                                sourceJigsawPos.z,
                                -deltaY,
                                sourceProjection,
                            )
                        )
                    }

                    this.pieces.add(targetPiece)

                    this.placing.add(PieceState(targetPiece, nextTargetDirection, newDirection), placementPriority)

                    return TriState.TRUE
                }
            }
        }

        return TriState.DEFAULT
    }

    internal data class PieceState(
        val targetPiece: PoolElementStructurePiece,
        val targetDirection: Direction,
        val nextTargetDirection: Direction,
    )

    companion object {
        private val LOGGER: Logger = LogUtils.getLogger()
        private const val UNSET_HEIGHT = Int.MIN_VALUE

        fun placeWall(
            pools: Registry<StructureTemplatePool>,
            startPiece: PoolElementStructurePiece,
            chunkGenerator: ChunkGenerator,
            structureTemplateManager: StructureTemplateManager,
            pieces: MutableList<PoolElementStructurePiece>,
            random: RandomSource,
            doExpansionHack: Boolean,
            heightAccessor: LevelHeightAccessor,
            randomState: RandomState,
            poolAliasLookup: PoolAliasLookup,
            liquidSettings: LiquidSettings,
        ) {
            val element = startPiece.element

            if (element !is WallStructurePoolElement) {
                return
            }

            val targetWallStart = element.wallPool.value().getRandomTemplate(random)

            if (targetWallStart == EmptyPoolElement.INSTANCE) {
                return
            }

            var minX = Int.MAX_VALUE
            var minZ = Int.MAX_VALUE
            var targetY = startPiece.position.y
            var maxX = Int.MIN_VALUE
            var maxZ = Int.MIN_VALUE

            for (piece in pieces) {
                val pieceBounds = piece.boundingBox

                if (pieceBounds.minX() < minX) {
                    minX = pieceBounds.minX()
                }

                if (pieceBounds.maxX() > maxX) {
                    maxX = pieceBounds.maxX()
                }

                if (pieceBounds.minY() < targetY) {
                    targetY = pieceBounds.minY()
                }

                if (pieceBounds.minZ() < minZ) {
                    minZ = pieceBounds.minZ()
                }

                if (pieceBounds.maxZ() > maxZ) {
                    maxZ = pieceBounds.maxZ()
                }
            }

            var lowestDistance = Int.MAX_VALUE
            val validPositions = mutableListOf<Pair<BlockPos, Direction>>()

            fun testPos(x: Int, z: Int, direction: Direction) {
                val y = chunkGenerator.getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState)
                val distance = abs(y - targetY)

                if (distance < lowestDistance) {
                    lowestDistance = distance
                    validPositions.clear()
                    validPositions.add(BlockPos(x, y, z) to direction)
                }
            }

            for (x in minX..maxX step max(maxX - minX, 16)) {
                testPos(x, minZ, Direction.NORTH)
                testPos(x, maxZ, Direction.SOUTH)
            }

            for (z in minZ..maxZ step max(maxZ - minZ, 16)) {
                testPos(minX, z, Direction.WEST)
                testPos(maxX, z, Direction.EAST)
            }

            val (startPos, direction) = validPositions[random.nextInt(validPositions.size)]

            val sourceJigsawBlock = StructureTemplate.StructureBlockInfo(
                startPos,
                Blocks.JIGSAW.defaultBlockState()
                    .setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(direction, Direction.UP)),
                CompoundTag().apply {
                    putString("target", element.targetName.toString())
                }
            )

            val initialTargetDirection = Rotation.CLOCKWISE_90.rotate(direction)

            val placer = WallJigsawPlacer(pools, chunkGenerator, structureTemplateManager, pieces, random)

            val structureBounds = BoundingBox(minX, 0, minZ, maxX, 0, maxZ)

            placer.tryPlaceFromSource(
                sourceJigsawBlock,
                poolAliasLookup,
                element.wallPool,
                startPiece,
                null,
                1,
                BoundingBox(startPos.relative(direction.opposite)),
                initialTargetDirection,
                structureBounds,
                doExpansionHack,
                StructureTemplatePool.Projection.TERRAIN_MATCHING,
                heightAccessor,
                randomState,
                liquidSettings,
            )

            while (placer.placing.hasNext()) {
                val state = placer.placing.next()

                placer.tryPlacingChildren(
                    startPiece,
                    state.targetPiece,
                    state.targetDirection,
                    state.nextTargetDirection,
                    structureBounds,
                    doExpansionHack,
                    heightAccessor,
                    randomState,
                    poolAliasLookup,
                    liquidSettings,
                )
            }
        }

        private fun readPoolKey(
            blockInfo: StructureTemplate.StructureBlockInfo,
            aliasLookup: PoolAliasLookup
        ): ResourceKey<StructureTemplatePool> {
            val nbt = Objects.requireNonNull<CompoundTag>(blockInfo.nbt()) { "$blockInfo nbt was null" }
            val key = Pools.parseKey(nbt.getString("pool"))
            return aliasLookup.lookup(key)
        }
    }
}
