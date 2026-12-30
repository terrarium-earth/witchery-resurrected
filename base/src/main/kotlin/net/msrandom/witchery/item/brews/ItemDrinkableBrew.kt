package net.msrandom.witchery.item.brews

import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.TrappedPlants
import java.util.UUID

// Can this be replaced with a PotionItem with the default component set?
open class ItemDrinkableBrew(properties: Properties, private vararg val effects: MobEffectInstance) : Item(properties), TrappedPlants.TrappedPlant {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder.success(player.getItemInHand(hand))
    }

    override fun getUseAnimation(stack: ItemStack) = UseAnim.DRINK

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32

    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        for (effect in effects) {
            entity.addEffect(MobEffectInstance(effect))
        }

        if (!world.isClientSide) {
            if (entity is ServerPlayer) {
                CriteriaTriggers.CONSUME_ITEM.trigger(entity, stack)
                entity.awardStat(Stats.ITEM_USED.get(this))
            }
            onDrunk(stack, world, entity)
            stack.consume(1, entity)
            return entity.getItemInHand(entity.usedItemHand)
        }

        stack.consume(1, entity)
        return super.finishUsingItem(stack, world, entity)
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        if (entity !is LivingEntity) {
            return false
        }

        for (effect in effects) {
            entity.addEffect(MobEffectInstance(effect))
        }

        if (!level.isClientSide) {
            onDrunk(stack, level, entity)
        }

        return true
    }

    protected open fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {}
}
