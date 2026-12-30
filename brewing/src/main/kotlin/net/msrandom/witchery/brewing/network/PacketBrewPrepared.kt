package net.msrandom.witchery.brewing.network

import net.msrandom.witchery.brewing.WitcheryBrewing
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.prepareSlot
import net.msrandom.witchery.brewing.item.BrewBagSlot
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket

class PacketBrewPrepared(private val slot: BrewBagSlot) : WitcheryInlineNetworkPacket {
    override fun apply(player: Player) {
        player.prepareSlot(slot)
    }

    override fun type() = TYPE

    companion object {
        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, PacketBrewPrepared> = BrewBagSlot.STREAM_CODEC.map(::PacketBrewPrepared, PacketBrewPrepared::slot)

        @JvmField
        val TYPE = CustomPacketPayload.Type<PacketBrewPrepared>(WitcheryBrewing.identifier("bag_brew_prepared"))
    }
}
