package net.msrandom.witchery.mutations.item

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Equipable
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class WingedMonkeyFezItem(properties: Properties) : Item(properties), Equipable {
    override fun getEquipmentSlot() = EquipmentSlot.HEAD
    override fun isEnchantable(stack: ItemStack) = false
}
