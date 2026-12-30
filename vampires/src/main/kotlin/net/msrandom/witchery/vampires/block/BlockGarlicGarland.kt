package net.msrandom.witchery.vampires.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.rite.effect.RiteEffectSanctity
import net.msrandom.witchery.vampires.entity.EntityVampire
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits

class BlockGarlicGarland(properties: Properties) : Block(properties) {
    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(TOP, false)
                .setValue(BOTTOM, false)
        )
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos,
    ): BlockState {
        var state = super.updateShape(state, direction, neighborState, level, pos, neighborPos) ?: state

        if (direction == Direction.UP) {
            state = state.setValue(TOP, neighborState.`is`(this))
        }

        if (direction == Direction.DOWN) {
            state = state.setValue(BOTTOM, neighborState.`is`(this))
        }

        return state
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return when (state.getValue(FACING)) {
            Direction.NORTH -> NORTH_AABB
            Direction.SOUTH -> SOUTH_AABB
            Direction.WEST -> WEST_AABB
            Direction.EAST -> EAST_AABB
            else -> DEFAULT_AABB
        }
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if (!level.isClientSide && entity is EntityVampire) {
            RiteEffectSanctity.push(entity, pos)
        } else if (entity is Player) {
            if (!entity.abilities.instabuild && entity.hasTrait(VampiresPlayerTraits.vampirism)) {
                RiteEffectSanctity.push(entity, pos, false)
            }
        }
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        return defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState =
        state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING, TOP, BOTTOM)
    }

    companion object {
        private val FACING = HorizontalDirectionalBlock.FACING

        private val TOP = BooleanProperty.create("top")
        private val BOTTOM = BooleanProperty.create("bottom")

        private val DEFAULT_AABB = Shapes.box(0.25, 0.0, 0.25, 0.75, 0.5, 0.75)
        private val NORTH_AABB = Shapes.box(0.1, 0.8, 0.85, 0.9, 1.0, 1.0)
        private val SOUTH_AABB = Shapes.box(0.1, 0.8, 0.0, 0.9, 1.0, 0.15)
        private val WEST_AABB = Shapes.box(0.85, 0.8, 0.1, 1.0, 1.0, 0.9)
        private val EAST_AABB = Shapes.box(0.0, 0.8, 0.1, 0.15, 1.0, 0.9)
    }
}
