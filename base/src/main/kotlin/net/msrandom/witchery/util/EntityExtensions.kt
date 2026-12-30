@file:JvmName("WitcheryEntityUtils")

package net.msrandom.witchery.util

import com.google.common.base.Predicates
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.portal.DimensionTransition
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.neoforged.neoforge.common.Tags
import java.util.Optional
import java.util.function.Predicate

inline val Entity.randomPitch get() = level().randomPitch

fun Projectile.findSourceOwner() =
    owner ?: ownerUUID?.let(level()::findEntity)

private fun Player.getOnlyEntityHitResult(distance: Double, start: Vec3, offset: Vec3, end: Vec3, predicate: Predicate<Entity> = Predicates.alwaysTrue()) =
    ProjectileUtil.getEntityHitResult(
        this,
        start,
        end,
        boundingBox.expandTowards(offset).inflate(1.1),
        EntitySelector.NO_SPECTATORS.and(Entity::isPickable).and(predicate),
        distance,
    )

fun Player.getOnlyEntityHitResult(distance: Double, predicate: Predicate<Entity>): EntityHitResult? {
    val start = eyePosition
    val offset = lookAngle.scale(distance)
    val end = start.add(offset)

    return getOnlyEntityHitResult(distance, start, offset, end, predicate)
}

private fun Entity.getOnlyBlockHitResult(start: Vec3, end: Vec3) =
    level()
        .clip(ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, this))
        .takeUnless { it.type == HitResult.Type.MISS }

fun Player.getBlockHitResult(distance: Double): BlockHitResult? {
    val start = eyePosition
    val offset = lookAngle.scale(distance)
    val end = start.add(offset)

    val block = getOnlyBlockHitResult(start, end) ?: return null
    val entity = getOnlyEntityHitResult(distance, start, offset, end) ?: return block

    return if (entity.location.distanceTo(start) < block.location.distanceTo(start)) {
        null
    } else {
        block
    }
}

fun Player.getRelativeBlockHitResult(distanceScale: Double) = getBlockHitResult(blockInteractionRange() * distanceScale)

fun Player.getEntityHitResult(distanceScale: Double): EntityHitResult? {
    val distance = entityInteractionRange() * distanceScale

    val start = eyePosition
    val offset = lookAngle.scale(distance)
    val end = start.add(offset)

    val entity = getOnlyEntityHitResult(distance, start, offset, end) ?: return null
    val block = getOnlyBlockHitResult(start, end) ?: return entity

    return if (entity.location.distanceTo(start) < block.location.distanceTo(start)) {
        entity
    } else {
        null
    }
}

private fun Player.getHitResult(blockDistance: Double, entityDistance: Double): HitResult? {
    val entityOffset = lookAngle.scale(entityDistance)

    val start = eyePosition

    val block = getOnlyBlockHitResult(start, start.add(lookAngle.scale(blockDistance)))
    val entity = getOnlyEntityHitResult(entityDistance, start, entityOffset, start.add(entityOffset)) ?: return block

    if (block == null) {
        return null
    }

    return if (entity.location.distanceTo(start) < block.location.distanceTo(start)) {
        entity
    } else {
        block
    }
}

fun Player.getHitResult(distance: Double) = getHitResult(distance, distance)

fun Player.getRelativeHitResult(blockDistanceScale: Double, entityDistanceScale: Double) =
    getHitResult(blockInteractionRange() * blockDistanceScale, entityInteractionRange() * entityDistanceScale)

@JvmOverloads
fun Player.playSoundAt(
    sound: SoundEvent,
    category: SoundSource = soundSource,
    volume: Float = 0.5f,
    pitch: Float = randomPitch
) {
    playSoundAt(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), category, volume, pitch)
}

// Play a sound to only one player
@JvmOverloads
fun Player.playSoundAt(
    sound: Holder<SoundEvent>,
    category: SoundSource = soundSource,
    volume: Float = 0.5f,
    pitch: Float = randomPitch
) {
    playNotifySound(sound.value(), category, volume, pitch)
}

// Add a bunch of particles for a single player, uses a packet on the server side
@JvmName("spawnParticlesAt")
fun Player.spawnParticles(particle: ParticleOptions, x: Double, y: Double, z: Double, speed: Double, count: Int) {
    level().addNewParticles(particle, x, y, z, speed, count)
}

fun Player.sendOverlayMessage(message: Component) =
    displayClientMessage(message, true)

fun Player.sendChatMessage(message: Component) =
    displayClientMessage(message, false)

@JvmOverloads
fun Entity.teleportToDimension(level: ServerLevel, position: BlockPos? = null, transition: DimensionTransition.PostDimensionTransition = DimensionTransition.DO_NOTHING): Entity? {
    val transition = if (position != null) {
        DimensionTransition(level, position.center, Vec3.ZERO, 0.0F, 0.0F, transition)
    } else {
        DimensionTransition(level, this, transition)
    }

    return changeDimension(transition)
}

val Entity.isBoss
    get() = type.`is`(Tags.EntityTypes.BOSSES)

val Entity.isNotBoss
    get() = !isBoss

// TODO Improve this logic to find "home" a bit better
val ServerPlayer.spawnPos: GlobalPos
    get() {
        respawnPosition?.let {
            return GlobalPos.of(respawnDimension, it)
        }

        val overworld = server.overworld()

        return GlobalPos.of(overworld.dimension(), overworld.sharedSpawnPos)
    }

fun Projectile.shootOffsetFromRotation(
    shooter: Entity,
    horizontal: Float,
    vertical: Float,
    pitchShift: Float,
    velocity: Float,
    inaccuracy: Float,
    offset: Float = 1.5f,
) {
    val horizontalCosine = Mth.cos(horizontal.asRadians())
    val y = vertical.asRadians()

    val dx = -Mth.sin(y) * horizontalCosine * offset
    val dy = -Mth.sin((horizontal + pitchShift).asRadians()) * offset
    val dz = Mth.cos(y) * horizontalCosine * offset

    shoot(dx.toDouble(), dy.toDouble(), dz.toDouble(), velocity, inaccuracy)

    val knownMovement = shooter.knownMovement

    val yVelocity = if (shooter.onGround()) {
        0.0
    } else {
        knownMovement.y
    }

    deltaMovement = deltaMovement.add(knownMovement.x, yVelocity, knownMovement.z)
}

private fun <T> Mob.isMemory(memory: MemoryModuleType<T>, predicate: Predicate<T>) = brain.hasMemoryValue(memory) && predicate.test(brain.getMemory(memory).get())

fun Mob.removeTarget(player: Player? = null) {
    if (player == null || target == player) {
        target = null
    }

    if (player == null || lastHurtByMob == player) {
        lastHurtByMob = null
    }

    if (player == null || isMemory(MemoryModuleType.ATTACK_TARGET) { it == player }) {
        brain.setMemory(MemoryModuleType.ATTACK_TARGET, Optional.empty())
    }

    if (player == null || isMemory(MemoryModuleType.ANGRY_AT) { it == player.uuid }) {
        brain.setMemory(MemoryModuleType.ANGRY_AT, Optional.empty())
    }
}

fun Player.killPlayer(damageSource: DamageSource) {
    if (abilities.instabuild) {
        return
    }

    if (isSleeping) {
        stopSleepInBed(true, true)
    }

    hurt(damageSource, Float.MAX_VALUE)
    health = 0f
}

fun Entity.pushTowards(target: Vec3, horizontalBoost: Double, verticalBoost: Double) {
    // TODO Tag
    if (this is EnderDragon || this is EntityHornedHuntsman || blockPosition() == BlockPos.containing(target)) {
        return
    }

    val offset = target - position()
    val distance = offset.length()
    if (distance < 0.01) {
        return
    }
    val horizontalScale = 0.1 + horizontalBoost
    val deltaX = offset.x * horizontalScale
    val deltaY = if (verticalBoost == 0.0) 0.4 else offset.y * 0.2 + 0.2 + verticalBoost
    val deltaZ = offset.z * horizontalScale

    val deltaMovement = Vec3(deltaX, deltaY, deltaZ)

    if (this is LivingEntity) {
        addEffect(MobEffectInstance(MobEffects.JUMP, 20, 1))
    }

    this.deltaMovement = deltaMovement
    hurtMarked = true
}
