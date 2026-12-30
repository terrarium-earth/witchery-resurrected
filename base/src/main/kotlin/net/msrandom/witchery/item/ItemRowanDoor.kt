package net.msrandom.witchery.item

import net.minecraft.core.GlobalPos
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.DoubleHighBlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryIngredientItems

class ItemRowanDoor(block: Block, properties: Properties) : DoubleHighBlockItem(block, properties) {
    override fun placeBlock(blockPlaceContext: BlockPlaceContext, state: BlockState): Boolean {
        val level = blockPlaceContext.level

        if (!level.isClientSide) {
            val pos = blockPlaceContext.clickedPos
            val location = blockPlaceContext.player?.position() ?: blockPlaceContext.clickLocation
            val keyStack = ItemStack(WitcheryIngredientItems.DOOR_KEY)
            keyStack.set(WitcheryComponents.locationBinding, GlobalPos(level.dimension(), pos))
            level.addFreshEntity(ItemEntity(level, location.x(), location.y() + 0.5, location.z(), keyStack))
        }

        return super.placeBlock(blockPlaceContext, state)
    }
}
