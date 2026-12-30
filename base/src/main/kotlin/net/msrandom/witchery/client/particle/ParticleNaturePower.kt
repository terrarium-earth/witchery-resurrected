package net.msrandom.witchery.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.particle.NaturePowerParticleOptions

class ParticleNaturePower(
    world: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    xSpeed: Double,
    ySpeed: Double,
    zSpeed: Double,
    private val sprites: SpriteSet,
) :
    TextureSheetParticle(world, x, y, z, xSpeed, ySpeed, zSpeed) {
    var canMove = false
    var circling = false
    var speed = 1.0

    init {
        setSpriteFromAge(sprites)
    }

    override fun tick() {
        xo = x
        yo = y
        zo = z

        if (age++ >= lifetime.coerceAtMost(600) || age < 0) {
            remove()
            return
        }

        if (canMove) {
            if (circling) {
                val motion = Vec3(xd, yd, zd).yRot(0.5f)
                xd = motion.x * speed * 1.08
                yd = motion.y * speed * 0.85
                zd = motion.z * speed * 1.08
            } else {
                yd -= gravity * 0.04
            }
            move(xd, yd, zd)
            if (onGround) {
                xd *= 0.7
                zd *= 0.7
            }
        }

        setSpriteFromAge(sprites)
    }

    override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

    class Factory(val sprites: SpriteSet) : ParticleProvider<NaturePowerParticleOptions> {
        override fun createParticle(
            particleOptions: NaturePowerParticleOptions,
            level: ClientLevel,
            x: Double,
            y: Double,
            z: Double,
            xSpeed: Double,
            ySpeed: Double,
            zSpeed: Double
        ) = ParticleNaturePower(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites).apply {
            val color = particleOptions.color

            // TODO Allow controlling alpha
            val red = FastColor.ARGB32.red(color) / 255f
            val green = FastColor.ARGB32.green(color) / 255f
            val blue = FastColor.ARGB32.blue(color) / 255f

            val scale = particleOptions.scale

            setColor(red, green, blue)
            setAlpha(1f)

            gravity = particleOptions.gravity

            if (scale > 0) {
                quadSize = scale * 0.1f
            }

            speed = particleOptions.speed
            canMove = particleOptions.canMove
            circling = particleOptions.isCircling

            if (particleOptions.lifetime >= 0) {
                lifetime = particleOptions.lifetime
            }
        }
    }
}
