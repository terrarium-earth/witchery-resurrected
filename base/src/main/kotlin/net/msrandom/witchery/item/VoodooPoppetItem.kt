package net.msrandom.witchery.item

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.FluidTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.events.EventArgs
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.WitcheryResurrected.Companion.isProtectedFromMagic
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.init.items.WitcheryPoppetItems.voodooProtectionActivated
import net.msrandom.witchery.util.addParticle
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.times

class VoodooPoppetItem(properties: Properties) : ItemPoppet(properties) {
    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slot: Int, selected: Boolean) {
        if (!level.isClientSide && entity.isEyeInFluid(FluidTags.WATER) && entity.airSupply <= 0) {
            val boundEntity = ItemTaglockKit.getBoundEntity(level, stack)
            if (boundEntity != null && boundEntity.isAlive && !WitcheryPoppetItems.voodooProtectionActivated(
                    entity as? Player,
                    stack,
                    boundEntity,
                    misfortune = true,
                    onlyDirect = false
                )
            ) {
                if (entity is Player) {
                    WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(entity, EventArgs.EMPTY)
                }
                val damageDisabled = boundEntity is Player && boundEntity.abilities.invulnerable
                if ((boundEntity !is Player || !boundEntity.isProtectedFromMagic) && !boundEntity.canBreatheUnderwater() && !boundEntity.hasEffect(MobEffects.WATER_BREATHING) && !damageDisabled) {
                    repeat(8) {
                        val x = level.random.nextDouble() - level.random.nextDouble()
                        val y = level.random.nextDouble() - level.random.nextDouble()
                        val z = level.random.nextDouble() - level.random.nextDouble()
                        level.addParticle(ParticleTypes.BUBBLE, boundEntity.position() + Vec3(x, y, z), boundEntity.deltaMovement)
                    }
                    boundEntity.hurt(level.damageSources().drown(), 1.0f)
                }
                boundEntity.clearFire()
            }
        }
        super.inventoryTick(stack, level, entity, slot, selected)
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide)
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
        return 80
    }

    override fun getUseAnimation(stack: ItemStack): UseAnim {
        return UseAnim.BOW
    }

    override fun releaseUsing(stack: ItemStack, world: Level, livingBase: LivingEntity, ticks: Int) {
        if (world.isClientSide || livingBase !is Player) return

        val entity = ItemTaglockKit.getBoundEntity(world, stack)

        if (entity == null) {
            super.releaseUsing(stack, world, livingBase, ticks)
            return
        }

        WitcheryResurrected.BLACK_MAGIC_PERFORMED_EVENT.accept(livingBase, EventArgs.EMPTY)
        val hitObject = getPlayerPOVHitResult(world, livingBase, ClipContext.Fluid.ANY)

        if (hitObject != null) {
            val hitFluid = world.getFluidState(hitObject.blockPos)
            if (hitFluid.`is`(FluidTags.LAVA)) {
                if (!voodooProtectionActivated(livingBase, stack, entity, misfortune = true, onlyDirect = false) && !livingBase.isProtectedFromMagic) {
                    entity.igniteForSeconds(10f)
                }

                if (stack == livingBase.offhandItem) {
                    livingBase.onEquippedItemBroken(stack.item, EquipmentSlot.OFFHAND)
                } else {
                    livingBase.onEquippedItemBroken(stack.item,EquipmentSlot.MAINHAND)
                }

                stack.shrink(1)
                world.playSound(null, livingBase.blockPosition(), SoundEvents.FIRE_EXTINGUISH, livingBase.soundSource, 0.4f, 2.0f + world.random.nextFloat() * 0.4f)
                return
            }
        }

        val equipmentSlot = EquipmentSlot.values().firstOrNull { livingBase.getItemBySlot(it) == stack }

        if (livingBase.isShiftKeyDown()) {
            var index = -1
            var found = livingBase.abilities.instabuild

            if (!found) {
                for (i in 0 until livingBase.inventory.containerSize) {
                    if (livingBase.inventory.getItem(i).item == WitcheryIngredientItems.BONE_NEEDLE) {
                        index = i
                        found = true
                        break
                    }
                }
            }

            if (found) {
                val damageSource = world.damageSources().source(DamageTypes.MAGIC, livingBase)
                if (!voodooProtectionActivated(livingBase, stack, entity, misfortune = true, onlyDirect = false)) {
                    entity.hurt(damageSource, 0.5f);
                    if (!livingBase.abilities.instabuild) {
                        if (index != -1) livingBase.inventory.getItem(index).shrink(1);

                        val level = livingBase.level()
                        if (level is ServerLevel) {
                            stack.hurtAndBreak(10, level, livingBase) { item ->
                                equipmentSlot?.let { slot ->
                                    livingBase.onEquippedItemBroken(item, slot)
                                }
                            }
                        }
                    }
                }
            }

            return
        }

        if (!voodooProtectionActivated(livingBase, stack, entity, misfortune = true, onlyDirect = false) && !livingBase.isProtectedFromMagic) {
            val look = livingBase.lookAngle
            val scaling = (getUseDuration(stack, livingBase) - ticks) / 20.0

            val deltaMovement = look * Vec3(0.9, 0.3, 0.9) * scaling

            entity.deltaMovement = deltaMovement
            entity.hurtMarked = true

            val level = livingBase.level()
            if (level is ServerLevel) {
                stack.hurtAndBreak(10, level, livingBase) { item ->
                    equipmentSlot?.let { slot ->
                        livingBase.onEquippedItemBroken(item, slot)
                    }
                }
            }
        }
    }
}
