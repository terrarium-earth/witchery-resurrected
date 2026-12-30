package net.msrandom.witchery.symbology.spell

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.playSoundAt

class MeliorateSpellEffect : SpellEffect(100) {
    override fun perform(world: Level, player: Player, level: Int) {
        if (world.isRaining) {
            (world as ServerLevel).resetWeatherCycle()
        } else {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        }
    }
}
