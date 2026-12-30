package net.msrandom.witchery.infusions.infusion

import net.minecraft.ChatFormatting
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.*
import net.msrandom.witchery.util.TeleportationUtil.teleport
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.event.entity.EntityTeleportEvent
import java.util.*
import kotlin.math.min

class OtherwhereInfusion : Infusion() {
    override val iconSpriteLocation: ResourceLocation
        get() = ICON

    private fun teleportFail(player: Player) {
        player.level().playSound(
            null,
            player.blockPosition(),
            WitcherySounds.GENERIC_FAILURE.value(),
            SoundSource.BLOCKS,
            0.5f,
            player.level().randomPitch
        )
    }

    override fun onLeftClickEntity(level: Level, player: Player, otherEntity: Entity) {
        if (otherEntity !is LivingEntity) {
            return
        }

        if (!player.isShiftKeyDown) {
            val playerUpHit: BlockHitResult = clipHike(level, player)

            val playerHike = if (playerUpHit.type == HitResult.Type.MISS) {
                HIKE_HEIGHT
            } else {
                min(playerUpHit.blockPos.y - otherEntity.y - 2.0, HIKE_HEIGHT)
            }

            if (canTeleport(player, player.position().add(0.0, playerHike, 0.0)) && consumeCharges(level, player, 2)) {
                val entityUpHit: BlockHitResult = clipHike(level, otherEntity)

                val entityHike = if (entityUpHit.type == HitResult.Type.MISS) {
                    HIKE_HEIGHT
                } else {
                    min(entityUpHit.blockPos.y - otherEntity.y - 2.0, HIKE_HEIGHT)
                }

                if (playerHike <= 0.0 || entityHike <= 0.0) {
                    return
                }

                teleport(
                    player.x,
                    player.y + playerHike,
                    player.z,
                    player.level().dimension(),
                    player,
                )

                // TODO Should we check canTeleport early here to avoid teleporting the player alone & wasting charges?
                if (canTeleport(otherEntity, otherEntity.position().add(0.0, entityHike, 0.0))) {
                    teleport(
                        otherEntity.x,
                        otherEntity.y + entityHike,
                        otherEntity.z,
                        otherEntity.level().dimension(),
                        otherEntity,
                    )
                }
            }
            return
        }

        val recallLocation = this.recallLocation(player)

        if (recallLocation == null) {
            teleportFail(player)
            return
        }

        if (BLACKLISTED_TELEPORT_DIMENSIONS.contains(recallLocation.dimension())) {
            teleportFail(player)
            return
        }

        if (BLACKLISTED_TELEPORT_DIMENSIONS.contains(level.dimension())) {
            teleportFail(player)
            return
        }

        if (!canTeleport(player, Vec3.atBottomCenterOf(recallLocation.pos()))) {
            teleportFail(player)
            return
        }

        if (!consumeCharges(level, player, 2)) {
            teleportFail(player)
            return
        }

        if (player is ServerPlayer) {
            player.fallDistance = 0.0f

            teleport(
                recallLocation.pos().x + 0.5,
                recallLocation.pos().y.toDouble(),
                recallLocation.pos().z + 0.5,
                recallLocation.dimension(),
                player,
            )

            if (canTeleport(otherEntity, Vec3.atBottomCenterOf(recallLocation.pos()))) {
                otherEntity.fallDistance = 0.0f

                teleport(
                    recallLocation.pos().x + 0.5,
                    recallLocation.pos().y.toDouble(),
                    recallLocation.pos().z + 0.5,
                    recallLocation.dimension(),
                    otherEntity,
                )
            }
        }
    }

    private fun teleportClip(player: Player, elapsedTicks: Int): HitResult? {
        return player.getBlockHitResult((elapsedTicks / 20.0) * 20 + 40)
    }

    override fun onUsingItemTick(stack: ItemStack, level: Level, player: Player, remainingUseDuration: Int) {
        val elapsedTicks = stack.getUseDuration(player) - remainingUseDuration
        if (player.isShiftKeyDown && elapsedTicks == SAVE_RECALL_POINT_THRESHOLD) {
            if (!level.isClientSide) {
                player.sendOverlayMessage("$descriptionId.recall_prompt".asTranslated.withStyle(ChatFormatting.GRAY))

                player.level().playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.NOTE_BLOCK_PLING.value(),
                    player.soundSource,
                    0.5f,
                    level.randomPitch
                )
            }

            return
        }

        if (player.isShiftKeyDown || elapsedTicks <= 0 || elapsedTicks % 20 != 0) {
            return
        }

        val hitResult = teleportClip(player, elapsedTicks)
        if (hitResult == null) {
            player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.ITEM_PICKUP,
                player.soundSource,
                0.5f,
                level.randomPitch
            )

            return
        }

        if (!level.isClientSide) {
            player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                player.soundSource,
                0.5f,
                level.randomPitch,
            )

            player.sendOverlayMessage("$descriptionId.teleport_prompt".asTranslated.withStyle(ChatFormatting.GRAY))
        }
    }

    override fun releaseUsing(stack: ItemStack, level: Level, player: Player, countdown: Int) {
        if (level.isClientSide) {
            return
        }
        val elapsedTicks = stack.getUseDuration(player) - countdown

        if (player.isShiftKeyDown && elapsedTicks >= SAVE_RECALL_POINT_THRESHOLD) {
            this.storeLocation(player)
            level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.FIRE_EXTINGUISH,
                player.soundSource,
                0.5f,
                level.randomPitch,
            )
            return
        }

        if (player.isShiftKeyDown) {
            val recallLocation = this.recallLocation(player)

            if (recallLocation != null && !BLACKLISTED_TELEPORT_DIMENSIONS.contains(recallLocation.dimension()) && !BLACKLISTED_TELEPORT_DIMENSIONS.contains(
                    level.dimension()
                ) &&
                canTeleport(player, Vec3.atBottomCenterOf(recallLocation.pos())) &&
                consumeCharges(level, player, 2, false)
            ) {
                if (player is ServerPlayer) {
                    player.fallDistance = 0.0f
                    teleport(
                        recallLocation.pos().x + 0.5,
                        recallLocation.pos().y.toDouble(),
                        recallLocation.pos().z + 0.5,
                        recallLocation.dimension(),
                        player,
                    )
                    player.cooldowns.addCooldown(stack.item, 30)
                }
            } else {
                level.playSound(
                    null,
                    player.blockPosition(),
                    WitcherySounds.GENERIC_FAILURE.value(),
                    SoundSource.BLOCKS,
                    0.5f,
                    level.randomPitch,
                )
            }
            return
        }

        val hitResult = teleportClip(player, elapsedTicks)

        if (hitResult == null) {
            level.playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                level.randomPitch,
            )

            player.sendOverlayMessage("$descriptionId.teleport_too_far".asTranslated.withStyle(ChatFormatting.RED))
            return
        }

        val hitVec = if (hitResult.type == HitResult.Type.ENTITY) {
            hitResult.getLocation()
        } else if (hitResult.type == HitResult.Type.BLOCK) {
            blockHitTeleportPosition(hitResult as BlockHitResult)
        } else {
            player.position()
        }

        if (!canTeleport(player, hitVec) || !consumeCharges(level, player, 1, false)) {
            level.playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                level.randomPitch,
            )

            if (hitResult.type == HitResult.Type.MISS) {
                player.sendOverlayMessage("$descriptionId.teleport_too_far".asTranslated.withStyle(ChatFormatting.RED))
            }
            return
        }

        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.ENDERMAN_TELEPORT,
            player.soundSource,
            0.5f,
            player.randomPitch
        )
        level.addNewParticles(
            ParticleTypes.PORTAL,
            player.x,
            player.y,
            player.z,
            0.0,
            20,
            0.5,
            2.0,
        )

        teleportEntity(player, hitResult)

        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.ENDERMAN_TELEPORT,
            player.soundSource,
            0.5f,
            player.randomPitch,
        )

        level.addNewParticles(
            ParticleTypes.PORTAL,
            player.x,
            player.y,
            player.z,
            0.0,
            20,
            0.5,
            2.0,
        )

        player.cooldowns.addCooldown(stack.item, 30)
    }

    private fun storeLocation(player: Player) {
        InfusionsDataExtensions.RECALL_POSITION[player] =
            Optional.of(GlobalPos(player.level().dimension(), player.blockPosition()))

        if (player.level().isClientSide) {
            return
        }

        val x = player.blockX
        val y = player.blockY
        val z = player.blockZ

        player.sendOverlayMessage(
            translationComponent(
                "$descriptionId.recall_set",
                player.level().description,
                x,
                y,
                z,
            ).withStyle(ChatFormatting.GRAY)
        )
    }

    private fun recallLocation(player: Player): GlobalPos? {
        return InfusionsDataExtensions.RECALL_POSITION.get<Player, Optional<GlobalPos?>>(player).orElse(null)
    }

    // TODO (release) ender inhibition amplifier 2 (III) should cancel this
    class InfusionTeleportEvent(entity: Entity, targetX: Double, targetY: Double, targetZ: Double) :
        EntityTeleportEvent(entity, targetX, targetY, targetZ)

    companion object {
        val BLACKLISTED_TELEPORT_DIMENSIONS: MutableSet<ResourceKey<Level>> = hashSetOf() // TODO tag

        private const val SAVE_RECALL_POINT_THRESHOLD = 60
        private const val HIKE_HEIGHT = 8.0
        private val ICON: ResourceLocation = ResourceLocation.withDefaultNamespace("block/nether_portal")

        private fun canTeleport(entity: LivingEntity, target: Vec3): Boolean {
            if (entity.type.`is`(Tags.EntityTypes.TELEPORTING_NOT_SUPPORTED)) {
                return false
            }

            val result = NeoForge.EVENT_BUS.post(
                InfusionTeleportEvent(
                    entity,
                    target.x,
                    target.y,
                    target.z,
                )
            )

            return !result.isCanceled()
        }

        private fun blockHitTeleportPosition(result: BlockHitResult): Vec3 {
            val location = result.getLocation()
            var x = location.x
            var y = location.y
            var z = location.z

            val direction = result.direction
            if (direction == Direction.DOWN) {
                y -= 2.0
            } else if (direction != Direction.UP) {
                x += direction.stepX * 0.5
                z += direction.stepZ * 0.5
            }

            return Vec3(x, y, z)
        }

        @JvmStatic
        fun teleportEntity(entity: Player?, hit: HitResult?) {
            if (hit != null && entity is ServerPlayer) {
                if (hit is EntityHitResult) {
                    entity.teleportTo(
                        hit.getLocation().x,
                        hit.getLocation().y,
                        hit.getLocation().z
                    )
                } else if (hit is BlockHitResult && hit.type == HitResult.Type.BLOCK) {
                    val position: Vec3 = blockHitTeleportPosition(hit)

                    entity.fallDistance = 0.0f
                    entity.teleportTo(position.x, position.y, position.z)
                }
            }
        }

        private fun clipHike(world: Level, player: LivingEntity): BlockHitResult {
            val playerPosition = player.eyePosition

            val playerViewOffset = Vec3(
                playerPosition.x,
                playerPosition.y + HIKE_HEIGHT,
                playerPosition.z
            )

            return world.clip(
                ClipContext(
                    playerPosition,
                    playerViewOffset,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.SOURCE_ONLY,
                    player,
                )
            )
        }
    }
}
