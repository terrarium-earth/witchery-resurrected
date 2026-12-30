package net.msrandom.witchery.spell

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect

class HinderSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x5E79FF
        size = 1.5f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        val caster = spell.owner

        applyEntityEffect(level, hit, spell, (spell.effectLevel - 1) * 3.0) { target ->
            if (target !== caster && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                target.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1))
            }
        }
    }
}
