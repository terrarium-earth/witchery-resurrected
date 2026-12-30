package net.msrandom.witchery.brewing.block

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.shapes.CollisionContext
import net.msrandom.witchery.brewing.fluid.BrewingFluids
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTrait.Companion.key
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.hasCreatureTrait

class BlockDisease(properties: Properties) : Block(properties) {
    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) =
        BrewingFluids.disease.getShape(state.fluidState, level, pos)

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (!level.isClientSide && entity is LivingEntity) {
            // TODO Tag? Probably a tag for golems + a tag containing that for this
            val isImmune = entity.hasCreatureTrait(WitcheryCreatureTraits.UNDEAD) ||
                entity.hasCreatureTrait(IMMUNE_TO_DISEASE) ||
                entity is AbstractGolem

            if (!isImmune && !entity.hasEffect(BrewingPotions.disease) && level.random.nextInt(3) == 0) {
                entity.addEffect(MobEffectInstance(BrewingPotions.disease, (level.random.nextInt(4) + 1) * 1200))
            }
        }
    }

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        super.tick(state, level, pos, random)
        val chance: Int = WitcheryConfigOptions.diseaseRemovalChance
        if (chance > 0) {
            if (random.nextInt(chance) == 0) {
                level.removeBlock(pos, false)
            }

            level.scheduleTick(pos, this, BrewingFluids.disease.getTickDelay(level))
        }
    }

    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType) = false

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        level.scheduleTick(pos, state.fluidState.type, BrewingFluids.disease.getTickDelay(level))
    }

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        neighborPos: BlockPos,
        movedByPiston: Boolean
    ) {
        level.scheduleTick(pos, state.fluidState.type, BrewingFluids.disease.getTickDelay(level))
    }

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        state.fluidState.randomTick(level, pos, random)
    }

    override fun getFluidState(state: BlockState): FluidState = BrewingFluids.disease.defaultFluidState()

    override fun getRenderShape(state: BlockState) = RenderShape.INVISIBLE

    override fun updateShape(
        state: BlockState,
        facing: Direction,
        facingState: BlockState,
        level: LevelAccessor,
        currentPos: BlockPos,
        facingPos: BlockPos
    ): BlockState {
        if (!state.canSurvive(level, currentPos)) {
            return Blocks.AIR.defaultBlockState()
        }

        return super.updateShape(state, facing, facingState, level, currentPos, facingPos)
    }

    protected override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        if (!super.canSurvive(state, level, pos)) {
            return false
        }

        val support = pos.below()

        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP)
    }

    companion object {
        // TODO ensure all entities that need to be in this are
        val IMMUNE_TO_DISEASE: ResourceKey<CreatureTrait> = key(WitcheryBrewing.identifier("immune_to_disease"))
    }
}
