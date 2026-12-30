package net.msrandom.witchery.dreams.fluid

import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.msrandom.witchery.block.CustomLevelLiquidBlock

class SpiritFluid(source: Boolean, block: () -> CustomLevelLiquidBlock, properties: Properties) : CustomLevelLiquidBlock.Fluid(source, block, properties) {
    override val levelProperty get() = LEVEL
    override val maxLevel get() = 5

    companion object {
        @JvmField
        val LEVEL: IntegerProperty = IntegerProperty.create("level", 0, 5)
    }
}
