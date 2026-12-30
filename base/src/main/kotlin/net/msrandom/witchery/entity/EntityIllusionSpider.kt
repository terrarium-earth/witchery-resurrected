package net.msrandom.witchery.entity

import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

class EntityIllusionSpider(type: EntityType<out EntityIllusionSpider>, world: Level) : EntityIllusion(type, world, EntityType.SPIDER) {
    override val fakeLivingSound: SoundEvent
        get() = SoundEvents.SPIDER_AMBIENT
}
