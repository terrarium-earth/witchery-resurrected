package net.msrandom.witchery.symbology.network

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket
import net.msrandom.witchery.symbology.WitcherySymbology
import net.msrandom.witchery.symbology.WitcherySymbology.Companion.prepareSpell
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.symbology.spell.StrokeArray

@Deprecated("Should be inverted so server sends prepare packet to client")
class PacketSpellPrepared(private val strokes: StrokeArray) : WitcheryInlineNetworkPacket {
    override fun apply(player: Player) {
        val effect = SpellSymbol.getEffect(player.registryAccess(), strokes)

        if (effect != null) {
            player.prepareSpell(effect)
        }
    }

    override fun type() = TYPE

    companion object {
        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, PacketSpellPrepared> = StrokeArray.STREAM_CODEC.map(::PacketSpellPrepared, PacketSpellPrepared::strokes)

        @JvmField
        val TYPE = CustomPacketPayload.Type<PacketSpellPrepared>(WitcherySymbology.identifier("spell_prepared"))
    }
}
