package net.msrandom.witchery.particle

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.msrandom.witchery.init.WitcheryParticles

data class CauldronBubbleParticleOptions(val color: Int, val canMove: Boolean) : ParticleOptions {
    override fun getType() = WitcheryParticles.CAULDRON_BUBBLE

    companion object {
        @JvmField
        val CODEC: MapCodec<CauldronBubbleParticleOptions> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.ARGB_COLOR_CODEC.fieldOf("color").forGetter(CauldronBubbleParticleOptions::color),
                Codec.BOOL.fieldOf("can_move").forGetter(CauldronBubbleParticleOptions::canMove),
            ).apply(it, ::CauldronBubbleParticleOptions)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, CauldronBubbleParticleOptions> = ByteBufCodecs.VAR_INT.map({
            CauldronBubbleParticleOptions(it and 0xFFFFFF, it and 0x1000000 > 0)
        }, {
            if (it.canMove) {
                it.color or 0x1000000
            } else {
                it.color
            }
        })
    }
}
