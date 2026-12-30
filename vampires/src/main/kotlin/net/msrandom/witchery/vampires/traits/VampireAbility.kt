package net.msrandom.witchery.vampires.traits;

import com.mojang.serialization.Codec
import io.netty.buffer.ByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.StringRepresentable

enum class VampireAbility(val initialCost: Int, val levelCap: Int, val entityAbility: Boolean = false) : StringRepresentable {
    DRINK(0, 1, true),
    TRANSFIX(50, 2, true),
    NIGHT_VISION(50, 2),
    SPEED(10, 4),
    BAT(50, 7),
    ULTIMATE(50, 10);

    override fun getSerializedName() = name.lowercase()

    companion object {
        @JvmField
        val CODEC: Codec<VampireAbility> = StringRepresentable.fromValues(entries::toTypedArray)

        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, VampireAbility> = ByteBufCodecs.idMapper(entries::get, VampireAbility::ordinal)

        @JvmStatic
        fun getMax(level: Int): VampireAbility {
            for (value in entries) {
                if (value.levelCap > level) {
                    return entries[value.ordinal - 1]
                }
            }

            return entries.last()
        }

        fun VampireAbility?.cycle(max: VampireAbility, reverse: Boolean = false): VampireAbility? {
            if (reverse) {
                return if (this == null) {
                    max
                } else if (ordinal == 0) {
                    null
                } else {
                    entries[ordinal - 1]
                }
            }

            return when (this) {
                max -> null
                null -> entries.first()
                else -> entries[ordinal + 1]
            }
        }
    }
}
