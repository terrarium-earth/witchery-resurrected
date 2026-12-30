package net.msrandom.witchery.item

import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.UseOnContext

class ItemIcyNeedle(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val player = context.player ?: return super.useOn(context)

        context.itemInHand.consume(1, player)

        player.hurt(context.level.damageSources().playerAttack(player), 1.0f)
        return InteractionResult.SUCCESS
    }
}
