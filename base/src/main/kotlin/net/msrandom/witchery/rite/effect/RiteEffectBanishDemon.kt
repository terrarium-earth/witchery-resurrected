package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.randomPitch

class RiteEffectBanishDemon(
    private val entityTypes: HolderSet<EntityType<*>>,
    private val radius: Int,
) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.banishing

    override fun update(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit,
    ): RiteStep.Result {
        level.playSound(
            null,
            pos,
            SoundEvents.FIRE_EXTINGUISH,
            SoundSource.PLAYERS,
            0.5f,
            level.randomPitch,
        )

        val bounds = AABB.encapsulatingFullBlocks(pos - radius, pos + radius)

        val banishable = level.getEntitiesOfClass(Mob::class.java, bounds) {
            entityTypes.contains(it.type.builtInRegistryHolder()) && pos.distSqr(it.blockPosition()) < radius * radius
        }

        for (entity in banishable) {
            entity.discard()
            level.addNewParticles(
                ParticleTypes.POOF,
                pos.x + 0.5,
                pos.y.toDouble(),
                pos.z + 0.5,
                xOffset = 3.0,
                yOffset = 3.0,
                count = 60,
            )
        }

        return RiteStep.Result.Complete
    }

    companion object {
        val CODEC: MapCodec<RiteEffectBanishDemon> = RecordCodecBuilder.mapCodec {
            it.group(
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(RiteEffectBanishDemon::entityTypes),
                Codec.INT.optionalFieldOf("radius", 9).forGetter(RiteEffectBanishDemon::radius)
            ).apply(it, ::RiteEffectBanishDemon)
        }
    }
}
