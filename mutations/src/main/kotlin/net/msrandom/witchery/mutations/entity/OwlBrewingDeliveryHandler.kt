package net.msrandom.witchery.mutations.entity

import net.minecraft.sounds.SoundEvents
import net.msrandom.witchery.brewing.entity.EntityBrew
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.shootOffsetFromRotation
import net.neoforged.bus.api.SubscribeEvent

object OwlBrewingDeliveryHandler {
    @SubscribeEvent
    fun handleBrewDelivery(event: Owl.DeliverItemEvent) {
        val stack = event.item
        val owl = event.owl
        val level = owl.level()

        if (stack.item != BrewingItems.splashBrew && stack.item != BrewingItems.lingeringBrew) {
            return
        }

        event.markDelivered()

        level.playSound(
            null,
            owl.blockPosition(),
            SoundEvents.ARROW_SHOOT,
            owl.soundSource,
            0.5f,
            owl.randomPitch,
        )

        val projectile = EntityBrew(level, owl, stack)
        projectile.shootOffsetFromRotation(owl, owl.xRot, owl.yRot, -20f, 0.75f, 1f, 1.5f)
        projectile.setDeltaMovement(0.0, projectile.deltaMovement.y, 0.0)
        level.addFreshEntity(projectile)
    }
}
