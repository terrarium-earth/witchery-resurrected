package net.msrandom.witchery.infusions

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.creature.*
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers.submergedMining
import net.msrandom.witchery.infusions.creature.ability.AttributeModifierCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.FlyCreatureAbility
import net.msrandom.witchery.infusions.creature.ability.JumpCreatureAbility
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.infusions.infusion.Infusion.Companion.calculateIncrease
import net.msrandom.witchery.infusions.infusion.Infusion.Companion.consumeCharges
import net.msrandom.witchery.infusions.infusion.OverworldInfusion
import net.msrandom.witchery.infusions.infusion.OverworldInfusion.Companion.handleFall
import net.msrandom.witchery.infusions.infusion.OverworldInfusion.Shockwave
import net.msrandom.witchery.infusions.item.InfusionItems.seepingShoes
import net.msrandom.witchery.infusions.rite.RiteEffectInfusePlayers
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.event.entity.living.LivingFallEvent
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.tick.EntityTickEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.min

object CommonEvents {
    @SubscribeEvent
    fun tickEntity(event: EntityTickEvent.Pre) {
        val player = event.entity
        val counter = player.level().gameTime

        if (player !is Player) {
            return
        }

        val creaturePowerData = InfusionsDataExtensions.CREATURE_POWER[player].getOrNull()

        if (creaturePowerData != null) {
            val power = creaturePowerData.power

            if (power != null) {
                for (ability in power.abilities) {
                    ability.tick(player)
                }
            } else if (counter % 20L == 0L) {
                for (instance in player.attributes.attributes.values) {
                    instance.removeModifier(AttributeModifierCreatureAbility.MODIFIER_ID)
                }
            }
        } else if (counter % 20L == 0L) {
            for (instance in player.attributes.attributes.values) {
                instance.removeModifier(AttributeModifierCreatureAbility.MODIFIER_ID)
            }
        }

        if (player.level().isClientSide) {
            return
        }

        if (counter % 20L != 0L) {
            return
        }

        if (!player.onGround()) {
            return
        }

        if (!player.hasEffect(MobEffects.POISON) && !player.hasEffect(MobEffects.WITHER)) {
            return
        }

        val shoes: ItemStack = player.getItemBySlot(EquipmentSlot.FEET)
        if (shoes.item !== seepingShoes) {
            return
        }

        var poisonRemoved = false

        if (player.hasEffect(MobEffects.POISON)) {
            player.removeEffect(MobEffects.POISON)
            poisonRemoved = true
        }

        if (player.hasEffect(MobEffects.WITHER)) {
            player.removeEffect(MobEffects.WITHER)
            poisonRemoved = true
        }

        if (poisonRemoved) {
            val p: BlockPos = player.blockPosition()
            for (pos in BlockPos.betweenClosed(p.offset(-3, -1, -3), p.offset(3, 1, 3))) {
                if (pos.distSqr(p) <= 9 && player.level().isAir(pos.above()) && !player.level().isAir(pos)) {
                    BoneMealItem.applyBonemeal(ItemStack(Items.BONE_MEAL), player.level(), pos, player)
                }
            }
        }
    }

    @SubscribeEvent
    fun onLivingFall(event: LivingFallEvent) {
        val player = event.entity

        if (player !is Player) {
            return
        }

        val infusionType = InfusionsDataExtensions.INFUSION_TYPE[player].orElse(null)
        if (infusionType is OverworldInfusion) {
            handleFall(player, player.level(), event)
        }

        val powerData = InfusionsDataExtensions.CREATURE_POWER[player].orElse(null) ?: return

        if (powerData.hasAbility(FlyCreatureAbility.type)) {
            if (event.distance > 5.0f) {
                event.distance = 5f
            }
        }

        if (powerData.hasAbility(JumpCreatureAbility.type)) {
            if (!player.level().isClientSide) {
                player.level().playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.SLIME_JUMP_SMALL,
                    player.soundSource,
                    0.5f,
                    player.level().randomPitch,
                )

                event.distance = 0f
            }
        }
    }

    @SubscribeEvent
    fun onWorldTick(event: LevelTickEvent.Pre) {
        Shockwave.SHOCKWAVES.removeIf { shockwave: Shockwave? -> shockwave!!.process(event.getLevel()) }
    }

    @SubscribeEvent
    fun onLivingHurt(event: LivingIncomingDamageEvent) {
        val player = event.entity

        if (player !is Player) {
            return
        }

        val powerData = InfusionsDataExtensions.CREATURE_POWER[player].getOrNull() ?: return

        val power = powerData.entityType.builtInRegistryHolder().getData(CreaturePower.DATA_MAP) ?: return

        val level: Level = player.level()

        val abilities = power.abilities

        if (!level.isClientSide && event.source.`is`(DamageTypeTags.IS_DROWNING)) {
            val drown = abilities.asSequence().filterIsInstance<DrownPreventionCreatureAbility>().firstOrNull()

            if (drown != null && consumeCharges(level, player, drown.cost, false)) {
                level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.FIRE_EXTINGUISH,
                    player.soundSource,
                    0.5f,
                    level.randomPitch,
                )

                player.addEffect(
                    MobEffectInstance(
                        MobEffects.WATER_BREATHING,
                        drown.duration,
                        drown.amplifier,
                    )
                )

                player.airSupply = drown.air
                event.setCanceled(true)
            }
        }

        if (event.source.`is`(DamageTypes.LIGHTNING_BOLT)) {
            val lightningRecharge = abilities.asSequence().filterIsInstance<LightningRechargeCreatureAbility>().firstOrNull()

            if (lightningRecharge != null) {
                if (!event.source.`is`(DamageTypes.LIGHTNING_BOLT)) {
                    return
                }

                val charges = InfusionsDataExtensions.INFUSION_CHARGES[player]
                InfusionsDataExtensions.INFUSION_CHARGES[player] = min(charges + calculateIncrease(lightningRecharge.increase), Infusion.MAX_CHARGES)
                event.setCanceled(true)
            }
        }

        if (event.source.`is`(DamageTypeTags.IS_FIRE) && !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            val fireProtection = abilities.filterIsInstance<FireProtectionCreatureAbility>().firstOrNull()

            if (fireProtection != null && consumeCharges(level, player, fireProtection.cost, false)) {
                player.addEffect(
                    MobEffectInstance(
                        MobEffects.FIRE_RESISTANCE,
                        fireProtection.duration,
                        fireProtection.amplifier,
                    ),
                )

                level.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.FIRE_EXTINGUISH,
                    player.soundSource,
                    0.5f,
                    level.randomPitch,
                )
            }
        }
    }

    @SubscribeEvent
    fun setBreakSpeed(event: PlayerEvent.BreakSpeed) {
        val floating = event.entity.isInWater && !event.entity.onGround()
        val eyeInWater = event.entity.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value())

        if (!floating && !eyeInWater) {
            return
        }

        val creaturePowerData = InfusionsDataExtensions.CREATURE_POWER.get<Player, Optional<CreaturePowerData?>>(event.entity).orElse(null)

        if (creaturePowerData != null && creaturePowerData.hasAbility(submergedMining)) {
            var speed = event.newSpeed

            if (floating) {
                speed *= 5f
            }

            if (eyeInWater) {
                speed /= event.entity.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED).toFloat()
            }

            event.newSpeed = speed
        }
    }

    @SubscribeEvent
    fun totemActivated(event: LivingUseTotemEvent) {
        if (event.source.`is`(RiteEffectInfusePlayers.BYPASS_TOTEM_OF_UNDYING)) {
            event.setCanceled(true)
        }
    }
}
