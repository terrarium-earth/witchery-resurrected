package net.msrandom.witchery.vampires.traits

import net.msrandom.witchery.vampires.WitcheryVampires
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.transformation.PlayerTrait

object VampiresPlayerTraits : ContentRegistrar<PlayerTrait>(PlayerTrait.REGISTRY, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val vampirism = register("vampirism", ::VampirismPlayerTrait)
}
