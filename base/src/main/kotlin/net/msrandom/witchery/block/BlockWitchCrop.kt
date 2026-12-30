package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.CropBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.neoforged.neoforge.common.CommonHooks

open class BlockWitchCrop @JvmOverloads constructor(properties: Properties, private val canFertilize: Boolean = true) : CropBlock(properties) {
    private val growthStages = ageProperty.possibleValues.maxOrNull() ?: 0

    public override fun getAgeProperty(): IntegerProperty = BlockStateProperties.AGE_4

    override fun getBaseSeedId(): Item = asItem()

    override fun getMaxAge(): Int = growthStages

    override fun randomTick(state: BlockState, serverLevel: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (serverLevel.getRawBrightness(pos.above(), 0) < 9) {
            return
        }

        val i = getAge(state)

        if (i >= this.maxAge) {
            return
        }

        val f = augmentGrowthChance(getGrowthSpeed(state, serverLevel, pos))

        if (CommonHooks.canCropGrow(serverLevel, pos, state, random.nextInt((25.0f / f).toInt() + 1) == 0)) {
            serverLevel.setBlock(pos, getStateForAge(i + 1), UPDATE_CLIENTS)
            CommonHooks.fireCropGrowPost(serverLevel, pos, state)
        }
    }

    protected open fun augmentGrowthChance(original: Float): Float {
        return original
    }

    override fun growCrops(level: Level, pos: BlockPos, state: BlockState) {
        if (level.isClientSide) {
            return
        }

        val stages = this.maxAge
        val current = getAge(state)
        if (current == stages) {
            return
        }

        var newAge = if (canFertilize) {
            current + Mth.nextInt(level.random, 2, stages)
        } else {
            current + 1
        }

        if (newAge > stages) {
            newAge = stages
        }

        level.setBlock(pos, state.setValue(ageProperty, newAge), UPDATE_CLIENTS)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(ageProperty)
    }
}
