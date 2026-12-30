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

class EntityBrewSpell : ThrowableItemProjectile {
    constructor(type: EntityType<EntityBrewSpell>, world: Level) : super(type, world)

    constructor(world: Level, thrower: LivingEntity, brewStack: ItemStack) : super(BrewingEntities.brewSpell, thrower, world) {
        item = brewStack
    }

    override fun getDefaultGravity() = 0.0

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

        dispersal.impact(level(), hit, data, this@EntityBrewSpell, true)

        val event = if (instant) {
            LevelEvent.PARTICLES_INSTANT_POTION_SPLASH
        } else {
            LevelEvent.PARTICLES_SPELL_POTION_SPLASH
        }

        level().levelEvent(event, blockPosition(), data.color)

        discard()
    }

    override fun getDefaultItem() = BrewingItems.splashBrew
}
