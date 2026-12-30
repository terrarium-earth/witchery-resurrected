package net.msrandom.witchery.dreams.block

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.util.*
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.dreams.block.entity.DreamBlockEntities
import net.msrandom.witchery.dreams.block.entity.TileEntityDreamWeaver
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class BlockDreamWeaver(
    properties: Properties,
    private val dreamPotion: Holder<MobEffect>,
    private val nightmarePotion: Holder<MobEffect>,
    private val duration: Int,
    val modifier: Optional<Modifier>,
) : BaseEntityBlock(properties) {
    constructor(
        properties: Properties,
        dreamPotion: Holder<MobEffect>,
        nightmarePotion: Holder<MobEffect>,
        duration: Int,
        modifier: Modifier?,
    ) : this(properties, dreamPotion, nightmarePotion, duration, Optional.ofNullable(modifier))

    init {
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH))
    }

    override fun codec(): MapCodec<BlockDreamWeaver> = RecordCodecBuilder.mapCodec {
        it.group(
            propertiesCodec(),
            MobEffect.CODEC.fieldOf("dream_effect").forGetter(BlockDreamWeaver::dreamPotion),
            MobEffect.CODEC.fieldOf("nightmare_effect").forGetter(BlockDreamWeaver::nightmarePotion),
            ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(BlockDreamWeaver::duration),
            Modifier.CODEC.optionalFieldOf("modifier").forGetter(BlockDreamWeaver::modifier),
        ).apply(it, ::BlockDreamWeaver)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)

    override fun rotate(state: BlockState, rotation: Rotation): BlockState =
        state.setValue(FACING, rotation.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun getShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext,
    ): VoxelShape = when (state.getValue(FACING)) {
        Direction.NORTH -> NORTH_AABB
        Direction.SOUTH -> SOUTH_AABB
        Direction.WEST -> WEST_AABB
        Direction.EAST -> EAST_AABB
        else -> super.getShape(state, level, pos, context)
    }

    override fun getCollisionShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext,
    ): VoxelShape = Shapes.empty()

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        DreamBlockEntities.dreamWeaver.create(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>,
    ) = if (level.isClientSide) {
        null
    } else {
        createTickerHelper(blockEntityType, DreamBlockEntities.dreamWeaver, TileEntityDreamWeaver::update)
    }

    fun applyEffect(player: Player, isDream: Boolean, isEnhanced: Boolean) {
        if (!isDream) {
            val amplifier = if (isEnhanced) {
                1
            } else {
                0
            }

            player.addEffect(MobEffectInstance(nightmarePotion, duration, amplifier))

            return
        }

        if (!isEnhanced) {
            player.addEffect(MobEffectInstance(dreamPotion, duration))
            return
        }

        val modifier = modifier.getOrNull()

        val duration = if (modifier == Modifier.LONGER_DREAMS) {
            duration + 2400
        } else {
            duration - 2400
        }

        val amplifier = if (modifier == Modifier.LONGER_DREAMS) {
            0
        } else {
            1
        }

        player.addEffect(MobEffectInstance(dreamPotion, duration, amplifier))
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ) = if (state.canSurvive(level, pos)) {
        super.updateShape(state, direction, neighborState, level, pos, neighborPos)
    } else {
        Blocks.AIR.defaultBlockState()
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        if (!level.getBlockState(pos.below()).isAir) {
            return false
        }

        val direction = state.getValue(FACING)
        val supportPos = pos.relative(direction.opposite)
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, direction, SupportType.CENTER)
    }

    enum class Modifier : StringRepresentable {
        LONGER_DREAMS,
        CAUSES_NIGHTMARES,
        ENHANCED_DREAMS;

        override fun getSerializedName() = name.lowercase()

        companion object {
            @JvmField
            val CODEC: Codec<Modifier> = StringRepresentable.fromValues(entries::toTypedArray)
        }
    }

    companion object {
        private val FACING = HorizontalDirectionalBlock.FACING
        private val NORTH_AABB = Shapes.box(0.25, 0.0, 0.92, 0.75, 0.87, 1.0)
        private val SOUTH_AABB = Shapes.box(0.25, 0.0, 0.0, 0.75, 0.87, 0.08)
        private val WEST_AABB = Shapes.box(0.92, 0.0, 0.25, 1.0, 0.87, 0.75)
        private val EAST_AABB = Shapes.box(0.0, 0.0, 0.25, 0.08, 0.87, 0.75)
    }
}
