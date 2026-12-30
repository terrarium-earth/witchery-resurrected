package net.msrandom.witchery.mutations.effect

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.sounds.SoundEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ambient.Bat
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

private fun createOwls(victim: LivingEntity, count: Int) {
    val level = victim.level()

    repeat(count) {
        val owl = Owl(level)

        owl.moveTo(
            victim.x - level.random.nextInt(5) + 2.0,
            victim.y + victim.bbHeight + level.random.nextInt(2) + 1.0,
            victim.z - level.random.nextInt(5) + 2.0,
            0.0f,
            0.0f,
        )

        owl.brain.setMemory(MemoryModuleType.ATTACK_TARGET, victim)
        owl.setLifetime(400)
        level.addFreshEntity(owl)
        owl.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, level.randomPitch)
        level.addNewParticles(ParticleTypes.PORTAL, owl.x, owl.y, owl.z)
    }
}

class PotionBodega : WitcheryPotion(MobEffectCategory.HARMFUL, 0) {
    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, indirectSource: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (indirectSource is Player && indirectSource.hasFamiliarPower(FamiliarTags.FAMILIAR_GRANTS_BROOM_MASTERY) && targetEntity !is Owl && targetEntity !is Bat) {
            if (effectScale == 1.0) {
                createOwls(targetEntity, amplifier + targetEntity.random.nextInt(2) + 3)
            } else if (targetEntity.random.nextInt(20) == 0) {
                createOwls(targetEntity, amplifier + 1)
            }
        }
    }

    override fun isInstantenous() = true
}
