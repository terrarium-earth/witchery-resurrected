package net.msrandom.witchery.werewolves

import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.RangedAttribute
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.neoforged.neoforge.common.PercentageAttribute

object WerewolvesAttributes : ContentRegistrar<Attribute>(Registries.ATTRIBUTE, WitcheryWerewolves.MOD_ID) {
    @JvmField
    val TOTAL_DAMAGE_BONUS = register("generic.total_damage_bonus") {
        RangedAttribute(
            "attribute.name.generic.${WitcheryWerewolves.MOD_ID}.total_damage_bonus",
            0.0,
            0.0,
            Double.MAX_VALUE,
        )
    }

    @JvmField
    val NO_WEAPON_DAMAGE_SPRINTING_BONUS = register("generic.no_weapon_sprinting_damage") {
        RangedAttribute(
            "attribute.name.generic.${WitcheryWerewolves.MOD_ID}.no_weapon_sprinting_damage",
            0.0,
            0.0,
            Double.MAX_VALUE
        )
    }

    @JvmField
    val SMASH_DAMAGE_PER_FALLEN_BLOCK = register("generic.smash_damage_per_fallen_block") {
        RangedAttribute(
            "attribute.name.generic.${WitcheryWerewolves.MOD_ID}.smash_damage_per_fallen_block",
            -1.0,
            -1.0,
            1024.0,
        )
    }

    @JvmField
    val ARMOR_EFFECTIVENESS_REDUCTION = register("generic.armor_effectiveness_reduction") {
        PercentageAttribute(
            "attribute.name.generic.${WitcheryWerewolves.MOD_ID}.armor_effectiveness_reduction",
            0.0,
            0.0,
            1.0,
        )
    }
}
