package net.msrandom.witchery.tags

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.WitcheryResurrected

object FamiliarTags {
    @JvmField
    val FAMILIAR_GRANTS_CURSE_MASTERY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("familiar_power/curse_mastery"))

    @JvmField
    val FAMILIAR_GRANTS_KETTLE_BREW_MASTERY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("familiar_power/kettle_brew_mastery"))

    @JvmField
    val FAMILIAR_GRANTS_BROOM_MASTERY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("familiar_power/broom_mastery"))

    @JvmField
    val CAN_BE_FAMILIAR: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("can_be_familiar"))
}
