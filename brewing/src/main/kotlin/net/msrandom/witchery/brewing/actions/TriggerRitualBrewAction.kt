package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.HolderSet
import net.minecraft.resources.ResourceKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.dispersal.Dispersal
import net.msrandom.witchery.cauldron.RitualBrewData
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.asComponent

class TriggerRitualBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.triggerRitual

    override fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {
        val builder = brewingData.brewBuilder
        val brewData = builder.data
        val dispersal = brewData.dispersal!!

        brewingData.setupRitual(
            Ritual.Data(
                brewData.effects,
                dispersal,
                builder.ritualTargets,
                extent = brewData.extent,
                linger = brewData.linger,
                brewingData.hasLeonardBoost(),
                brewingData.covenSize(),
            ),
            itemEntity,
        )
    }

    override fun isCauldronReady(cauldron: AbstractTileEntityWitchCauldron): Boolean {
        return super.isCauldronReady(cauldron) && cauldron.isFull
    }

    override fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) =
        brewBuilder.data.effects.isEmpty() || brewBuilder.data.dispersal == null

    object Ritual : TriggeredCauldronRitual<Ritual.Data> {
        override val codec get() = Data.CODEC

        override fun update(
            cauldron: AbstractTileEntityWitchCauldron,
            data: Data,
        ): CauldronRitualStatus {
            val target = data.mainTarget(cauldron)

            if (!isDistanceAllowed(cauldron.level!!, cauldron.blockPos, target.pos, target.dimension, data.covenSize, data.leonard)) {
                return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.TARGET_TOO_FAR)
            }

            if (data.effects.any { !it.validRitualCircles(cauldron, data.mainTarget(cauldron)) }) {
                return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.INVALID_CIRCLES)
            }

            return data.dispersal.updateRitual(cauldron, data, data.covenSize)
        }

        data class Data(
            val effects: List<ItemBrewEffectInstance>,
            val dispersal: Dispersal,
            val ritualTargets: List<GlobalPos>,
            val extent: Int,
            val linger: Int,
            val leonard: Boolean,
            val covenSize: Int,
        ) : RitualBrewData {
            override val ritual
                get() = BrewingCauldronRitualTypes.dispersed

            override val risk
                get() = if (leonard) {
                    1
                } else {
                    0
                }

            fun mainTarget(cauldron: AbstractTileEntityWitchCauldron): GlobalPos =
                ritualTargets.getOrElse(0) {
                    GlobalPos.of(cauldron.level!!.dimension(), cauldron.blockPos)
                }

            companion object {
                @JvmField
                val CODEC: MapCodec<Data> = RecordCodecBuilder.mapCodec {
                    it.group(
                        ItemBrewEffectInstance.CODEC.listOf().fieldOf("Effects").forGetter(Data::effects),
                        Dispersal.REGISTRY.byNameCodec().fieldOf("Dispersal").forGetter(Data::dispersal),
                        GlobalPos.CODEC.sizeLimitedListOf(2).fieldOf("Targets").forGetter(Data::ritualTargets),
                        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Extent", 0).forGetter(Data::extent),
                        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("Linger", 0).forGetter(Data::linger),
                        Codec.BOOL.optionalFieldOf("Leonard", false).forGetter(Data::leonard),
                        Codec.BYTE.xmap(Byte::toInt, Int::toByte).fieldOf("CovenSize").forGetter(Data::covenSize),
                    ).apply(it, ::Data)
                }
            }
        }
    }

    companion object {
        fun isDistanceAllowed(world: Level, pos: BlockPos, target: BlockPos, dimension: ResourceKey<Level>, covenSize: Int, leonard: Boolean): Boolean {
            if (world.dimension() != dimension) {
                return covenSize >= 6 && leonard
            }

            if (covenSize >= 6) {
                return true
            }

            val range = covenSize * 4 + 4
            val radius = range * range * 2
            return pos.distSqr(target) <= radius * radius
        }
    }
}
