package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.level.pathfinder.PathFinder
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.mutations.entity.WingedMonkey

class WingedMonkeyPathNavigation(val monkey: WingedMonkey, level: Level) : PathNavigation(monkey, level) {

    private val bounds: AABB get() = this.monkey.pathfindingBoundingBox
    private val position: Vec3 get() = Vec3(this.monkey.x, bounds.minY, this.monkey.z)
    private val blockPos: BlockPos get() = BlockPos.containing(this.monkey.x, bounds.minY, this.monkey.z)
    private var isStuck = false

    override fun createPathFinder(maxVisitedNodes: Int): PathFinder {
        this.nodeEvaluator = WingedMonkeyNodeEvaluator()
        this.nodeEvaluator.setCanPassDoors(true)
        this.nodeEvaluator.setCanFloat(true)

        return PathFinder(this.nodeEvaluator, maxVisitedNodes * 2)
    }

    override fun canMoveDirectly(startPos: Vec3, stopPos: Vec3): Boolean =
        mob.level().clip(
            ClipContext(
                startPos,
                Vec3(stopPos.x, stopPos.y + bounds.ysize * 0.5, stopPos.z),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                mob
            )
        ).type == HitResult.Type.MISS

    override fun canUpdatePath(): Boolean = (this.canFloat() && this.mob.isInLiquid) || !this.mob.isPassenger
    override fun getTempMobPos(): Vec3 = this.position
    override fun isStableDestination(pos: BlockPos): Boolean = true

    override fun createPath(
        targets: Set<BlockPos?>,
        regionOffset: Int,
        offsetUpward: Boolean,
        accuracy: Int,
        followRange: Float
    ): Path? {
        return super.createPath(targets, regionOffset, offsetUpward, accuracy, followRange * 2)
    }

    private fun getNextEntityPos(): Vec3 {
        val nextNode = this.path!!.nextNode
        val bounds = this.bounds

        return Vec3(
            nextNode.x.toDouble() + 0.5,
            nextNode.y.toDouble() + (bounds.ysize - this.monkey.bbHeight),
            nextNode.z.toDouble() + 0.5
        )
    }

    private fun getNextNextPos(): Vec3 {
        val nextNode = Vec3.atBottomCenterOf(this.path!!.getNodePos(this.path!!.nextNodeIndex + 1))
        val bounds = this.bounds

        return Vec3(
            nextNode.x,
            nextNode.y + (bounds.ysize - this.monkey.bbHeight),
            nextNode.z
        )
    }

    override fun followThePath() {
        val vec3 = this.getTempMobPos()
        val bounds = this.bounds.inflate(0.25)
        val vec3i = this.getNextEntityPos()
        if (bounds.contains(vec3i) || this.canCutCorner(this.path!!.nextNode.type) && this.shouldTargetNextNodeInDirection(vec3)) {
            this.path!!.advance()
        }

        this.doStuckDetection(vec3)
    }

    override fun doStuckDetection(positionVec3: Vec3) {
        if (this.tick - this.lastStuckCheck > 100) {
            val f = if (this.mob.speed >= 1.0f) this.mob.speed else this.mob.speed * this.mob.speed
            val f1 = f * 100.0f * 0.25f
            if (positionVec3.distanceToSqr(this.lastStuckCheckPos) < (f1 * f1).toDouble()) {
                this.isStuck = true
                this.stop()
            } else {
                this.isStuck = false
            }

            this.lastStuckCheck = this.tick
            this.lastStuckCheckPos = positionVec3
        }

        if (this.path != null && !this.path!!.isDone) {
            val vec3 = this.getNextEntityPos()
            val vec3i = BlockPos.containing(vec3)
            val i = this.level.gameTime
            if (vec3i == this.timeoutCachedNode) {
                this.timeoutTimer += (i - this.lastTimeoutCheck)
            } else {
                this.timeoutCachedNode = vec3i
                val d0 = positionVec3.distanceTo(vec3)
                this.timeoutLimit = if (this.mob.speed > 0.0f) d0 / this.mob.speed.toDouble() * 10.0 else 0.0
            }

            if (this.timeoutLimit > 0.0 && this.timeoutTimer.toDouble() > this.timeoutLimit * 3.0) {
                this.resetStuckTimeout()
                this.stop()
            }

            this.lastTimeoutCheck = i
        }
    }

    override fun resetStuckTimeout() {
        super.resetStuckTimeout()
        this.isStuck = false
    }

    override fun shouldTargetNextNodeInDirection(vec: Vec3): Boolean {
        if (this.path!!.nextNodeIndex + 1 >= this.path!!.nodeCount) {
            return false
        } else {
            val vec3 = this.getNextEntityPos()
            if (!vec.closerThan(vec3, 2.0)) {
                return false
            } else if (this.canMoveDirectly(vec, this.getNextEntityPos())) {
                return true
            } else {
                val vec31 = this.getNextNextPos()
                val vec32 = vec3.subtract(vec)
                val vec33 = vec31.subtract(vec)
                val d0 = vec32.lengthSqr()
                val d1 = vec33.lengthSqr()
                val flag = d1 < d0
                val flag1 = d0 < 0.5
                if (!flag && !flag1) {
                    return false
                } else {
                    val vec34 = vec32.normalize()
                    val vec35 = vec33.normalize()
                    return vec35.dot(vec34) < 0.0
                }
            }
        }
    }

    override fun tick() {
        ++this.tick;
        if (this.hasDelayedRecomputation) {
            this.recomputePath()
        }

        if (!this.isDone) {
            if (this.canUpdatePath()) {
                this.followThePath()
            } else if (this.path != null && !this.path!!.isDone) {
                val pos = this.getNextEntityPos()
                val blockpos = this.blockPos
                if (blockpos.x == Mth.floor(pos.x) && blockpos.y == Mth.floor(pos.y) && blockpos.z == Mth.floor(pos.z)) {
                    this.path!!.advance()
                }
            }

            DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, 0.5f)
            if (!this.isDone) {
                val pos = this.getNextEntityPos()
                this.mob.getMoveControl().setWantedPosition(pos.x, pos.y, pos.z, this.speedModifier)
            }
        }
    }
}
