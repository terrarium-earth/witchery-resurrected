package net.msrandom.witchery.network

import net.minecraft.core.registries.Registries
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.common.Chant

class PacketUsePoppet(val poppet: Item) : WitcheryNetworkPacket {
    override fun type() = TYPE

    companion object {
        val TYPE = CustomPacketPayload.Type<PacketUsePoppet>(
            ResourceLocation.fromNamespaceAndPath(
                WitcheryResurrected.MOD_ID,
                "use_poppet",
            ),
        )

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketUsePoppet> = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), PacketUsePoppet::poppet,
            ::PacketUsePoppet,
        )
    }
}
