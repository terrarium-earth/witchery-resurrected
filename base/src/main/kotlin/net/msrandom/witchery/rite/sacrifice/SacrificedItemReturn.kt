package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected

// TODO Use loot functions
interface SacrificedItemReturn {
    val serializer: SacrificedItemReturnSerializer<*>

    fun handleItem(stack: ItemStack): ItemStack

    companion object {
        @JvmField
        val CODEC: Codec<SacrificedItemReturn> = SacrificedItemReturnSerializer.REGISTRY.byNameCodec().dispatch(SacrificedItemReturn::serializer, SacrificedItemReturnSerializer<*>::codec)

        @Deprecated("This should not be serialized over network, so find way around that")
        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SacrificedItemReturn> = ByteBufCodecs.registry(SacrificedItemReturnSerializer.REGISTRY.key()).dispatch(SacrificedItemReturn::serializer, SacrificedItemReturnSerializer<*>::streamCodec)
    }
}

interface SacrificedItemReturnSerializer<T : SacrificedItemReturn> {
    val codec: MapCodec<T>

    @Deprecated("This should not be serialized over network, so find way around that")
    val streamCodec: StreamCodec<RegistryFriendlyByteBuf, T>

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<SacrificedItemReturnSerializer<*>>(WitcheryResurrected.identifier("sacrificed_item_return_type"))
    }
}
