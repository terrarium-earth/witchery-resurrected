package net.msrandom.witchery.dreams.fluid

import net.msrandom.witchery.block.CustomLevelLiquidBlock

open class SpiritLiquid(fluid: Fluid, properties: Properties) : CustomLevelLiquidBlock(fluid, properties) {
    override val levelProperty get() = SpiritFluid.LEVEL
}
