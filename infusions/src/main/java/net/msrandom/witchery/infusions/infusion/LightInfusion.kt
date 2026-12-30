package net.msrandom.witchery.infusions.infusion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.BlockBarrier.Companion.setBlock
import net.msrandom.witchery.init.WitcheryBlocks.barrier
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.CircleUtils.hollow
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.getHitResult
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.placeShield
import net.msrandom.witchery.util.removeTarget

class LightInfusion : Infusion() {
    override val iconSpriteLocation: ResourceLocation
        get() = ICON

    override fun onLeftClickEntity(level: Level, player: Player, otherEntity: Entity) {
        if (level.isClientSide) {
            return
        }

        if (otherEntity !is LivingEntity) {
            return
        }

        val pos = otherEntity.blockPosition().above(4)

        for (dy in 0..BARRIER_RADIUS) {
            if (!level.isAir(pos.offset(0, dy, 0))) {
                return
            }

            for (direction in Direction.Plane.HORIZONTAL) {
                if (!level.isAir(pos.offset(direction.stepX, dy, direction.stepZ))) {
                    return
                }
            }
        }

        if (!consumeCharges(level, player, 5)) {
            return
        }

        CircleUtils.filled(BARRIER_RADIUS) { dx: Int, dz: Int ->
            updateBlock(level, pos.offset(dx, -1, dz), null)
            updateBlock(level, pos.offset(dx, BARRIER_HEIGHT, dz), null)
        }

        hollow(BARRIER_RADIUS) { x: Int, z: Int ->
            for (dy in 0..<BARRIER_HEIGHT) {
                updateBlock(level, pos.offset(x, dy, z), null)
            }
        }

        otherEntity.teleportTo(pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
    }

    override fun onUsingItemTick(stack: ItemStack, level: Level, player: Player, remainingUseDuration: Int) {
        if (!level.isClientSide) {
            val elapsedTicks = stack.getUseDuration(player) - remainingUseDuration
            if (elapsedTicks % 15 == 0 && elapsedTicks > 19) {
                this.bendLightAroundPlayer(level, player, consumeCharges(level, player, 1))
            }
            return
        }

        if (player.isPassenger) {
            return
        }

        // TODO Probably do this with an attribute modifier
        val pos = player.blockPosition().below(2)
        if (!level.getBlockState(pos).`is`(BlockTags.ICE)) {
            if (player.onGround()) {
                if (!player.isInWater) {
                    player.deltaMovement = player.deltaMovement.multiply(1.65, 1.0, 1.65)
                } else {
                    player.deltaMovement = player.deltaMovement.multiply(1.1, 1.0, 1.1)
                }
            }
        } else {
            player.deltaMovement = player.deltaMovement.multiply(1.1, 1.0, 1.1)
        }
    }

    private fun bendLightAroundPlayer(world: Level, player: Player, active: Boolean) {
        if (active) {
            player.addEffect(MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, true))
            val r: Int = AGGRO_DROP_RADIUS
            val bounds = AABB(
                player.x - r,
                player.y,
                player.z - r,
                player.x + r,
                player.y + BARRIER_RADIUS,
                player.z + r
            )
            for (entity in world.getEntitiesOfClass(Mob::class.java, bounds)) {
                if (entity.distanceToSqr(player) <= r * r) {
                    entity.removeTarget(player)
                }
            }
        } else {
            player.removeEffect(MobEffects.INVISIBILITY)
        }
    }

    override fun releaseUsing(stack: ItemStack, level: Level, player: Player, countdown: Int) {
        if (level.isClientSide) {
            return
        }

        this.bendLightAroundPlayer(level, player, false)
        val elapsedTicks = stack.getUseDuration(player) - countdown

        if (elapsedTicks >= 20 || !player.isShiftKeyDown) {
            return
        }

        val hit = player.getHitResult(16.0) ?: return
        if (hit is EntityHitResult) {
            val targetEntity = hit.entity
            if (targetEntity !is LivingEntity) {
                return
            }

            if (!consumeCharges(level, player, 3)) {
                return
            }

            val pos: BlockPos = targetEntity.blockPosition()

            CircleUtils.filled(1) { dx: Int, dz: Int ->
                updateBlock(level, pos.offset(dx, dz, -1), player)
            }

            val mutablePos = BlockPos.MutableBlockPos()
            for (dy in 0..<BARRIER_HEIGHT) {
                mutablePos.y = pos.y + dy

                hollow(BARRIER_RADIUS) { dx: Int, dz: Int ->
                    updateBlock(
                        level,
                        mutablePos.setX(pos.x + dx).setZ(pos.z + dz),
                        player
                    )
                }
            }

            CircleUtils.filled(BARRIER_RADIUS) { dx: Int, dz: Int ->
                updateBlock(level, pos.offset(dx, dz, BARRIER_HEIGHT), player)
            }
        } else if (hit is BlockHitResult && hit.type == HitResult.Type.BLOCK) {
            if (hit.direction == Direction.UP && consumeCharges(level, player, 3)) {
                level.placeShield(hit.blockPos, player.yRot) { pos -> setBarrierBlock(level, player, pos) }
                return
            }

            if (hit.direction == Direction.UP || !consumeCharges(level, player, 3)) {
                return
            }

            val sproutExtent = 16
            val isInitialBlockSolid = level.getBlockState(hit.blockPos).isSolid

            val start = if (hit.direction == Direction.UP && !isInitialBlockSolid) {
                0
            } else {
                1
            }

            for (i in start..<sproutExtent) {
                if (!setBlockIfNotSolid(level, hit.blockPos.relative(hit.direction, i), player)) {
                    break
                }
            }
        }
    }

    private fun updateBlock(world: Level, pos: BlockPos, player: Player?) {
        val state = world.getBlockState(pos)

        if ((!state.isSolid || state.block === barrier || state.isAir) && world.checkPlayerPermissions(player, pos)) {
            setBlock(world, pos, BARRIER_TICKS_TO_LIVE, true, player)
        }
    }

    companion object {
        private const val BARRIER_TICKS_TO_LIVE: Int = 200
        private const val BARRIER_RADIUS = 2
        private const val BARRIER_HEIGHT = 3
        private const val AGGRO_DROP_RADIUS = 20

        private val ICON: ResourceLocation = ResourceLocation.withDefaultNamespace("block/snow")

        private fun setBlockIfNotSolid(world: Level, pos: BlockPos, player: Player?): Boolean {
            if (world.getBlockState(pos).canBeReplaced() && world.checkPlayerPermissions(player, pos)) {
                setBlock(world, pos, BARRIER_TICKS_TO_LIVE, true, player)
                return true
            }
            return false
        }

        fun setBarrierBlock(world: Level, player: Player?, pos: BlockPos) {
            val state = world.getBlockState(pos)
            if ((state.canBeReplaced() || state.block === barrier) && world.checkPlayerPermissions(player, pos)) {
                setBlock(world, pos, BARRIER_TICKS_TO_LIVE, true, player)
            }
        }
    }
}
