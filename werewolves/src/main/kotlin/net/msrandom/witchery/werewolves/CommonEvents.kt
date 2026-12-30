package net.msrandom.witchery.werewolves

import net.minecraft.ChatFormatting
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal
import net.minecraft.world.entity.animal.Fox
import net.minecraft.world.entity.animal.Sheep
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.entity.animal.WolfVariants
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.AbstractSkeleton
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.monster.Zoglin
import net.minecraft.world.entity.monster.hoglin.Hoglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.monster.piglin.Piglin
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.integration.IntegrationManager.dropPlayerBackpack
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.*
import net.msrandom.witchery.util.Cooldown.Companion.isReady
import net.msrandom.witchery.util.Cooldown.Companion.reset
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.werewolves.entity.EntityHellhound
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.werewolves.extensions.ScheduledArmorRemoval
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.item.ItemMoonCharm
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.msrandom.witchery.werewolves.traits.GenericQuestState
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.item.ItemTossEvent
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.level.BlockDropsEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import java.util.*
import java.util.function.Predicate
import kotlin.jvm.optionals.getOrNull

object CommonEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun checkArmorRemoval(event: EntityTickEvent.Pre) {
        val entity = event.entity as? Player ?: return

        val (slot, armor, previousDamage) = WerewolvesDataExtensions.SCHEDULED_ARMOR_REMOVAL[entity].getOrNull() ?: return

        val current = entity.getItemBySlot(slot)

        if (armor != current) {
            return
        }

        if (armor.damageValue <= previousDamage) {
            val canceled = CancellableEventArgs().also {
                WitcheryResurrected.REMOVE_ARMOR_EVENT.accept(entity, it)
            }.isCanceled

            if (!canceled) {
                // The armor did not sustain any damage. Consider it unbreakable and rip it off.
                entity.setItemSlot(slot, ItemStack.EMPTY)
                entity.spawnAtLocation(armor, 1.0f)?.setPickUpDelay(100)
            }
        }
    }

    @SubscribeEvent
    fun swapHands(event: LivingSwapItemsEvent.Hands) {
        val entity = event.entity

        if (entity !is Player) {
            return
        }

        val currentForm = entity.currentForm

        if (currentForm != null && currentForm.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Pre) {
        val entity = event.entity

        if (entity is Player) {
            val currentForm = entity.currentForm

            if (currentForm != null && currentForm.`is`(WerewolvesPlayerForms.WOLFMAN)) {
                if (!entity.mainHandItem.`is`(WerewolvesItems.moonCharm) &&!entity.offhandItem.`is`(WerewolvesItems.moonCharm))

                for (slot in 0..Inventory.getSelectionSize()) {
                    if (entity.inventory.getItem(slot).`is`(WerewolvesItems.moonCharm)) {
                        entity.inventory.selected = slot
                        break
                    }
                }
            }
        }

        if (entity.level().isClientSide) {
            return
        }

        if (entity is Player) {
            val level = entity.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)
            if (event.entity.tickCount % 40 != 1 || level <= 0) {
                return
            }

            val isFullMoon = entity.level().isFullMoon
            val form = entity.currentForm

            if (form == null || !form.`is`(WerewolvesPlayerForms.WOLF)) {
                val stack = entity.getItemBySlot(EquipmentSlot.BODY)

                if (stack.`is`(Items.WOLF_ARMOR)) {
                    entity.spawnAtLocation(stack, 1f)
                    entity.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY)
                }
            }

            if (form != null && entity.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true) {
                if (!isFullMoon && !hasMoonCharm(entity, level) && ItemMoonCharm.canTransform(entity)) {
                    WitcheryDataExtensions.playerForm[entity] = null

                    entity.level().playSound(
                        null,
                        entity.blockPosition(),
                        SoundEvents.FIRE_EXTINGUISH,
                        entity.soundSource,
                        0.5f,
                        entity.randomPitch,
                    )

                    entity.level().addNewParticles(
                        ParticleTypes.POOF,
                        entity.x,
                        entity.y,
                        entity.z,
                        xOffset = 1.5,
                        yOffset = 1.5,
                    )
                } else {
                    updateWerewolfEffects(entity)
                }
            } else if (form == null) {
                if (isFullMoon && !hasMoonCharm(entity, level) && ItemMoonCharm.canTransform(entity)) {
                    entity.currentForm = entity.registryAccess()
                        .registry(PlayerForm.REGISTRY)
                        .flatMap { it.getHolder(WerewolvesPlayerForms.WOLF) }
                        .getOrNull()

                    entity.level().playSound(
                        null,
                        entity.blockPosition(),
                        SoundEvents.FIRE_EXTINGUISH,
                        entity.soundSource,
                        0.5f,
                        entity.randomPitch,
                    )

                    entity.level().addNewParticles(
                        ParticleTypes.POOF,
                        entity.x,
                        entity.y,
                        entity.z,
                        xOffset = 1.5,
                        yOffset = 1.5
                    )

                    updateWerewolfEffects(entity)
                }
            }
        } else if (entity is Villager) {
            val werewolfState = WerewolvesDataExtensions.WEREWOLF_STATE[entity]

            if (werewolfState != VillagerWerewolfState.None) {
                if (entity.tickCount % 100 == 3 && !entity.isBaby && entity.level().isFullMoon && !entity.hasEffect(WitcheryWerewolves.WOLFSBANE)) {
                    val wolfman = WerewolvesEntities.werewolf.create(entity.level())!!

                    if (werewolfState == VillagerWerewolfState.Infectious) {
                        wolfman.setInfectious()
                    }

                    wolfman.villagerData = entity.villagerData

                    wolfman.finalizeSpawn(
                        entity.level() as ServerLevelAccessor,
                        entity.level().getCurrentDifficultyAt(wolfman.blockPosition()),
                        MobSpawnType.CONVERSION,
                        null
                    )

                    EntityWolfman.setProperties(wolfman, entity)
                    entity.playSound(
                        SoundEvents.PLAYER_SPLASH,
                        0.5f,
                        entity.randomPitch,
                    )
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onLivingHurt(event: LivingDamageEvent.Pre) {
        val entity = event.entity
        val level = entity.level()
        if (!level.isClientSide) {
            if (entity is Player) {
                if (
                    entity.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true &&
                    !event.source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY) &&
                    !event.source.isCreativePlayer &&
                    !event.source.`is`(DamageTypes.IN_WALL) &&
                    !event.source.`is`(DamageTypeTags.IS_DROWNING) &&
                    !event.source.`is`(DamageTypeTags.IS_FALL) &&
                    event.source.directEntity.let { it is LivingEntity && it !in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE } &&
                    EntityWolfman.isSilverDamage(event.source)
                ) {
                    // The "2x" damage against werewolves, the base damage for a silver sword is 1+4 so this is using that as the multiplier
                    event.newDamage += 5
                }
            }

            val trueSource = event.source.entity

            if (!event.source.`is`(DamageTypes.PLAYER_ATTACK)) {
                return
            }

            if (trueSource !is Player) {
                return
            }

            val totalBonus = trueSource.getAttributeValue(WerewolvesAttributes.TOTAL_DAMAGE_BONUS)
            val noWeaponBonus = trueSource.getAttributeValue(WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS)

            event.newDamage += totalBonus.toFloat()

            if (noWeaponBonus > 0) {
                val stack = trueSource.mainHandItem

                val modifiers = stack.attributeModifiers
                val hasWeapon =
                    modifiers.modifiers.any { it.slot() == EquipmentSlotGroup.MAINHAND && it.attribute == Attributes.ATTACK_DAMAGE }

                if (hasWeapon) {
                    event.newDamage = 2.0f
                } else if (trueSource.isSprinting) {
                    event.newDamage += noWeaponBonus.toFloat()
                }
            }

            if (trueSource.getTraitLevel(WerewolvesPlayerTraits.lycanthropy) >= 3 && trueSource.currentForm == null && trueSource.isShiftKeyDown) {
                val look = trueSource.lookAngle
                val deltaMovement = Vec3(
                    look.x * 1.8,
                    0.9,
                    look.z * 1.8,
                )

                event.entity.deltaMovement = deltaMovement
                event.entity.hurtMarked = true
            }

            if (trueSource.currentForm?.`is`(WerewolvesPlayerForms.WOLFMAN) != true) {
                return
            }

            if (trueSource.getTraitLevel(WerewolvesPlayerTraits.lycanthropy) < 9) {
                return
            }

            val armors = entity.armorAndBodyArmorSlots.toList()
            val armor = armors[entity.random.nextInt(armors.size)]

            if (armor.isEmpty) {
                return
            }

            val slot = EquipmentSlot.entries.first {
                it.isArmor && entity.getItemBySlot(it) == armor
            }

            if (armor.isDamageableItem) {
                val damage = armor.damageValue
                val rendAmount = Mth.ceil(armor.maxDamage * 0.25)
                armor.hurtAndBreak(rendAmount, entity, slot)

                if (entity is Player) {
                    WerewolvesDataExtensions.SCHEDULED_ARMOR_REMOVAL[entity] =
                        Optional.of(ScheduledArmorRemoval(slot, armor, damage))
                }
            } else if (entity is Player) {
                val canceled = CancellableEventArgs().also {
                    WitcheryResurrected.REMOVE_ARMOR_EVENT.accept(entity, it)
                }.isCanceled

                if (!canceled) {
                    entity.setItemSlot(slot, ItemStack.EMPTY)
                    entity.spawnAtLocation(armor, 1.0f)?.setPickUpDelay(100)
                }
            }
        }
    }

    @SubscribeEvent
    fun onLivingDamage(event: LivingDamageEvent.Post) {
        val entity = event.entity
        if (!entity.level().isClientSide) {
            val entitySource = event.source.directEntity
            if (event.source.`is`(DamageTypes.PLAYER_ATTACK)) {
                if (entitySource is Player) {
                    processWolfInfection(entity, entitySource, event.newDamage)
                }
            } else if (event.source.`is`(DamageTypes.MOB_ATTACK) && entitySource is EntityWolfman) {
                processWolfInfection(entity, entitySource, event.newDamage)
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    fun onLivingDeath(event: LivingDeathEvent) {
        val entity = event.entity
        if (!entity.level().isClientSide) {
            val attacker = event.source.entity

            if (attacker is Player) {
                val werewolfLevel = attacker.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)
                if (werewolfLevel == 4 && event.entity is EntityHornedHuntsman && WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[attacker] === GenericQuestState.STARTED) {
                    WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[attacker] = GenericQuestState.COMPLETE
                }
            } else if (event.entity is EntityHornedHuntsman) {
                val lastAttacker = (event.entity as EntityHornedHuntsman).attackingPlayer
                if (lastAttacker != null) {
                    val werewolfLevel = lastAttacker.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)

                    if (werewolfLevel == 4 && WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[lastAttacker] === GenericQuestState.STARTED) {
                        WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[lastAttacker] = GenericQuestState.COMPLETE
                    }
                }
            }
            val entitySource = event.source.directEntity
            if (entitySource is Player) {
                val werewolfLevel = entitySource.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)

                val wolfForm = entitySource.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true

                if (wolfForm && werewolfLevel >= 4 && !WitcheryCreatureTraits.UNDEAD.contains(event.entity)) {
                    if (entitySource.random.nextInt(3) == 0) {
                        entitySource.level().playSound(
                            null,
                            event.entity.blockPosition(),
                            TransformationSounds.ENTITY_WEREWOLF_EAT,
                            SoundSource.PLAYERS,
                            0.5f,
                            event.entity.randomPitch,
                        )
                    }
                    entitySource.level().addNewParticles(
                        DustParticleOptions.REDSTONE,
                        event.entity.x,
                        event.entity.y,
                        event.entity.z,
                        yOffset = 2.0
                    )
                    entitySource.foodData.eat(8, 0.8f)
                }

                when (werewolfLevel) {
                    2 -> {
                        val sheepKills = WerewolvesDataExtensions.SHEEP_KILLS[entitySource]
                        if (sheepKills >= 0 && wolfForm && event.entity is Sheep && !event.entity.isBaby) {
                            WerewolvesDataExtensions.SHEEP_KILLS[entitySource] = (sheepKills + 1).coerceAtMost(40)
                        }
                    }

                    5 -> {
                        val leapKills = WerewolvesDataExtensions.LEAP_KILLS[entitySource]
                        if (wolfForm && leapKills >= 0 && event.entity is Enemy && !entitySource.onGround()) {
                            WerewolvesDataExtensions.LEAP_KILLS[entitySource] = (leapKills + 1).coerceAtMost(10)
                        }
                    }

                    8 -> {
                        val hoglinKills = WerewolvesDataExtensions.HOGLIN_KILLS[entitySource]
                        if (hoglinKills >= 0 && WitcheryDataExtensions.playerForm[entitySource].getOrNull()?.`is`(WerewolvesPlayerForms.WOLFMAN) == true && (event.entity is Hoglin || event.entity is Zoglin)) {
                            WerewolvesDataExtensions.HOGLIN_KILLS[entitySource] = (hoglinKills + 1).coerceAtMost(20)
                        }
                    }

                    9 -> {
                        val humanKillQuestState = WerewolvesDataExtensions.HUMAN_KILL_QUEST_STATE[entitySource]
                        if (wolfForm && humanKillQuestState == GenericQuestState.STARTED && (event.entity is Villager || event.entity is Player)) {
                            WerewolvesDataExtensions.HUMAN_KILL_QUEST_STATE[entitySource] = GenericQuestState.COMPLETE
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    fun interactBlock(event: PlayerInteractEvent.RightClickBlock) {
        val result = howl(event) ?: return

        event.cancellationResult = result
        event.isCanceled = true
    }

    @SubscribeEvent
    fun interactEmpty(event: PlayerInteractEvent.RightClickEmpty) {
        howl(event)
    }

    @SubscribeEvent
    fun interactItem(event: PlayerInteractEvent.RightClickItem) {
        val form = event.entity.currentForm ?: return

        val stack = event.itemStack
        if (form.`is`(WerewolvesPlayerForms.WOLFMAN) && !stack.isEmpty && !stack.`is`(WerewolvesItems.moonCharm)) {
            event.cancellationResult = InteractionResult.FAIL
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun dropItem(event: ItemTossEvent) {
        val form = event.player.currentForm ?: return

        val stack = event.entity.item
        if (form.`is`(WerewolvesPlayerForms.WOLFMAN) && stack.`is`(WerewolvesItems.moonCharm)) {
            event.isCanceled = true
            event.player.inventory.add(stack)
        }
    }

    private fun instantHarvest(player: Player, state: BlockState): Boolean {
        if (player.abilities.instabuild) {
            return false
        }

        if (player.currentForm?.`is`(WerewolvesPlayerForms.WOLF) != true) {
            return false
        }

        if (player.getTraitLevel(WerewolvesPlayerTraits.lycanthropy) < 3) {
            return false
        }

        if (!player.isShiftKeyDown) {
            return false
        }

        return state.`is`(BlockTags.DIRT) || state.`is`(BlockTags.SAND)
    }

    @SubscribeEvent
    fun harvestCheck(event: PlayerEvent.HarvestCheck) {
        if (instantHarvest(event.entity,event.level.getBlockState(event.pos))) {
            event.setCanHarvest(true)
        }
    }

    @SubscribeEvent
    fun breakSpeed(event: PlayerEvent.BreakSpeed) {
        if (instantHarvest(event.entity, event.state)) {
            event.newSpeed = Float.MAX_VALUE
        }
    }

    @SubscribeEvent
    fun onEntityInteract(event: PlayerInteractEvent.EntityInteract) {
        val target = event.target

        if (event.level.isClientSide || target !is Wolf) {
            return
        }

        val werewolfLevel = event.entity.getTraitLevel(WerewolvesPlayerTraits.lycanthropy)

        if (werewolfLevel != 7) {
            return
        }

        val wolvesTamed = WerewolvesDataExtensions.WOLVES_TAMED[event.entity]

        if (wolvesTamed >= 0 && event.entity.currentForm?.`is`(WerewolvesPlayerForms.WOLF) == true && !target.isTame && !target.isAngry) {
            if (target.random.nextInt(3) == 0) {
                target.tame(event.entity)
                target.navigation.stop()
                target.target = null
                target.isOrderedToSit = true
                target.level().broadcastEntityEvent(target, EntityEvent.TAMING_SUCCEEDED)
                WerewolvesDataExtensions.WOLVES_TAMED[event.entity] = (wolvesTamed + 1).coerceAtMost(6)
            } else {
                target.level().broadcastEntityEvent(target, EntityEvent.TAMING_FAILED)
                if (target.random.nextInt(10) == 0) {
                    target.target = event.entity
                }
            }
        }
    }

    @SubscribeEvent
    fun onHarvestDrops(event: BlockDropsEvent) {
        val level = event.level

        if (level.isClientSide) {
            return
        }

        if (!level.gameRules.getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            return
        }

        if (level.restoringBlockSnapshots) {
            return
        }

        (event.breaker as? Player)?.let {
            // TODO Loot table
            if (
                it.getTraitLevel(WerewolvesPlayerTraits.lycanthropy) >= 3 &&
                it.currentForm?.`is`(WerewolvesPlayerForms.WOLF) == true &&
                event.drops.size == 1 &&
                event.drops[0].item.item == Blocks.DIRT.asItem() &&
                WerewolvesDataExtensions.BONE_DIG_COOLDOWN.isReady(it) &&
                it.random.nextInt(20) == 0
            ) {
                WerewolvesDataExtensions.BONE_DIG_COOLDOWN.reset(it)
                val count = if (it.random.nextInt(5) == 0) {
                    2
                } else {
                    1
                }

                val pos = event.pos
                val yOffset = EntityType.ITEM.height / 2.0

                val x = pos.x + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5
                val y = pos.y + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5 - yOffset
                val z = pos.z + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5

                event.drops.add(ItemEntity(level, x, y, z, ItemStack(Items.BONE, count)))
            }
        }
    }

    private fun processWolfInfection(entity: LivingEntity, player: Player, health: Float) {
        if (
            player.getTraitLevel(WerewolvesPlayerTraits.lycanthropy) < 10 ||
            player.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) != true
        ) {
            return
        }

        if (entity is Villager) {
            if (
                WerewolvesDataExtensions.WEREWOLF_STATE[entity] == VillagerWerewolfState.None &&
                health < entity.maxHealth * 0.25f &&
                health > 0.0f &&
                entity.random.nextInt(4) == 1
            ) {
                WerewolvesDataExtensions.WEREWOLF_STATE[entity] = VillagerWerewolfState.Infected
            }
        } else if (entity is Player && WerewolvesConfig.allowPlayerToPlayerWolfInfection) {
            if (
                health < entity.maxHealth * 0.25f &&
                health > 0.0f &&
                // TODO (hunters) !ItemSilveredHunterClothes.isWolfProtectionActive(entityLiving) &&
                entity.random.nextInt(4) == 1
            ) {
                // TODO (vampires)
                // if (TransformationConfig.allowVampireWolfHybrids || !playerEx.hasPlayerTrait(TransformationPlayerTraits.vampirism)) {

                val variant = WerewolvesDataExtensions.WEREWOLF_VARIANT[player].orElseGet {
                    WolfVariants.getSpawnVariant(entity.registryAccess(), entity.level().getBiome(entity.blockPosition()))
                }

                WerewolvesPlayerTraits.lycanthropy.get().infectWithVariant(entity, variant)
                // }
            }
        }
    }

    private fun processWolfInfection(entity: LivingEntity, attackingEntity: EntityWolfman, health: Float) {
        if (!attackingEntity.isInfectious) {
            return
        }

        if (entity is Villager) {
            val werewolfState = WerewolvesDataExtensions.WEREWOLF_STATE[entity]
            if (werewolfState == VillagerWerewolfState.None && health < entity.maxHealth * 0.25f) {
                WerewolvesDataExtensions.WEREWOLF_STATE[entity] = VillagerWerewolfState.Infected
            }
        } else if (entity is Player) {
            // TODO (vampires)
            // if (TransformationConfig.allowVampireWolfHybrids || !victimEx.hasPlayerTrait(TransformationPlayerTraits.vampirism)) {
            WerewolvesPlayerTraits.lycanthropy.get().infectWithVariant(entity, attackingEntity.variant)
            // }
        }
    }

    @SubscribeEvent
    fun onPlayerSleepInBed(event: CanPlayerSleepEvent) {
        val player = event.entity
        val world = player.level()
        if (!world.isClientSide && event.problem == null) {
            if (player.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true) {
                player.sendOverlayMessage(
                    (WitcheryWerewolves.MOD_ID + ".nosleep.wolf").asTranslated.withStyle(
                        ChatFormatting.RED
                    )
                )
                event.problem = Player.BedSleepingProblem.OTHER_PROBLEM
            }
        }
    }

    private fun updateWerewolfEffects(player: Player) {
        player.addEffect(MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, false))

        // TODO Apply this in the applicable event
        if (player.hasEffect(MobEffects.POISON)) {
            player.removeEffect(MobEffects.POISON)
        }

        dropPlayerBackpack(player)

        val offhandItem = player.offhandItem

        if (!offhandItem.isEmpty) {
            player.spawnAtLocation(offhandItem)
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY)
            player.inventoryMenu.broadcastChanges()
        }

        for (slot in EquipmentSlot.entries) {
            if (!slot.isArmor) {
                continue
            }

            val stack = player.getItemBySlot(slot)

            if (slot.type == EquipmentSlot.Type.ANIMAL_ARMOR) {
                if (stack.`is`(Items.WOLF_ARMOR) && player.currentForm?.`is`(WerewolvesPlayerForms.WOLF) == true) {
                    continue
                }
            }

            if (!stack.isEmpty) {
                player.spawnAtLocation(stack, 1f)
                player.setItemSlot(slot, ItemStack.EMPTY)
            }
        }
    }

    private fun hasMoonCharm(player: Player, level: Int): Boolean {
        if (level < 2) {
            // If you have not been blessed with a moon charm by the wolf deity, you can not control your transformation
            return false
        }

        if (player.mainHandItem.item === WerewolvesItems.moonCharm || player.offhandItem.item === WerewolvesItems.moonCharm) {
            return true
        }

        player.inventory.forEach {
            if (it.item == WerewolvesItems.moonCharm) {
                return true
            }
        }

        return false
    }

    @SubscribeEvent
    fun onHurt(event: LivingDamageEvent.Post) {
        val hurt = event.entity

        if (hurt !is AbstractPiglin) {
            return
        }

        val source = event.source
        val attacker = source.entity

        if (attacker !is LivingEntity || attacker is Piglin) {
            return
        }

        val radius = hurt.getAttributeValue(Attributes.FOLLOW_RANGE)
        val bounds = AABB.unitCubeFromLowerCorner(hurt.position()).inflate(radius, 10.0, radius)
        val hellhounds = hurt.level().getEntitiesOfClass(EntityHellhound::class.java, bounds, EntitySelector.NO_SPECTATORS)

        for (hellhound in hellhounds) {
            if (hellhound.isAlliedTo(attacker)) {
                continue
            }

            val existingTarget = hellhound.target
            val newTarget = BehaviorUtils.getNearestTarget(hellhound, Optional.ofNullable(existingTarget), attacker)

            if (existingTarget != newTarget) {
                hellhound.target = newTarget
            }
        }
    }

    @SubscribeEvent
    fun onEntityJoinWorld(event: EntityJoinLevelEvent) {
        val entity = event.entity

        if (entity is AbstractSkeleton) {
            entity.goalSelector.addGoal(3, AvoidEntityGoal(entity, EntityHellhound::class.java, 6.0f, 1.0, 1.2))

            entity.goalSelector.addGoal(3, AvoidEntityGoal(entity, Player::class.java, 6.0f, 1.0, 1.2, {
                it is Player && (it.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true)
            }))
        }
    }

    @SubscribeEvent
    fun changeTarget(event: LivingChangeTargetEvent) {
        val entity = event.entity
        val target = event.newAboutToBeSetTarget

        if (entity.lastHurtByMob == target) {
            return
        }

        if (entity is AbstractSkeleton && target is Player && target.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true) {
            event.isCanceled = true
        }
    }
}
