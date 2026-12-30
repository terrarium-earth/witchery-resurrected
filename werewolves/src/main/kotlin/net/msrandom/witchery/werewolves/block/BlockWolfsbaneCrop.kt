package net.msrandom.witchery.werewolves.block

import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.msrandom.witchery.block.BlockWitchCrop

class BlockWolfsbaneCrop(properties: Properties) : BlockWitchCrop(properties, false) {
    override fun getAgeProperty(): IntegerProperty = BlockStateProperties.AGE_5
}
