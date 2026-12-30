package net.msrandom.witchery.cauldron

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.cauldron.RecipeCauldronRitual.Data
import net.msrandom.witchery.init.WitcheryCauldronRitualTypes

interface TriggeredCauldronRitual<DataT : RitualBrewData> {
    val codec: MapCodec<DataT>

    fun update(
        cauldron: AbstractTileEntityWitchCauldron,
        data: DataT,
    ): CauldronRitualStatus

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<TriggeredCauldronRitual<*>>(WitcheryResurrected.identifier("cauldron_ritual_type"))
    }
}

interface RitualBrewData {
    val ritual: TriggeredCauldronRitual<*>

    val risk
        get() = 0
}

abstract class ItemCauldronRitual<DataT : RitualBrewData> : TriggeredCauldronRitual<DataT> {
    override fun update(
        cauldron: AbstractTileEntityWitchCauldron,
        data: DataT,
    ): CauldronRitualStatus {
        val level = cauldron.level!!
        val position = cauldron.blockPos
        val result = createItem(data)

        if (!result.isEmpty) {
            val stage = cauldron.ritualStage - AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES

            val item = ItemEntity(level, position.x + 0.5, position.y + 1.5, position.z + 0.5, result)
            item.setDeltaMovement(0.0, 0.2, 0.0)
            level.addFreshEntity(item)

            return CauldronRitualStatus.success(stage >= amount(data))
        }

        return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)
    }

    open fun amount(data: DataT): Int = 1
    abstract fun createItem(data: DataT): ItemStack
}

object RecipeCauldronRitual : ItemCauldronRitual<Data>() {
    override val codec: MapCodec<Data>
        get() = RecordCodecBuilder.mapCodec {
            it.group(
                ItemStack.CODEC.fieldOf("Item").forGetter(Data::result),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("Stacks", 1).forGetter(Data::stacks),
            ).apply(it, ::Data)
        }

    override fun amount(data: Data) = data.stacks
    override fun createItem(data: Data) = data.result.copy()

    data class Data(val result: ItemStack, val stacks: Int) : RitualBrewData {
        override val ritual get() = WitcheryCauldronRitualTypes.recipe
    }
}
