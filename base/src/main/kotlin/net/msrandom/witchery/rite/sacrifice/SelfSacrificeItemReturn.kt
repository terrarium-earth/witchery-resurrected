package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.MapCodec
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack

object SelfSacrificeItemReturn : SacrificedItemReturn {
    override val serializer get() = Serializer

    override fun handleItem(stack: ItemStack): ItemStack = stack.copy()

    object Serializer : SacrificedItemReturnSerializer<SelfSacrificeItemReturn> {
        override val codec: MapCodec<SelfSacrificeItemReturn> = MapCodec.unit(SelfSacrificeItemReturn)
        override val streamCodec: StreamCodec<RegistryFriendlyByteBuf, SelfSacrificeItemReturn> = StreamCodec.unit(SelfSacrificeItemReturn)
    }
}
