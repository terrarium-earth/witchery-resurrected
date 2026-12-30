package net.msrandom.witchery.item

import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.block.RotatedPillarBlock
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.rangeTo

class ItemDemonicBlood(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val pos = context.clickedPos
        val level = context.level
        val initialState = level.getBlockState(pos)

        if (level.isClientSide) {
            return super.useOn(context)
        }

        if (initialState.block != WitcheryBlocks.WICKER_BUNDLE) {
            return super.useOn(context)
        }

        if (!level.checkPlayerPermissions(context.player, pos)) {
            return super.useOn(context)
        }

        var uses = 5
        for (p in pos.offset(-1, -1, -1)..(pos.offset(1, 1, 1))) {
            if (uses <= 0) {
                break
            }
            val state = level.getBlockState(p)
            if (state.block == WitcheryBlocks.WICKER_BUNDLE && level.checkPlayerPermissions(context.player, p)) {
                level.setBlockAndUpdate(
                    p,
                    WitcheryBlocks.BLOODIED_WICKER_BUNDLE
                        .defaultBlockState()
                        .setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS))
                )
                --uses
            }
        }

        context.itemInHand.shrink(1)
        return InteractionResult.SUCCESS
    }
}
