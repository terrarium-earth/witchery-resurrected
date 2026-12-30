package net.msrandom.witchery.vampires.potion

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.potion.PotionParalysis

class MesmerizedParalysisMobEffect(color: Int) : PotionParalysis(color) {
    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity is Player) {
            entity.addEffect(MobEffectInstance(WitcheryMobEffects.QUEASY, 1800, 0, true, true));
            return false
        }

        return true
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int) = duration <= 1
}
