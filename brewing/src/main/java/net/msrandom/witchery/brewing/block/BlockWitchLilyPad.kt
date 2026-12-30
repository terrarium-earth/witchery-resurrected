package net.msrandom.witchery.brewing.block

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.WaterlilyBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.HitResult
import org.joml.Vector2i

class BlockWitchLilyPad(properties: Properties) : WaterlilyBlock(properties) {
    init {
        this.registerDefaultState(getStateDefinition().any().setValue(GROWTH, 0))
    }

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        level.scheduleTick(pos, this, 20)
    }

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        tick(state, level, pos, random)
    }

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (!this.canSpread(state)) {
            return
        }

        val offset: Vector2i = GROW_OFFSET[level.random.nextInt(GROW_OFFSET.size)]
        val spreadPos = pos.offset(offset.x(), 0, offset.y())
        if (this.canSurvive(level.getBlockState(spreadPos), level, spreadPos)) {
            val growth = state.getValue(GROWTH)

            if (level.random.nextInt(growth) == 0) {
                level.setBlockAndUpdate(pos, state.setValue(GROWTH, growth - 1))
            }

            level.setBlockAndUpdate(spreadPos, state.setValue(GROWTH, growth - 1))
        }

        level.scheduleTick(pos, this, 20)
    }

    private fun canSpread(meta: BlockState) = meta.getValue(GROWTH) > 0

    override fun getCloneItemStack(
        state: BlockState,
        target: HitResult,
        level: LevelReader,
        pos: BlockPos,
        player: Player
    ): ItemStack {
        return ItemStack(Blocks.LILY_PAD)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(GROWTH)
    }

    companion object {
        val GROWTH: IntegerProperty = IntegerProperty.create("growth", 0, 4)

        private val GROW_OFFSET = arrayOf(
            Vector2i(-1, -1),
            Vector2i(-1, -1),
            Vector2i(-1, 0),
            Vector2i(-1, 1),
            Vector2i(-1, 1),
            Vector2i(0, -1),
            Vector2i(0, 1),
            Vector2i(1, -1),
            Vector2i(1, -1),
            Vector2i(1, 0),
            Vector2i(1, 1),
            Vector2i(1, 1)
        )
    }
}
