package net.msrandom.witchery.vampires

import com.google.common.collect.ImmutableList
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.*
import net.minecraft.world.entity.npc.AbstractVillager
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.BedBlock.PART
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.util.*
import net.msrandom.witchery.vampires.block.BlockCoffin
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.damage.VampireDamageTypes
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.entity.Elle
import net.msrandom.witchery.vampires.entity.MesmerizedFollowVampire
import net.msrandom.witchery.vampires.entity.VampireEntities
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.extensions.tryDecreaseBloodPower
import net.msrandom.witchery.vampires.item.ItemGlassGoblet
import net.msrandom.witchery.vampires.item.VampireComponents
import net.msrandom.witchery.vampires.item.VampireItems
import net.msrandom.witchery.vampires.item.VampireItems.glassGoblet
import net.msrandom.witchery.vampires.network.PacketTriggerSelectedVampireAbility
import net.msrandom.witchery.vampires.potion.TransformationPotions
import net.msrandom.witchery.vampires.potion.TransformationPotions.isTransfixed
import net.msrandom.witchery.vampires.traits.*
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.living.*
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import java.util.*
import kotlin.collections.plus
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

object CommonEvents {
    private var harvestCheckEventReentry: Boolean = false

    @SubscribeEvent
    fun onSleepTimeCheck(event: CanPlayerSleepEvent) {
        val player = event.entity
        val vampireCoffin = player.hasTrait(VampiresPlayerTraits.vampirism) && player.level()
            .getBlockState(event.pos).block is BlockCoffin

        if (!vampireCoffin) {
            return
        }

        if (player.level().isNight) {
            // Try not to override other mods' problems, and override vanilla NOT_SAFE if it's night-time to match the behavior of daytime checking having higher priority
            if (event.problem == null || (event.vanillaProblem == event.problem && event.problem == Player.BedSleepingProblem.NOT_SAFE)) {
                event.problem = Player.BedSleepingProblem.NOT_POSSIBLE_NOW
            }
            return
        }

        if (event.vanillaProblem == event.problem && event.problem == Player.BedSleepingProblem.NOT_POSSIBLE_NOW) {
            if (player.isCreative) {
                event.problem = null
                return
            }

            // Vanilla doesn't check for monsters nearby if it already failed the daytime check, which it would for a vampire sleeping in a coffin
            //  So we have to manually check that
            //  Unless we want vampires to sleep through that? TODO
            val horizontalRadius = 8.0
            val verticalRadius = 5.0
            val vec3 = Vec3.atBottomCenterOf(event.pos)

            val monstersNearby = player.level()
                .getEntitiesOfClass(
                    Monster::class.java,
                    AABB(
                        vec3.x() - horizontalRadius,
                        vec3.y() - verticalRadius,
                        vec3.z() - horizontalRadius,
                        vec3.x() + horizontalRadius,
                        vec3.y() + verticalRadius,
                        vec3.z() + horizontalRadius,
                    )
                ) { it.isPreventingPlayerRest(player) }

            if (monstersNearby.isNotEmpty()) {
                event.problem = Player.BedSleepingProblem.NOT_SAFE
                return
            }

            event.problem = null
        }
    }

    @SubscribeEvent
    fun canContinueSleeping(event: CanContinueSleepingEvent) {
        val entity = event.entity

        if (entity !is Player) {
            return
        }

        val pos = entity.sleepingPos.getOrNull()

        if (
            pos != null &&
            entity.hasTrait(VampiresPlayerTraits.vampirism) &&
            entity.level().getBlockState(pos).block is BlockCoffin
        ) {
            if (event.mayContinueSleeping()) {
                // Do wake up the player if it isn't night time
                if (entity.level().isNight) {
                    event.setContinueSleeping(false)
                }
            } else if (event.problem == Player.BedSleepingProblem.NOT_POSSIBLE_NOW && entity.level().isDay) {
                // Don't wake up a vampire player for it being daytime
                event.setContinueSleeping(true)
            }
        }
    }

    @SubscribeEvent
    fun getSleepFinishTime(event: SleepFinishedTimeEvent) {
        if ((event.level as ServerLevel).isNight) {
            return
        }

        val sleepingPlayers = event.level.players().filter(Player::isSleepingLongEnough)

        val vampires = sleepingPlayers.count {
            it.hasTrait(VampiresPlayerTraits.vampirism) && event.level.getBlockState(it.blockPosition()).block is BlockCoffin
        }

        val humans = sleepingPlayers.size - vampires

        if (humans > vampires) {
            return
        }

        event.setTimeAddition((event.level.dayTime() + 13000L) % 24000L)
    }

    @SubscribeEvent
    fun onPlayerWakeUpEvent(event: PlayerWakeUpEvent) {
        val player = event.entity
        val level = player.level()

        if (level.isClientSide) {
            return
        }

        val headPos = player.blockPosition()
        val state = level.getBlockState(headPos)

        if (state.block !is BlockCoffin) {
            return
        }

        var footPos = headPos

        if (state.getValue(PART) == BedPart.FOOT) {
            if (level.getBlockState(footPos).block != state.block) {
                return
            }
        } else {
            footPos = footPos.relative(state.getValue(FACING).opposite)
        }

        level.setBlock(footPos, level.getBlockState(footPos).setValue(BlockCoffin.OPEN, true), Block.UPDATE_ALL)
    }

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Pre) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            return
        }

        if (entity !is Villager) {
            return
        }

        val sleepCounter = VampireDataExtensions.VILLAGER_SLEEP_COUNTER[entity]

        if (entity.isSleeping) {
            VampireDataExtensions.VILLAGER_SLEEP_COUNTER[entity] = sleepCounter + 1
            return
        }

        // If slept for longer than a minute, give a 10th of the blood meter for every minute
        if (sleepCounter > 1200) {
            entity.getCapability(BloodContainer.CAPABILITY)?.give(sleepCounter / 24)
        }

        VampireDataExtensions.VILLAGER_SLEEP_COUNTER[entity] = 0
    }

    @SubscribeEvent
    fun playerTick(event: PlayerTickEvent.Pre) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            return
        }

        val vampireLevel = entity.getTraitLevel(VampiresPlayerTraits.vampirism)
        if (vampireLevel > 0) {
            val lastLevel = VampireDataExtensions.LAST_FOOD_LEVEL[entity]

            entity.foodData.setSaturation(0f)

            val hunger = entity.foodData.foodLevel
            if (lastLevel != -1 && lastLevel < hunger) {
                entity.foodData.eat(-entity.foodData.foodLevel, 0.0f)
            }
        }

        if (entity.tickCount % 2 == 0) {
            if (vampireLevel >= 5 && entity.isInSunlight() && !entity.abilities.instabuild && !entity.isSpectator) {
                entity.bloodPower -= 3
            }
        }

        if (entity.tickCount % 40 != 0) {
            return
        }

        if (vampireLevel <= 0) {
            entity.getCapability(BloodContainer.CAPABILITY)?.give(2)

            return
        }

        if (entity.isInWater) {
            entity.airSupply = 300
        }

        val form = WitcheryDataExtensions.playerForm[entity].getOrNull()
        if (form != null && form.`is`(TransformationCreatureForms.BAT) && !entity.tryDecreaseBloodPower(1)) {
            WitcheryDataExtensions.playerForm[entity] = Optional.empty()
        }

        if (vampireLevel == 3 && !entity.level().isDay) {
            val timeSpentInDarkness = VampireDataExtensions.TIME_SPENT_IN_DARKNESS[entity]

            if (timeSpentInDarkness >= 12000 || timeSpentInDarkness >= 400 && entity.abilities.instabuild) {
                if (entity.canLevelUp) {
                    entity.levelUp(VampiresPlayerTraits.vampirism)
                }
            } else if (VampiresConfig.allowVampireQuests) {
                VampireDataExtensions.TIME_SPENT_IN_DARKNESS[entity] += 40
            }
        }

        if (vampireLevel == 7 && entity.canLevelUp) {
            val visitedVillages = entity.getData(VampireDataExtensions.villagesVisited)
            val sectionPos = SectionPos.of(entity)

            val closestVillage = SectionPos.cube(sectionPos, 1).asSequence().filter {
                (entity.level() as ServerLevel).sectionsToVillage(it) == 0
            }.minByOrNull { it.distSqr(sectionPos) }

            if (closestVillage != null && !visitedVillages.contains(closestVillage)) {
                entity.setData(VampireDataExtensions.villagesVisited, visitedVillages + closestVillage)
                if (visitedVillages.size >= 4) {
                    entity.levelUp(VampiresPlayerTraits.vampirism)
                } else {
                    entity.level().playSound(
                        null,
                        entity.blockPosition(),
                        SoundEvents.NOTE_BLOCK_PLING.value(),
                        entity.soundSource,
                        1f,
                        1f
                    )
                }
            }
        }

        if (entity.isOnFire && entity.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            entity.hurt(entity.damageSources().source(VampireDamageTypes.VAMPIRE_FIRE), 2.0f)
        }

        if (!entity.abilities.instabuild) {
            val foodIncrease = (20 - entity.foodData.foodLevel).coerceAtLeast(0)

            if (foodIncrease > 0 && entity.bloodPower > 5) {
                val possibleFoodIncrease = if (foodIncrease * 5 > entity.bloodPower) {
                    entity.bloodPower / 5
                } else {
                    foodIncrease
                }

                entity.bloodPower -= possibleFoodIncrease * 5
                entity.foodData.eat(possibleFoodIncrease, 0f)
            }
        }

        VampireDataExtensions.LAST_FOOD_LEVEL[entity] = entity.foodData.foodLevel

        if (entity.bloodPower <= 0 && entity.foodData.foodLevel == 0) {
            entity.addEffect(MobEffectInstance(MobEffects.WEAKNESS, 200, 8, true, true))
            entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1, true, true))
            entity.addEffect(MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 1, true, true))
        }

        if (!entity.isInSunlight() || entity.abilities.instabuild || entity.isSpectator) {
            return
        }

        if (entity.bloodPower <= 0 && entity.tickCount > 400) {
            if (entity.isSleeping) {
                entity.stopSleepInBed(true, true)
            }

            entity.hurt(
                entity.damageSources().source(VampireDamageTypes.SUN),
                Float.MAX_VALUE
            )
            entity.health = 0f
        }

        if (vampireLevel >= 5) {
            entity.addEffect(MobEffectInstance(MobEffects.WEAKNESS, 200, 3, false, true))
            entity.addEffect(
                MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    200,
                    0,
                    true,
                    true
                )
            )
            entity.addEffect(MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 0, true, true))
        } else {
            entity.bloodPower = 0
        }

        if (entity.bloodPower <= 0) {
            entity.igniteForSeconds(5f)
        }
    }

    @SubscribeEvent
    fun onLivingSetAttackTarget(event: LivingChangeTargetEvent) {
        val entity = event.entity
        val target = event.newAboutToBeSetTarget
        // TODO Tag
        if (entity is Zombie || entity is Phantom) {
            if (target is Player && target.getTraitLevel(VampiresPlayerTraits.vampirism) >= 10) {
                event.isCanceled = true
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    fun onEntityJoinWorld(event: EntityJoinLevelEvent) {
        val entity = event.entity

        if (entity is Zombie || entity is AbstractSkeleton) {
            val creature = entity as PathfinderMob
            creature.targetSelector.addGoal(
                3,
                NearestAttackableTargetGoal(creature, Elle::class.java, 0, false, false, null)
            )
        }

        if (entity is Villager) {
            @Suppress("UNCHECKED_CAST")
            val brain = entity.brain as Brain<Villager>

            brain.addActivityAndRemoveMemoryWhenStopped(
                WitcheryVampires.mesmerizedActivity,
                0,
                ImmutableList.of(MesmerizedFollowVampire.create()),
                WitcheryVampires.mesmerizerMemory,
            )
        }
    }

    @SubscribeEvent
    fun onPlayerDrops(event: LivingDropsEvent) {
        val entity = event.entity

        if (
            !entity.level().isClientSide &&
            entity is Player &&
            entity.hasTrait(VampiresPlayerTraits.vampirism)
        ) {
            val ticks = (VampiresConfig.vampireDeathItemKeepAliveMins * 1200).toInt()
            for (item in event.drops) {
                item.lifespan = ticks
            }
        }
    }

    private fun isCoffinNear(world: Level, entity: Entity): Boolean {
        val entityPosition = entity.blockPosition()
        for (pos in BlockPos.betweenClosed(entityPosition.offset(-4, -4, -4), entityPosition.offset(4, 4, 4))) {
            if (world.getBlockState(pos).block is BlockCoffin) {
                return true
            }
        }
        return false
    }

    private fun convertToVampire(entity: Mob) {
        val vampire = VampireEntities.vampire.create(entity.level())!!
        vampire.setPersistenceRequired()
        vampire.copyPosition(entity)
        vampire.finalizeSpawn(
            entity.level() as ServerLevelAccessor,
            entity.level().getCurrentDifficultyAt(entity.blockPosition()),
            MobSpawnType.CONVERSION,
            null
        )
        entity.discard()
        entity.level().addFreshEntity(vampire)
        entity.level().levelEvent(LevelEvent.SOUND_DRAGON_FIREBALL, vampire.blockPosition(), 0)
    }

    private fun handleEntityVampireAbilities(ability: VampireAbility, player: Player, target: Entity, hand: InteractionHand): Boolean {
        if (hand != InteractionHand.MAIN_HAND) {
            return false
        }

        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)

        if (ability == VampireAbility.DRINK) {
            if (!player.level().isClientSide) {
                drinkBlood(player, target, vampireLevel)
            }

            return true
        } else if (ability == VampireAbility.TRANSFIX && vampireLevel >= VampireAbility.TRANSFIX.levelCap) {
            if (!player.level().isClientSide) {
                player.useMesmerize(target)
            }

            return true
        }

        return false
    }

    private fun handleStaking(player: Player, stack: ItemStack, target: Entity): Boolean {
        if (stack.item != VampireItems.stake || !VampiresConfig.allowStakingVampires || target !is Player) {
            return false
        }

        val level = player.level()

        if (!target.hasTrait(VampiresPlayerTraits.vampirism) || !target.isSleeping) {
            return false
        }

        if (level.isClientSide) {
            return true
        }

        player.level().playSound(
            null,
            target.x,
            target.y + target.bbHeight * 0.8,
            target.z,
            TransformationSounds.ENTITY_VAMPIRE_STAKED,
            player.soundSource,
            0.5f,
            player.randomPitch
        )
        target.level().addNewParticles(
            ParticleTypes.FLAME,
            target.x,
            target.y,
            target.z,
            xOffset = target.bbWidth.toDouble(),
            yOffset = target.bbHeight.toDouble(),
        )

        target.hurt(
            target.damageSources().source(VampireDamageTypes.STAKE, player),
            Float.MAX_VALUE
        )

        stack.consume(1, player)
        return true
    }

    @SubscribeEvent
    fun onEntityInteract(event: PlayerInteractEvent.EntityInteract) {
        val player = event.entity

        player.getEffect(TransformationPotions.mesmerized)?.let {
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        player.getEffect(TransformationPotions.transfixed)?.let {
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        val target = event.target
        val ability = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (ability != null && handleEntityVampireAbilities(ability, player, target, event.hand)) {
            event.cancellationResult = InteractionResult.CONSUME_PARTIAL
            event.isCanceled = true
            return
        }

        val heldStack = player.getItemInHand(event.hand)
        if (heldStack.isEmpty) {
            return
        }

        if (handleStaking(player, heldStack, event.target)) {
            event.cancellationResult = InteractionResult.sidedSuccess(event.level.isClientSide)
            event.isCanceled = true
            return
        }

        // TODO Clean this up
        if (heldStack.item != VampireItems.fullGlassGoblet || target.isVampire()) {
            return
        }

        // TODO Villager guards, or just tag
        if (target !is AbstractVillager) {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE, player.soundSource)
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        if (!target.isTransfixed()) {
            player.sendOverlayMessage(
                "${glassGoblet.descriptionId}.victim_not_transfixed".asTranslated.withStyle(
                    ChatFormatting.RED
                )
            )

            player.playSoundAt(WitcherySounds.GENERIC_FAILURE, player.soundSource)
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        val blood = target.getCapability(BloodContainer.CAPABILITY)?.currentQuantity ?: 0

        if (blood != 0) {
            player.sendOverlayMessage(
                "${glassGoblet.descriptionId}.victim_has_blood".asTranslated.withStyle(
                    ChatFormatting.RED
                )
            )

            player.playSoundAt(WitcherySounds.GENERIC_FAILURE, player.soundSource)

            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        if (!isCoffinNear(player.level(), target)) {
            player.sendOverlayMessage(
                "${glassGoblet.descriptionId}.needs_coffin".asTranslated.withStyle(
                    ChatFormatting.RED
                )
            )

            player.playSoundAt(WitcherySounds.GENERIC_FAILURE, player.soundSource)

            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
            return
        }

        if (!event.level.isClientSide) {
            convertToVampire(target)

            if (
                player.getTraitLevel(VampiresPlayerTraits.vampirism) == 9 &&
                player.canLevelUp &&
                heldStack.get(WitcheryComponents.entityBinding)?.id == player.uuid
            ) {
                player.levelUp(VampiresPlayerTraits.vampirism)
            }

            player.level().playSound(
                null,
                target.blockPosition(),
                TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
                SoundSource.PLAYERS,
                0.5f,
                player.randomPitch
            )

            player.level().addNewParticles(
                DustParticleOptions.REDSTONE,
                target.x,
                target.y,
                target.z,
                xOffset = target.bbWidth.toDouble(),
                yOffset = target.bbHeight.toDouble()
            )

            player.setItemInHand(
                event.hand,
                (heldStack.item as ItemGlassGoblet).getNewGoblet(heldStack, null)
            )
        }

        event.isCanceled = true
        event.cancellationResult = InteractionResult.sidedSuccess(player.level().isClientSide)
        return
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingHurt(event: LivingIncomingDamageEvent) {
        val entity = event.entity

        if (
            !entity.level().isClientSide &&
            entity is Player &&
            event.source === entity.damageSources().drown() &&
            entity.hasTrait(VampiresPlayerTraits.vampirism)
        ) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingDamage(event: LivingDamageEvent.Post) {
        if (event.newDamage < 1.0) {
            return
        }

        val mesmerizedParalysis = event.entity.getEffect(TransformationPotions.transfixed)
        val mesmerizedFollow = event.entity.getEffect(TransformationPotions.mesmerized)

        if (mesmerizedParalysis != null) {
            event.entity.removeEffect(mesmerizedParalysis.effect)
        }

        if (mesmerizedFollow != null) {
            event.entity.removeEffect(mesmerizedFollow.effect)
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingDeath(event: LivingDeathEvent) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            if (entity is Player) {
                if (entity.hasTrait(VampiresPlayerTraits.vampirism)) {
                    event.isCanceled = true
                    entity.health = 1.0f
                }
            }
            return
        }

        if (entity is Player) {
            if (entity.hasTrait(VampiresPlayerTraits.vampirism)) {
                if (entity.health > 0.0f) {
                    event.isCanceled = true
                    return
                }

                if (checkForVampireDeath(entity, event.source)) {
                    event.isCanceled = true
                    return
                }
            }
        }

        val entitySource = event.source.directEntity
        if (entitySource !is Player) {
            return
        }

        val vampireLevel = entitySource.getTraitLevel(VampiresPlayerTraits.vampirism)

        if (vampireLevel == 5 && entitySource.canLevelUp && event.entity is Blaze) {
            val blazesKilled = VampireDataExtensions.BLAZES_DIRECTLY_KILLED[entitySource]

            if (blazesKilled >= 19) {
                entitySource.levelUp(VampiresPlayerTraits.vampirism)
            } else {
                VampireDataExtensions.BLAZES_DIRECTLY_KILLED[entitySource] = blazesKilled + 1
            }
        }

        ItemGlassGoblet.handleCreatureDeath(entitySource.level() as ServerLevel, entitySource, entity)

        val stack = event.source.weaponItem

        if ((entity is Mob && WitcheryDataExtensions.noLoot[entity]) || stack == null || stack.item != VampireItems.drawnCaneSword || vampireLevel <= 0) {
            return
        }

        val mortalBlood = entity.getCapability(BloodContainer.CAPABILITY)?.currentQuantity ?: -1

        if (mortalBlood <= 0) {
            return
        }

        val bloodReserve = stack.getOrDefault(VampireComponents.bloodReserve, 0)
        val newBloodReserve = (bloodReserve + mortalBlood).coerceAtMost(250)

        if (newBloodReserve != bloodReserve) {
            stack.set(VampireComponents.bloodReserve, newBloodReserve)
        }
    }

    @SubscribeEvent
    fun interactEmpty(event: PlayerInteractEvent.RightClickEmpty) {
        val player = event.entity
        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)
        val ability = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (vampireLevel > 0 && ability != null && event.hand == InteractionHand.MAIN_HAND && !ability.entityAbility) {
            sendToServer(PacketTriggerSelectedVampireAbility)
        }
    }

    @SubscribeEvent
    fun interactItem(event: PlayerInteractEvent.RightClickItem) {
        val player = event.entity
        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)
        val ability = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (vampireLevel > 0 && ability != null) {
            if (!event.level.isClientSide && event.hand == InteractionHand.MAIN_HAND && !ability.entityAbility) {
                triggerSelectedPower(player)
            }

            event.cancellationResult = InteractionResult.sidedSuccess(player.level().isClientSide)
            event.isCanceled = true
            return
        }
    }

    @SubscribeEvent
    fun interactBlock(event: PlayerInteractEvent.RightClickBlock) {
        val player = event.entity

        player.getEffect(TransformationPotions.mesmerized)?.let {
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
        }

        player.getEffect(TransformationPotions.transfixed)?.let {
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
        }

        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)
        val ability = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (vampireLevel > 0 && ability != null) {
            if (!event.level.isClientSide && event.hand == InteractionHand.MAIN_HAND && !ability.entityAbility) {
                triggerSelectedPower(player)
            }

            event.cancellationResult = InteractionResult.sidedSuccess(player.level().isClientSide)
            event.isCanceled = true
            return
        }

        if (event.level.isClientSide) {
            return
        }

        if (!player.getItemInHand(event.hand).`is`(WitcheryIngredientItems.BONE_NEEDLE)) {
            return
        }

        if (vampireLevel <= 0) {
            return
        }

        val world = event.level
        val pos = event.pos
        val state = world.getBlockState(pos)
        val block = state.block

        if (block != Blocks.WHITE_WOOL) {
            return
        }

        if (vampireLevel < 4 || !player.tryDecreaseBloodPower(125)) {
            return
        }

        world.setBlock(pos, VampireBlocks.bloodedWool.defaultBlockState(), Block.UPDATE_ALL)

        // TODO soundevent subtitle
        world.playSound(
            null,
            pos.x + 0.5,
            pos.y + 0.5,
            pos.z + 0.5,
            TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
            SoundSource.PLAYERS,
            0.5f,
            world.randomPitch
        )

        world.addNewParticles(DustParticleOptions.REDSTONE, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)
        event.cancellationResult = InteractionResult.sidedSuccess(player.level().isClientSide)
        event.isCanceled = true

        return
    }

    private fun instantHarvest(player: Player, pos: BlockPos?, state: BlockState) = instantHarvest(player, state) {
        if (pos == null) {
            player.hasCorrectToolForDrops(state)
        } else {
            // Hacky but we don't want our own event to be called as that won't accurately tell us if the player would otherwise not be able to harvest
            harvestCheckEventReentry = true
            val canHarvest = player.hasCorrectToolForDrops(state, player.level(), pos)
            harvestCheckEventReentry = false

            canHarvest
        }
    }

    private fun instantHarvest(player: Player, state: BlockState, canHarvest: () -> Boolean): Boolean {
        if (player.abilities.instabuild) {
            return false
        }

        val stack = player.getItemInHand(InteractionHand.MAIN_HAND)

        if (!player.hasTrait(VampiresPlayerTraits.vampirism)) {
            return false
        }

        if (
            state.`is`(Tags.Blocks.STONES) &&
            player.getTraitLevel(VampiresPlayerTraits.vampirism) >= 6 &&
            WitcheryDataExtensions.playerForm[player].isEmpty &&
            player.isShiftKeyDown &&
            (stack.isEmpty || !canHarvest()) &&
            player.foodData.foodLevel > 0
        ) {
            return true
        }

        return false
    }

    // Priority lowest so that other subscribers can change the result and we can check their changes accurately
    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun harvestCheck(event: PlayerEvent.HarvestCheck) {
        if (harvestCheckEventReentry) {
            // Checking from another of event subscriber of ours, so skip this check to avoid ruining the result
            return
        }

        if (
            instantHarvest(
                event.entity,
                event.level.getBlockState(event.pos),
                event::canHarvest,
            )
        ) {
            event.setCanHarvest(true)
        }
    }

    @SubscribeEvent
    fun breakSpeed(event: PlayerEvent.BreakSpeed) {
        val player = event.entity

        if (instantHarvest(player, event.position.getOrNull(), event.state)) {
            event.newSpeed = Float.MAX_VALUE
        }
    }

    @SubscribeEvent
    fun blockBreak(event: BlockEvent.BreakEvent) {
        val player = event.player

        if (instantHarvest(player, event.pos, event.state)) {
            player.causeFoodExhaustion(10.0f)
        }
    }

    @SubscribeEvent
    fun interactHit(event: PlayerInteractEvent.LeftClickBlock) {
        if (event.level.isClientSide || event.entity.abilities.instabuild) {
            return
        }

        val state = event.level.getBlockState(event.pos)

        if (!event.entity.hasTrait(VampiresPlayerTraits.vampirism)) {
            return
        }

        if (state.block == VampireBlocks.garlicGarland) {
            event.entity.igniteForSeconds(1f)
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun isEffectApplicable(event: MobEffectEvent.Applicable) {
        val effect = event.effectInstance ?: return

        if (!effect.`is`(WitcheryVampires.weakenVampires)) {
            return
        }

        if (!event.entity.isVampire()) {
            event.result = MobEffectEvent.Applicable.Result.DO_NOT_APPLY
        }
    }
}
