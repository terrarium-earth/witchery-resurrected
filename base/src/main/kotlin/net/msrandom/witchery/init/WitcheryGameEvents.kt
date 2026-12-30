package net.msrandom.witchery.init

import net.minecraft.core.registries.Registries
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected

object WitcheryGameEvents : ContentRegistrar<GameEvent>(Registries.GAME_EVENT, WitcheryResurrected.MOD_ID) {
    @JvmField
    val MANDRAKE_SCREAM = register("mandrake_scream") {
        GameEvent(32)
    }
}
