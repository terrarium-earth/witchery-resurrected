package net.msrandom.witchery.covens.entity

import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.block.BlockHeartGlyph.Companion.activateBlock
import net.msrandom.witchery.config.WitcheryConfigOptions.allowCovenWitchVisits
import net.msrandom.witchery.covens.WitcheryCovens
import net.msrandom.witchery.covens.entity.CovenDataExtensions.covenWitches
import net.msrandom.witchery.covens.entity.EntityCovenWitch.Companion.summonCovenMember
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.randomPitch
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import kotlin.jvm.optionals.getOrNull

object CommonEvents {
    @SubscribeEvent
    fun onPlayerInteract(event: PlayerInteractEvent.RightClickBlock) {
        if (event.itemStack.item !== WitcheryCovens.seerStone) {
            return
        }

        val covenSize: Int = covenWitches[event.entity].size

        activateBlock(
            event.level,
            event.pos,
            event.entity,
            { ritual ->
                val nearbyWitches = event.level.getEntitiesOfClass(
                    EntityCovenWitch::class.java,
                    event.entity.boundingBox.inflate(64.0, 16.0, 64.0)
                ) {
                    it.isTame && it.owner == event.entity
                }

                for (witch in nearbyWitches) {
                    witch.playSound(
                        SoundEvents.ENDERMAN_TELEPORT,
                        0.5f,
                        witch.randomPitch
                    )

                    event.level.broadcastEntityEvent(witch, EntityEvent.ZOMBIE_CONVERTING)
                    witch.discard()
                }

                ritual.steps.add(0, EntityCovenWitch.SummonCovenRiteStep)
            },
            covenSize
        )

        event.cancellationResult = InteractionResult.sidedSuccess(event.level.isClientSide)
        event.setCanceled(true)
    }

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Pre) {
        val player = event.entity
        val level = player.level()
        val counter = level.gameTime

        if (player !is Player) {
            return
        }

        if (level.isClientSide) {
            return
        }

        if (counter % 100L != 0L) {
            return
        }

        if (!allowCovenWitchVisits) {
            return
        }

        if (covenWitches[player].isEmpty()) {
            return
        }

        if (player.getRandom().nextInt(20) != 0) {
            return
        }

        val serverPlayer = (player as ServerPlayer)

        if (level.dimension() != serverPlayer.respawnDimension) {
            return
        }

        val pos = serverPlayer.respawnPosition

        if (pos != null && pos.distSqr(player.blockPosition()) < 256) {
            summonCovenMember(level, player, 1800)
        }
    }

    @SubscribeEvent
    fun entityKilled(event: LivingDeathEvent) {
        val killer = event.source.entity

        if (killer !is Player) {
            return
        }

        val petId = CovenDataExtensions.covenWitchQuestPetId[killer].getOrNull()

        if (event.entity.uuid == petId) {
            CovenDataExtensions.killedCovenWitchQuestPet[killer] = true
        }
    }
}
