package net.msrandom.witchery.network.book

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.ritual.SmallRitual
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryBookItems
import net.msrandom.witchery.rite.Rite
import java.util.*

typealias RitualPage = Either<Holder<Rite>, SmallRitual>

val CIRCLE_MAGIC_PAGE_CODEC: Codec<RitualPage> = Codec.BOOL.dispatch("Small", {
    it.right().isPresent
}, {
    val codec: Codec<Either<Holder<Rite>, SmallRitual>> = if (it) {
        SmallRitual.REGISTRY.byNameCodec().xmap({ Either.right(it) }, { it.right().get() })
    } else {
        RegistryFixedCodec.create(Rite.REGISTRY).xmap({ Either.left(it) }, { it.left().get() })
    }

    codec.fieldOf("Ritual")
})

// Ugly workaround to generic issues, not sure if there's a better solution or not
@Suppress("UNCHECKED_CAST")
private val REGISTRY_BOOL_STREAM_CODEC = ByteBufCodecs.BOOL as StreamCodec<RegistryFriendlyByteBuf, Boolean>

private val CIRCLE_MAGIC_PAGE_STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, RitualPage> = REGISTRY_BOOL_STREAM_CODEC.dispatch({
    it.right().isPresent
}, {
    val codec: StreamCodec<RegistryFriendlyByteBuf, Either<Holder<Rite>, SmallRitual>> = if (it) {
        ByteBufCodecs.registry(SmallRitual.REGISTRY.key()).map({ Either.right(it) }, { it.right().get() })
    } else {
        ByteBufCodecs.holderRegistry(Rite.REGISTRY).map({ Either.left(it) }, { it.left().get() })
    }

    codec
})

class PacketSyncCircleMagicBook(hand: InteractionHand, private var ritePage: Optional<RitualPage>) :
    PacketSyncDynamicBook(hand, 0) {

    override fun apply(player: Player) {
        val heldItem = player.getItemInHand(hand)
        if (heldItem.item == WitcheryBookItems.CIRCLE_MAGIC_BOOK) {
            if (ritePage.isEmpty) {
                heldItem.remove(WitcheryComponents.ritualPage)
            } else {
                heldItem.set(WitcheryComponents.ritualPage, ritePage.get())
            }
        }
    }

    override fun type() = TYPE

    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PacketSyncCircleMagicBook> = StreamCodec.composite(
            INTERACTION_HAND_STREAM_CODEC, PacketSyncCircleMagicBook::hand,
            ByteBufCodecs.optional(CIRCLE_MAGIC_PAGE_STREAM_CODEC), PacketSyncCircleMagicBook::ritePage,
            ::PacketSyncCircleMagicBook,
        )

        val TYPE = CustomPacketPayload.Type<PacketSyncCircleMagicBook>(WitcheryResurrected.identifier("sync_circle_magic_book"))
    }
}
