package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.MapCodec
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.msrandom.witchery.brewing.actions.BrewingCauldronRitualTypes
import net.msrandom.witchery.cauldron.RitualBrewData
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.summonEntity

class SummonLeonardBrewEffect : BrewEffect(0) {
    override val type: BrewEffectType
        get() = BrewEffectType.RITUAL

    override fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {
        super.setupRitual(cauldron, brewingData, stack, itemEntity)

        brewingData.setupRitual(Ritual.Data, itemEntity)
    }

    object Ritual : TriggeredCauldronRitual<Ritual.Data> {
        override val codec: MapCodec<Data> = MapCodec.unit(Data)

        override fun update(
            cauldron: AbstractTileEntityWitchCauldron,
            data: Data,
        ): CauldronRitualStatus {
            val world = cauldron.level!!
            val position = cauldron.blockPos

            val creature = world.summonEntity(BrewingEntities.leonard, MobSpawnType.TRIGGERED, position.above(), 0, 0) {
                level().playSound(
                    null,
                    x,
                    y,
                    z,
                    SoundEvents.WITHER_SPAWN,
                    soundSource,
                    0.5f,
                    world.randomPitch,
                )

                level().addNewParticles(
                    ParticleTypes.POOF,
                    x,
                    y,
                    z,
                    0.0,
                    20,
                    1.0,
                    bbHeight.toDouble(),
                )

                setPersistenceRequired()
            }

            if (creature != null) {
                return CauldronRitualStatus.success(true)
            }

            return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)
        }

        object Data : RitualBrewData {
            override val ritual get() = BrewingCauldronRitualTypes.summonLeonard
        }
    }
}
