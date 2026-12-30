package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.entity.EntitySpellEffect

// TODO (release) rename to something starting with S
class DazeSpellEffect : ProjectileSpellEffect(5, heavy = true) {
    init {
        color = 0x4FF
        size = 1.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit !is EntityHitResult) {
            return
        }

        val target = hit.entity
        if (target is LivingEntity) {
            if (!target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                target.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6000, 9))
            }
        }
    }
}
