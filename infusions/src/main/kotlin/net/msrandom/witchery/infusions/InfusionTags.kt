package net.msrandom.witchery.infusions

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.dimension.DimensionType
import net.msrandom.witchery.WitcheryResurrected

object InfusionsTags {
    @JvmField
    val RUBY_SLIPPERS_DISALLOWED: TagKey<DimensionType> = TagKey.create(Registries.DIMENSION_TYPE, WitcheryInfusions.identifier("ruby_slippers_disallowed"))

    @JvmField
    val FAMILIAR_INCREASES_INFUSION_CAPACITY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryInfusions.identifier("familiar_power/increased_infusion_capacity"))
}
