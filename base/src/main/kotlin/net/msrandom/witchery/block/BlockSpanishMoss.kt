package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.VineBlock
import net.minecraft.world.level.block.state.BlockState
import java.util.*

class BlockSpanishMoss(properties: Properties) : VineBlock(properties) {
    override fun getFlammability(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) =
        15

    override fun getFireSpreadSpeed(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) =
        100

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        // Speed up growth by ticking twice
        super.randomTick(state, level, pos, random)
        super.randomTick(state, level, pos, random)
    }
}
