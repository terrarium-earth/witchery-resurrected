package net.msrandom.witchery.item

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

class ItemArtichokeGlobe(properties: Properties) : Item(properties) {
    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        if (entity is Player) {
            val foodLevel = entity.foodData.foodLevel
            super.finishUsingItem(stack, world, entity)
            entity.addEffect(MobEffectInstance(MobEffects.HUNGER, (entity.foodData.foodLevel - foodLevel) * 60, 2))
            return stack
        }
        return super.finishUsingItem(stack, world, entity)
    }
}
