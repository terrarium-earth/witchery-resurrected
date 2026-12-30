package net.msrandom.witchery.werewolves.traits

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.transformation.PlayerTrait

object WerewolvesPlayerTraits : ContentRegistrar<PlayerTrait>(PlayerTrait.REGISTRY, WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val lycanthropy = register("lycanthropy", ::LycanthropyPlayerTrait)
}
