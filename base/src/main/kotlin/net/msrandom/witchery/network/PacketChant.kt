package net.msrandom.witchery.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.common.Chant

class PacketChant(private val chant: Chant) : WitcheryInlineNetworkPacket {
    override fun apply(player: Player) = chant.execute(player)

    override fun type() = TYPE

    companion object {
        val TYPE = CustomPacketPayload.Type<PacketChant>(
            ResourceLocation.fromNamespaceAndPath(
                WitcheryResurrected.MOD_ID,
                "chant",
            ),
        )

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketChant> = StreamCodec.composite(
            ByteBufCodecs.registry(Chant.REGISTRY.key()), PacketChant::chant,
            ::PacketChant,
        )
    }
}
