package net.msrandom.witchery.brewing.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

class TileEntityLiquidBrew(pos: BlockPos, state: BlockState) : TileEntityFluidBrew<TileEntityLiquidBrew>(BrewingTileEntities.liquidBrew, pos, state) {
    override val lifetime
        get() = 3
}
