package net.msrandom.witchery.dreams.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.block.DreamBlocks.flowingSpirit
import net.msrandom.witchery.util.spreadPlant

class WispyCottonBlock(properties: Properties) : BushBlock(properties) {
    private fun allowsSpreading(world: Level, pos: BlockPos): Boolean {
        return !world.getBlockState(pos).`is`(flowingSpirit)
    }

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (level.isClientSide || level.random.nextInt(6) != 0) {
            return
        }

        if (level.dimension() !== WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        var surrounded = true
        for (direction in Direction.Plane.HORIZONTAL) {
            if (!allowsSpreading(level, pos.offset(direction.stepX, -1, direction.stepZ))) {
                surrounded = false
                break
            }
        }

        if (surrounded) {
            return
        }

        spreadPlant(level, this, pos, random) {
            val existingState = level.getBlockState(it)

            if (canSurvive(existingState, level, it)) {
                val stateBelow = level.getBlockState(it.below())
                stateBelow.`is`(Blocks.DIRT) || stateBelow.`is`(Blocks.GRASS_BLOCK)
            } else {
                false
            }
        }
    }

    override fun codec(): MapCodec<WispyCottonBlock> = simpleCodec(::WispyCottonBlock)
}
