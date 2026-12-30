package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.item.ItemChalk
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.getBlockHitResult
import net.msrandom.witchery.util.playSoundAt

class FoulSpellEffect : SpellEffect(1) {
    override fun perform(world: Level, player: Player, level: Int) {
        val hit = player.getBlockHitResult(4.0)
        if (hit != null && hit.type == HitResult.Type.BLOCK && world.checkPlayerPermissions(player, hit.blockPos)) {
            ItemChalk.drawGlyph(world, hit.blockPos, hit.direction, WitcheryBlocks.GLYPH_INFERNAL, player)
        } else {
            player.playSoundAt(WitcherySounds.GENERIC_FAILURE)
        }
    }
}
