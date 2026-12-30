package net.msrandom.witchery.vampires.traits;

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.StringRepresentable
import net.msrandom.witchery.util.intClampingCodec

data class VampireUltimate(val type: Type, val charges: Int = 5) {
    companion object {
        @JvmField
        val CODEC: Codec<VampireUltimate> = RecordCodecBuilder.create {
            it.group(
                Type.CODEC.fieldOf("Type").forGetter(VampireUltimate::type),
                intClampingCodec(1, 5).fieldOf("Charges").forGetter(VampireUltimate::charges),
            ).apply(it, ::VampireUltimate)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, VampireUltimate> = StreamCodec.composite(
            Type.STREAM_CODEC, VampireUltimate::type,
            ByteBufCodecs.BYTE, { it.charges.toByte() },
            { type, charges -> VampireUltimate(type, charges.toInt()) }
        )
    }

    enum class Type : StringRepresentable {
        CALL_STORM,
        BAT_SWARM,
        TELEPORT;

        override fun getSerializedName() = name.lowercase()

        companion object {
            @JvmField
            val CODEC: Codec<Type> = StringRepresentable.fromValues(entries::toTypedArray)

            @JvmField
            val STREAM_CODEC: StreamCodec<ByteBuf, Type> = ByteBufCodecs.idMapper(entries::get, Type::ordinal)
        }
    }
}
