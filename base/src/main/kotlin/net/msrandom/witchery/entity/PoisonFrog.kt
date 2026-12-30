package net.msrandom.witchery.entity

import com.mojang.serialization.Codec
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.frog.Frog
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.event.tick.EntityTickEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries

// TODO Move more features to self-contained objects like this which handle the relevant registration and events
object PoisonFrog : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryResurrected.MOD_ID) {
    private val poisonTimer = ExtendedDataType<Frog, Int>("poison_timer", this, -1, Codec.INT)

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Post) {
        val frog = event.entity

        if (frog !is Frog) {
            return
        }

        val poisonTimer = poisonTimer[frog]

        if (poisonTimer < 0) {
            return
        }

        if (poisonTimer > 1) {
            PoisonFrog.poisonTimer[frog] = poisonTimer - 1
            return
        }

        val level = frog.level()
        frog.discard()

        val entitiesToPoison = level.getEntitiesOfClass(LivingEntity::class.java, frog.boundingBox.inflate(3.0, 2.0, 3.0))

        if (entitiesToPoison.isNotEmpty()) {
            for (entity in entitiesToPoison) {
                val distanceSquared = frog.distanceToSqr(entity)
                if (distanceSquared < 9.0) {
                    entity.addEffect(MobEffectInstance(MobEffects.POISON, 60, 0))
                }
            }
        }

        frog.playSound(SoundEvents.FROG_LONG_JUMP, 0.5f, frog.randomPitch)

        level.addNewParticles(ParticleTypes.ITEM_SLIME, frog.x, frog.y, frog.z, xOffset = 2.0)

        level.addNewParticles(
            ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0),
            frog.x,
            frog.y,
            frog.z,
            xOffset = 2.0,
        )
    }

    fun Frog.setPoisonTimer(lifetime: Int) {
        poisonTimer[this] = lifetime
    }
}
