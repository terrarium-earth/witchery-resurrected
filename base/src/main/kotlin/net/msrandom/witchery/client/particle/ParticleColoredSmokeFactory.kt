package net.msrandom.witchery.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SmokeParticle
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.ColorParticleOption

class ParticleColoredSmokeFactory(private val sprites: SpriteSet) : ParticleProvider<ColorParticleOption> {
    override fun createParticle(
        type: ColorParticleOption,
        level: ClientLevel,
        x: Double,
        y: Double,
        z: Double,
        xSpeed: Double,
        ySpeed: Double,
        zSpeed: Double,
    ): Particle {
        return object : SmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, 1f, sprites) {
            init {
                // TODO Alpha?
                setColor(type.red, type.green, type.blue)
            }
        }
    }
}
