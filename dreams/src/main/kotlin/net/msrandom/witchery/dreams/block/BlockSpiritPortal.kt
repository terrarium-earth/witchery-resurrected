package net.msrandom.witchery.dreams.block

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.GlobalPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.block.DreamBlocks.flowingSpirit
import net.msrandom.witchery.dreams.block.DreamBlocks.spiritPortal
import net.msrandom.witchery.dreams.world.SpiritWorldHandler
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.teleportToDimension
import java.util.*
import java.util.function.Predicate

class BlockSpiritPortal(properties: Properties) : Block(properties) {
    init {
        registerDefaultState(getStateDefinition().any().setValue(AXIS, Direction.Axis.X))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(AXIS)
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) =
        if (state.getValue(AXIS) === Direction.Axis.X) {
            X_AABB
        } else {
            Z_AABB
        }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos,
    ): BlockState {
        val axis = if (!level.getBlockState(pos.west()).`is`(this) && !level.getBlockState(pos.east()).`is`(this)) {
            Direction.Axis.Z
        } else {
            Direction.Axis.X
        }

        return state.setValue(AXIS, axis)
    }

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        neighborPos: BlockPos,
        movedByPiston: Boolean
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston)

        var x = 0
        var z = 1

        if (level.getBlockState(pos.west()).`is`(this) || level.getBlockState(pos.east()).`is`(this)) {
            x = 1
            z = 0
        }

        var basePos = pos

        while (level.getBlockState(basePos.below()).`is`(this)) {
            basePos = basePos.below()
        }

        if (!FRAME.test(level.getBlockState(basePos.below()))) {
            level.removeBlock(pos, false)
            return
        }

        var y = 1

        while (y < 3 && level.getBlockState(basePos.above(y)).`is`(this)) {
            ++y
        }

        if (y != 2) {
            level.removeBlock(pos, false)
            return
        }

        if (!FRAME.test(level.getBlockState(basePos.above(y)))) {
            level.removeBlock(pos, false)
            return
        }

        val xMatches = level.getBlockState(pos.west()).`is`(this) || level.getBlockState(pos.east()).`is`(this)
        val zMatches = level.getBlockState(pos.north()).`is`(this) || level.getBlockState(pos.south()).`is`(this)

        if (xMatches && zMatches) {
            level.removeBlock(pos, false)
            return
        }

        if (FRAME.test(level.getBlockState(pos.offset(x, 0, z)))) {
            return
        }

        if (FRAME.test(level.getBlockState(pos.offset(-x, 0, -z)))) {
            return
        }

        level.removeBlock(pos, false)
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        super.entityInside(state, level, pos, entity)

        if (
            !level.isClientSide &&
            entity is Player &&
            entity.level().dimension() === WitcheryDreams.SPIRIT_WORLD &&
            entity.vehicle == null &&
            entity.passengers.isEmpty()
        ) {
            if (entity.getData(DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING) < 100) {
                return
            }

            entity.setData(DreamsDataExtensions.MANIFESTED_GHOST, true)

            SpiritWorldHandler.dismount(entity)

            val server = level.server!!
            val dimension = entity.getData(DreamsDataExtensions.AWAKE_POSITION)
                .map(GlobalPos::dimension)
                .flatMap {
                    Optional.ofNullable(server.getLevel(it))
                }
                .orElse(server.overworld())!!

            entity.teleportToDimension(dimension, SpiritWorldHandler.findClosestVerticalPosition(level, entity.blockPosition()))
        }
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        repeat(2) {
            var x = (pos.x + random.nextFloat()).toDouble()
            val y = (pos.y + random.nextFloat()).toDouble()
            var z = (pos.z + random.nextFloat()).toDouble()

            val extent = random.nextInt(2) * 2 - 1

            var speedX = (random.nextFloat() - 0.5) * 0.5
            val speedY = (random.nextFloat() - 0.5) * 0.5
            var speedZ = (random.nextFloat() - 0.5) * 0.5

            if (!level.getBlockState(pos.west()).`is`(this) && !level.getBlockState(pos.east()).`is`(this)) {
                x = pos.x + 0.5 + 0.25 * extent
                speedX = (random.nextFloat() * 2.0f * extent).toDouble()
            } else {
                z = pos.z + 0.5 + 0.25 * extent
                speedZ = (random.nextFloat() * 2.0f * extent).toDouble()
            }

            level.addParticle(ParticleTypes.DRIPPING_WATER, x, y, z, speedX, speedY, speedZ)
        }
    }

    companion object {
        private val AXIS: EnumProperty<Direction.Axis?> = BlockStateProperties.HORIZONTAL_AXIS
        private val X_AABB: VoxelShape = Shapes.box(0.0, 0.0, 0.375, 1.0, 1.0, 0.625)
        private val Z_AABB: VoxelShape = Shapes.box(0.375, 0.0, 0.0, 0.625, 1.0, 1.0)

        @JvmField
        val FRAME: Predicate<BlockState> = { it.`is`(Blocks.SNOW_BLOCK) }

        @JvmStatic
        fun tryToCreatePortal(level: Level, pos: BlockPos): Boolean {
            var pos = pos
            var x = 0
            var z = 0

            if (FRAME.test(level.getBlockState(pos.west())) || FRAME.test(level.getBlockState(pos.east()))) {
                x = 1
            }

            if (FRAME.test(level.getBlockState(pos.north())) || FRAME.test(level.getBlockState(pos.south()))) {
                z = 1
            }

            if (x == z) {
                return false
            }

            if (level.isAir(pos.offset(-x, 0, -z))) {
                pos = pos.offset(-x, 0, -z)
            }

            val width = 2
            val height = 2
            for (horizontalOffset in -1..width) {
                for (y in -1..height) {
                    val frame = horizontalOffset == -1 || horizontalOffset == width || y == -1 || y == width

                    if ((horizontalOffset != -1 && horizontalOffset != height) || (y != -1 && y != height)) {
                        val p = pos.offset(x * horizontalOffset, y, z * horizontalOffset)
                        val state = level.getBlockState(p)

                        if (frame) {
                            if (!FRAME.test(state)) {
                                return false
                            }
                        } else if (!state.isAir && !state.`is`(flowingSpirit)) {
                            return false
                        }
                    }
                }
            }

            for (horizontalOffset in 0..1) {
                for (y in 0..1) {
                    level.setBlock(
                        pos.offset(x * horizontalOffset, y, z * horizontalOffset),
                        spiritPortal.defaultBlockState(),
                        UPDATE_CLIENTS,
                    )
                }
            }

            return true
        }
    }
}
