package net.msrandom.witchery.block.wood

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.grower.TreeGrower
import net.minecraft.world.level.block.state.BlockState

class WitcheryBlockSapling(val tree: TreeGrower, properties: Properties) : SaplingBlock(tree, properties) {
    override fun isBonemealSuccess(level: Level, random: RandomSource, pos: BlockPos, state: BlockState) =
        level.random.nextFloat() < 0.75f
}
