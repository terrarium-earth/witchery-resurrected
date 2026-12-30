package net.msrandom.witchery.item

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.msrandom.witchery.config.WitcheryConfigOptions

// TODO Is this Level.ExplosionInteraction.TNT? Or should we make a new game rule & mixin into the enum?
val ITEM_EXPLOSION_INTERACTION = Level.ExplosionInteraction.TNT

class ItemCreeperHeart(properties: Properties) : ItemSimpleEdible(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.EAT

    override fun use(world: Level, entity: LivingEntity) {
        entity.addEffect(MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20))
        if (!world.isClientSide) {
            if (WitcheryConfigOptions.allowExplodingCreeperHearts) {
                world.explode(entity, entity.x, entity.y, entity.z, 3.0f, ITEM_EXPLOSION_INTERACTION)
            } else {
                world.explode(entity, entity.x, entity.y, entity.z, 1.0f, Level.ExplosionInteraction.NONE)
            }
        }
    }
}

class ItemFrozenHeart(properties: Properties) : ItemSimpleEdible(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.EAT

    override fun use(world: Level, entity: LivingEntity) {
        entity.addEffect(MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20))
        // TODO (torment)
/*        if (!world.isClientSide && entity is Player) {
            entity.playerEffects.clear()
        }*/
    }
}
