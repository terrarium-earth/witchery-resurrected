package net.msrandom.witchery.symbology.spell

import net.minecraft.tags.BlockTags
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.findSourceOwner
import net.neoforged.neoforge.common.Tags

class DredgeSpellEffect : ProjectileSpellEffect(3) {
    init {
        color = 0x3D291C
        size = 2.5f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit.type == HitResult.Type.BLOCK) {
            applyBlockEffect(world, spell.findSourceOwner(), spell.playerCast, hit as BlockHitResult, spell.effectLevel) { pos, state ->
                // TODO Make parent tag
                if (
                    state.`is`(BlockTags.DIRT) ||
                    state.`is`(BlockTags.ICE) ||
                    state.`is`(Tags.Blocks.STONES) ||
                    state.`is`(BlockTags.SAND) ||
                    state.`is`(BlockTags.SNOW)
                ) {
                    Block.dropResources(state, world, pos, world.getBlockEntity(pos), spell.owner, ItemStack.EMPTY)
                    world.removeBlock(pos, false)
                }
            }
        }
    }
}
