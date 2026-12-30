package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.MapCodec
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class CopyDataSacrificedItemReturn(private val item: Item) : SacrificedItemReturn {
    override val serializer get() = Serializer

    override fun handleItem(stack: ItemStack): ItemStack {
        val newStack = item.defaultInstance

        newStack.applyComponents(stack.components)

        return newStack
    }

    object Serializer : SacrificedItemReturnSerializer<CopyDataSacrificedItemReturn> {
        override val codec: MapCodec<CopyDataSacrificedItemReturn> = BuiltInRegistries.ITEM
            .byNameCodec()
            .fieldOf("item")
            .xmap(::CopyDataSacrificedItemReturn, CopyDataSacrificedItemReturn::item)

        override val streamCodec: StreamCodec<RegistryFriendlyByteBuf, CopyDataSacrificedItemReturn> =
            ByteBufCodecs.registry(Registries.ITEM)
                .map(::CopyDataSacrificedItemReturn, CopyDataSacrificedItemReturn::item)
    }
}
