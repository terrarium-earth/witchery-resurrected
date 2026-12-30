package net.msrandom.witchery.item

import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected

open class WitcheryItemBook(properties: Properties) : Item(properties) {
    override fun use(world: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)

        if (world.isClientSide) {
            WitcheryResurrected.openBookScreen(stack, hand)
        }

        return InteractionResultHolder(InteractionResult.SUCCESS, stack)
    }
}
