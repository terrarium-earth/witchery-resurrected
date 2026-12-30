package net.msrandom.witchery.dreams.world

import it.unimi.dsi.fastutil.objects.Reference2FloatFunction
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BiomeTags
import net.minecraft.tags.FluidTags
import net.minecraft.tags.TagKey
import net.minecraft.world.Container
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.portal.DimensionTransition
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.dreams.*
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler.goToSpiritWorld
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler.manifestAsGhost
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler.returnFromSpiritWorld
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler.returnGhostToSpiritWorld
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler.stopManifestingInOverworld
import net.msrandom.witchery.dreams.entity.DreamEntities.sleepingBody
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.integration.IntegrationManager.dropPlayerBackpack
import net.msrandom.witchery.util.*
import net.neoforged.neoforge.common.Tags
import java.util.*
import java.util.function.Predicate
import java.util.function.Supplier

object SpiritWorldHandler {
    @JvmField
    val PRESERVE_FROM_SPIRIT_WORLD = itemTransferTag("from_spirit_world")

    @JvmField
    val PRESERVE_TO_SPIRIT_WORLD = itemTransferTag("to_spirit_world")

    @JvmField
    val PRESERVE_FROM_GHOST_WALKING = itemTransferTag("from_ghost_walking")

    @JvmField
    val PRESERVE_TO_GHOST_WALKING = itemTransferTag("to_ghost_walking")

    private fun itemTransferTag(name: String): TagKey<Item> =
        TagKey.create(Registries.ITEM, WitcheryDreams.identifier("preserve_$name"))

    fun preSendPlayerToSpiritWorld(player: Player) {
        player.setData(DreamsDataExtensions.AWAKE_POSITION, Optional.of(GlobalPos.of(player.level().dimension(), player.blockPosition())))

        val nightmareTypes = mutableListOf<Holder<NightmareType>>()

        val registry = player
            .registryAccess()
            .registryOrThrow(NightmareType.REGISTRY)

        val probabilities = registry
            .stream()
            .map(NightmareType::initialProbability)
            .toList()

        val resolvedProbabilities: Reference2FloatFunction<NightmareProbability> =
            NightmareProbability.resolve(player, probabilities)

        registry
            .holders()
            .forEach { nightmareType ->
                val chance = resolvedProbabilities.getFloat(nightmareType.value().initialProbability)
                if (player.getRandom().nextFloat() < chance) {
                    nightmareTypes.add(nightmareType)
                }
            }

        player.setData(DreamsDataExtensions.NIGHTMARE_TYPES, nightmareTypes)

        val sleepingBody = sleepingBody.create(player.level())!!
        sleepingBody.setOwner(player)
        sleepingBody.moveTo(
            player.blockX + 0.5,
            player.y,
            player.blockZ + 0.5,
            player.yRot,
            0.0f
        )
        player.level().addFreshEntity(sleepingBody)

        player.setData(DreamsDataExtensions.SLEEPING_BODY_ID, Optional.of(sleepingBody.getUUID()))

        dropPlayerBackpack(player)
    }

    fun useSpiritWorldData(player: Player) {
        preserveItems(player, PRESERVE_TO_SPIRIT_WORLD) {
            goToSpiritWorld(player)
        }

        player.deltaMovement = player.deltaMovement.add(0.0, 0.1, 0.1)
        player.hurtMarked = true
    }

    private fun takeFromContainer(container: Container, tag: TagKey<Item>, output: MutableList<ItemStack>) {
        for (i in 0 until container.containerSize) {
            val item = container.getItem(i)
            if (item.`is`(tag)) {
                output.add(item)
                container.removeItemNoUpdate(i)
            }
        }
    }

    private fun preserveItems(
        player: Player,
        tag: TagKey<Item>,
        swapData: () -> Unit,
    ) {
        val takenItems = mutableListOf<ItemStack>()

        try {
            takeFromContainer(player.inventory, tag, takenItems)
            takeFromContainer(player.inventoryMenu.craftSlots, tag, takenItems)

            val carried = player.containerMenu.carried
            if (carried.`is`(tag)) {
                takenItems.add(carried.copyAndClear())
            }

            swapData()
        } finally {
            for (stack in takenItems) {
                player.addItem(stack)
            }
        }
    }

    @JvmStatic
    fun returnPlayerToOverworld(player: Player?, fromGhostWalking: Boolean) {
        if (player == null || player.level().isClientSide) {
            return
        }

        DreamsDataExtensions.NIGHTMARE_TORMENTORS_LAST_SPAWN_TIME.get(player).clear()
        DreamsDataExtensions.NIGHTMARE_LAST_KILL_TIMES.get(player).clear()
        DreamsDataExtensions.NIGHTMARE_TORMENTORS_SPAWNED.get(player).clear()

        val fromSpiritWorld = !fromGhostWalking

        if (fromSpiritWorld) {
            preserveItems(player, PRESERVE_FROM_SPIRIT_WORLD) {
                returnFromSpiritWorld(player)

                val sleepingBodyId = player.getData(DreamsDataExtensions.SLEEPING_BODY_ID).orElse(null)
                val sleepingBody = if (sleepingBodyId == null) {
                    null
                } else {
                    (player.level() as ServerLevel).getEntity(sleepingBodyId)
                }

                sleepingBody?.discard()
            }
        } else {
            // TODO Put items in spirit world inventory if they're under the tag PRESERVE_FROM_GHOST_WALKING but not PRESERVE_FROM_SPIRIT_WORLD.
            preserveItems(player, PRESERVE_FROM_GHOST_WALKING) {
                stopManifestingInOverworld(player)
            }
        }

        player.removeData(DreamsDataExtensions.SLEEPING_BODY_ID)

        player.setData(DreamsDataExtensions.NIGHTMARE_TYPES, emptyList())
        player.clearFire()
        player.deltaMovement = player.deltaMovement.add(0.0, 0.1, 0.1)
        player.hurtMarked = true
    }

    @JvmStatic
    fun endGhostWalking(player: Player) {
        player.getInventory().dropAll()
        dropPlayerBackpack(player)
    }

    fun postReturnGhostPlayerToSpiritWorld(player: Player) {
        player.setData(DreamsDataExtensions.MANIFESTED_GHOST, false)

        preserveItems(player, PRESERVE_FROM_GHOST_WALKING) {
            returnGhostToSpiritWorld(player)
        }
    }

    fun preManifestPlayerInOverworldAsGhost(player: Player) {
        dropPlayerBackpack(player)
    }

    fun postManifestPlayerInOverworldAsGhost(player: Player) {
        preserveItems(player, PRESERVE_TO_GHOST_WALKING) {
            manifestAsGhost(player)
        }
    }

    fun teleportToSpiritWorld(player: Player): Boolean {
        if (player.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            return false
        }

        val spiritWorld = player.server!!.getLevel(WitcheryDreams.SPIRIT_WORLD)

        if (spiritWorld != null) {
            dismount(player)
            player.teleportToDimension(spiritWorld, findBiomeTopPosition(spiritWorld, player))
            return true
        }

        return false
    }

    @JvmStatic
    @JvmOverloads
    fun teleportBack(
        player: Player,
        transition: DimensionTransition.PostDimensionTransition = DimensionTransition.DO_NOTHING,
    ) {
        val awakePosition = player.getData(DreamsDataExtensions.AWAKE_POSITION).orElseGet(Supplier {
            GlobalPos(Level.OVERWORLD, player.blockPosition())
        })

        var level = player.server!!.getLevel(awakePosition.dimension())

        if (level == null) {
            level = player.server!!.overworld()
        }

        dismount(player)
        player.teleportToDimension(level, findClosestVerticalPosition(level, awakePosition.pos()), transition)
    }

    fun dismount(player: Player) {
        player.removeEntitiesOnShoulder()
        if (player.isPassenger) {
            player.stopRiding()
        }
    }

    private fun findBiomeTopPosition(level: ServerLevel, player: Entity): BlockPos {
        val biomePredicate = if (player.level().dimensionType().ultraWarm()) {
            Predicate<Holder<Biome>> { it.`is`(BiomeTags.IS_NETHER) }
        } else {
            Predicate<Holder<Biome>> { !it.`is`(BiomeTags.IS_NETHER) && !it.`is`(Tags.Biomes.IS_CAVE) }
        }

        val biome = level.findClosestBiome3d(biomePredicate, player.blockPosition(), 768, 32, 64)

        return if (biome == null) {
            findClosestVerticalPosition(level, player.blockPosition())
        } else {
            findClosestVerticalPosition(level, biome.first)
        }
    }

    @JvmStatic
    fun findClosestVerticalPosition(level: Level, pos: BlockPos): BlockPos {
        var pos = pos

        if (isValidSpawnPoint(level, pos)) {
            return pos
        }

        val minY = level.minBuildHeight + 2

        for (i in 0..level.height) {
            if (pos.y + i < level.maxBuildHeight && isValidSpawnPoint(level, pos.above(i))) {
                pos = pos.above(i)
                break
            }

            if (pos.y - i > minY && isValidSpawnPoint(level, pos.below(i))) {
                pos = pos.below(i)
                break
            }

            if (pos.y - i <= minY && pos.y + i >= level.maxBuildHeight - 1) {
                break
            }
        }

        return pos
    }

    private fun isValidSpawnPoint(world: Level, pos: BlockPos): Boolean {
        val stateBelow = world.getBlockState(pos.below())

        return !stateBelow.isAir && !stateBelow.fluidState.`is`(FluidTags.LAVA) && world.isAir(pos) && world.isAir(pos.above())
    }

    private fun handleProjectile(level: Level, player: Player, projectile: TormentingProjectile) {
        val entity = projectile.projectile.create(level) ?: return

        entity.deltaMovement = Vec3(projectile.direction).normalize().scale(projectile.speed)

        entity.moveTo(
            player.x + projectile.horizontal.sample(player.getRandom()),
            player.y + projectile.vertical.sample(player.getRandom()),
            player.z + projectile.horizontal.sample(player.getRandom()),
        )

        level.addFreshEntity(entity)
    }

    private fun isTormentorConcluded(player: Player, tormentor: TormentorConfig): Boolean {
        val spawned = DreamsDataExtensions.NIGHTMARE_TORMENTORS_SPAWNED[player]
        val totalSpawned: Int = spawned.getOrDefault(tormentor, 0)

        return tormentor.spawnParameters.maxSpawnedIn in 1..totalSpawned
    }

    private fun handleTormentor(level: Level, player: Player, tormentor: TormentorConfig) {
        val lastKillTimes = DreamsDataExtensions.NIGHTMARE_LAST_KILL_TIMES[player]

        val spawnParameters = tormentor.spawnParameters
        if (level.gameTime - lastKillTimes.getOrDefault(tormentor, 0L) <= spawnParameters.killGracePeriod) {
            return
        } else {
            lastKillTimes.remove(tormentor)
        }

        if (isTormentorConcluded(player, tormentor)) {
            return
        }

        val lastSpawnTimes = DreamsDataExtensions.NIGHTMARE_TORMENTORS_LAST_SPAWN_TIME[player]

        if (level.gameTime - lastSpawnTimes.getOrDefault(tormentor, 0L) <= spawnParameters.spawnDelay) {
            return
        } else {
            lastSpawnTimes.remove(tormentor)
        }

        val radius = spawnParameters.checkRadius

        val bounds = AABB(
            player.getX() - radius,
            player.getY() - radius,
            player.getZ() - radius,
            player.getX() + radius,
            player.getY() + radius,
            player.getZ() + radius
        )

        val spawnables = tormentor.spawn.unwrap()

        val entities = level.getEntities(player, bounds) { entity ->
            var tormentorUnavailable = false

            for (wrapper in spawnables) {
                if (entity.type.`is`(wrapper.data())) {
                    if (tormentor.canBeSharedBetweenTormentees) {
                        return@getEntities true
                    }

                    val victimId = DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[entity].orElse(null)

                    // If this nightmare entity can not be shared, do not count it as hostile at all
                    if (victimId == null || victimId != player.getUUID()) {
                        tormentorUnavailable = true
                    } else {
                        return@getEntities true
                    }
                }
            }

            if (tormentorUnavailable) {
                return@getEntities false
            }

            entity.type.`is`(tormentor.matchingHostiles)
        }

        var casualHostiles = 0
        var tormentors = 0

        for (entity in entities) {
            var isTormentor = false

            for (wrapper in spawnables) {
                if (entity.getType().`is`(wrapper.data())) {
                    ++tormentors
                    isTormentor = true
                    break
                }
            }

            if (!isTormentor && entity.getType().`is`(tormentor.matchingHostiles)) {
                ++casualHostiles
            }
        }

        if (casualHostiles + tormentors >= spawnParameters.maxHostiles || tormentors >= spawnParameters.maxConcurrentTormentors) {
            return
        }

        val entityType = tormentor
            .spawn
            .getRandomValue(player.getRandom())
            .orElseThrow()
            .getRandomElement(player.getRandom())
            .orElseThrow()
            .value()

        @Suppress("UNCHECKED_CAST")
        level
            .summonEntity(
                entityType as EntityType<out Mob>,
                MobSpawnType.TRIGGERED,
                player.blockPosition(),
                spawnParameters.minimumSpawnDistance,
                spawnParameters.maximumSpawnDistance
            ) {
                val entity = this
                entity.target = player
                entity.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player)

                DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM.set(entity, Optional.of(player.getUUID()))
                DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG.set(entity, Optional.of(tormentor))

                val spawns = DreamsDataExtensions.NIGHTMARE_TORMENTORS_SPAWNED[player]
                spawns[tormentor] = spawns.getOrDefault(tormentor, 0) + 1
                lastSpawnTimes[tormentor] = level.gameTime

                level
                    .addNewParticles(
                        ParticleTypes.SMOKE,
                        entity.x,
                        entity.y,
                        entity.z,
                        0.0,
                        28
                    )

                level.playSound(
                    null,
                    entity.x,
                    entity.y,
                    entity.z,
                    SoundEvents.WITHER_DEATH,
                    entity.soundSource,
                    0.5f,
                    player.randomPitch,
                )
            }
    }

    fun updatePlayerEffects(level: Level, player: Player) {
        if (player.abilities.instabuild || player.isSpectator || level.difficulty == Difficulty.PEACEFUL || player.level().dimension() != WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        val nightmareTypes = DreamsDataExtensions.NIGHTMARE_TYPES[player]

        for (nightmareType in nightmareTypes) {
            var concluded = true
            for (tormentor in nightmareType.value().tormentors.unwrap()) {
                if (tormentor is TormentorConfig && !isTormentorConcluded(player, tormentor)) {
                    concluded = false
                    continue
                }
            }

            if (concluded) {
                DreamsDataExtensions.NIGHTMARE_TYPES[player] -= nightmareType

                continue
            }

            val randomTormentor = nightmareType.value().tormentors.getRandom(player.getRandom()).orElseThrow()

            if (randomTormentor is TormentingProjectile) {
                handleProjectile(level, player, randomTormentor)
            } else if (randomTormentor is TormentorConfig) {
                handleTormentor(level, player, randomTormentor)
            }
        }
    }
}
