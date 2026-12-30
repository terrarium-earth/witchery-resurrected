package net.msrandom.witchery

import com.google.common.collect.ImmutableList
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.AbstractSkeleton
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.cauldron.RecipeCauldronRitual
import net.msrandom.witchery.common.CommonEvents
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import net.msrandom.witchery.entity.familiar.handleLivingDeath
import net.msrandom.witchery.entity.familiar.handleFamiliarOwnerHurt
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.potion.PotionParalysis
import net.msrandom.witchery.recipe.CauldronRecipeInput
import net.msrandom.witchery.ritual.SmallRitual
import net.msrandom.witchery.ritual.SmallRitual.Companion.smallRituals
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.hasCreatureTrait
import net.msrandom.witchery.transformation.PlayerForm.Companion.data
import net.msrandom.witchery.transformation.PlayerForm.Companion.popSizeForm
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findCircleBlocks
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.world.gen.structure.ModifiedStructureTemplatePool
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent
import net.neoforged.neoforge.event.entity.living.*
import net.neoforged.neoforge.event.entity.player.ArrowNockEvent
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.level.BlockDropsEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

object ForgeCommonEvents {
    @SubscribeEvent
    fun onUseItem(event: PlayerInteractEvent.RightClickItem) = CommonEvents.onUseItem(event.entity, event.hand)

    @SubscribeEvent
    fun onUseItem(event: PlayerInteractEvent.LeftClickBlock) = CommonEvents.onUseItem(event.entity, event.hand)

    @SubscribeEvent
    fun onUseItem(event: PlayerInteractEvent.RightClickBlock) = CommonEvents.onUseItem(event.entity, event.hand)

    @SubscribeEvent
    fun onUseItem(event: PlayerInteractEvent.RightClickEmpty) = CommonEvents.onUseItem(event.entity, event.hand)

    private fun testRitual(level: Level, currentPosition: BlockPos, ritual: SmallRitual): BlockPos? {
        var circleCenter: BlockPos? = null
        val size = ritual.circle.size
        for (x in -size..size) {
            for (z in -size..size) {
                val position = currentPosition.offset(x, 0, z)
                var block: Block? = null
                var hasActive = false
                val toReset = hashSetOf<BlockPos>()

                findCircleBlocks(position, size) { pos ->
                    val state = level.getBlockState(pos)

                    if (block == null) {
                        if (level.isAir(pos) || state.block !== ritual.circle.glyph) {
                            return@findCircleBlocks false
                        }

                        block = state.block

                        if (BlockCircleGlyph.ACTIVE in state.properties) {
                            hasActive = true
                        }
                    } else {
                        if (state.block !== block) {
                            block = null

                            for (blockPos in toReset) {
                                val oldState = level.getBlockState(blockPos)
                                if (oldState.properties.contains(BlockCircleGlyph.ACTIVE)) {
                                    level.setBlockAndUpdate(blockPos, oldState.setValue(BlockCircleGlyph.ACTIVE, false))
                                }
                            }

                            return@findCircleBlocks false
                        }
                    }

                    if (hasActive) {
                        toReset.add(pos.immutable())
                        level.setBlockAndUpdate(pos, state.setValue(BlockCircleGlyph.ACTIVE, true))
                    }

                    true
                }

                if (block != null) {
                    circleCenter = position
                    break
                }
            }

            if (circleCenter != null) {
                return circleCenter
            }
        }

        return null
    }

    private fun testRitual(entity: ItemEntity, activeRitual: SmallRitual.ActiveRitual?) {
        if (!entity.level().getBlockState(entity.blockPosition().below()).isSolid) {
            WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity] = Optional.empty()

            activeRitual?.reset(entity.level())

            return
        }

        val stack = entity.item

        for (ritual in smallRituals.getOrDefault(stack.item, emptyList())) {
            val ritualCenter = testRitual(entity.level(), entity.blockPosition(), ritual)

            if (ritualCenter != null) {
                if (ritualCenter != entity.blockPosition()) {
                    entity.moveTo(ritualCenter, entity.yRot, entity.xRot)
                }

                if (activeRitual == null || activeRitual.type != ritual) {
                    WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity] =
                        Optional.of(
                            SmallRitual.ActiveRitual(
                                ritual,
                                ritualCenter,
                                entity.tickCount,
                            )
                        )

                    activeRitual?.reset(entity.level())
                }

                return
            }
        }

        WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity] = Optional.empty()
        activeRitual?.reset(entity.level())
    }

    @SubscribeEvent
    fun tick(event: EntityTickEvent.Post) {
        val entity = event.entity

        (entity as? LivingEntity)?.let(CommonEvents::tick)

        if (entity !is ItemEntity) {
            return
        }

        val activeRitual = WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity].getOrNull()

        if (entity.tickCount % 5 == 0) {
            testRitual(entity, activeRitual)
        }

        if (activeRitual != null) {
            val needsPower = WitcheryDataExtensions.RITUAL_NEEDS_POWER[entity]
            val ritualAge = entity.tickCount - activeRitual.start

            if (entity.level().isClientSide) {
                activeRitual.type.addParticles(entity.level(), entity.position(), ritualAge, needsPower)
            } else if (ritualAge >= SmallRitual.RITUAL_TICKS) {

                val ritualStatus = activeRitual.type.activate(
                    entity.level(),
                    entity,
                    entity.item,
                    activeRitual.pos,
                )

                when (ritualStatus) {
                    SmallRitual.Result.DONE -> entity.discard()

                    SmallRitual.Result.EXPLODE -> {
                        findCircleBlocks(activeRitual.pos, activeRitual.type.circle.size) {
                            entity.level().removeBlock(it, false)
                        }

                        entity.level().addNewParticles(
                            ParticleTypes.EXPLOSION,
                            entity.x,
                            entity.y,
                            entity.z,
                            xOffset = 2.0,
                        )

                        entity.discard()
                    }

                    SmallRitual.Result.NO_POWER -> {
                        WitcheryDataExtensions.RITUAL_NEEDS_POWER[entity] = true

                        entity.level().addNewParticles(
                            ParticleTypes.SMOKE,
                            entity.x,
                            entity.y,
                            entity.z,
                            xOffset = 2.0,
                        )

                        WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity] = Optional.of(
                            activeRitual.copy(start = entity.tickCount - (SmallRitual.RITUAL_TICKS / 2)),
                        )
                    }
                }
            }
        }
    }

    @SubscribeEvent
    fun onPickupItem(event: ItemEntityPickupEvent.Pre) {
        val ritual = WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[event.itemEntity].getOrNull()

        val minPickupRange = 0.75
        val minPickupRangeSq = minPickupRange * minPickupRange

        if (ritual != null && event.itemEntity.distanceToSqr(event.player) > minPickupRangeSq) {
            event.setCanPickup(TriState.FALSE)
        }
    }

    @SubscribeEvent
    fun onLeaveLevel(event: EntityLeaveLevelEvent) {
        val entity = event.entity

        if (entity !is ItemEntity) {
            return
        }

        WitcheryDataExtensions.ACTIVE_ITEM_RITUAL[entity]
            .getOrNull()
            ?.reset(event.level)
    }

    @SubscribeEvent
    fun onLivingFall(event: LivingFallEvent) = (event.entity as? Player)?.let {
        event.distance = CommonEvents.onLivingFall(it, event.distance)
    }

    @SubscribeEvent
    fun onLivingSetAttackTarget(event: LivingChangeTargetEvent) {
        if (event.targetType != LivingChangeTargetEvent.LivingTargetType.MOB_TARGET) {
            return
        }

        val mob = event.entity
        val target = event.originalAboutToBeSetTarget

        if (mob !is Mob || target !is Player) return

        event.isCanceled = CommonEvents.onLivingSetAttackTarget(mob, target)
    }

    @SubscribeEvent
    fun onArrowNock(event: ArrowNockEvent) = CommonEvents.onArrowNock(event.entity, event.bow)?.let(event::setAction)

    @SubscribeEvent
    fun onEntityInteract(event: PlayerInteractEvent.EntityInteract) {
        val target = event.target as? LivingEntity ?: return
        val result = CommonEvents.onEntityInteract(event.entity, target, event.hand) ?: return

        event.cancellationResult = result
        event.isCanceled = true
    }

    // TODO Make sure both handleIncomingDamage and onLivingDamage are correct. they seem pretty sus
    @SubscribeEvent
    fun handleIncomingDamage(event: LivingIncomingDamageEvent) = (event.entity as? Player)?.let {
        if (CommonEvents.onLivingDamage(it, event.source, event.originalAmount)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun onLivingDamage(event: LivingDamageEvent.Pre) = (event.entity as? Player)?.let {
        // TODO Is this correct? CommonEvents.onLivingHurt is supposed to be called right before the damage is applied
        event.newDamage = CommonEvents.onLivingHurt(it, event.source, event.newDamage)

        handleFamiliarOwnerHurt(event, it)
    }

    @SubscribeEvent
    fun onDamageBlocked(event: LivingShieldBlockEvent) {
        val entity = event.entity

        if (entity is Player) {
            if (CommonEvents.onDamageBlocked(entity, event.damageSource, entity.useItem)) {
                event.blocked = false
            }
        }
    }

    @SubscribeEvent
    fun onLivingDeath(event: LivingDeathEvent) {
        CommonEvents.onLivingDeath(event.entity, event.source)
        handleLivingDeath(event)
    }

    @SubscribeEvent
    fun canMobEffectBeApplied(event: MobEffectEvent.Applicable) {
        val effectInstance = event.effectInstance ?: return

        if (effectInstance.effect == MobEffects.POISON || effectInstance.effect == MobEffects.REGENERATION) {
            if (event.entity.level().isClientSide()) {
                return
            }

            if (event.entity.hasCreatureTrait(WitcheryCreatureTraits.IGNORES_POISON_AND_REGEN)) {
                event.result = MobEffectEvent.Applicable.Result.DO_NOT_APPLY
            }
        } else if (effectInstance.effect == WitcheryMobEffects.PARALYZED) {
            if (!PotionParalysis.canApplyToEntity(event.entity, effectInstance.amplifier)) {
                event.result = MobEffectEvent.Applicable.Result.DO_NOT_APPLY
            }
        }
    }

    @SubscribeEvent
    fun modifyBlockToolUsage(event: BlockEvent.BlockToolModificationEvent) {
        if (event.itemAbility != ItemAbilities.AXE_STRIP) {
            return
        }

        for (type in WitcheryWoodType.KEY_MAPPER.values) {
            val stripped = when {
                event.state.`is`(type.log) -> type.strippedLog
                event.state.`is`(type.wood) -> type.strippedWood
                else -> null
            }

            if (stripped == null) {
                continue
            }

            event.finalState = stripped
                .defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, event.state.getValue(RotatedPillarBlock.AXIS))

            return
        }
    }

    @SubscribeEvent
    fun handleDrops(event: BlockDropsEvent) = TrappedPlants.handleDrops(
        event.level,
        event.pos,
        event.state,
        event.tool,
        event.drops,
    )

    @SubscribeEvent
    fun onLivingJump(event: LivingEvent.LivingJumpEvent) {
        val player = event.entity

        if (player !is Player) {
            return
        }

        val jump = player.getAttributeValue(WitcheryEntityAttributes.extraJumpVelocity)
        val leap = player.getAttributeValue(WitcheryEntityAttributes.leapVelocity)

        val deltaMotion = if (player.isSprinting && leap > 0.0) {
            val angle = Math.toRadians(player.yRot.toDouble()).toFloat()
            Vec3((-Mth.sin(angle) * leap), jump, (Mth.cos(angle) * leap))
        } else if (jump > 0.0) {
            Vec3(0.0, jump, 0.0)
        } else {
            Vec3.ZERO
        }

        if (deltaMotion != Vec3.ZERO) {
            player.deltaMovement += deltaMotion
        }
    }

    fun handleEntitySize(player: Player, poseDimensions: EntityDimensions, pose: Pose): EntityDimensions {
        val currentForm = player.popSizeForm() ?: player.currentForm
        val formData = currentForm.data

        val dimensions = formData.dimensions[pose] ?: formData.dimensions[Pose.STANDING]

        return dimensions?.let {
            EntityDimensions.scalable(it.width, it.height).withEyeHeight(it.eyeHeight)
        } ?: poseDimensions
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    fun mayPlaceCauldronRecipeItem(event: AbstractTileEntityWitchCauldron.CheckCanAddItemEvent) {
        val cauldron = event.cauldron
        val level = cauldron.level!!

        if (!cauldron.isReady) {
            return
        }

        if (!cauldron.isFull) {
            return
        }

        val stack = event.stack
        val block = cauldron.blockState.block

        val usedInRecipe = level.recipeManager.getAllRecipesFor(WitcheryCustomRecipeTypes.cauldron).any {
            it.value.mayPlace(block, stack)
        }

        if (usedInRecipe) {
            event.allow()
        }
    }

    @SubscribeEvent
    fun addCauldronRecipeItem(event: AbstractTileEntityWitchCauldron.NewItemAddedEvent) {
        val cauldron = event.cauldron
        val level = cauldron.level!!
        val input = CauldronRecipeInput(cauldron.blockState, cauldron.items)

        val recipes = level.recipeManager.getRecipesFor(WitcheryCustomRecipeTypes.cauldron, input, level)

        if (recipes.isNotEmpty()) {
            val result = recipes.firstNotNullOfOrNull {
                val result = it.value().assemble(input, level.registryAccess())

                if (result.isEmpty) {
                    null
                } else {
                    it.value() to result
                }
            }

            if (result != null) {
                val (recipe, result) = result
                val initiator = event.entity?.thrower?.let(event.entity.level()::getPlayerByUUID)

                cauldron.startRitual(RecipeCauldronRitual.Data(result, recipe.stacks), initiator)
            }
        }
    }

    @SubscribeEvent
    fun injectTemplatePoolEntries(event: ServerAboutToStartEvent) {
        val registryAccess = event.server.registryAccess()

        val templatePools = registryAccess.registryOrThrow(Registries.TEMPLATE_POOL)

        templatePools.holders().forEach(ModifiedStructureTemplatePool::modify)
    }

    @SubscribeEvent
    fun registerCommands(event: RegisterCommandsEvent) {
        event.dispatcher.register(MutablePlayerData.buildCommand(event.buildContext))
    }
}
