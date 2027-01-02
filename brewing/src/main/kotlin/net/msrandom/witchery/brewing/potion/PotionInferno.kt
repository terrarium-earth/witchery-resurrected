package net.msrandom.witchery.brewing.potion

import net.minecraft.core.GlobalPos
import net.minecraft.world.entity.LivingEntity
import net.minecraft.sounds.SoundEvents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.MobSpawnType
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.isCauldronRitualCircleGlyph
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.summonEntity

class PotionInferno : WitcheryPotion(0xD816E), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun validRitualCircles(cauldron: AbstractTileEntityWitchCauldron, mainTarget: GlobalPos) =
        isCauldronRitualCircleGlyph(
            cauldron.targetLevel(mainTarget),
            mainTarget.pos,
            3,
            WitcheryBlocks.GLYPH_INFERNAL,
        )

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean {
        val k = 25 shr amplifier
        return k <= 0 || duration % k == 0
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        val world = entity.level()

        if (world.isClientSide) {
            return true
        }

        val entities = world.getEntitiesOfClass(LivingEntity::class.java, entity.boundingBox.inflate(1.5, 0.0, 1.5))
        for (otherEntity in entities) {
            if (entity !== otherEntity) {
                otherEntity.hurt(otherEntity.damageSources().source(DamageTypes.ON_FIRE, entity), 1.0f)
                otherEntity.level().playSound(
                    null,
                    otherEntity.blockPosition(),
                    SoundEvents.GHAST_SHOOT,
                    entity.soundSource,
                    0.5f,
                    otherEntity.randomPitch
                )
                otherEntity.level().addNewParticles(
                    ParticleTypes.FLAME,
                    otherEntity.x,
                    otherEntity.y,
                    otherEntity.z,
                    xOffset = otherEntity.bbWidth.toDouble(),
                    yOffset = otherEntity.bbHeight.toDouble()
                )
                if (amplifier <= 0) {
                    continue
                }
                otherEntity.igniteForSeconds(amplifier.toFloat())
            }
        }

        return true
    }

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        amplifier: Int
    ): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target)
            ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        level.summonEntity(WitcheryEntities.demon, MobSpawnType.TRIGGERED, target.pos, 0, 2) {
            level().addNewParticles(ParticleTypes.FLAME, x, y, z, 0.0, 20)
            level().playSound(null, x, y, z, SoundEvents.ENDER_DRAGON_GROWL, soundSource, 0.5f, randomPitch)
        }

        return null
    }
}
