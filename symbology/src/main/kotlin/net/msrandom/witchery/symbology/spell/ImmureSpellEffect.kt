package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.randomPitch

class ImmureSpellEffect : ProjectileSpellEffect(10, true) {
    init {
        color = 0xA30FFF
        size = 1.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        val caster = spell.owner

        if (caster !is Player || hit !is EntityHitResult) {
            return
        }

        val target = hit.entity

        if (target !is Mob) {
            return
        }

        if (PotionEnslaved.canCreatureBeEnslaved(target)) {
            if (PotionEnslaved.setEnslaverForMob(target, caster)) {
                target.playSound(SoundEvents.ZOMBIE_INFECT, 0.5f, target.randomPitch)
                (world as ServerLevel).sendParticles(ParticleTypes.EFFECT, target.x, target.y, target.z, 20, 1.0, 2.0, 1.0, 0.0)
            }
        }
    }
}
