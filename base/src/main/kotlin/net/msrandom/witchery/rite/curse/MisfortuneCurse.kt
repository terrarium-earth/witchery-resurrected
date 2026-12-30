package net.msrandom.witchery.rite.curse

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import kotlin.math.cos
import kotlin.math.sin

class MisfortuneCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) {
        if (entity.level().isClientSide || entity.level().gameTime % 20L != 0L) {
            return
        }

        if (!entity.hasEffect(MobEffects.BLINDNESS) && !entity.hasEffect(MobEffects.WEAKNESS) && !entity.hasEffect(MobEffects.DIG_SLOWDOWN) && !entity.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !entity.hasEffect(
                MobEffects.POISON
            ) && entity.level().random.nextInt(20) == 0
        ) {
            when (entity.level().random.nextInt(level.coerceAtMost(5) + 1)) {
                0 -> entity.addEffect(MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, (level - 1).coerceAtMost(4)))
                1 -> entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, (level - 1).coerceAtMost(4)))
                2 ->
                    entity.addEffect(MobEffectInstance(MobEffects.WEAKNESS, (13 + 2 * level) * 20, (level - 2).coerceAtMost(4)))

                3 -> {
                    entity.addEffect(MobEffectInstance(MobEffects.BLINDNESS, 5 * level * 20))
                    if (level > 5) {
                        entity.addEffect(MobEffectInstance(MobEffects.NIGHT_VISION, 5 * level * 20))
                    }
                }

                5 -> {
                    if (entity is Player) {
                        val heldItemIndex = entity.inventory.selected
                        if (!entity.inventory.items[heldItemIndex].isEmpty) {
                            entity.spawnAtLocation(entity.inventory.items[heldItemIndex])
                            entity.inventory.items[heldItemIndex] = ItemStack.EMPTY
                        }
                        return
                    }

                    fun drop(stack: ItemStack) {
                        val dropped = ItemEntity(entity.level(), entity.x, entity.y - 0.3 + entity.eyeHeight, entity.z, stack)
                        val distance = entity.level().random.nextFloat() * 0.5
                        val angle = entity.level().random.nextFloat() * Math.PI * 2

                        dropped.setPickUpDelay(40)
                        dropped.setDeltaMovement(sin(angle) * -distance, 0.2, cos(angle) * distance)
                        entity.level().addFreshEntity(dropped)
                    }

                    val mainItem = entity.mainHandItem
                    val offItem = entity.mainHandItem
                    if (!mainItem.isEmpty) {
                        drop(mainItem)
                        entity.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
                    }
                    if (!offItem.isEmpty) {
                        drop(offItem)
                        entity.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY)
                    }
                }
            }
        }
    }
}
