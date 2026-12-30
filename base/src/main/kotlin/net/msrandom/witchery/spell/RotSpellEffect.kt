package net.msrandom.witchery.spell

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.WitcheryDamageTypes
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class RotSpellEffect : ProjectileSpellEffect(2, true) {
    init {
        color = 0xFFE760
        size = 3f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        val caster = spell.owner

        for (hitEntity in level.getEntitiesOfClass(LivingEntity::class.java, spell.boundingBox.inflate(1.5))) {
            if (spell.distanceToSqr(hitEntity) > 2.25) {
                continue
            }

            val scale = hitEntity.getAttributeValue(Attributes.MAX_HEALTH) / hitEntity.getAttributeBaseValue(Attributes.MAX_HEALTH)
            val healthPercentage = (caster as? LivingEntity)?.let { it.health / it.maxHealth } ?: 1f
            val damage = (12 - healthPercentage * 10).coerceAtLeast(2f)
            hitEntity.hurt(level.damageSources().source(WitcheryDamageTypes.DEMONIC, caster), damage * scale.toFloat())
            hitEntity.playSound(SoundEvents.FLINTANDSTEEL_USE, 0.5f, hitEntity.randomPitch)
            level.addNewParticles(ParticleTypes.FLAME, hitEntity.x, hitEntity.y, hitEntity.z, 0.0, 20)
        }
    }
}
