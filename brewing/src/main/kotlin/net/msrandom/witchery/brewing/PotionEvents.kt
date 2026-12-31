package net.msrandom.witchery.brewing

import net.minecraft.ChatFormatting
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.Spider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.BlockPlacedEvent
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.backupInventory
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.restoreInventoryFrom
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.brewing.potion.BrewingPotions.poisonWeapons
import net.msrandom.witchery.brewing.potion.PotionIcyShell
import net.msrandom.witchery.brewing.potions.PotionResizing
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.*
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.damagesource.DamageContainer
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.event.VanillaGameEvent
import net.neoforged.neoforge.event.entity.EntityTeleportEvent
import net.neoforged.neoforge.event.entity.living.*
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent
import net.neoforged.neoforge.event.level.BlockDropsEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object PotionEvents {
    private fun handleVolatility(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val effect = entity.getEffect(BrewingPotions.volatility) ?: return

        val level = entity.level()

        if (!canExplode(event.source)) {
            return
        }

        val amplifier = effect.amplifier

        val interaction = if (WitcheryConfigOptions.allowVolatilityPotionBlockDamage && level.isBlockBreakable(entity, entity is Player, entity.blockPosition())) {
            // TODO?
            Level.ExplosionInteraction.TNT
        } else {
            Level.ExplosionInteraction.NONE
        }

        if (!event.source.`is`(DamageTypeTags.IS_EXPLOSION) && level.random.nextInt(5 - min(amplifier, 3)) != 0) {
            return
        }

        if (level.random.nextInt(amplifier + 3) == 0) {
            entity.removeEffect(effect.effect)
        }

        level.explode(
            if (event.source.`is`(DamageTypeTags.IS_EXPLOSION)) {
                entity
            } else {
                null
            },
            entity.x,
            entity.y,
            entity.z,
            min(2.0f + 0.5f * amplifier, 3.0f),
            interaction,
        )
    }

    private fun canExplode(source: DamageSource): Boolean {
        // TODO Tag
        return !source.`is`(DamageTypeTags.IS_DROWNING) &&
            !source.`is`(DamageTypes.FREEZE) &&
            !source.`is`(DamageTypes.IN_WALL) &&
            !source.`is`(DamageTypeTags.IS_FALL) &&
            !source.`is`(DamageTypes.STARVE) &&
            !source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)
    }

    private fun handleMoonshine(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val moonshine = entity.getEffect(BrewingPotions.moonshine)
        val source = event.source

        if (
            moonshine != null &&
            entity is Player &&
            (source.`is`(DamageTypes.MOB_ATTACK) || source.typeHolder()
                .`is`(DamageTypes.PLAYER_ATTACK) || (event.source.entity != null && event.source.entity is LivingEntity))
        ) {
            val damage = event.newDamage

            val food = entity.foodData.foodLevel

            if (food > 0) {
                val amplifier = moonshine.amplifier.toFloat().coerceAtLeast(0.5f)

                val minimum = when (moonshine.amplifier) {
                    0 -> 3f
                    1 -> 2f
                    else -> 1f
                }

                val modifiedDamage = ceil(max(damage / amplifier, minimum)).toInt()
                val foodPenalty = min(modifiedDamage, food)

                entity.foodData.eat(-foodPenalty, 2.0f)
                event.newDamage = 0f
            }
        }
    }

    private fun handleResizing(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val effectDefender: MobEffectInstance? = entity.getEffect(BrewingPotions.resizing)
        val source = event.source

        // TODO Use a tag
        if (source.`is`(DamageTypes.MOB_ATTACK) || source.`is`(DamageTypes.PLAYER_ATTACK)) {
            val attacker = source.entity
            if (attacker is LivingEntity) {
                val effectAttacker = attacker.getEffect(BrewingPotions.resizing)
                if (effectDefender != null || effectAttacker != null) {
                    val scale = PotionResizing.getDamageMultiplier(effectAttacker, effectDefender)
                    event.newDamage *= scale.coerceIn(0.5f, 3f)
                }
            }
        } else if (
            source === entity.damageSources().fall() &&
            effectDefender != null &&
            PotionResizing.getScaleFactor(effectDefender.amplifier) > event.newDamage
        ) {
            event.newDamage = 0f
        }
    }

    private fun handleReflectDamage(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val effect = entity.getEffect(BrewingPotions.reflectDamage) ?: return
        val amplifier = effect.amplifier

        val attacker = event.source.entity as? LivingEntity
        if (attacker != null && attacker != entity && (!event.source.`is`(DamageTypeTags.IS_PROJECTILE) || amplifier >= 2)) {
            val extraStrength = if (event.source.`is`(DamageTypeTags.IS_PROJECTILE)) {
                0
            } else {
                1
            }

            val amount = ceil(event.newDamage * (amplifier + extraStrength) * 0.1f)
            attacker.hurt(event.source, amount)
            event.newDamage -= amount
        }
    }

    private fun handleReflectAttackers(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val effect = entity.getEffect(BrewingPotions.repell) ?: return
        val amplifier = effect.amplifier
        val attacker = event.source.entity as? LivingEntity

        val range = 3.0
        if (attacker != null && attacker !== entity && !event.source.`is`(DamageTypeTags.IS_PROJECTILE) && attacker.distanceToSqr(entity) < range * range) {
            attacker.knockback(entity.position(), 1.0 + amplifier * 0.75, 0.5 + amplifier * 0.2)
        }
    }

    private fun handlePoisonWeapons(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        val attacker = event.source.entity as? LivingEntity ?: return
        val poisonedAttack = attacker.getEffect(poisonWeapons) ?: return

        val damageType = event.source.typeHolder()

        if (!damageType.`is`(DamageTypes.PLAYER_ATTACK) && !damageType.`is`(DamageTypes.MOB_ATTACK)) {
            return
        }

        when (poisonedAttack.amplifier) {
            0 -> entity.addEffect(MobEffectInstance(MobEffects.POISON, 100, 0))
            1 -> entity.addEffect(MobEffectInstance(MobEffects.POISON, 100, 1))
            2 -> entity.addEffect(MobEffectInstance(MobEffects.POISON, 300, 1))
            else -> entity.addEffect(MobEffectInstance(MobEffects.WITHER, 400, 0))
        }
    }

    fun handleAbsorbMagic(entity: LivingEntity, event: LivingDamageEvent.Pre) {
        if (!event.source.`is`(Tags.DamageTypes.IS_MAGIC)) {
            return
        }

        val effect = entity.getEffect(BrewingPotions.absorbMagic) ?: return

        val absorb = event.newDamage * 0.2f * (effect.amplifier + 1)

        event.container.addModifier(DamageContainer.Reduction.MOB_EFFECTS) { _, reduction ->
            reduction + absorb
        }

        if (entity is Player && absorb > 1) {
            val currentCharges = InfusionsDataExtensions.INFUSION_CHARGES[entity]

            val max = Infusion.MAX_CHARGES

            if (currentCharges >= max) {
                return
            }

            InfusionsDataExtensions.INFUSION_CHARGES[entity] = (currentCharges + Infusion.calculateIncrease(absorb.toInt())).coerceAtMost(max)
        }
    }

    @SubscribeEvent
    fun onLivingHurt(event: LivingDamageEvent.Pre) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            return
        }

        if (event.source.`is`(DamageTypeTags.IS_FIRE)) {
            entity.getEffect(BrewingPotions.vines)?.let {
                event.newDamage = event.newDamage * it.amplifier + 1
            }

            entity.getEffect(BrewingPotions.cold)?.let {
                val limit = if (it.amplifier >= 2) {
                    0.0f
                } else {
                    1.0f
                }

                val minimumDamage = event.newDamage.coerceAtMost(limit)
                event.newDamage = (event.newDamage - (it.amplifier + 1)).coerceAtLeast(minimumDamage)
            }
        }

        handleResizing(entity, event)
        handleVolatility(entity, event)
        handleMoonshine(entity, event)
        handleReflectDamage(entity, event)
        handleReflectAttackers(entity, event)
        handlePoisonWeapons(entity, event)
        handleAbsorbMagic(entity, event)
    }

    @SubscribeEvent
    fun onPlayerTick(event: PlayerTickEvent.Pre) {
        DoubleJumpHandler.handle(event.entity)
    }

    @SubscribeEvent
    fun onPlayerDrops(event: LivingDropsEvent) {
        val entity = event.entity

        if (entity !is Player || !(!entity.level().isClientSide && entity.hasEffect(BrewingPotions.stickyItems))) {
            return
        }

        event.isCanceled = true
    }

    @SubscribeEvent
    fun onPlayerSleepInBed(event: CanPlayerSleepEvent) {
        val world = event.entity.level()
        val player = event.entity
        if (!world.isClientSide && event.problem != null) {
            if (event.entity.hasEffect(BrewingPotions.resizing)) {
                player.displayClientMessage(
                    "${WitcheryBrewing.MOD_ID}.nosleep.resized".asTranslated.withStyle(
                        ChatFormatting.RED
                    ), true
                )
                event.problem = Player.BedSleepingProblem.OTHER_PROBLEM
            }
        }
    }

    @SubscribeEvent
    fun onLivingDeath(event: LivingDeathEvent) {
        val entity = event.entity

        if (entity.level().isClientSide) {
            return
        }

        val reincarnate = entity.getEffect(BrewingPotions.reincarnate)

        if (reincarnate != null) {
            val amplifier = reincarnate.amplifier

            val creatureToSpawn: EntityType<out Monster>
            if (entity is Animal || entity is Spider) {
                if (amplifier > 2) {
                    creatureToSpawn = EntityType.CREEPER
                } else if (amplifier > 1) {
                    creatureToSpawn = EntityType.CAVE_SPIDER
                } else {
                    creatureToSpawn = EntityType.SPIDER
                }
            } else if (amplifier > 2) {
                creatureToSpawn = EntityType.BLAZE
            } else if (amplifier > 1) {
                creatureToSpawn = EntityType.SKELETON // TODO Use skeleton variants based on biome
            } else {
                creatureToSpawn = EntityType.ZOMBIE // TODO Use zombie variants based on biome
            }

            val attacker = event.source.entity

            entity.level().summonEntity(type = creatureToSpawn, MobSpawnType.CONVERSION, entity.blockPosition(), 0, 0, {
                level().addNewParticles(
                    ParticleTypes.INSTANT_EFFECT,
                    x,
                    y,
                    z,
                    xOffset = 1.0,
                    yOffset = bbHeight.toDouble()
                )
                level().playSound(
                    null,
                    x,
                    y,
                    z,
                    SoundEvents.ZOMBIE_AMBIENT,
                    soundSource,
                    0.5f,
                    randomPitch
                )

                if (attacker is LivingEntity) {
                    setTarget(attacker)
                }
            })
        }

        if (entity !is Player) {
            return
        }

        if (entity.hasEffect(BrewingPotions.stickyItems)) {
            if (!entity.level().gameRules.getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                entity.backupInventory()
            }
        }

        val activeEffects = entity.activeEffects
        if (activeEffects.isEmpty()) {
            return
        }

        val permanentEffectList = mutableListOf<MobEffectInstance>()
        val amplifier = entity.getEffect(BrewingPotions.stickyPotionEffects)?.amplifier ?: -1

        for (effect in activeEffects) {
            val potion = effect.effect
            if (potion is WitcheryPotion) {
                if (potion.isPermanent(effect.amplifier)) {
                    permanentEffectList.add(effect)
                    continue
                }
            }
            if (WitcheryPotion.isBad(potion.value()) || amplifier < effect.amplifier) {
                continue
            }
            permanentEffectList.add(effect)
        }

        if (permanentEffectList.isNotEmpty()) {
            WitcheryBrewing.PERMANENT_EFFECTS[entity] = permanentEffectList
        }
    }

    // TODO (release) Do not apply to our own `EntityTeleportEvent`s
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun onEnderTeleport(event: EntityTeleportEvent) {
        val entity = event.entity

        if (entity is LivingEntity && entity.hasEffect(BrewingPotions.enderInhibition)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onHarvestDrops(event: BlockDropsEvent) {
        val fortuneEffect = (event.breaker as? LivingEntity)?.getEffect(BrewingPotions.fortune) ?: return

        val level = event.level

        // TODO Can we do this by changing the loot context inputs before the loot table is ran to avoid having to run every loot table twice?
        //  And also to avoid having to check game rules among other things
        if (level.isClientSide || !level.gameRules.getBoolean(GameRules.RULE_DOBLOCKDROPS) || level.restoringBlockSnapshots) {
            return
        }

        val tool = event.tool.copy()

        val increase = fortuneEffect.amplifier.coerceIn(1, 2)

        // TODO (fortune)
        level.registryAccess()
            .registryOrThrow(Registries.ENCHANTMENT)
            .getHolder(Enchantments.FORTUNE)
            .ifPresent {
                tool.enchant(it, tool.getEnchantmentLevel(it) + increase)
            }

        val pos = event.pos
        val newDrops = Block.getDrops(event.state, event.level, pos, event.blockEntity, event.breaker, tool)
        val yOffset = EntityType.ITEM.height / 2.0

        event.drops.clear()

        event.drops.addAll(newDrops.mapNotNull {
            if (it.isEmpty) {
                null
            } else {
                val x = pos.x + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5
                val y = pos.y + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5 - yOffset
                val z = pos.z + Mth.nextDouble(level.random, -0.25, 0.25) + 0.5

                ItemEntity(level, x, y, z, it)
            }
        })
    }

    @SubscribeEvent
    fun onLivingJump(event: LivingEvent.LivingJumpEvent) {
        val resizingEffect = event.entity.getEffect(BrewingPotions.resizing) ?: return

        val scale = PotionResizing.getScaleFactor(resizingEffect.amplifier)
        val entity = event.entity

        // 2.0
        if (scale > 1.0f) {
            entity.deltaMovement *= Vec3(1.0, scale * 0.5 + 0.5, 1.0)
        } else {
            entity.deltaMovement *= Vec3(1.0, scale.toDouble().coerceAtLeast(0.5) * 1.5, 1.0)
        }
    }

    @SubscribeEvent
    fun onLivingSetAttackTarget(event: LivingChangeTargetEvent) {
        val entity = event.entity
        if (entity is Mob && entity.hasEffect(WitcheryMobEffects.ENSLAVED)) {
            if (event.newAboutToBeSetTarget != null && event.newAboutToBeSetTarget is Player) {
                val enslaver = PotionEnslaved.getMobEnslaverId(entity)

                if (event.newAboutToBeSetTarget?.uuid == enslaver) {
                    event.isCanceled = true
                }
            }
        }
    }

    @SubscribeEvent
    fun onPlayerCloneEvent(event: PlayerEvent.Clone) {
        event.entity.restoreInventoryFrom(event.original)
    }

    @SubscribeEvent
    fun onPlayerRespawn(event: PlayerEvent.PlayerRespawnEvent) {
        if (!event.entity.level().isClientSide) {
            val player = event.entity

            for (permanentEffect in WitcheryBrewing.PERMANENT_EFFECTS[player]) {
                if (!player.hasEffect(permanentEffect.effect)) {
                    player.addEffect(permanentEffect)
                }
            }

            WitcheryBrewing.PERMANENT_EFFECTS[player] = emptyList()
        }
    }

    @SubscribeEvent
    fun interactBlock(event: PlayerInteractEvent.RightClickBlock) {
        if (!event.itemStack.`is`(Items.GLASS_BOTTLE)) {
            return
        }

        val cauldron = WitcheryTileEntities.fluidCauldron.getBlockEntity(event.level, event.pos) ?: return

        if (!event.level.isClientSide && cauldron.isEmpty) {
            return
        }

        event.useItem = TriState.FALSE
        event.useBlock = TriState.FALSE
        event.isCanceled = true

        val data = cauldron.getData(BrewingCauldronData.ATTACHMENT_TYPE)
        val bottled = data.tryBottle(event.entity)

        if (bottled.isEmpty) {
            event.cancellationResult = InteractionResult.FAIL

            return
        }

        event.cancellationResult = InteractionResult.sidedSuccess(event.level.isClientSide)

        event.entity.setItemInHand(event.hand, ItemUtils.createFilledResult(event.itemStack, event.entity, bottled))
    }

    @SubscribeEvent
    fun isEffectApplicable(event: MobEffectEvent.Applicable) {
        val effect = event.effectInstance ?: return

        if (!effect.`is`(BrewingPotions.icyShell)) {
            return
        }

        val livingEntity = event.entity

        val resistant = PotionIcyShell.isEntityResistant(livingEntity)
        if (resistant || livingEntity.level().dimensionType().ultraWarm()) {
            event.result = MobEffectEvent.Applicable.Result.DO_NOT_APPLY
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun levelTick(event: LevelTickEvent.Pre) {
        if (!event.level.isClientSide) {
            event.level.getData(WitcheryBrewing.CURRENT_TICK_INTERACTIONS).clear()
        }
    }

    @SubscribeEvent
    fun onUseItem(event: UseItemOnBlockEvent) {
        if (event.usePhase != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK || event.level.isClientSide) {
            return
        }

        val item = event.itemStack.item
        if (item is ArmorItem && item.equipmentSlot.type == EquipmentSlot.Type.HUMANOID_ARMOR) {
            return
        }

        event.player?.let {
            CurseMap.handleItemCurses(event.level, event.itemStack, it)
        }
    }

    @SubscribeEvent
    fun interact(event: PlayerInteractEvent.RightClickEmpty) {
        if (event.level.isClientSide) {
            return
        }

        val item = event.itemStack.item
        if (item is ArmorItem && item.equipmentSlot.type == EquipmentSlot.Type.HUMANOID_ARMOR) {
            return
        }

        CurseMap.handleItemCurses(event.level, event.itemStack, event.entity)
    }

    @SubscribeEvent
    fun gameEvent(event: VanillaGameEvent) {
        if (event.vanillaEvent.`is`(GameEvent.EQUIP)) {
            event.context
        }
    }

    @SubscribeEvent
    fun blockPlaced(event: BlockPlacedEvent) {
        if (event.state.`is`(event.oldState.block)) {
            CurseMap.checkBlockChange(event.level, event.pos)
        } else {
            CurseMap.remove(event.level, event.pos)
        }
    }

    fun Entity.knockback(from: Vec3, horizontalSpeed: Double, verticalSpeed: Double) {
        val direction = -(from - position()).normalize()
        deltaMovement = Vec3(direction.x() * horizontalSpeed, max(direction.y(), verticalSpeed), direction.z() * horizontalSpeed)
        hurtMarked = true
    }
}
