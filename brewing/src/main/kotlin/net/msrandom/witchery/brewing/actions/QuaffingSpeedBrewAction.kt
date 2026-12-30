package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields

class QuaffingSpeedBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean, val speed: Int) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.speed

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        brewBuilder.data.drinkingSpeed += speed
    }

    class Serializer : BrewActionType<QuaffingSpeedBrewAction> {
        override val codec: MapCodec<QuaffingSpeedBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                ExtraCodecs.POSITIVE_INT.fieldOf("speed").forGetter(QuaffingSpeedBrewAction::speed)
            ).apply(it, ::QuaffingSpeedBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, QuaffingSpeedBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, QuaffingSpeedBrewAction::hidden,
            ByteBufCodecs.VAR_INT, QuaffingSpeedBrewAction::speed,
        ) { hidden, speed ->
            QuaffingSpeedBrewAction(HolderSet.empty(), 0, hidden, speed)
        }
    }
}
