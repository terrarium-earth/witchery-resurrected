package net.msrandom.witchery.brewing.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemSplashBrew

class EntityBrew : ThrowableItemProjectile {
    constructor(entityType: EntityType<EntityBrew>, world: Level) : super(entityType, world)

    constructor(world: Level, thrower: LivingEntity, brewStack: ItemStack) : super(
        BrewingEntities.brew,
        thrower,
        world
    ) {
        item = brewStack
    }

    constructor(world: Level, x: Double, y: Double, z: Double, brewStack: ItemStack) : super(
        BrewingEntities.brew,
        x,
        y,
        z,
        world
    ) {
        item = brewStack
    }

    override fun getDefaultItem(): ItemSplashBrew = BrewingItems.splashBrew

    override fun getDefaultGravity() = 0.05

    override fun onHit(hit: HitResult) {
        if (level().isClientSide) {
            return
        }

        val data = item.get(BrewingComponents.splashBrewData)

        if (data == null) {
            discard()
            return
        }

        val dispersal = data.dispersal
        val instant = data.effects.any(ItemBrewEffectInstance::isInstantenous)

        dispersal.impact(level(), hit, data, this@EntityBrew, true)

        val event = if (instant) {
            LevelEvent.PARTICLES_INSTANT_POTION_SPLASH
        } else {
            LevelEvent.PARTICLES_SPELL_POTION_SPLASH
        }

        level().levelEvent(event, blockPosition(), data.color)

        discard()
    }
}
