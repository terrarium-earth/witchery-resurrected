package net.msrandom.witchery.mutations

import net.minecraft.resources.ResourceKey
import net.msrandom.witchery.transformation.PlayerForm

object WitcheryPlayerForms {
    @JvmField
    val NEWT: ResourceKey<PlayerForm> = ResourceKey.create(PlayerForm.REGISTRY, WitcheryMutations.identifier("newt"))
}
