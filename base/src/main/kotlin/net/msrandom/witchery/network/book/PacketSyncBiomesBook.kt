package net.msrandom.witchery.network.book

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryBookItems
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket

class PacketSyncBiomesBook(val hand: InteractionHand, val biome: Holder<Biome>) : WitcheryInlineNetworkPacket {
    override fun apply(player: Player) {
        val stack = player.getItemInHand(hand)
        if (stack.item == WitcheryBookItems.biomesBook) {
            stack.set(WitcheryComponents.biome, biome)
        }
    }

    override fun type() = TYPE

    companion object {
        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketSyncBiomesBook> = StreamCodec.composite(
            INTERACTION_HAND_STREAM_CODEC, PacketSyncBiomesBook::hand,
            ByteBufCodecs.holderRegistry(Registries.BIOME), PacketSyncBiomesBook::biome,
            ::PacketSyncBiomesBook,
        )

        @JvmField
        val TYPE = CustomPacketPayload.Type<PacketSyncBiomesBook>(WitcheryResurrected.identifier("sync_biomes_book"))
    }
}
