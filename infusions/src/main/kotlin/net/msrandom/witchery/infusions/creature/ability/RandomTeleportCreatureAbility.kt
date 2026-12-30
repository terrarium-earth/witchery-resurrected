package net.msrandom.witchery.infusions.creature.ability

import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class RandomTeleportCreatureAbility : CreatureAbility() {
    override val type
        get() = InfusionsCreatureAbilitySerializers.randomTeleport

    override fun onActivate(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?) {
        for (a in 0 until 16) {
            val oldPosition = player.position()

            val targetX = player.x + (player.random.nextDouble() - 0.5) * 16.0

            val targetY = Mth.clamp(
                player.y + (player.random.nextInt(16) - 8).toDouble(),
                level.minBuildHeight.toDouble(),
                (level.minBuildHeight + (level as ServerLevel).logicalHeight - 1).toDouble()
            )

            val targetZ = player.z + (player.random.nextDouble() - 0.5) * 16.0

            if (player.randomTeleport(targetX, targetY, targetZ, true)) {
                level.gameEvent(GameEvent.TELEPORT, oldPosition, GameEvent.Context.of(player))

                level.playSound(
                    null,
                    player.x,
                    player.y,
                    player.z,
                    SoundEvents.PLAYER_TELEPORT,
                    SoundSource.PLAYERS
                )

                player.resetFallDistance()
                break
            }
        }
    }
}
