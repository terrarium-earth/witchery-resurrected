package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields

class SetColorBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean, override val dyeColor: DyeColor) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.setColor

    class Serializer : BrewActionType<SetColorBrewAction> {
        override val codec: MapCodec<SetColorBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                DyeColor.CODEC.fieldOf("color").forGetter(SetColorBrewAction::dyeColor)
            ).apply(it, ::SetColorBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, SetColorBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, SetColorBrewAction::hidden,
            DyeColor.STREAM_CODEC, SetColorBrewAction::dyeColor,
        ) { hidden, color ->
            SetColorBrewAction(HolderSet.empty(), 0, hidden, color)
        }
    }
}
