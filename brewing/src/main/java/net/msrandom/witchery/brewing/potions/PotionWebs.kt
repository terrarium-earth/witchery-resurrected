package net.msrandom.witchery.brewing.potions

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.item.brews.ItemWebsBrew
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.canReplace

class PotionWebs : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val isFilterable: Boolean
        get() = false

    override val effect: MobEffect
        get() = this

    override fun isInstantenous(): Boolean {
        return true
    }

    override fun applyInstantenousEffect(
        source: Entity?,
        thrower: Entity?,
        targetEntity: LivingEntity,
        amplifier: Int,
        effectScale: Double
    ) {
        this.placeWeb(targetEntity.level(), targetEntity.blockPosition(), amplifier, Direction.UP, thrower, true)
    }

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        this.placeWeb(world, position, amplifier, side, permissionEntity, playerThrown)
    }

    private fun placeWeb(world: Level, pos: BlockPos, amplifier: Int, side: Direction, source: Entity?, playerThrown: Boolean) {
        val location = run {
            val targetPos = if (canReplace(world, pos, source, playerThrown)) {
                var below = pos.below()

                while (canReplace(world, below, source, playerThrown)) {
                    below = below.below()
                }

                below.above()
            } else if (side == Direction.UP) {
                pos.above()
            } else if (
                side != Direction.DOWN &&
                canReplace(world, pos.relative(side), source, playerThrown) &&
                !canReplace(world, pos.offset(side.stepX, -1, side.stepZ), source, playerThrown)
            ) {
                pos.relative(side)
            } else {
                null
            }

            if (targetPos != null) {
                val replaceBlock = world.getBlockState(targetPos)
                if (world.isBlockBreakable(source, playerThrown, targetPos, replaceBlock)) {
                    targetPos
                } else {
                    return
                }
            } else {
                return
            }
        }

        if (amplifier == 0) {
            ItemWebsBrew.setWeb(world, location, source, playerThrown)
        } else {
            ItemWebsBrew.explodeWeb(world, location, side, source, playerThrown, amplifier > 1)
        }

        if (amplifier <= 1) {
            return
        }

        for (y in arrayOf(-1, 1)) {
            for (i in arrayOf(-1, 1)) {
                ItemWebsBrew.setWeb(world, location.offset(i, y, 0), source, playerThrown)
            }

            for (i in arrayOf(-1, 1)) {
                ItemWebsBrew.setWeb(world, location.offset(0, y, i), source, playerThrown)
            }
        }
    }
}
