package net.msrandom.witchery.entity

import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.init.items.WitcheryGeneralItems

interface ColoredSpiritEntity : ItemSupplier {
    val color: Int
        get() = 0xFFCC00

    override fun getItem() = ItemStack(WitcheryGeneralItems.subduedSpirit)
}
