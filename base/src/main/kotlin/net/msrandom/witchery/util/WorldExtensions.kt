@file:JvmName("WitcheryWorldUtils")

package net.msrandom.witchery.util

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions

import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.loading.FMLLoader
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.EventHooks
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent
import net.neoforged.neoforge.server.ServerLifecycleHooks
import java.util.*
import java.util.function.Consumer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

inline val Level.randomPitch get() = getRandomPitch(random)

val globalServer: MinecraftServer? get() =
    ServerLifecycleHooks.getCurrentServer()

val globalRegistryAccess get() = if (FMLLoader.getDist() == Dist.CLIENT) {
    WitcheryResurrected.clientRegistryAccess()
} else {
    globalServer?.registryAccess()
}

val Level.isFullMoon
    get() = moonPhase == 0 && !isDay

val Level.isNewMoon
    get() = moonPhase == 4

fun getRandomPitch(random: RandomSource) = 0.4f / (random.nextFloat() * 0.4f + 0.8f)

private fun mayGrief(level: Level, entity: Entity?) = entity != null && EntityMobGriefingEvent(level, entity).run {
    NeoForge.EVENT_BUS.post(this)

    canGrief()
}

private fun mayInteract(level: Level, entity: Entity?, pos: BlockPos) = entity == null || entity.mayInteract(level, pos)

@JvmOverloads
fun Level.allowedToSet(entity: Entity?, playerInitiated: Boolean, position: BlockPos, state: BlockState = getBlockState(position)) =
    checkPermissions(entity, position, playerInitiated) && (isAir(position, state) || !state.hasBlockEntity()) && !state.isOf(Blocks.DRAGON_EGG) && !state.isOf(WitcheryBlocks.barrier)

@JvmOverloads
fun Level.allowedToSet(entity: Player?, position: BlockPos, state: BlockState = getBlockState(position)) =
    allowedToSet(entity, true, position, state)

// TODO Is this correct for null players? do we really want to allow an action without checking permissions if the current player isn't online?
fun Level.checkPlayerPermissions(entity: Player?, position: BlockPos) =
    mayInteract(this, entity, position)

fun Level.checkPermissions(entity: Entity?, position: BlockPos, playerInitiated: Boolean) =
    if (playerInitiated && (entity == null || entity is Player)) {
        checkPlayerPermissions(entity, position)
    } else {
        mayInteract(this, entity, position) && mayGrief(this, entity)
    }

@JvmOverloads
fun Level.isBlockBreakable(entity: Entity?, playerInitiated: Boolean, position: BlockPos, state: BlockState = getBlockState(position)) =
    checkPermissions(entity, position, playerInitiated) && state.getDestroySpeed(this, position) != -1.0f

@JvmOverloads
fun Level.isBlockBreakable(entity: Player?, position: BlockPos, state: BlockState = getBlockState(position)) =
    isBlockBreakable(entity, true, position, state)

@JvmOverloads
fun BlockGetter.isAir(pos: BlockPos, state: BlockState = getBlockState(pos)) = state.isAir

fun Level.addParticle(particle: ParticleOptions, position: Vec3, speed: Vec3) =
    addParticle(particle, position.x, position.y, position.z, speed.x, speed.y, speed.z)

// Add a bunch of particles to the world, uses a packet on the server side
@JvmOverloads
fun Level.addNewParticles(particle: ParticleOptions, x: Double, y: Double, z: Double, speed: Double = 0.0, count: Int = 20, xOffset: Double = 1.0, yOffset: Double = 1.0) {
    if (this is ServerLevel) {
        sendParticles(
            particle,
            x,
            y,
            z,
            count,
            xOffset,
            yOffset,
            xOffset,
            speed,
        )
    } else {
        repeat(count) {
            addParticle(
                particle,
                false,
                x + random.nextGaussian() * xOffset,
                y + random.nextGaussian() * yOffset,
                z + random.nextGaussian() * xOffset,
                random.nextGaussian() * speed,
                random.nextGaussian() * speed,
                random.nextGaussian() * speed,
            )
        }
    }
}

// Use the best UUID -> Online Player implementation possible, also provide UUID null handling for cleaner code
fun Level.getPlayer(id: UUID?): Player? {
    if (id == null) {
        return null
    }

    return if (this is ServerLevel) {
        getEntity(id) as? Player
    } else {
        getPlayerByUUID(id)
    }
}

fun Level.findSpawnPosition(position: BlockPos, minimumDistance: Int, maximumDistance: Int): BlockPos? {
    val radius = maximumDistance - minimumDistance

    var x = random.nextInt(radius * 2 + 1)
    if (x > radius) {
        x += minimumDistance * 2
    }

    var z = random.nextInt(radius * 2 + 1)
    if (z > radius) {
        z += minimumDistance * 2
    }

    var spawnPosition = position.offset(x - maximumDistance, 0, z - maximumDistance)
    while (!isAir(spawnPosition) && spawnPosition.y < position.y + 8) {
        spawnPosition = spawnPosition.above()
    }

    while (isAir(spawnPosition) && spawnPosition.y > minBuildHeight) {
        spawnPosition = spawnPosition.below()
    }

    var height = 0
    while (isAir(spawnPosition.above(height + 1)) && height < 6) {
        ++height
    }

    if (height < 2) {
        return null
    }

    return spawnPosition
}

@JvmOverloads
fun <T : Mob> Level.summonEntity(type: EntityType<T>, spawnType: MobSpawnType, position: BlockPos, minimumDistance: Int, maximumDistance: Int, action: T.() -> Unit = {}): T? {
    if (isClientSide) {
        return null
    }

    val spawnPosition = findSpawnPosition(position, minimumDistance, maximumDistance) ?: return null

    val creature = type.create(
        this as ServerLevel,
        action,
        spawnPosition.above(),
        spawnType,
        false,
        false,
    ) ?: return null

    if (EventHooks.checkSpawnPosition(creature, this, spawnType)) {
        addFreshEntityWithPassengers(creature)

        return creature
    }

    creature.discard()

    return null
}

fun Level.placeShield(pos: BlockPos, yaw: Float, placer: Consumer<BlockPos>) {
    val yawRadians = -yaw.asRadians()
    val direction = Vec3(sin(yawRadians - PI), 0.0, cos(yawRadians - PI))

    val target: BlockPos
    val start: BlockPos
    if (!getBlockState(pos).isSolid) {
        target = pos
        start = pos.below()
    } else {
        target = pos.above()
        start = pos
    }

    fun place(position: BlockPos) {
        repeat(3) {
            placer.accept(position.above(it))
        }
    }

    val left = direction.yRot((PI / 2).toFloat())
    val right = direction.yRot((PI / -2).toFloat())

    place(target)
    place(start.offset(Mth.floor(left.x + 0.5), 1, Mth.floor(left.z + 0.5)))
    place(start.offset(Mth.floor(right.x + 0.5), 1, Mth.floor(right.z + 0.5)))
}

fun sendBlockUpdated(world: Level, pos: BlockPos) {
    val state = world.getBlockState(pos)
    world.sendBlockUpdated(pos, state, state, 0)
}

fun canReplace(world: Level, pos: BlockPos, playerInitiated: Boolean): Boolean {
    return canReplace(world, pos, null, playerInitiated)
}

fun canReplace(world: Level, pos: BlockPos, entity: Entity?, playerInitiated: Boolean): Boolean {
    val state = world.getBlockState(pos)
    return world.allowedToSet(entity, playerInitiated, pos, state) && state.canBeReplaced()
}

fun replaceBlock(world: Level, pos: BlockPos, state: BlockState, actor: Entity?, playerInitiated: Boolean): Boolean {
    if (state.canBeReplaced() && world.checkPermissions(actor, pos, playerInitiated)) {
        world.setBlock(pos, state, 3)
        return true
    }

    return false
}
