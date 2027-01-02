package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.entity.FlamesEffectEntity
import net.msrandom.witchery.potion.WitcheryPotion

class PotionFlames : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (!targetEntity.level().isClientSide) {
            targetEntity.igniteForSeconds(amplifier * 2f + 2f)
            if (effectScale == 1.0) {
                FlamesEffectEntity.flames(targetEntity.level(), targetEntity.blockPosition(), amplifier, thrower?.uuid)
            }
        }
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
        if (!world.isClientSide) {
            FlamesEffectEntity.flames(world, position.relative(side), amplifier, permissionEntity?.uuid)
        }
    }

    override fun isInstantenous() = true
}
