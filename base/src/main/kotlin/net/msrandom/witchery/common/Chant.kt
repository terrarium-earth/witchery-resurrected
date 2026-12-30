package net.msrandom.witchery.common

import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected

class Chant(
    val canExecute: (player: Player) -> Boolean,
    val execute: (player: Player) -> Unit,
) {
    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<Chant>(WitcheryResurrected.identifier("chant"))
    }
}
