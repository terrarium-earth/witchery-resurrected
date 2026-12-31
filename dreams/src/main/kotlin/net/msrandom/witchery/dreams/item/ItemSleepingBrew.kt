package net.msrandom.witchery.dreams.item

import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.world.SpiritWorldHandler
import net.msrandom.witchery.item.brews.ItemGlassBrew

class ItemSleepingBrew(properties: Properties) : ItemGlassBrew(properties) {
    override fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {
        super.onDrunk(stack, world, entity)

        val dimensionType = entity.level().dimensionType()
        if (entity !is Player || (!dimensionType.bedWorks() && !dimensionType.ultraWarm())) {
            return
        }

        if (entity.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            return
        }

        entity.setData(DreamsDataExtensions.SLEEPING_ITEM, stack.copyWithCount(1))

        world.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_BURP, entity.soundSource, 0.5f, world.random.nextFloat() * 0.1f + 0.9f)
        SpiritWorldHandler.teleportToSpiritWorld(entity)
    }
}
