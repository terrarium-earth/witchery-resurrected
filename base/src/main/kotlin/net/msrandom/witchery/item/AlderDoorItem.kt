package net.msrandom.witchery.item

import net.minecraft.world.item.DoubleHighBlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryComponents
import java.util.function.Supplier

class AlderDoorItem(block: Block, private val disguisedBlock: Supplier<Block>, properties: Properties) : DoubleHighBlockItem(block, properties) {
    override fun getPlacementState(context: BlockPlaceContext): BlockState? {
        if (!context.itemInHand.has(WitcheryComponents.itemBinding)) {
            return super.getPlacementState(context)
        }

        val disguisedState = disguisedBlock.get().getStateForPlacement(context)

        return if (disguisedState != null && this.canPlace(context, disguisedState)) {
            disguisedState
        } else {
            null
        }
    }

    override fun registerBlocks(blockToItemMap: MutableMap<Block, Item>, item: Item) {
        super.registerBlocks(blockToItemMap, item)

        blockToItemMap[disguisedBlock.get()] = item
    }
}
