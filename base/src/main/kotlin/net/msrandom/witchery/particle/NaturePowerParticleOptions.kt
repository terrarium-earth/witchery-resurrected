package net.msrandom.witchery.particle

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import kotlin.experimental.and
import kotlin.experimental.or

data class NaturePowerParticleOptions @JvmOverloads constructor(
    private val type: ParticleType<NaturePowerParticleOptions>,
    val color: Int,
    val lifetime: Int,
    val gravity: Float = 0f,
    val scale: Float = 0f,
    val speed: Double = 1.0,
    val canMove: Boolean = false,
    val isCircling: Boolean = false,
) : ParticleOptions {
    override fun getType() = type

    companion object {
        const val CAN_MOVE_FLAG: Byte = 1
        const val IS_CIRCLING_FLAG: Byte = 2

        private fun flag(value: Boolean, flag: Byte) = if (value) {
            flag
        } else {
            0
        }

        fun codec(particleType: ParticleType<NaturePowerParticleOptions>): MapCodec<NaturePowerParticleOptions> = RecordCodecBuilder.mapCodec {
            it.group(
                it.point(particleType),
                ExtraCodecs.ARGB_COLOR_CODEC.fieldOf("color").forGetter(NaturePowerParticleOptions::color),
                Codec.INT.optionalFieldOf("lifetime", -1).forGetter(NaturePowerParticleOptions::lifetime),
                Codec.FLOAT.optionalFieldOf("gravity", 0f).forGetter(NaturePowerParticleOptions::gravity),
                Codec.FLOAT.optionalFieldOf("scale", 0f).forGetter(NaturePowerParticleOptions::scale),
                Codec.DOUBLE.optionalFieldOf("speed", 1.0).forGetter(NaturePowerParticleOptions::speed),
                Codec.BOOL.optionalFieldOf("can_move", false).forGetter(NaturePowerParticleOptions::canMove),
                Codec.BOOL.optionalFieldOf("is_circling", false).forGetter(NaturePowerParticleOptions::isCircling)
            ).apply(it, ::NaturePowerParticleOptions)
        }

        fun streamCodec(particleType: ParticleType<NaturePowerParticleOptions>): StreamCodec<RegistryFriendlyByteBuf, NaturePowerParticleOptions> =
            StreamCodec.composite(
                ByteBufCodecs.VAR_INT, NaturePowerParticleOptions::color,
                ByteBufCodecs.VAR_INT, NaturePowerParticleOptions::lifetime,
                ByteBufCodecs.FLOAT, NaturePowerParticleOptions::gravity,
                ByteBufCodecs.FLOAT, NaturePowerParticleOptions::scale,
                ByteBufCodecs.DOUBLE, NaturePowerParticleOptions::speed,
                ByteBufCodecs.BYTE, { (flag(it.canMove, CAN_MOVE_FLAG) or flag(it.isCircling, IS_CIRCLING_FLAG)) },
            ) { color, lifetime, gravity, scale, speed, flags ->
                NaturePowerParticleOptions(
                    particleType,
                    color,
                    lifetime,
                    gravity,
                    scale,
                    speed,
                    flags and CAN_MOVE_FLAG > 0,
                    flags and IS_CIRCLING_FLAG > 0,
                )
            }
    }
}
