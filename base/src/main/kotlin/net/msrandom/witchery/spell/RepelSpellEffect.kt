package net.msrandom.witchery.spell

import net.minecraft.world.effect.MobEffects
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.EntitySpellEffect

class RepelSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0xFFF999
        size = 3f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        val spellX = spell.deltaMovement.x
        val spellZ = spell.deltaMovement.z
        val caster = spell.owner

        applyEntityEffect(level, hit, spell, (spell.effectLevel - 1) * 3.0) { target ->
            if (spell.effectLevel == 2 || target !== caster) {
                val speed = if (target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) 3 else 1
                val deltaMovement = Vec3(spellX * speed, 0.3, spellZ * speed)
                target.deltaMovement = deltaMovement
                target.hurtMarked = true
            }
        }
    }
}
