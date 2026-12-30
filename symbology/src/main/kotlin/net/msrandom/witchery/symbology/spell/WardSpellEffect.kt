package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.msrandom.witchery.infusions.infusion.LightInfusion
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.getBlockHitResult
import net.msrandom.witchery.util.placeShield
import net.msrandom.witchery.util.playSoundAt

class WardSpellEffect : SpellEffect() {
    override fun perform(world: Level, player: Player, level: Int) {
        val hit = player.getBlockHitResult(4.0)
        if (hit != null && hit.type == HitResult.Type.BLOCK) {
            world.placeShield(hit.blockPos, player.yRot) { LightInfusion.setBarrierBlock(world, player, it) }
        } else {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        }
    }
}
