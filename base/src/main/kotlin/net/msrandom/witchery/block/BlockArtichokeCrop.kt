package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.IceBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluids

class BlockArtichokeCrop(properties: Properties) : BlockWitchCrop(properties, true) {
    override fun mayPlaceOn(state: BlockState, level: BlockGetter, pos: BlockPos): Boolean {
        val underState = level.getFluidState(pos)
        val currentState = level.getFluidState(pos.above())
        return state.block == Blocks.WATER && underState.type == Fluids.WATER && currentState.type === Fluids.EMPTY
    }
}
