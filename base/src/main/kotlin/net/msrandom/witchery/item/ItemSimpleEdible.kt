package net.msrandom.witchery.item

import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level

abstract class ItemSimpleEdible(properties: Properties) : Item(properties) {
    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder(InteractionResult.SUCCESS, player.getItemInHand(hand))
    }

    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        use(world, entity)

        if (entity is Player) {
            if (entity is ServerPlayer) {
                CriteriaTriggers.CONSUME_ITEM.trigger(entity, stack)
                entity.awardStat(Stats.ITEM_USED.get(this))
            }
            if (!entity.abilities.instabuild) {
                stack.shrink(1)
            }
        }

        world.playSound(
            null,
            entity.blockPosition(),
            SoundEvents.PLAYER_BURP,
            entity.soundSource,
            0.5f,
            world.random.nextFloat() * 0.1f + 0.9f
        )

        return super.finishUsingItem(stack, world, entity)
    }

    protected abstract fun use(world: Level, entity: LivingEntity)

    override fun getUseAnimation(stack: ItemStack) = UseAnim.DRINK
    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32
}
