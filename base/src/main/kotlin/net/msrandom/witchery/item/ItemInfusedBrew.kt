package net.msrandom.witchery.item

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.item.brews.ItemGlassBrew

class ItemInfusedBrew(properties: Properties, private val effect: ResourceLocation) : ItemGlassBrew(properties) {
    override fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {
        super.onDrunk(stack, world, entity)
        if (entity is Player) {
            // WitcheryDreams.extension[entity].activateInfusedEffect(effect)
        }
    }
}
