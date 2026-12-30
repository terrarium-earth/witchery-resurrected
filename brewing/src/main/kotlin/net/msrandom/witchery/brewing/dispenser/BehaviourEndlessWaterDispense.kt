package net.msrandom.witchery.brewing.dispenser

import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.DispenserBlock
import net.msrandom.witchery.brewing.item.ItemEndlessWaterBrew
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.util.isOf

class BehaviourEndlessWaterDispense : DispenseItemBehavior {
    private val defaultBehavior = DefaultDispenseItemBehavior()

    override fun dispense(block: BlockSource, stack: ItemStack): ItemStack {
        if (!block.level.isClientSide) {
            val side = block.state.getValue(DispenserBlock.FACING)
            val pos = block.pos.relative(side)
            val item = stack.item as ItemEndlessWaterBrew
            val remaining = item.getRemaining(stack)
            if (remaining >= 0) {
                if (ItemEndlessWaterBrew.use(block.level, pos, null, stack, side, false) != InteractionResult.SUCCESS) {
                    return defaultBehavior.dispense(block, stack)
                }
            }
        }
        return stack
    }
}
