package net.msrandom.witchery.item.brews

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions

class ItemDepthsBrew(properties: Properties) : ItemGlassBrew(properties) {
    override fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {
        super.onDrunk(stack, world, entity)
        WitcheryDataExtensions.depthsTicks[entity] = 300
    }
}
