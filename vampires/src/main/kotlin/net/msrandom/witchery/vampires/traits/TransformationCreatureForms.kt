package net.msrandom.witchery.vampires.traits

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.resources.ResourceKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.transformation.PlayerForm

object TransformationCreatureForms {
    @JvmField
    val BAT: ResourceKey<PlayerForm> = ResourceKey.create(PlayerForm.REGISTRY, WitcheryVampires.identifier("bat"))
}
