package net.msrandom.witchery.brewing.item;

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

enum class BrewBagSlot(val x: Int, val y: Int) {
    UP(0, -32),
    UP_RIGHT(24, -24),
    RIGHT(32, 0),
    DOWN_RIGHT(24, 24),
    DOWN(0, 32),
    DOWN_LEFT(-24, 24),
    LEFT(-32, 0),
    UP_LEFT(-24, -24);

    val index: Int
        get() = ordinal

    override fun toString() = name.lowercase()

    companion object {
        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, BrewBagSlot> = ByteBufCodecs.idMapper(::byIndex, BrewBagSlot::index)

        @JvmStatic
        fun byIndex(index: Int) = entries[index]
    }
}
