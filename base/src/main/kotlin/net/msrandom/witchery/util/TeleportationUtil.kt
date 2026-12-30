package net.msrandom.witchery.util

import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.component.DataComponents
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.events.priority.PriorityEventHandler
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.integration.IntegrationManager.getRestrictedTeleportDimensions
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.item.brews.ItemKettleBrew

object TeleportationUtil {
    @JvmField
    val TELEPORTATION_EFFECTS_EVENT = PriorityEventHandler<Entity, CancellableEventArgs>()

    @JvmStatic
    fun teleport(x: Double, y: Double, z: Double, dimension: ResourceKey<Level>, entity: Entity) {
        teleport(BlockPos.containing(x, y, z), dimension, entity)
    }

    @JvmStatic
    fun teleport(x: Double, y: Double, z: Double, dimension: ResourceKey<Level>, entity: Entity, particle: ParticleOptions?, sound: SoundEvent?) {
        teleport(BlockPos.containing(x, y, z), dimension, entity, particle, sound)
    }

    @JvmOverloads
    @JvmStatic
    fun teleport(
        pos: BlockPos,
        dimension: ResourceKey<Level>,
        entity: Entity,
        particle: ParticleOptions? = ParticleTypes.PORTAL,
        sound: SoundEvent? = SoundEvents.ENDERMAN_TELEPORT,
    ) {
        if (!CancellableEventArgs().also { TELEPORTATION_EFFECTS_EVENT.accept(entity, it) }.isCanceled) {
            if (sound != null) {
                entity.playSound(sound, 0.5f, entity.randomPitch)
            }

            entity.level().addNewParticles(particle!!, entity.x, entity.y, entity.z, 0.0, 20, 0.5, 2.0)
        }

        val x = pos.x + 0.5
        val y = pos.y.toDouble()
        val z = pos.z + 0.5

        if (entity is Player) {
            if (entity.level().dimension() != dimension) {
                entity.setPos(x, y, z)
                travelToDimension(entity, dimension)
            }

            entity.teleportTo(x, y, z)
        } else if (entity is Mob) {
            if (entity.level().dimension() != dimension) {
                travelToDimension(entity, dimension, pos)
            } else {
                entity.moveTo(x, y, z, entity.yRot, entity.xRot)
                entity.lerpTo(x, y, z, entity.yRot, entity.xRot, 0)
                entity.deltaMovement = Vec3.ZERO
            }
        } else if (entity.level().dimension() != dimension) {
            travelToDimension(entity, dimension, pos)
        } else {
            entity.moveTo(x, y, z, entity.yRot, entity.xRot)
            entity.lerpTo(x, y, z, entity.yRot, entity.xRot, 0)
            entity.deltaMovement = Vec3.ZERO
        }

        if (!CancellableEventArgs().also { TELEPORTATION_EFFECTS_EVENT.accept(entity, it) }.isCanceled) {
            if (sound != null) {
                entity.playSound(sound, 0.5f, entity.randomPitch)
            }

            entity.level().addNewParticles(particle!!, entity.x, entity.y, entity.z, 0.0, 20, 0.5, 2.0)
        }
    }

    @JvmStatic
    fun travelToDimension(player: Player, dimension: ResourceKey<Level>): Entity? {
        return player.teleportToDimension(player.server?.getLevel(dimension)!!)
    }

    private fun travelToDimension(entity: Entity, dimension: ResourceKey<Level>, pos: BlockPos) {
        entity.teleportToDimension(entity.server?.getLevel(dimension)!!, pos)
    }

    @JvmStatic
    fun isBrew(stack: ItemStack): Boolean {
        return stack.item is ItemKettleBrew && (stack.item as ItemKettleBrew).isPotion
    }

    @JvmStatic
    fun bindToLocation(pos: BlockPos, dimension: ResourceKey<Level>, stack: ItemStack) {
        stack.set(WitcheryComponents.locationBinding, GlobalPos(dimension, pos))
    }

    @JvmStatic
    fun hasLocationBinding(stack: ItemStack) = stack.has(WitcheryComponents.locationBinding)

    @JvmStatic
    fun copyLocationBinding(from: ItemStack, to: ItemStack) {
        val binding = from.get(WitcheryComponents.locationBinding)

        if (binding != null) {
            to.set(WitcheryComponents.locationBinding, binding)

            val name = to.get(DataComponents.CUSTOM_NAME)

            if (name == null) {
                to.remove(DataComponents.CUSTOM_NAME)
            } else {
                to.set(DataComponents.CUSTOM_NAME, name)
            }
        }
    }

    private fun isAllowedTeleportTarget(source: ResourceKey<Level>, target: ResourceKey<Level>): Boolean {
        val dimensions = getRestrictedTeleportDimensions()

        return source == target || source !in dimensions && target !in dimensions
    }

    @JvmStatic
    fun teleport(world: Level, stack: ItemStack, entity: Entity, radius: Int): Boolean {
        val location = stack.get(WitcheryComponents.locationBinding)
        if (location != null) {
            val newX = location.pos().x - radius + world.random.nextInt(radius * 2 + 1)
            val newY = location.pos().y
            val newZ = location.pos().z - radius + world.random.nextInt(radius * 2 + 1)

            if (isAllowedTeleportTarget(entity.level().dimension(), location.dimension())) {
                teleport(newX.toDouble(), newY.toDouble(), newZ.toDouble(), location.dimension(), entity)
                return true
            }
        } else {
            val target = ItemTaglockKit.getBoundEntity(world, stack)
            if (target != null && isAllowedTeleportTarget(entity.level().dimension(), target.level().dimension())) {
                teleport(target.x, target.y, target.z, target.level().dimension(), entity)
                return true
            }
        }

        return false
    }
}
