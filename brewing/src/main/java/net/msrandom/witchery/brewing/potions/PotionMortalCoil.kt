package net.msrandom.witchery.brewing.potions

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.killPlayer

class PotionMortalCoil : WitcheryPotion(MobEffectCategory.HARMFUL, 0) {
    init {
        this.setIncurable()
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int) = duration == 1

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        val level = entity.level()

        if (level.isClientSide) {
            return true
        }

        val damageSource = level.damageSources().source(DAMAGE_TYPE)

        if (entity is Mob) {
            entity.hurt(damageSource, Float.MAX_VALUE)
            entity.health = 0f
        } else if (entity is Player) {
            entity.killPlayer(damageSource)
        }

        return true
    }

    companion object {
        @JvmField
        val DAMAGE_TYPE: ResourceKey<DamageType> = ResourceKey.create(Registries.DAMAGE_TYPE, WitcheryBrewing.identifier("mortal_coil"))
    }
}
