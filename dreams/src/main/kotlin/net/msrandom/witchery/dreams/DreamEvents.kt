package net.msrandom.witchery.dreams

import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.BlockRemovedEvent
import net.msrandom.witchery.block.SetBlockDataEvent
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.entity.DreamEntities.nightmare
import net.msrandom.witchery.dreams.entity.EntityMinedrake
import net.msrandom.witchery.dreams.entity.EntityNightmare
import net.msrandom.witchery.dreams.world.SpiritWorldHandler
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.integration.IntegrationManager
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.util.summonEntity
import net.msrandom.witchery.util.translationComponent
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.VanillaGameEvent
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent
import net.neoforged.neoforge.event.level.BlockDropsEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max
import kotlin.streams.asSequence

@EventBusSubscriber(modid = WitcheryDreams.MOD_ID)
object DreamEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onEat(event: LivingEntityUseItemEvent.Finish) {
        if (!event.item.has(WitcheryDreams.sleepingCurse)) {
            return
        }

        val entity = event.entity
        val level = entity.level()

        if (entity.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            return
        }

        if (level.dimensionTypeRegistration().value().bedWorks() && !level.isClientSide) {
            val result = event.resultStack
            event.resultStack = ItemStack.EMPTY

            entity.setData(DreamsDataExtensions.SLEEPING_ITEM, event.item)

            if (event.item != result) {
                entity.setItemInHand(event.hand, result)
            }

            entity.stopUsingItem()

            SpiritWorldHandler.teleportToSpiritWorld(entity as Player)
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun travelToDimension(event: EntityTravelToDimensionEvent) {
        val player = event.entity

        if (player !is Player) {
            return
        }

        val manifestedAsGhost = player.getData(DreamsDataExtensions.MANIFESTED_GHOST)

        val to = event.dimension
        val from = player.level().dimension()

        if (to == WitcheryDreams.SPIRIT_WORLD) {
            if (manifestedAsGhost) {
                // Return from manifesting as a ghost, like when using icy needle or when time is up
                SpiritWorldHandler.endGhostWalking(player)
            } else {
                // Go to spirit world while being awake, like from the brew of sleeping or a command
                SpiritWorldHandler.preSendPlayerToSpiritWorld(player)

                // Drop backpack so manifesting as a ghost doesn't have it
                IntegrationManager.dropPlayerBackpack(player)
            }
        } else if (from == WitcheryDreams.SPIRIT_WORLD) {
            if (manifestedAsGhost) {
                // Manifest as ghost, via spirit world
                SpiritWorldHandler.preManifestAsGhost(player)
            }
        }
    }

    @SubscribeEvent
    fun dimensionChanged(event: PlayerEvent.PlayerChangedDimensionEvent) {
        val player = event.entity

        val manifestedAsGhost = player.getData(DreamsDataExtensions.MANIFESTED_GHOST)

        if (event.to == WitcheryDreams.SPIRIT_WORLD) {
            if (manifestedAsGhost) {
                // Return from manifesting as a ghost, like when using icy needle or when time is up
                SpiritWorldHandler.postReturnGhostToSpiritWorld(player)
            } else {
                // Go to spirit world while being awake, like from the brew of sleeping or a command
                SpiritWorldHandler.useSpiritWorldData(player)
            }
        } else if (event.from == WitcheryDreams.SPIRIT_WORLD) {
            if (manifestedAsGhost) {
                // Manifest as ghost, via spirit world
                SpiritWorldHandler.postManifestAsGhost(player)
            } else {
                // Wake up, like from dying or using an icy needle
                SpiritWorldHandler.returnPlayerToOverworld(player, false)
            }

            DreamsDataExtensions.SLEEPING_ITEM[player] = ItemStack.EMPTY
        }

        // CuriosApi.getCuriosInventory(player).getOrNull()?.curios
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingDeath(event: LivingDeathEvent) {
        val entity = event.entity

        if (entity.level().isClientSide || entity !is Player) {
            return
        }

        if (entity.level().dimension() == WitcheryDreams.SPIRIT_WORLD) {
            // Wake up if you die
            event.setCanceled(true)

            entity.setData(DreamsDataExtensions.MANIFESTED_GHOST, false)
            SpiritWorldHandler.teleportBack(entity)
        } else if (entity.getData(DreamsDataExtensions.MANIFESTED_GHOST) && !event.source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            // Players manifesting as ghosts can not die
            event.setCanceled(true)
            entity.health = 1f
            // TODO (symbology, brewing) Handle "butcher" spell & mortal coil. the former should not work, the latter should send kill your real body,
        }
    }

    @SubscribeEvent
    fun onPlayerInteract(event: PlayerInteractEvent.RightClickItem) {
        if (event.itemStack.item !== WitcheryIngredientItems.icyNeedle) {
            return
        }

        val level = event.level
        val player = event.entity

        if (level.dimension() == WitcheryDreams.SPIRIT_WORLD) {
            event.cancellationResult = InteractionResult.sidedSuccess(level.isClientSide)
            event.isCanceled = true

            if (level.isClientSide) {
                return
            }

            SpiritWorldHandler.teleportBack(player)
        } else if (player.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            event.cancellationResult = InteractionResult.sidedSuccess(level.isClientSide)
            event.isCanceled = true

            if (level.isClientSide) {
                return
            }

            SpiritWorldHandler.teleportToSpiritWorld(player)
            player.setData(DreamsDataExtensions.MANIFESTED_GHOST, false)
        }
    }

    @SubscribeEvent
    fun handleWakingNightmareEffect(event: EntityTickEvent.Pre) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            return
        }

        if (entity.level().gameTime % 20L != 3L) {
            return
        }

        if (entity.level().dimension() == WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        if (entity is LivingEntity) {
            val wakingNightmare = entity.getEffect(WitcheryDreams.wakingNightmareMobEffect) ?: return

            val chanceBound = when {
                wakingNightmare.amplifier > 3 -> 30
                wakingNightmare.amplifier > 1 -> 60
                else -> 180
            }

            if (entity.random.nextInt(chanceBound) == 0) {
                val radius = 16.0
                val height = 8.0
                val bounds = AABB(entity.x - radius, entity.y - height, entity.z - radius, entity.x + radius, entity.y + height, entity.z + radius)
                val entities = entity.level().getEntitiesOfClass(EntityNightmare::class.java, bounds)

                var playerTargeted = false

                for (nightmare in entities) {
                    if (entity.getUUID() == DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[nightmare].getOrNull()) {
                        playerTargeted = true
                        break
                    }
                }

                if (!playerTargeted) {
                    entity.level().summonEntity(
                        nightmare,
                        MobSpawnType.TRIGGERED,
                        entity.blockPosition(),
                        2,
                        6
                    ) {
                        DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[entity] = Optional.of(entity.uuid)
                        target = entity
                    }
                }
            }
        }
    }

    @SubscribeEvent
    fun handleManifestation(event: PlayerTickEvent.Pre) {
        val player = event.entity

        if (player.level().isClientSide) {
            return
        }

        if (player.level().gameTime % 100L != 0L) {
            return
        }

        SpiritWorldHandler.updatePlayerEffects(player.level(), player)

        if (player.level().dimension() == WitcheryDreams.SPIRIT_WORLD || !player.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            return
        }

        var timeRemaining = player.getData(DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING)

        if (timeRemaining > 0) {
            timeRemaining = max(0, timeRemaining - 100)
            if (timeRemaining in 1200..1280 || timeRemaining in 600..680 || timeRemaining in 300..380) {
                player.sendChatMessage(
                    translationComponent(
                        "rite." + WitcheryDreams.MOD_ID + ".manifestation.countdown",
                        timeRemaining / 20,
                    ).withStyle(ChatFormatting.LIGHT_PURPLE)
                )
            }
        }

        if (timeRemaining <= 0) {
            SpiritWorldHandler.teleportToSpiritWorld(player)
            player.setData(DreamsDataExtensions.MANIFESTED_GHOST, false)
        } else {
            player.setData(DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING, timeRemaining)
        }
    }

    @SubscribeEvent
    fun targetChanged(event: LivingChangeTargetEvent) {
        val entity = event.newAboutToBeSetTarget

        if (entity is Player && entity.level().dimension() == WitcheryDreams.SPIRIT_WORLD && !entity.hasNightmare) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    fun onEntityJoinWorld(event: EntityJoinLevelEvent) {
        if (event.level.dimension() == WitcheryDreams.SPIRIT_WORLD && WitcheryConfigOptions.disallowedDreamEntities.contains(event.entity.type)) {
            event.setCanceled(true)
        }
    }

    @SubscribeEvent
    fun onEntityAdded(event: EntityJoinLevelEvent) {
        if (event.level.isClientSide) {
            return
        }

        val entity = event.entity

        if (entity is ItemEntity && entity.item.item == DreamBlocks.minedrakeCrop.asItem()) {
            entity.lifespan = 60
        }
    }

    @SubscribeEvent
    fun onItemExpireEvent(event: ItemExpireEvent) {
        if (event.entity.item.item == DreamBlocks.minedrakeCrop.asItem()) {
            repeat(event.entity.item.count) {
                val minedrake = EntityMinedrake(event.entity.level())
                minedrake.moveTo(event.entity.x, event.entity.y, event.entity.z, 0.0f, 0.0f)
                val throwerId = event.entity.thrower

                if (throwerId != null) {
                    minedrake.setPersistenceRequired()
                    minedrake.setTame(true, true)
                    minedrake.ownerUUID = throwerId
                }

                minedrake.level().playSound(
                    null,
                    minedrake.blockPosition(),
                    SoundEvents.ITEM_PICKUP,
                    minedrake.soundSource,
                    0.5f,
                    minedrake.randomPitch,
                )

                minedrake.level().addNewParticles(ParticleTypes.POOF, minedrake.x, minedrake.y, minedrake.z)
                event.entity.level().addFreshEntity(minedrake)
            }
        }
    }

    @SubscribeEvent
    fun onSpawnPhantoms(event: PlayerSpawnPhantomsEvent) {
        // How do you have insomnia if you're sleeping?
        if (event.entity.level().dimension() == WitcheryDreams.SPIRIT_WORLD) {
            event.result = PlayerSpawnPhantomsEvent.Result.DENY
        }
    }

    @SubscribeEvent
    fun entityDeathEvent(event: LivingDeathEvent) {
        val source = event.source
        val killer = source.entity ?: return

        val entity = event.entity

        val tormentVictim = DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[entity].getOrNull() ?: return

        if (tormentVictim != killer.uuid) {
            return
        }

        val tormentorConfig = DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG[entity].getOrNull() ?: return

        DreamsDataExtensions.NIGHTMARE_LAST_KILL_TIMES[killer][tormentorConfig] = entity.level().gameTime
    }

    private fun handleAttackInfection(tormented: Player, tormentor: Entity, shouldInfect: (TormentorConfig) -> Boolean) {
        val tormentVictim = DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[tormentor].getOrNull() ?: return

        if (tormentVictim == tormented.uuid) {
            return
        }

        val tormentorConfig = DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG[tormentor].getOrNull() ?: return

        if (shouldInfect(tormentorConfig)) {
            val nightmareType = tormented.registryAccess()
                .registryOrThrow(NightmareType.REGISTRY)
                .holders()
                .asSequence()
                .first { tormentorConfig in it.value().tormentors.unwrap() }

            infect(tormented, nightmareType)
        }
    }

    @SubscribeEvent
    fun entityHurtEvent(event: LivingDamageEvent.Post) {
        val source = event.source
        val attacker = source.entity ?: return
        val entity = event.entity

        (attacker as? Player)?.let {
            handleAttackInfection(it, entity, TormentorConfig::infectAttackerWhenHurt)
        }

        (entity as? Player)?.let {
            handleAttackInfection(it, attacker, TormentorConfig::infectVictimWhenAttacking)
        }
    }

    @SubscribeEvent
    fun handleNightmareDespawning(event: EntityTickEvent.Pre) {
        val entity = event.entity

        if (entity !is LivingEntity) {
            return
        }

        if (entity.level().dimension() != WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        val victimId = DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[entity]?.getOrNull()

        var target = if (entity is Mob) {
            entity.target ?: run {
                if (entity.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
                    entity.brain.getMemory(MemoryModuleType.ATTACK_TARGET).getOrNull()
                } else {
                    null
                }
            }
        } else {
            null
        }

        if (target == null && victimId != null) {
            target = (entity.level() as ServerLevel).getPlayerByUUID(victimId)
        }

        val wakingNightmare = entity is EntityNightmare && target != null && run {
            val curseLevel = WitcheryDataExtensions.curses[target].getOrDefault(WitcheryDreams.wakingNightmare, 0)

            curseLevel > 0 || target.hasEffect(WitcheryDreams.wakingNightmareMobEffect)
        }

        val tormentorConfig = DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG[entity]?.getOrNull()

        if (!wakingNightmare && tormentorConfig != null && tormentorConfig.canBeSharedBetweenTormentees) {
            val nightmareType = entity.registryAccess()
                .registryOrThrow(NightmareType.REGISTRY)
                .holders()
                .asSequence()
                .firstOrNull { tormentorConfig in it.value().tormentors.unwrap() }

            if (nightmareType == null) {
                entity.discard()
            } else {
                val noPlayerHasNightmare = entity.level().players().none {
                    it.distanceToSqr(entity) < nightmareType.value().contactInfectionRange && nightmareType in DreamsDataExtensions.NIGHTMARE_TYPES[entity]
                }

                if (noPlayerHasNightmare) {
                    entity.discard()
                }
            }

            return
        }

        if (victimId == null) {
            return
        }

        var stopTargeting = target == null || (target.isRemoved || entity.distanceToSqr(target) > 16 * 16)

        if (!stopTargeting) {
            if (!wakingNightmare && tormentorConfig != null && entity.random.nextInt(5) == 0 && target is Player) {
                val nightmareType = entity.registryAccess()
                    .registryOrThrow(NightmareType.REGISTRY)
                    .holders()
                    .asSequence()
                    .firstOrNull { tormentorConfig in it.value().tormentors.unwrap() }

                val nightmareTypes = DreamsDataExtensions.NIGHTMARE_TYPES[target]

                nightmareType as Holder<*>

                if (nightmareType !in nightmareTypes) {
                    stopTargeting = true
                }
            }
        }

        if (stopTargeting) {
            entity.level().addNewParticles(
                ParticleTypes.POOF,
                entity.x,
                entity.y,
                entity.z,
                0.0,
                20,
                yOffset = 2.0,
            )

            entity.discard()
        }
    }

    @SubscribeEvent
    fun targetChangeEvent(event: LivingChangeTargetEvent) {
        val entity = event.entity

        if (entity !is LivingEntity) {
            return
        }

        val victimId = DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[entity]?.getOrNull() ?: return
        val tormentorConfig = DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG[entity]?.getOrNull()

        if (tormentorConfig != null && tormentorConfig.canBeSharedBetweenTormentees) {
            return
        }

        val target = event.newAboutToBeSetTarget

        if (target != null && target.uuid != victimId) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun onPlayerInteract(event: PlayerInteractEvent.EntityInteract) {
        if (event.level.dimension() != WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        val tormentorConfig = DreamsDataExtensions.NIGHTMARE_TORMENT_CONFIG[event.target].getOrNull()

        if (tormentorConfig != null) {
            event.cancellationResult = InteractionResult.FAIL
            event.setCanceled(true)
        }
    }

    @SubscribeEvent
    fun gameEvent(event: VanillaGameEvent) {
        val level = event.level

        if (level !is ServerLevel) {
            return
        }

        if (level.dimension() != WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        for (nightmareType in level.registryAccess().registryOrThrow(NightmareType.REGISTRY).holders()) {
            val infectionGameEvent: GameEventPredicate = nightmareType.value().infectionGameEvent

            if (!infectionGameEvent.isValid) {
                continue
            }

            val pos = event.eventPosition

            if (!infectionGameEvent.test(level, event.vanillaEvent, event.context, pos)) {
                continue
            }

            if (infectionGameEvent.infectOnlyEventEntity) {
                (event.context.sourceEntity() as? Player)?.let {
                    infect(it, nightmareType)
                }
            } else {
                val range = nightmareType.value().contactInfectionRange.toDouble()

                val box = AABB(
                    pos.subtract(range, range, range),
                    pos.add(range, range, range),
                )

                val toInfect = level.getEntitiesOfClass(Player::class.java, box) {
                    it.distanceToSqr(pos) <= range * range
                }

                for (player in toInfect) {
                    infect(player, nightmareType)
                }
            }
        }
    }

    @SubscribeEvent
    fun setBlockData(event: SetBlockDataEvent) {
        PitTrapMap.onBlockPlaced(event.level, event.pos, event.stack)
    }

    @SubscribeEvent
    fun blockRemoved(event: BlockRemovedEvent) {
        PitTrapMap.reset(event.level, event.pos)
    }

    @SubscribeEvent
    fun handleDrops(event: BlockDropsEvent) = PitTrapMap.handleDrops(
        event.level,
        event.pos,
        event.drops,
    )
}
