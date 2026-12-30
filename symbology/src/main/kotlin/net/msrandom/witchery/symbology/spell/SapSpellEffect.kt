package net.msrandom.witchery.symbology.spell

import net.minecraft.world.effect.MobEffects
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.entity.EntitySpellEffect

// TODO (release) rename to something starting with E
class SapSpellEffect : ProjectileSpellEffect(1, heavy = true) {
    init {
        color = 0xFF077B
        size = 1.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        applyEntityEffect(world, hit, spell, (spell.effectLevel - 1) * 2.0) { target ->
            if (target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                target.removeEffect(MobEffects.MOVEMENT_SLOWDOWN)
            }
            if (target.hasEffect(MobEffects.DIG_SLOWDOWN)) {
                target.removeEffect(MobEffects.DIG_SLOWDOWN)
            }
            if (target.hasEffect(MobEffects.CONFUSION)) {
                target.removeEffect(MobEffects.CONFUSION)
            }
        }
    }
}
