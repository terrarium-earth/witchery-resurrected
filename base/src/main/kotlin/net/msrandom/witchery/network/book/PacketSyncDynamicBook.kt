package net.msrandom.witchery.network.book

import io.netty.buffer.ByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket

val INTERACTION_HAND_STREAM_CODEC: StreamCodec<ByteBuf, InteractionHand> =
    ByteBufCodecs.BOOL.map(
        {
            if (it) {
                InteractionHand.OFF_HAND
            } else {
                InteractionHand.MAIN_HAND
            }
        },
        { it == InteractionHand.OFF_HAND },
    )

open class PacketSyncDynamicBook(val hand: InteractionHand, val page: Int) :
    WitcheryInlineNetworkPacket {
    override fun apply(player: Player) {
        val stack = player.getItemInHand(hand)

        if (stack.item !is WitcheryItemBook) {
            return
        }

        if (page == 0) {
            stack.remove(WitcheryComponents.page)
        } else {
            stack.set(WitcheryComponents.page, page)
        }
    }

    override fun type(): CustomPacketPayload.Type<out PacketSyncDynamicBook> = TYPE

    companion object {
        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketSyncDynamicBook> = StreamCodec.composite(
            INTERACTION_HAND_STREAM_CODEC, PacketSyncDynamicBook::hand,
            ByteBufCodecs.VAR_INT, PacketSyncDynamicBook::page,
            ::PacketSyncDynamicBook,
        )

        @JvmField
        val TYPE = CustomPacketPayload.Type<PacketSyncDynamicBook>(
            ResourceLocation.fromNamespaceAndPath(
                WitcheryResurrected.MOD_ID,
                "sync_book"
            )
        )
    }
}
