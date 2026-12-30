package net.msrandom.witchery.item.brews

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.Level

open class ItemGlassBrew(properties: Properties, vararg effects: MobEffectInstance) : ItemDrinkableBrew(properties, *effects) {
    override fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {
        super.onDrunk(stack, world, entity)

        if (stack.isEmpty) {
            entity.setItemInHand(entity.usedItemHand, ItemStack(Items.GLASS_BOTTLE))
        } else if (entity is Player) {
            val drop = ItemStack(Items.GLASS_BOTTLE)

            if (!entity.inventory.add(drop)) {
                entity.spawnAtLocation(drop)
            }
        }
    }

    override fun isFoil(stack: ItemStack) = true
}
