package net.msrandom.witchery.item

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level

class ItemHappenstanceOil(properties: Properties) : ItemSimpleEdible(properties) {
    override fun use(world: Level, entity: LivingEntity) {
        entity.addEffect(MobEffectInstance(MobEffects.NIGHT_VISION, 1200))
    }
}
