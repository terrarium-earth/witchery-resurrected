package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.RangedAttribute
import net.msrandom.kotlinutils.registry.ContentRegistrar

object VampireAttributes : ContentRegistrar<Attribute>(Registries.ATTRIBUTE, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val bloodPower = register("player.blood_power") {
        RangedAttribute("attribute.name.player.blood_power", 0.0, 0.0, 100_000.0)
            .setSyncable(true)
    }
}
