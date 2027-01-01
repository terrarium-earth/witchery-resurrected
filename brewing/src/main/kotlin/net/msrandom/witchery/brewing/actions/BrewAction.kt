package net.msrandom.witchery.brewing.actions

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.mojang.serialization.Codec
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.neoforged.neoforge.registries.datamaps.DataMapType

interface EffectBrewAction {
    val capacityRequired: Int
    val name: Component
}

abstract class BrewAction protected constructor(
    val nullifiers: HolderSet<Item>,
    val yieldPenalty: Int,
    val hidden: Boolean,
) {
    abstract val type: BrewActionType<*>

    open val effectFactory: (BrewBuilder.(stack: ItemStack) -> ItemBrewEffectInstance?)?
        get() = null

    open val dyeColor: DyeColor?
        get() = null

    // TODO This does not recompute the builder data, making it inaccurate.
    fun processNullifiers(cauldron: AbstractTileEntityWitchCauldron) {
        if (nullifiers.size() <= 0) {
            return
        }

        for (i in cauldron.containerSize - 1 downTo 0) {
            if (cauldron.getItem(i).`is`(nullifiers)) {
                cauldron.removeItemNoUpdate(i)
            }
        }
    }

    open fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {}

    open fun isCauldronReady(cauldron: AbstractTileEntityWitchCauldron): Boolean = cauldron.isReady
    open fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter): Boolean = false
    open fun updateCapacity(counter: CapacityCounter) {}
    open fun updateCauldron(cauldron: AbstractTileEntityWitchCauldron, item: ItemEntity?) {}

    open fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {}

    open fun bottle(data: BrewDataBuilder, capacityUsed: Int, forcedColor: DyeColor?): ItemStack = ItemStack.EMPTY
    open fun appendHoverText(tooltipComponents: MutableList<Component>) {}

    companion object {
        @JvmField
        val CODEC: Codec<BrewAction> = BrewActionType.REGISTRY.byNameCodec().dispatch(BrewAction::type, BrewActionType<*>::codec)

        @JvmField
        val DATA_MAP: DataMapType<Item, BrewAction> = DataMapType.builder(WitcheryBrewing.identifier("brew_action"), Registries.ITEM, CODEC).synced(CODEC, true).build()

        fun forItem(item: Item) =
            item.builtInRegistryHolder().getData(DATA_MAP)
    }
}
