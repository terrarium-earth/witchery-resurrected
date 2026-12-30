package net.msrandom.witchery.item

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level

class ItemWormyApple(properties: Properties) : ItemSimpleEdible(properties) {
    override fun getUseAnimation(stack: ItemStack) = UseAnim.EAT

    override fun use(world: Level, entity: LivingEntity) {
        entity.addEffect(MobEffectInstance(MobEffects.POISON, 60))
    }
}
