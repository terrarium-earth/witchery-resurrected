package net.msrandom.witchery.infusions.entity

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryEntities

object InfusionEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryInfusions.MOD_ID) {
    @JvmStatic
    val thrownEarth by create<EntityThrownEarth>(
        "thrown_earth",
        EntityType.Builder.of(::EntityThrownEarth, MobCategory.MISC).sized(1f, 1f),
    )

    @JvmStatic
    val shotSpiderWeb by create<ShotSpiderWeb>(
        "shot_spider_web",
        EntityType.Builder.of(::ShotSpiderWeb, MobCategory.MISC).sized(0.25f, 0.25f).updateInterval(3)
            .setTrackingRange(64)
    )

    private inline fun <reified T : Entity> create(
        name: String,
        builder: EntityType.Builder<T>,
    ) = WitcheryEntities.create(this, name, builder)
}
