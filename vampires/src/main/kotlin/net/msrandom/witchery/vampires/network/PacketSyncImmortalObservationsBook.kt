package net.msrandom.witchery.vampires.network

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.network.book.PacketSyncDynamicBook
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.item.ItemImmortalObservationsBook
import net.msrandom.witchery.vampires.item.VampireComponents
import net.msrandom.witchery.vampires.item.VampireItems

class PacketSyncImmortalObservationsBook(hand: InteractionHand, page: Int) : PacketSyncDynamicBook(hand, page) {
    override fun apply(player: Player) {
        val stack = player.getItemInHand(hand)

        if (stack.item != VampireItems.immortalObservationsBook) {
            return
        }

        val bookLevel = stack.getOrDefault(VampireComponents.level, 0)

        if (page == 0 && bookLevel <= 0) {
            return
        }

        var importantPagesRead = page -
            ItemImmortalObservationsBook.BASE_PAGES -
            ItemImmortalObservationsBook.UNIMPORTANT_TORN_PAGES

        if (page > ItemImmortalObservationsBook.BASE_PAGES + ItemImmortalObservationsBook.EXTRA_PAGE_LEVEL_THRESHOLD) {
            importantPagesRead -= 1
        }

        val pagesRead = VampireDataExtensions.BOOK_PAGES_READ[player]

        if (pagesRead < importantPagesRead) {
            VampireDataExtensions.BOOK_PAGES_READ[player] = importantPagesRead
        }

        if (page <= ItemImmortalObservationsBook.maxPage(bookLevel)) {
            stack.set(WitcheryComponents.page, page)
        }
    }

    override fun type() = TYPE

    companion object {
        @JvmField
        val TYPE = CustomPacketPayload.Type<PacketSyncImmortalObservationsBook>(WitcheryVampires.identifier("sync_book"))

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketSyncImmortalObservationsBook> = PacketSyncDynamicBook.STREAM_CODEC
            .map(
                { PacketSyncImmortalObservationsBook(it.hand, it.page) },
                { it },
            )
    }
}
