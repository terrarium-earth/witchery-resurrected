package net.msrandom.witchery.brewing.fluid

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.msrandom.witchery.block.CustomLevelLiquidBlock
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.neoforged.neoforge.fluids.BaseFlowingFluid

class LiquidBrewFluid(source: Boolean, block: () -> CustomLevelLiquidBlock, properties: Properties) : CustomLevelLiquidBlock.Fluid(source, block, properties) {
    override val levelProperty get() = LEVEL
    override val maxLevel get() = 6

    companion object {
        @JvmField
        val LEVEL: IntegerProperty = IntegerProperty.create("level", 0, 6)
    }
}
