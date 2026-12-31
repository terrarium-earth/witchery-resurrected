package net.msrandom.witchery.brewing.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.fluid.BrewingFluids
import net.msrandom.witchery.brewing.potion.BrewingPotions

class GasBrewBlock(properties: Properties) : BaseEntityBlock(properties) {
    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
        Shapes.empty()

    override fun getVisualShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape = Shapes.empty()

    override fun codec(): MapCodec<GasBrewBlock> = simpleCodec(::GasBrewBlock)

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        level.scheduleTick(pos, state.fluidState.type, BrewingFluids.gasBrew.getTickDelay(level))
    }

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        neighborPos: BlockPos,
        movedByPiston: Boolean
    ) {
        level.scheduleTick(pos, state.fluidState.type, BrewingFluids.gasBrew.getTickDelay(level))
    }

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        state.fluidState.randomTick(level, pos, random)
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (entity !is LivingEntity || level.isClientSide || level.random.nextInt(10) != 4) {
            return
        }

        val gas = BrewingTileEntities.gasBrew.getBlockEntity(level, pos) ?: return
        val skipHarmful = entity.hasEffect(BrewingPotions.gasMask)

        gas.brewData?.effects?.forEach { effect ->
            if (effect.category == MobEffectCategory.BENEFICIAL || !skipHarmful || effect.isFilterable) {
                effect.weaklyAffectEntity(null, gas.thrower, entity, 0.25)
            }
        }
    }

    override fun getFluidState(state: BlockState): FluidState = BrewingFluids.gasBrew.defaultFluidState().setValue(EXTENT, state.getValue(EXTENT))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(EXTENT)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        BrewingTileEntities.gasBrew.create(pos, state)

    companion object {
        @JvmField
        val EXTENT: IntegerProperty = IntegerProperty.create("extent", 0, 10)
    }
}
