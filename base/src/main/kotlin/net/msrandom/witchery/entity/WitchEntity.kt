package net.msrandom.witchery.entity

import net.minecraft.core.component.DataComponents
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.msrandom.witchery.WitcheryResurrected
import java.util.*

interface WitchEntity {
    var lastItem: ItemStack
    var isDrinkingPotion: Boolean
    var potionUseTimer: Int

    companion object {
        @JvmField
        val DRINKING_SPEED_PENALTY: AttributeModifier =
            AttributeModifier(WitcheryResurrected.identifier("drinking"), -0.25, AttributeModifier.Operation.ADD_VALUE)

        @JvmStatic
        fun <T> T.doWitchAttack() where T : PathfinderMob, T : WitchEntity {
            if (!level().isClientSide) {
                if (isDrinkingPotion) {
                    if (potionUseTimer-- <= 0) {
                        isDrinkingPotion = false
                        val stack = mainHandItem
                        setItemInHand(InteractionHand.MAIN_HAND, lastItem)
                        lastItem = ItemStack.EMPTY
                        if (!stack.isEmpty && stack.item === Items.POTION) {
                            val effects = stack.get(DataComponents.POTION_CONTENTS)?.allEffects ?: emptyList()

                            for (effect in effects) {
                                addEffect(MobEffectInstance(effect))
                            }
                        }
                        getAttribute(Attributes.MOVEMENT_SPEED)?.removeModifier(DRINKING_SPEED_PENALTY)
                    }
                } else {
                    val target = target
                    val type = when {
                        random.nextFloat() < 0.15f && isEyeInFluid(FluidTags.WATER) && !hasEffect(MobEffects.WATER_BREATHING) -> Potions.WATER_BREATHING
                        random.nextFloat() < 0.15f && isOnFire && !hasEffect(MobEffects.FIRE_RESISTANCE) -> Potions.FIRE_RESISTANCE
                        random.nextFloat() < 0.05f && health < maxHealth -> Potions.HEALING
                        random.nextFloat() < 0.5f && target != null && !hasEffect(MobEffects.MOVEMENT_SPEED) && distanceToSqr(target) > 121.0 -> Potions.SWIFTNESS
                        else -> null
                    }

                    if (type != null) {
                        lastItem = mainHandItem
                        setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION,type))
                        potionUseTimer = mainHandItem.getUseDuration(this)
                        isDrinkingPotion = true
                        level().playSound(null, x, y, z, SoundEvents.WITCH_DRINK, this.soundSource, 1.0f, 0.8f + random.nextFloat() * 0.4f)
                        val instance = getAttribute(Attributes.MOVEMENT_SPEED)
                        instance?.removeModifier(DRINKING_SPEED_PENALTY)
                        instance?.addTransientModifier(DRINKING_SPEED_PENALTY)
                    }
                }
                if (random.nextFloat() < 7.5E-4f) {
                    level().broadcastEntityEvent(this, EntityEvent.WITCH_HAT_MAGIC)
                }
            }
        }
    }
}
