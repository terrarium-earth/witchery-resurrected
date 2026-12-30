package net.msrandom.witchery.common

import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.FluidTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.monster.AbstractSkeleton
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.level.block.Blocks
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.WitcheryResurrected.Companion.canUseMagic
import net.msrandom.witchery.block.entity.AreaMarkerRegistry
import net.msrandom.witchery.entity.EntityEnchantedBroom
import net.msrandom.witchery.entity.ai.EnslaverHurtByTargetGoal
import net.msrandom.witchery.entity.familiar.dismiss
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.init.items.WitcheryPoppetItems.cancelDamage
import net.msrandom.witchery.init.items.WitcheryPoppetItems.checkForArmorProtection
import net.msrandom.witchery.init.items.WitcheryPoppetItems.usePoppet
import net.msrandom.witchery.init.items.WitcheryPoppetItems.voodooProtectionActivated
import net.msrandom.witchery.integration.IntegrationManager.cancelDamageCap
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.potion.PotionParalysis
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.hasCreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.boundEntity
import net.msrandom.witchery.util.capAround
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.common.Tags
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max
import kotlin.math.min

object CommonEvents {
    fun onUseItem(player: Player, hand: InteractionHand) {
        if (player.level().isClientSide) {
            return
        }

        val heldItem = player.getItemInHand(hand)
        if (heldItem.isEmpty || !heldItem.isDamageableItem) {
            return
        }

        val damageValue = heldItem.damageValue
        val maxDamage = heldItem.maxDamage
        val repairThreshold = (maxDamage * 0.9f).toInt()

        if (damageValue < repairThreshold) {
            return
        }

        if (usePoppet(WitcheryPoppetItems.TOOL_PROTECTION, player) == null) {
            return
        }

        heldItem.damageValue = 0
        player.level().playSound(
            null,
            player.blockPosition(),
            SoundEvents.EXPERIENCE_ORB_PICKUP,
            player.soundSource,
            0.5f,
            player.randomPitch,
        )
    }

    fun tick(entity: LivingEntity) {
        val counter = entity.level().gameTime
        if (entity is Player) {
            if (!entity.level().isClientSide) {
                if (entity.tickCount % 40 == 1) {
                    val holdableItems = entity.getAllowedHoldableItems().toList()
                    if (holdableItems.isNotEmpty()) {
                        for (slot in EquipmentSlot.entries) {
                            if (slot.isArmor) {
                                continue
                            }

                            val stack = entity.getItemBySlot(slot)
                            if (!stack.isEmpty && !holdableItems.contains(stack.item)) {
                                entity.spawnAtLocation(stack, 1.0f)
                                entity.setItemSlot(slot, ItemStack.EMPTY)
                            }
                        }
                    }
                }

                if (counter % 20L == 0L) {
                    handleBrewDepthsEffect(entity)
                }
            }

            handleCurseEffects(entity)
            handleIcySlippersEffect(entity)
        } else {
            handleCurseEffects(entity)
        }

        val paralysis = entity.getEffect(WitcheryMobEffects.PARALYZED)
        if (paralysis != null && PotionParalysis.canApplyToEntity(entity, paralysis.amplifier)) {
            if (!entity.level().isClientSide) {
                if (entity is Creeper) {
                    entity.swellDir = -1
                }
            }

            entity.setDeltaMovement(entity.deltaMovement.x, -0.2, entity.deltaMovement.z)
        }

        if (entity.hasEffect(WitcheryMobEffects.ENSLAVED) && !entity.level().isClientSide && entity.level().gameTime % 20L == 0L && entity is PathfinderMob) {
            if (entity.brain.memories.isNotEmpty()) {
                // Effect only works for non-brain entities
                // TODO (release?) might be good to make it do that, for things like piglins
                return
            }

            for (task in entity.targetSelector.availableGoals) {
                if (task.goal is EnslaverHurtByTargetGoal) {
                    return
                }
            }

            entity.targetSelector.addGoal(1, EnslaverHurtByTargetGoal(entity))
        }
    }

    fun onLivingFall(player: Player, distance: Float): Float {
        var newDistance = distance
        if (player.isPassenger && player.vehicle is EntityEnchantedBroom) {
            newDistance = 0f
        }
        return newDistance
    }

    fun onLivingSetAttackTarget(mob: Mob, target: Player): Boolean {
        if (target.isInvisible) {
            if (mob.level().getNearestPlayer(mob, 16.0) !== target) {
                return true
            }
        } else if (mob.hasEffect(MobEffects.BLINDNESS)) {
            return true
        } else if (mob is Creeper) {
            val stack = target.getItemBySlot(EquipmentSlot.CHEST)
            if (!stack.isEmpty && stack.item === WitcheryEquipmentItems.WITCH_ROBES) {
                return true
            }
        }

        if (mob.hasEffect(WitcheryMobEffects.ENSLAVED) && PotionEnslaved.isMobEnslavedBy(mob, target)) {
            return true
        }

        return false
    }

    private fun handleIcySlippersEffect(player: Player) {
        val shoes = player.getItemBySlot(EquipmentSlot.FEET)

        if (shoes.item != WitcheryEquipmentItems.icySlippers) {
            return
        }

        val y = player.y - 1.0
        for (z in 0..1) {
            for (x in 0..1) {
                val x = player.x + x - 0.5
                val z = player.z + z - 0.5

                val pos = BlockPos.containing(x, y, z)

                val block = player.level().getBlockState(pos)
                if (block.`is`(Blocks.WATER)) {
                    player.level().setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState())
                } else if (block.`is`(Blocks.LAVA)) {
                    player.level().setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState())

                    if (player.level().random.nextInt(10) == 0) {
                        shoes.hurtAndBreak(1, player, EquipmentSlot.FEET)
                    }
                }
            }
        }
    }

    private fun handleBrewDepthsEffect(player: Player) {
        val depthsTicks = WitcheryDataExtensions.depthsTicks[player]

        if (depthsTicks <= 0) {
            return
        }

        if (!player.hasEffect(MobEffects.WATER_BREATHING)) {
            player.addEffect(MobEffectInstance(MobEffects.WATER_BREATHING, 6000))
        }

        if (!player.isEyeInFluid(FluidTags.WATER)) {
            if (!player.hasEffect(MobEffects.WITHER)) {
                player.addEffect(MobEffectInstance(MobEffects.WITHER, 100, 1))
            }
        } else if (player.hasEffect(MobEffects.WITHER)) {
            player.removeEffect(MobEffects.WITHER)
        }


        if (depthsTicks - 1 == 0) {
            if (player.hasEffect(MobEffects.WATER_BREATHING)) {
                player.removeEffect(MobEffects.WATER_BREATHING)
            }

            if (player.hasEffect(MobEffects.POISON)) {
                player.removeEffect(MobEffects.POISON)
            }
        }
    }

    private fun handleCurseEffects(entity: LivingEntity) {
        for ((curse, level) in WitcheryDataExtensions.curses[entity]) {
            curse.value().affectEntity(level, entity)
        }
    }

    fun onArrowNock(player: Player, stack: ItemStack): InteractionResultHolder<ItemStack>? {
        val form = WitcheryDataExtensions.playerForm[player].getOrNull()

        return if (form != null) {
            InteractionResultHolder.fail(stack)
        } else {
            null
        }
    }

    private fun handleFamiliarDismissal(player: Player, target: LivingEntity): InteractionResult? {
        if (!player.isShiftKeyDown || !target.isFamiliar || target !is OwnableEntity || target.ownerUUID != player.uuid) {
            return null
        }

        if (target is TamableAnimal && !target.isInSittingPose) {
            return null
        }

        target.dismiss()
        return InteractionResult.sidedSuccess(target.level().isClientSide())
    }

    fun onEntityInteract(player: Player, target: LivingEntity, hand: InteractionHand): InteractionResult? {
        val familiarDismissalResult = handleFamiliarDismissal(player, target)

        if (familiarDismissalResult != null) {
            return familiarDismissalResult
        }

        if (target is Mob && PotionEnslaved.isMobEnslavedBy(target, player)) {
            val heldObject = player.getItemInHand(hand)
            // TODO Tag containing zombie variants, skeleton variants, and zombified piglins.
            if (!heldObject.isEmpty && (target is Zombie || target is AbstractSkeleton)) {
                if (heldObject.item is ArmorItem) {
                    val armor = heldObject.item as ArmorItem
                    if (target.getItemBySlot(armor.equipmentSlot).isEmpty) {
                        target.setItemSlot(armor.equipmentSlot, heldObject.split(1))
                        target.setPersistenceRequired()
                        return InteractionResult.sidedSuccess(player.level().isClientSide())
                    } else {
                        return InteractionResult.FAIL
                    }
                } else if (heldObject.item is SwordItem && target.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty) {
                    target.setItemSlot(EquipmentSlot.MAINHAND, heldObject.split(1))
                    target.setPersistenceRequired()
                    return InteractionResult.sidedSuccess(player.level().isClientSide())
                }
            }
        }

        return null
    }

    private fun ignoreProtection(
        form: Holder<PlayerForm>?,
        @Suppress("UNUSED_PARAMETER") source: DamageSource
    ): Boolean {
        // TODO (hunters)
        // EntityCrossbowBolt bolt = EntityCrossbowBolt.getSourceBolt(source);
        return form?.`is`(WitcheryCreatureTraits.IGNORE_MAGICAL_PROTECTION) == true /* || bolt != null && bolt.isPoweredDraining()*/
    }

    fun onDamageBlocked(player: Player, source: DamageSource, shieldingStack: ItemStack): Boolean {
        if (!shieldingStack.`is`(WitcheryGeneralItems.spearOfTheHuntsman)) {
            return false
        }

        // TODO Have a tag similarly to BYPASSES_SHIELD
        if (source.`is`(DamageTypeTags.IS_EXPLOSION)) {
            return true
        }

        if (player.random.nextDouble() >= 0.25 || source.entity == null || source.entity !is LivingEntity) {
            return false
        }

        val living = source.entity as LivingEntity

        if (living.isAlive) {
            val wolf = EntityType.WOLF.create(player.level())
            wolf!!.moveTo(player.x, player.y, player.z, player.yHeadRot, player.xRot)

            wolf.target = living
            wolf.addEffect(MobEffectInstance(MobEffects.WITHER, 12000, 1), player)
            player.level().addFreshEntity(wolf)
        }

        return false
    }

    fun onLivingHurt(player: Player, source: DamageSource, amount: Float): Float {
        var amount = amount
        val level = player.level()

        if (level.isClientSide) {
            return amount
        }

        if (
            !source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY) &&
            !source.isCreativePlayer &&
            !source.`is`(DamageTypes.IN_WALL) &&
            !source.`is`(DamageTypeTags.IS_DROWNING) &&
            !source.`is`(DamageTypeTags.IS_FALL)
        ) {
            val damageReduction = player.getAttributeValue(WitcheryEntityAttributes.hurtDamageReduction)
            val damageCap = player.getAttributeValue(WitcheryEntityAttributes.damageCap)

            if (damageReduction > 0 && !source.`is`(DamageTypeTags.IS_FIRE)) {
                amount = max(0.0, (amount - damageReduction)).toFloat()
            }

            if (damageCap > 0) {
                if (!source.`is`(Tags.DamageTypes.IS_MAGIC) && !cancelDamageCap(player, source)) {
                    // TODO The coerceAtLeast is only intended for werewolves
                    amount = amount.capAround(damageCap).coerceAtLeast(2f)
                }
            }
        }

        if (amount <= 0.0f) {
            return 0f
        }

        // EntityCrossbowBolt bolt = EntityCrossbowBolt.getSourceBolt(source);
        val ignoreProtection = ignoreProtection(WitcheryDataExtensions.playerForm[player].getOrNull(), source)

        if (source.entity == null) {
            checkForArmorProtection(player)
            return amount
        }

        if (ignoreProtection || player.hasTraitTag(WitcheryCreatureTraits.NO_VAMPIRIC_POPPET)) {
            checkForArmorProtection(player)
            return amount
        }

        val vampiricPoppetStack =
            usePoppet(WitcheryPoppetItems.VAMPIRIC, player, 66, checkTargetBinding = true, onlyDirect = false)
        if (vampiricPoppetStack == null) {
            checkForArmorProtection(player)
            return amount
        }

        WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(player, EventArgs.EMPTY)
        val targetEntity = vampiricPoppetStack.get(WitcheryComponents.targetEntityBinding)?.boundEntity(level)

        if (targetEntity == null) {
            checkForArmorProtection(player)
            return amount
        }

        if (voodooProtectionActivated(player, vampiricPoppetStack, targetEntity, misfortune = true, onlyDirect = false)) {
            checkForArmorProtection(player)
            return amount
        }

        if (!player.canUseMagic) {
            checkForArmorProtection(player)
            return amount
        }

        if (targetEntity is Player) {
            targetEntity.hurt(source, amount)
            return -1f
        } else if (targetEntity is Mob && targetEntity.isAlive) {
            targetEntity.hurt(source, min(amount.toDouble(), 15.0).toFloat())

            if (!targetEntity.isAlive) {
                vampiricPoppetStack.remove(WitcheryComponents.targetEntityBinding)
            }

            return -1f
        }

        return amount
    }

    fun onLivingDamage(entity: Player, source: DamageSource, amount: Float): Boolean {
        val level = entity.level()

        if (level.isClientSide) {
            return false
        }

        if (entity.health - amount <= 0.0 && !entity.hasCreatureTrait(WitcheryCreatureTraits.DISALLOW_POPPETS)) {
            var dead = true

            if (source.`is`(DamageTypeTags.IS_FALL) || source.`is`(DamageTypes.FALLING_BLOCK)) {
                if (cancelDamage(entity, WitcheryPoppetItems.EARTH_PROTECTION, false)) {
                    dead = false
                }
            } else if (source.`is`(DamageTypeTags.IS_FIRE) || source.`is`(DamageTypeTags.IS_EXPLOSION)) {
                if (cancelDamage(entity, WitcheryPoppetItems.FIRE_PROTECTION, true)) {
                    dead = false
                    entity.addEffect(MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0))
                }
            } else if (source.`is`(DamageTypeTags.IS_DROWNING)) {
                if (cancelDamage(entity, WitcheryPoppetItems.WATER_PROTECTION, true)) {
                    dead = false
                    entity.addEffect(MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0))
                }
            } else if (source.`is`(DamageTypes.STARVE)) {
                if (cancelDamage(entity, WitcheryPoppetItems.STARVATION_PROTECTION, true)) {
                    dead = false
                    entity.addEffect(MobEffectInstance(MobEffects.SATURATION, 60, 0))
                }
            }

            if (!dead) {
                return true
            }

            if (cancelDamage(
                    entity,
                    WitcheryPoppetItems.DEATH_PROTECTION,
                    true,
                    ignoreProtection(WitcheryDataExtensions.playerForm[entity].getOrNull(), source)
                )
            ) {
                if (entity.isOnFire || source.`is`(DamageTypeTags.IS_FIRE) || source.`is`(DamageTypeTags.IS_EXPLOSION)) {
                    entity.addEffect(MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0))
                } else if (source.`is`(DamageTypeTags.IS_DROWNING)) {
                    entity.addEffect(MobEffectInstance(MobEffects.WATER_BREATHING, 120, 0))
                } else if (source.`is`(DamageTypes.STARVE)) {
                    entity.addEffect(MobEffectInstance(MobEffects.SATURATION, 120, 0))
                }

                return true
            }
        }

        if (entity.health - amount <= 2.0f && source.`is`(DamageTypes.STARVE)) {
            if (cancelDamage(entity, WitcheryPoppetItems.STARVATION_PROTECTION, true)) {
                entity.addEffect(MobEffectInstance(MobEffects.SATURATION, 60, 0))
                return true
            }
        }

        return false
    }

    fun onLivingDeath(entity: LivingEntity, source: DamageSource) {
        val directEntity = source.directEntity

        if (!entity.level().isClientSide) {
            if (entity is Player) {
                if (directEntity is Player && directEntity !== entity) {
                    val areaProtectionEntities = AreaMarkerRegistry.getProtectionEntities(AreaMarkerRegistry.allProtectionMarkers, directEntity)

                    for (entity in areaProtectionEntities) {
                        entity.addKiller(directEntity)
                    }
                }

                WitcheryDataExtensions.depthsTicks[entity] = 0
            }
        }
    }
}
