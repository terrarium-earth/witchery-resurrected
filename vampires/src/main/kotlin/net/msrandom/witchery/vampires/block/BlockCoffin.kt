package net.msrandom.witchery.vampires.block

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.BooleanOp
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.vampires.block.entity.TileEntityCoffin
import net.msrandom.witchery.vampires.block.entity.TransformationTileEntities
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import kotlin.jvm.optionals.getOrNull

data class ShapeKey(
    val direction: Direction,
    val part: BedPart,
    val isOpen: Boolean,
) {
    companion object {
        @JvmField
        val VALUES = Direction.Plane.HORIZONTAL.flatMap { direction ->
            BedPart.entries.flatMap { part ->
                listOf(
                    ShapeKey(direction, part, false),
                    ShapeKey(direction, part, true),
                )
            }
        }
    }
}

class BlockCoffin(color: DyeColor, properties: Properties) : BedBlock(color, properties) {
    companion object {
        @JvmField
        val OPEN: BooleanProperty = BooleanProperty.create("open")

        private val OPEN_SHAPE: VoxelShape = box(0.0, 0.0, 0.0, 16.0, 13.0, 16.0)
        private val CLOSED_SHAPE: VoxelShape = box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0)

        private val Z_HEAD_INSIDE_SHAPE: VoxelShape =
            box(2.0, 3.0, 2.0, 14.0, 13.0, 16.0)

        private val Z_FOOT_INSIDE_SHAPE: VoxelShape =
            box(2.0, 3.0, 0.0, 14.0, 13.0, 14.0)

        private val X_HEAD_INSIDE_SHAPE: VoxelShape =
            box(2.0, 3.0, 2.0, 16.0, 13.0, 14.0)

        private val X_FOOT_INSIDE_SHAPE: VoxelShape =
            box(0.0, 3.0, 2.0, 14.0, 13.0, 14.0)

        private val SHAPES = ShapeKey.VALUES.associateWith {
            val outerShape = if (it.isOpen) {
                OPEN_SHAPE
            } else {
                CLOSED_SHAPE
            }

            Shapes.join(
                outerShape,
                getInsideShape(it.direction, it.part),
                BooleanOp.ONLY_FIRST,
            )
        }

        private fun getInsideShape(direction: Direction, part: BedPart): VoxelShape {
            val isHead = part == BedPart.HEAD
            val isNegativeDirection = direction.axisDirection == Direction.AxisDirection.NEGATIVE
            val horizontal = direction.axis == Direction.Axis.X

            val (footShape, headShape) = if (horizontal) {
                X_FOOT_INSIDE_SHAPE to X_HEAD_INSIDE_SHAPE
            } else {
                Z_FOOT_INSIDE_SHAPE to Z_HEAD_INSIDE_SHAPE
            }

            return if (isHead == isNegativeDirection) {
                headShape
            } else {
                footShape
            }
        }
    }

    init {
        registerDefaultState(defaultBlockState().setValue(OPEN, false))
    }

    private fun isInside(entityPos: Vec3, direction: Direction, headPos: BlockPos, footPos: BlockPos): Boolean {
        val footShape = getInsideShape(direction, BedPart.FOOT)
            .move(
                footPos.x.toDouble(),
                footPos.y.toDouble(),
                footPos.z.toDouble(),
            )

        val headShape = getInsideShape(direction, BedPart.HEAD)
            .move(
                headPos.x.toDouble(),
                headPos.y.toDouble(),
                headPos.z.toDouble(),
            )

        return Shapes.or(footShape, headShape).toAabbs().any {
            it.contains(entityPos)
        }
    }

    override fun getShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext,
    ): VoxelShape {
        val facing = state.getValue(FACING)
        val part = state.getValue(PART)
        val open = state.getValue(OPEN)
        val key = ShapeKey(facing, part, open)

        return SHAPES.getValue(key)
    }

    override fun isBed(state: BlockState, level: BlockGetter, pos: BlockPos, sleeper: LivingEntity) = true

    private fun startSleeping(player: Player, headPos: BlockPos, footPos: BlockPos, footState: BlockState): Player.BedSleepingProblem? {
        return player.startSleepInBed(headPos)
            .ifRight {
                player.level().setBlock(footPos, footState.setValue(OPEN, false), UPDATE_ALL)
            }
            .left()
            .getOrNull()
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        var headPos = pos
        var footPos = headPos
        if (level.isClientSide) {
            return InteractionResult.CONSUME
        }

        val direction = state.getValue(FACING)

        if (state.getValue(PART) == BedPart.FOOT) {
            headPos = headPos.relative(direction)
            if (level.getBlockState(footPos).block !== this) {
                return InteractionResult.CONSUME
            }
        } else {
            footPos = footPos.relative(direction.opposite)
        }

        val footState = level.getBlockState(footPos)

        val canSetSpawn = canSetSpawn(level)

        if (player.isShiftKeyDown) {
            if (
                canSetSpawn &&
                footState.getValue(OPEN) &&
                isInside(player.position(), direction, headPos, footPos) &&
                !footState.getValue(OCCUPIED)
            ) {
                startSleeping(player, headPos, footPos, footState)
                    ?: return InteractionResult.CONSUME
            }

            val aboveHead = headPos.above()

            val aboveFoot = BlockPos(
                footPos.x,
                headPos.y + 1,
                footPos.z
            )

            // Can't open if top is obstructed
            if (
                level.getBlockState(aboveHead).isFaceSturdy(level, aboveHead, Direction.DOWN) ||
                level.getBlockState(aboveFoot).isFaceSturdy(level, aboveFoot, Direction.DOWN)
            ) {
                return InteractionResult.CONSUME
            }

            level.setBlock(footPos, footState.setValue(OPEN, !footState.getValue(OPEN)), UPDATE_ALL)
            return InteractionResult.CONSUME
        }

        if (!footState.getValue(OPEN)) {
            player.displayClientMessage(("block.${WitcheryVampires.MOD_ID}.coffin.closed").asTranslated, true)
            return InteractionResult.CONSUME
        }

        if (!canSetSpawn) {
            level.removeBlock(headPos, false)
            val facing = footState.getValue(FACING)
            headPos = headPos.relative(facing)
            if (level.getBlockState(headPos).block === this) {
                level.removeBlock(headPos, false)
            }
            level.explode(null, headPos.x + 0.5, headPos.y + 0.5, headPos.z + 0.5, 5.0f, true, Level.ExplosionInteraction.BLOCK)
        } else {
            if (footState.getValue(OCCUPIED)) {
                player.displayClientMessage("block.${WitcheryVampires.MOD_ID}.coffin.occupied".asTranslated, true)
                return InteractionResult.SUCCESS
            }

            startSleeping(player, headPos, footPos, footState)?.let {
                when (it) {
                    Player.BedSleepingProblem.NOT_POSSIBLE_NOW -> {
                        player.displayClientMessage(
                            if (player.hasTrait(VampiresPlayerTraits.vampirism)) {
                                "block.${WitcheryVampires.MOD_ID}.coffin.no_sleep".asTranslated
                            } else {
                                it.message!!
                            },
                            true
                        )
                    }

                    Player.BedSleepingProblem.TOO_FAR_AWAY -> {
                        player.displayClientMessage(
                            ("block.${WitcheryVampires.MOD_ID}.coffin.too_far_away").asTranslated,
                            true
                        )
                    }

                    Player.BedSleepingProblem.OBSTRUCTED -> {
                        player.displayClientMessage(
                            ("block.${WitcheryVampires.MOD_ID}.coffin.obstructed").asTranslated,
                            true
                        )
                    }

                    else -> {
                        if (it.message != null) {
                            player.displayClientMessage(it.message, true)
                        }
                    }
                }
            }
        }
        return InteractionResult.SUCCESS
    }

    override fun fallOn(level: Level, state: BlockState, pos: BlockPos, entity: Entity, fallDistance: Float) {
        val fallDistance = if (level.getBlockState(pos).getValue(OPEN)) {
            fallDistance
        } else {
            fallDistance * 2
        }

        super.fallOn(level, state, pos, entity, fallDistance)
    }

    override fun updateEntityAfterFallOn(level: BlockGetter, entity: Entity) {
        entity.setDeltaMovement(entity.deltaMovement.x, 0.0, entity.deltaMovement.z)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = TransformationTileEntities.coffin.create(pos, state)

    override fun updateShape(
        state: BlockState,
        facing: Direction,
        facingState: BlockState,
        level: LevelAccessor,
        currentPos: BlockPos,
        facingPos: BlockPos
    ): BlockState {
        var actualState = super.updateShape(state, facing, facingState, level, currentPos, facingPos)
        if (state.getValue(PART) == BedPart.HEAD) {
            val footState = level.getBlockState(currentPos.relative(state.getValue(FACING).opposite))
            if (footState.block === this) {
                actualState = state.setValue(OPEN, footState.getValue(OPEN))
            }
        }

        return actualState
    }

    override fun triggerEvent(state: BlockState, level: Level, pos: BlockPos, id: Int, param: Int) =
        level.getBlockEntity(pos)?.triggerEvent(id, param) ?: super.triggerEvent(state, level, pos, id, param)

    override fun <T : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>
    ): BlockEntityTicker<T>? {
        if (blockEntityType != TransformationTileEntities.coffin) {
            return null
        }

        if (!level.isClientSide) {
            return null
        }

        return BlockEntityTicker<T> { level, pos, state, blockEntity ->
            (blockEntity as TileEntityCoffin).update()
        }
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(OPEN)
    }
}
