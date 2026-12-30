package net.msrandom.witchery.covens.items

import net.minecraft.ChatFormatting
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.covens.entity.EntityCovenWitch.Companion.summonCoven
import net.msrandom.witchery.util.getEntityHitResult
import net.msrandom.witchery.util.sendChatMessage

class ItemSeerStone(properties: Properties) : Item(properties) {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        if (player.isShiftKeyDown) {
            if (!world.isClientSide) {
                val hit = player.getEntityHitResult(1.0)
                if (hit is EntityHitResult) {
                    val entity = hit.entity
                    if (entity is Player) {
                        readPlayer(player, entity)
                        player.cooldowns.addCooldown(this, 10)
                    }
                } else {
                    readPlayer(player, player)
                    player.cooldowns.addCooldown(this, 10)
                }
            }
        } else {
            player.startUsingItem(hand)
        }
        return InteractionResultHolder.success(stack)
    }

    override fun onUseTick(level: Level, entity: LivingEntity, stack: ItemStack, remainingUseDuration: Int) {
        if (level.isClientSide || entity !is Player) {
            return
        }

        summonCoven(
            level,
            entity,
            entity.blockPosition(),
            stack.getUseDuration(entity) - remainingUseDuration,
        )
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 1200
    override fun getUseAnimation(stack: ItemStack) = UseAnim.BOW
    override fun isFoil(stack: ItemStack) = true

    private fun readPlayer(player: Player, targetPlayer: Player) {
        player.sendChatMessage(MutablePlayerData.seerStoneDescribe(targetPlayer).withStyle(ChatFormatting.BLUE))
    }
}
