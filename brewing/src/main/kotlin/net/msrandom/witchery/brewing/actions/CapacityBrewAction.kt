package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.translationComponent

class CapacityBrewAction(
    nullifiers: HolderSet<Item>,
    yieldPenalty: Int,
    hidden: Boolean,
    val increment: Int,
    val ceiling: Int,
    private val removeUpgradeLimit: Boolean = false,
) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.capacity

    override fun updateCapacity(counter: CapacityCounter) {
        if (counter.total < ceiling) {
            counter.remaining += increment
        }
    }

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        if (removeUpgradeLimit) {
            brewBuilder.unlimitedUpgrades = true
        }
    }

    override fun appendHoverText(tooltipComponents: MutableList<Component>) {
        super.appendHoverText(tooltipComponents)
        tooltipComponents.add(translationComponent("${BrewingItems.witchesBrewsBook.descriptionId}.tooltip.capacity", increment))
    }

    class Serializer : BrewActionType<CapacityBrewAction> {
        override val codec: MapCodec<CapacityBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    ExtraCodecs.POSITIVE_INT.fieldOf("increase").forGetter(CapacityBrewAction::increment),
                    ExtraCodecs.POSITIVE_INT.fieldOf("limit").forGetter(CapacityBrewAction::ceiling),
                    Codec.BOOL.optionalFieldOf("remove_upgrade_limit", false).forGetter(CapacityBrewAction::removeUpgradeLimit),
                )
            ).apply(it, ::CapacityBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, CapacityBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, CapacityBrewAction::hidden,
            ByteBufCodecs.VAR_INT, CapacityBrewAction::increment,
            ByteBufCodecs.VAR_INT, CapacityBrewAction::ceiling,
            ByteBufCodecs.BOOL, CapacityBrewAction::removeUpgradeLimit
        ) { hidden, increase, limit, removeUpgradeLimit ->
            CapacityBrewAction(HolderSet.empty(), 0, hidden, increase, limit, removeUpgradeLimit)
        }
    }
}
