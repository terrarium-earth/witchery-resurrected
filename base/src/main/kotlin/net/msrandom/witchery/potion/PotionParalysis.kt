package net.msrandom.witchery.potion

import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeMap
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.util.isNotBoss

open class PotionParalysis(color: Int) : WitcheryPotion(MobEffectCategory.HARMFUL, color) {
    init {
        setIncurable()
    }

    companion object {
        @JvmStatic
        fun canApplyToEntity(entity: LivingEntity, amplifier: Int): Boolean {
            return entity.isNotBoss && (entity !is Player || amplifier >= 2)
        }
    }
}
