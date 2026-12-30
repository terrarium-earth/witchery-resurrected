package net.msrandom.witchery.werewolves.traits

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.resources.ResourceKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.transformation.PlayerForm

object WerewolvesPlayerForms {
    @JvmField
    val WOLF: ResourceKey<PlayerForm> = ResourceKey.create(PlayerForm.REGISTRY, WitcheryWerewolves.identifier("wolf"))

    @JvmField
    val WOLFMAN: ResourceKey<PlayerForm> = ResourceKey.create(PlayerForm.REGISTRY, WitcheryWerewolves.identifier("wolfman"))
}
