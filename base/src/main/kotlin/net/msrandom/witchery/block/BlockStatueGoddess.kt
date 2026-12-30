package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.translationComponent

class BlockStatueGoddess(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(this
            .getStateDefinition()
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(BlockStateProperties.HALF, Half.BOTTOM)
        )
    }

    override fun codec(): MapCodec<BlockStatueGoddess> = simpleCodec(::BlockStatueGoddess)

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState {
        return defaultBlockState().setValue(FACING, blockPlaceContext.horizontalDirection.opposite)
    }

    override fun setPlacedBy(level: Level, pos: BlockPos, state: BlockState, placer: LivingEntity?, stack: ItemStack) {
        level.setBlockAndUpdate(pos.above(), state.setValue(BlockStateProperties.HALF, Half.TOP))

        if (!level.isClientSide && placer is Player) {
            val entity = WitcheryTileEntities.GODDESS_STATUE.getBlockEntity(level, pos)

            entity?.setOwner(placer)
        }
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)))
    }

    override fun mirror(state: BlockState, mirror: Mirror): BlockState {
        return state.rotate(mirror.getRotation(state.getValue(FACING)))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
        builder.add(BlockStateProperties.HALF)
    }

    override fun attack(state: BlockState, world: Level, pos: BlockPos, player: Player) {
        if (world.isClientSide) {
            return
        }

        val bottomPos = if (state.getValue(BlockStateProperties.HALF) == Half.BOTTOM) {
            pos
        } else {
            pos.below()
        }

        val entity = WitcheryTileEntities.GODDESS_STATUE.getBlockEntity(world, bottomPos) ?: return

        if (player.uuid != entity.ownerUUID || !player.isShiftKeyDown) {
            return
        }

        val topPos = bottomPos.above()

        world.removeBlock(bottomPos, false)
        world.removeBlock(topPos, false)
        world.addFreshEntity(ItemEntity(world, topPos.x + 0.5, topPos.y + 0.5, topPos.z + 0.5, ItemStack(this)))
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val playerCurses = WitcheryDataExtensions.curses[player].keys.toList()

        if (playerCurses.isEmpty()) {
            level.playSound(null, player.blockPosition(), WitcherySounds.GENERIC_FAILURE.value(), SoundSource.BLOCKS, 0.5f, level.randomPitch)
            return InteractionResult.CONSUME
        }

        WitcheryDataExtensions.curses[player] = emptyMap()

        val text = "".asComponent
        var i = 0
        val cursesSize = playerCurses.size
        while (i < cursesSize) {
            if (i > 0) {
                if (i == cursesSize - 1) {
                    text.append(" ")
                    text.append(AND_TRANSLATION_KEY.asTranslated)
                    text.append(" ")
                } else {
                    text.append(", ")
                }
            }
            val curse = playerCurses[i]
            val key = curse.key!!.location()

            text.append("curse.${key.namespace}.${key.path}.goddess_removal".asTranslated)
            i++
        }

        player.displayClientMessage(translationComponent("$descriptionId.curse_removal", text).withStyle(ChatFormatting.BLUE), true)

        if (player.hasEffect(MobEffects.POISON)) {
            player.removeEffect(MobEffects.POISON)
        }
        if (player.hasEffect(MobEffects.WEAKNESS)) {
            player.removeEffect(MobEffects.WEAKNESS)
        }
        if (player.hasEffect(MobEffects.BLINDNESS)) {
            player.removeEffect(MobEffects.BLINDNESS)
        }
        if (player.hasEffect(MobEffects.DIG_SLOWDOWN)) {
            player.removeEffect(MobEffects.DIG_SLOWDOWN)
        }
        if (player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN)
        }

        // TODO custom sound event with subtitle
        player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, player.randomPitch)
        level.addNewParticles(ParticleTypes.INSTANT_EFFECT, player.x, player.y, player.z, yOffset = 2.0)
        return InteractionResult.CONSUME
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ): BlockState {
        return if (!state.canSurvive(level, pos)) {
            Blocks.AIR.defaultBlockState()
        } else if (direction == Direction.UP && state.getValue(BlockStateProperties.HALF) == Half.BOTTOM && !level.getBlockState(neighborPos).`is`(this)) {
            Blocks.AIR.defaultBlockState()
        } else {
            super.updateShape(state, direction, neighborState, level, pos, neighborPos)
        }
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        return state.getValue(BlockStateProperties.HALF) != Half.TOP || level.getBlockState(pos.below()).`is`(this)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        if (state.getValue(BlockStateProperties.HALF) == Half.BOTTOM) {
            WitcheryTileEntities.GODDESS_STATUE.create(pos, state)
        } else {
            null
        }

    companion object {
        const val AND_LITERAL = "and"
        const val AND_TRANSLATION_KEY: String = WitcheryResurrected.MOD_ID + "." + AND_LITERAL
        private val FACING = HorizontalDirectionalBlock.FACING
    }
}
