package net.msrandom.witchery.item

import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.potion.WitcheryPotion

class ItemPurifiedMilk(properties: Properties) : Item(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.DRINK

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        player.startUsingItem(hand)
        return InteractionResultHolder.success(player.getItemInHand(hand))
    }

    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        val player = entity as? Player

        stack.consume(1, player)

        if (player is ServerPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack)
            player.awardStat(Stats.ITEM_USED.get(this))
            if (world.random.nextBoolean()) {
                val effects = player.activeEffects
                if (effects.isNotEmpty()) {
                    val effect = effects.elementAt(world.random.nextInt(effects.size))

                    if (!WitcheryPotion.isCurable(effect)) {
                        player.removeEffect(effect.effect)
                    }
                }
            }
        }

        if (player == null || !player.abilities.instabuild) {
            // TODO Should this use craftRemainder?
            if (stack.isEmpty) {
                return ItemStack(WitcheryGeneralItems.CLAY_JAR)
            }

            player?.inventory?.add(ItemStack(WitcheryGeneralItems.CLAY_JAR))
        }

        return stack
    }
}
