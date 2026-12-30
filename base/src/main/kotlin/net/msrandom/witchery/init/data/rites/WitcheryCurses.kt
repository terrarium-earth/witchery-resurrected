package net.msrandom.witchery.init.data.rites

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.curse.*

object WitcheryCurses : ContentRegistrar<Curse>(Curse.REGISTRY, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val misfortune by registering(::MisfortuneCurse)

    @JvmStatic
    val insanity by registering(::InsanityCurse)

    @JvmStatic
    val sinking by registering(::SinkingCurse)

    @JvmStatic
    val overheating by registering(::OverheatingCurse)
}
