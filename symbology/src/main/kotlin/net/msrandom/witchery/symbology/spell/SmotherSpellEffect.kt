package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.rangeTo

class SmotherSpellEffect : SpellEffect(50) {
    override fun perform(world: Level, player: Player, level: Int) {
        for (pos in player.blockPosition().offset(-10, -10, -10)..player.blockPosition().offset(10, 10, 10)) {
            val state = world.getBlockState(pos)
            if (world.getLightEmission(pos) > 7 && world.allowedToSet(player, pos, state) && world.isBlockBreakable(player, pos, state)) {
                Block.dropResources(state, world, pos, world.getBlockEntity(pos), player, ItemStack.EMPTY)
                world.removeBlock(pos, false)
            }
        }
    }
}
