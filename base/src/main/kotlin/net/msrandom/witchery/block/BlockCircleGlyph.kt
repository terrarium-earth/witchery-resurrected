package net.msrandom.witchery.block

import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.util.RandomSource
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SupportType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

class BlockCircleGlyph(val textFormatting: ChatFormatting?, private val particles: ParticleOptions?, properties: Properties?) : Block(properties) {
    constructor(properties: Properties?) : this(null, null, properties)

    init {
        registerDefaultState(getStateDefinition().any().setValue(ACTIVE, false).setValue(GLYPH, Type.KA))
    }

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape =
        AABB

    override fun playerDestroy(level: Level, player: Player, pos: BlockPos, state: BlockState, blockEntity: BlockEntity?, stack: ItemStack) {}

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        val x = pos.x
        val y = pos.y
        val z = pos.z

        if (particles != null && !state.getValue(ACTIVE)) {
            val particleX = (x + random.nextFloat() * 0.2 + 0.4)
            val particleY = (y + random.nextFloat() * 0.3 + 0.1)
            val particleZ = (z + random.nextFloat() * 0.2 + 0.4)
            world.addParticle(particles, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val below = pos.below()
        val state = level.getBlockState(pos)
        val stateBelow = level.getBlockState(below)
        return stateBelow.isFaceSturdy(level, below, Direction.UP, SupportType.CENTER) &&
                stateBelow.isSolid &&
                !state.isFaceSturdy(level, pos, Direction.DOWN, SupportType.CENTER) &&
                state.canBeReplaced()
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ): BlockState = if (direction != Direction.DOWN || state.canSurvive(level, pos)) {
        super.updateShape(state, direction, neighborState, level, pos, neighborPos)
    } else {
        Blocks.AIR.defaultBlockState()
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        if (defaultBlockState().canSurvive(context.level, context.clickedPos)) {
            return super.getStateForPlacement(context)
        }

        return null
    }

    override fun skipRendering(state: BlockState, neighborState: BlockState, direction: Direction) = direction != Direction.UP

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(ACTIVE, GLYPH)
    }

    enum class Type : StringRepresentable {
        KA,
        GO,
        SA,
        ZA,
        TA,
        DO,
        NI,
        HI,
        BO,
        PO,
        MA,
        RI;

        override fun getSerializedName(): String {
            return name.lowercase()
        }

        companion object {
            @JvmStatic
            fun getForPlacement(random: RandomSource): Type {
                return entries[random.nextInt(entries.size)]
            }
        }
    }

    companion object {
        @JvmField
        val ACTIVE: BooleanProperty = BooleanProperty.create("active")

        @JvmField
        val GLYPH: EnumProperty<Type> = EnumProperty.create("glyph", Type::class.java)

        private val AABB = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.015625, 1.0)
    }
}
