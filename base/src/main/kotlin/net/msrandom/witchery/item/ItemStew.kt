package net.msrandom.witchery.item

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level

class ItemStew(properties: Properties) : Item(properties) {
    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        super.finishUsingItem(stack, world, entity)
        if (entity is Player && entity.abilities.instabuild) {
            return stack
        }
        return Items.BOWL.defaultInstance
    }
}
