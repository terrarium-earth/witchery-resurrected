package net.msrandom.witchery.spell

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect

class CloySpellEffect : ProjectileSpellEffect() {
    init {
        color = 0xFFE900
        size = 1.5f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        applyEntityEffect(level, hit, spell, (spell.effectLevel - 1) * 2.0) { target ->
            if (!target.hasEffect(MobEffects.CONFUSION)) {
                target.addEffect(MobEffectInstance(MobEffects.CONFUSION, 600))
            }
        }
    }
}
