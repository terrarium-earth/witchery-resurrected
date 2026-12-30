package net.msrandom.witchery.spell

import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.times
import kotlin.math.cos
import kotlin.math.sin

abstract class ProjectileSpellEffect @JvmOverloads constructor(spellCost: Int = 1, curse: Boolean = false, val heavy: Boolean = false) : SpellEffect(spellCost, curse) {
    var color = 0xFF0000
    var size = 1f

    var lifetime = -1

    private fun Float.toRadians() = Math.toRadians(toDouble())

    override fun perform(world: Level, player: Player, level: Int) {
        val motionX = -sin(player.yRot.toRadians()) * cos(player.xRot.toRadians())
        val motionY = -sin(player.xRot.toRadians())
        val motionZ = cos(player.yRot.toRadians()) * cos(player.xRot.toRadians())
        val look = player.getViewVector(1.0f)

        val entity = EntitySpellEffect(world, player, Vec3(motionX, motionY, motionZ), this, level)
        entity.playerCast = true

        if (lifetime > 0) {
            entity.setLifetime(lifetime)
        }

        world.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, player.blockPosition(), 0)

        entity.accelerationPower = 0.3

        entity.setPos(player.position() + look * 1.5 + Vec3(0.0, player.eyeHeight - 0.1, 0.0))

        world.addFreshEntity(entity)
    }

    abstract fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect)
}
