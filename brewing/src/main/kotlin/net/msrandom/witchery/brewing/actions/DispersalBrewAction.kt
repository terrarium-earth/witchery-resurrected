package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields
import net.msrandom.witchery.brewing.dispersal.Dispersal
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems

class DispersalBrewAction(
    nullifiers: HolderSet<Item>,
    yieldPenalty: Int,
    hidden: Boolean,
    val dispersal: Dispersal,
    val durationScale: Float,
    // TODO Familiar power, decanting, bottling skill, and equipment bonuses should be decided here
    //  Not sure what to do about non-dispersal brews
) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.dispersal

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        brewBuilder.data.dispersal = dispersal
    }

    override fun bottle(data: BrewDataBuilder, capacityUsed: Int, forcedColor: DyeColor?): ItemStack {
        val item = if (data.linger > 0) {
            BrewingItems.lingeringBrew
        } else {
            BrewingItems.splashBrew
        }

        val durationScale = durationScale * dispersal.durationScale(data, data.linger, capacityUsed)

        return item.defaultInstance.apply {
            set(BrewingComponents.splashBrewData, data.buildSplash(forcedColor, capacityUsed, durationScale))
        }
    }

    class Serializer : BrewActionType<DispersalBrewAction> {
        override val codec: MapCodec<DispersalBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    Dispersal.REGISTRY.byNameCodec().fieldOf("dispersal").forGetter(DispersalBrewAction::dispersal),
                    ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("duration_scale", 0.5f)
                        .forGetter(DispersalBrewAction::durationScale),
                )
            ).apply(it, ::DispersalBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, DispersalBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, DispersalBrewAction::hidden,
            ByteBufCodecs.registry(Dispersal.REGISTRY.key()), DispersalBrewAction::dispersal,
            ByteBufCodecs.FLOAT, DispersalBrewAction::durationScale,
        ) { hidden, dispersal, durationScale ->
            DispersalBrewAction(HolderSet.empty(), 0, hidden, dispersal, durationScale)
        }
    }
}
