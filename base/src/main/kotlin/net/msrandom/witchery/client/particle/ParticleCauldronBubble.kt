package net.msrandom.witchery.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.particle.TextureSheetParticle
import net.msrandom.witchery.particle.CauldronBubbleParticleOptions

class ParticleCauldronBubble(
    world: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    speedX: Double,
    speedY: Double,
    speedZ: Double,
    private val sprites: SpriteSet,
) : TextureSheetParticle(world, x, y, z, speedX, speedY, speedZ) {
    var canMove = false

    init {
        quadSize = 0.04f
        alpha = 0.2f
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
            yd -= 0.04 * gravity
            move(xd, yd, zd)
            if (onGround) {
                xd *= 0.7
                zd *= 0.7
            }
        }

        setSpriteFromAge(sprites)
    }

    override fun getRenderType(): ParticleRenderType = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT

    class Factory(private val sprites: SpriteSet) : ParticleProvider<CauldronBubbleParticleOptions> {
        override fun createParticle(
            type: CauldronBubbleParticleOptions,
            level: ClientLevel,
            x: Double,
            y: Double,
            z: Double,
            xSpeed: Double,
            ySpeed: Double,
            zSpeed: Double,
        ) = ParticleCauldronBubble(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites).apply {
            val color = type.color
            val canMove = type.canMove

            if (canMove) {
                lifetime = level.random.nextInt(10) + 15
                gravity = -0.02f
            } else {
                lifetime = level.random.nextInt(10) + 10
            }

            setColor((color shr 16 and 0xFF) / 255f, (color shr 8 and 0xFF) / 255f, (color and 0xFF) / 255f)
        }
    }
}
