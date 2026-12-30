package net.msrandom.witchery.init

import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.RangedAttribute
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.common.PercentageAttribute

object WitcheryEntityAttributes : ContentRegistrar<Attribute>(Registries.ATTRIBUTE, WitcheryResurrected.MOD_ID) {
    // Note: this is different from Attributes.JUMP_STRENGTH as it ignores the block jump factor
    @JvmField
    val extraJumpVelocity = register("extra_jump_velocity", 0.0, minimum = 0.0, sync = true)

    @JvmField
    val leapVelocity = register("leap_velocity", 0.0, minimum = 0.0, sync = true)

    @JvmField
    val hurtDamageReduction = register("hurt_damage_reduction", 0.0, minimum = 0.0)

    @JvmField
    val touchOfDeathDamageCap = register("mob_touch_of_death_damage_cap", 10000.0, minimum = 0.0, maximum = Double.MAX_VALUE)

    @JvmField
    val playerTouchOfDeathDamageCap = register("player_touch_of_death_damage_cap", 10000.0, minimum = 0.0, maximum = Double.MAX_VALUE)

    @JvmField
    val damageCap = register("generic.damage_cap") {
        PercentageAttribute("attribute.name.generic.${WitcheryResurrected.MOD_ID}.damage_cap", 0.0, 0.0, Double.MAX_VALUE)
    }

    private fun register(name: String, defaultValue: Double, minimum: Double = Double.NEGATIVE_INFINITY, maximum: Double = Double.POSITIVE_INFINITY, sync: Boolean = false) = register("player.$name") {
        RangedAttribute("attribute.name.player.${WitcheryResurrected.MOD_ID}.$name", defaultValue, minimum, maximum).setSyncable(sync)
    }
}
