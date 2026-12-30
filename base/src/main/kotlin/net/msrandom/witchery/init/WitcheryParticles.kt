package net.msrandom.witchery.init

import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ParticleTypeRegistrar.register
import net.msrandom.kotlinutils.registry.ParticleTypeRegistrar.registering
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.particle.CauldronBubbleParticleOptions
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.util.getValue

object WitcheryParticles : ContentRegistrar<ParticleType<*>>(Registries.PARTICLE_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val naturePower by registering(NaturePowerParticleOptions::codec, NaturePowerParticleOptions::streamCodec)

    @JvmStatic
    val CAULDRON_BUBBLE: ParticleType<CauldronBubbleParticleOptions> by register<CauldronBubbleParticleOptions>(
        "cauldron_bubble",
        { CauldronBubbleParticleOptions.CODEC },
        { CauldronBubbleParticleOptions.STREAM_CODEC },
    )

    @JvmStatic
    val coloredSmoke: ParticleType<ColorParticleOption> by registering(
        ColorParticleOption::codec,
        ColorParticleOption::streamCodec,
    )
}
