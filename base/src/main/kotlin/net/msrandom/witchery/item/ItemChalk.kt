package net.msrandom.witchery.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemNameBlockItem
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.BlockCircleGlyph.Type.Companion.getForPlacement
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.canReplace

class ItemChalk(block: Block, properties: Properties) : ItemNameBlockItem(block, properties.durability(64)) {
    override fun useOn(context: UseOnContext): InteractionResult {
        if (!context.level.isClientSide) {
            val stack = context.itemInHand
            val player = context.player
            val chalkUsed = drawGlyph(context.level, context.clickedPos, context.clickedFace, block, player)
            if (chalkUsed && player != null) {
                if (!player.abilities.instabuild) {
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.hand))
                }
            } else {
                return InteractionResult.PASS
            }
        }
        return InteractionResult.SUCCESS
    }

    companion object {
        // TODO Simplify this, preferably by removing this item class entirely
        fun drawGlyph(world: Level, pos: BlockPos, side: Direction, block: Block, player: Player?): Boolean {
            var chalkUsed = false
            if (block !== WitcheryBlocks.HEART_GLYPH) {
                val overBlock = world.getBlockState(pos).block
                if (overBlock === block) {
                    world.setBlockAndUpdate(pos, overBlock.defaultBlockState().setValue(BlockCircleGlyph.GLYPH, getForPlacement(world.random)))
                    chalkUsed = true
                } else if (overBlock === WitcheryBlocks.GLYPH_RITUAL || overBlock === WitcheryBlocks.GLYPH_OTHERWHERE || overBlock === WitcheryBlocks.GLYPH_INFERNAL) {
                    world.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockCircleGlyph.GLYPH, getForPlacement(world.random)))
                    chalkUsed = true
                } else if (
                    side == Direction.UP &&
                    WitcheryBlocks.GLYPH_RITUAL.defaultBlockState().canSurvive(world, pos.above()) &&
                    canReplace(world, pos.above(), player, true)
                ) {
                    world.setBlockAndUpdate(pos.above(), block.defaultBlockState().setValue(BlockCircleGlyph.GLYPH, getForPlacement(world.random)))
                    chalkUsed = true
                }
            } else if (world.getBlockState(pos).block !== block && side == Direction.UP && WitcheryBlocks.HEART_GLYPH.defaultBlockState().canSurvive(world, pos.above())) {
                world.setBlockAndUpdate(pos.above(), block.defaultBlockState())
                chalkUsed = true
            }
            if (chalkUsed) {
                world.playSound(null, pos, WitcherySounds.ITEM_CHALK_USE.value(), SoundSource.BLOCKS, 1f, 1f)
            }
            return chalkUsed
        }
    }
}
