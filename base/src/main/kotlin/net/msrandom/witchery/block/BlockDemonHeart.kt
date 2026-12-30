package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*

class BlockDemonHeart(val isWall: Boolean, properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH))
    }

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext) =
        if (isWall) WALL_AABB[state.getValue(FACING)] else AABB

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, blockPlaceContext.horizontalDirection.opposite)

    override fun rotate(state: BlockState, rotation: Rotation): BlockState = state.setValue(FACING, rotation.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState = state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = Entity(pos, state)

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        val x = random.nextDouble() * 0.3 + 0.35
        val y = pos.y + 0.8
        val z = random.nextDouble() * 0.3 + 0.35

        if (random.nextInt(10) == 0) {
            world.addParticle(ParticleTypes.FLAME, pos.x + x, y, pos.z + z, 0.0, 0.0, 0.0)
            world.addParticle(ParticleTypes.SMOKE, pos.x + x, y, pos.z + z, 0.0, 0.0, 0.0)
        }
    }

    @Suppress("DEPRECATION")
    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val direction = if (isWall) {
            state.getValue(FACING)
        } else {
            Direction.UP
        }

        val supportingPosition = pos.relative(direction.opposite)
        val state = level.getBlockState(supportingPosition)

        return state.isFaceSturdy(level, supportingPosition, direction, SupportType.CENTER) && state.isSolid
    }

    override fun codec(): MapCodec<BlockDemonHeart> = simpleCodec { BlockDemonHeart(isWall, it) }

    class Entity(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.DEMON_HEART, pos, state) {
        /*        override fun update() {
                    if (world != null && world.isClientSide) {
                        playSound()
                    }
                }

                @SideOnly(Side.CLIENT)
                private fun playSound() {
                    val player: Player = Minecraft.getInstance().player
                    if (player.tickCount % 25 == 3) {
                        world.playSound(pos.x + 0.5, pos.y.toDouble(), pos.z.toDouble(), WitcherySounds.BLOCK_DEMONHEART_BEAT, SoundSource.BLOCKS, 0.8f, 1.0f, false)
                    }
                }*/
    }

    companion object {
        val FACING: DirectionProperty = HorizontalDirectionalBlock.FACING

        private val AABB = box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0)

        private val WALL_AABB = EnumMap<Direction, VoxelShape>(Direction::class.java).also {
            it[Direction.NORTH] = box(0.25 * 16, 0.4 * 16, 0.8 * 16, 0.75 * 16, 1.0 * 16, 1.0 * 16)
            it[Direction.SOUTH] = box(0.25 * 16, 0.4 * 16, 0.0, 0.75 * 16, 1.0 * 16, 0.2 * 16)
            it[Direction.WEST] = box(0.8 * 16, 0.4 * 16, 0.25 * 16, 1.0 * 16, 1.0 * 16, 0.75 * 16)
            it[Direction.EAST] = box(0.0, 0.4 * 16, 0.25 * 16, 0.2 * 16, 1.0 * 16, 0.75 * 16)
        }
    }
}
