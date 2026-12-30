package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.ItemTags
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.entity.CandelabraBlockEntity
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.div
import net.msrandom.witchery.util.plus
import net.neoforged.neoforge.common.ItemAbilities
import java.util.*
import java.util.function.BiConsumer

open class BlockCandelabra(properties: Properties, val candleCount: Int) : BaseEntityBlock(properties) {
    override fun hasDynamicLightEmission(state: BlockState) = true

    override fun getLightEmission(state: BlockState, level: BlockGetter, pos: BlockPos): Int {
        val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos) ?: return super.getLightEmission(state, level, pos)

        val litCandles = entity.candles.values.count {
            it != null && CandleBlock.LIT in it.properties && it.getValue(CandleBlock.LIT)
        }

        return (litCandles * 3).coerceAtMost(15)
    }

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape {
        val entity = WitcheryTileEntities.candelabra.getBlockEntity(source, pos) ?: return BASE_SHAPE

        return entity.fullShape()
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
    ): ItemInteractionResult {
        val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos)
            ?:  return super.useItemOn(stack, state, level, pos, player, hand, hitResult)

        if (stack.`is`(ItemTags.CANDLES)) {
            val block = (stack.item as? BlockItem)?.block
                ?: return super.useItemOn(stack, state, level, pos, player, hand, hitResult)

            val hitIndex = getHitIndex(entity, hitResult)

            if (hitIndex.isPresent) {
                entity.setCandle(hitIndex.asInt, block.defaultBlockState())

                stack.consume(1, player)
                return ItemInteractionResult.sidedSuccess(level.isClientSide())
            }
        }

        if (stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT)) {
            val hitIndex = getHitIndex(entity, hitResult)

            if (hitIndex.isPresent) {
                val candleState = entity.candles.get(hitIndex.asInt)

                if (candleState != null && CandleBlock.LIT in candleState.properties) {
                    entity.setCandle(hitIndex.asInt, candleState.setValue(CandleBlock.LIT, true))

                    return ItemInteractionResult.sidedSuccess(level.isClientSide())
                }
            }
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult,
    ): InteractionResult {
        val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos)
            ?: return super.useWithoutItem(state, level, pos, player, hitResult)

        val hitIndex = getHitIndex(entity, hitResult)

        if (!hitIndex.isPresent) {
            return super.useWithoutItem(state, level, pos, player, hitResult)
        }

        val candleState =
            entity.candles.get(hitIndex.asInt) ?: return super.useWithoutItem(state, level, pos, player, hitResult)

        entity.removeCandle(hitIndex.asInt)

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS
        }

        val candleDrops = getDrops(candleState, level as ServerLevel, pos, null)

        for (stack in candleDrops) {
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false)
            }
        }

        return InteractionResult.CONSUME
    }

    private fun getHitIndex(blockEntity: CandelabraBlockEntity, hitResult: BlockHitResult): OptionalInt {
        val pos = blockEntity.blockPos

        val index = (0 until candleCount).firstNotNullOfOrNull { index ->
            val aabbs = blockEntity.shape(index)
                .move(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())
                .toAabbs()

            if (aabbs.any { it.inflate(0.0625).contains(hitResult.location) }) {
                OptionalInt.of(index)
            } else {
                null
            }
        } ?: OptionalInt.empty()

        return index
    }

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val pos = pos.below()
        val state = level.getBlockState(pos)

        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.CENTER) && state.isSolid
    }

    override fun onProjectileHit(level: Level, state: BlockState, hit: BlockHitResult, projectile: Projectile) {
        if (level.isClientSide || !projectile.isOnFire) {
            return
        }

        val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, hit.blockPos) ?: return
        val hitIndex = getHitIndex(entity, hit)

        if (hitIndex.isPresent) {
            val state = entity.candles.get(hitIndex.asInt) ?: return

            if (CandleBlock.LIT in state.properties && !state.getValue(CandleBlock.LIT)) {
                entity.setCandle(hitIndex.asInt, state.setValue(CandleBlock.LIT, true))
            }
        }
    }

    override fun onExplosionHit(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        explosion: Explosion,
        dropConsumer: BiConsumer<ItemStack, BlockPos>,
    ) {
        if (explosion.canTriggerBlocks()) {
            val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos)

            if (entity != null) {
                for (index in 0 until candleCount) {
                    val state = entity.candles[index]

                    if (state != null && CandleBlock.LIT in state.properties && state.getValue(CandleBlock.LIT)) {
                        val offset = (entity.offset(index) / 16.0).add(0.0, 0.5, 0.0)

                        entity.setCandle(index, state.setValue(CandleBlock.LIT, false))

                        level.addParticle(
                            ParticleTypes.SMOKE,
                            pos.x.toDouble() + offset.x() + 0.5,
                            pos.y.toDouble() + offset.y(),
                            pos.z.toDouble() + offset.z() + 0.5,
                            0.0,
                            0.1,
                            0.0,
                        )
                    }
                }
            }

            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f)
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos)
        }

        super.onExplosionHit(state, level, pos, explosion, dropConsumer)
    }

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean,
    ) {
        if (!state.`is`(newState.block)) {
            val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos)

            if (entity != null && entity.candles.isNotEmpty()) {
                for (index in 0..<candleCount) {
                    val candle = entity.candles.get(index)

                    if (candle != null) {
                        dropResources(candle, level, pos)
                    }
                }

                entity.candles.clear()
            }

            super.onRemove(state, level, pos, newState, movedByPiston)
        }
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        val entity = WitcheryTileEntities.candelabra.getBlockEntity(level, pos)
            ?: return super.animateTick(state, level, pos, random)

        for ((index, candle) in entity.candles) {
            if (candle == null || CandleBlock.LIT !in candle.properties || !candle.getValue(CandleBlock.LIT)) {
                continue
            }

            val offset = pos.bottomCenter + (entity.offset(index) / 16.0).add(0.0, 0.5, 0.0)

            val chance = random.nextFloat()

            if (chance < 0.3f) {
                level.addParticle(ParticleTypes.SMOKE, offset.x, offset.y, offset.z, 0.0, 0.0, 0.0)

                if (chance < 0.17f) {
                    level.playLocalSound(
                        offset.x + 0.5,
                        offset.y + 0.5,
                        offset.z + 0.5,
                        SoundEvents.CANDLE_AMBIENT,
                        SoundSource.BLOCKS,
                        1.0f + random.nextFloat(),
                        random.nextFloat() * 0.7f + 0.3f,
                        false
                    )
                }
            }

            level.addParticle(ParticleTypes.SMALL_FLAME, offset.x, offset.y, offset.z, 0.0, 0.0, 0.0)
        }
    }

    override fun codec(): MapCodec<out BlockCandelabra> = simpleCodec { BlockCandelabra(it, candleCount) }

    override fun newBlockEntity(
        pos: BlockPos,
        state: BlockState,
    ) = WitcheryTileEntities.candelabra.create(pos, state)

    companion object {
        @JvmField
        internal val BASE_SHAPE: VoxelShape = box(6.0, 0.0, 6.0, 10.0, 1.0, 10.0)
    }
}

class AxisBlockCandelabra(properties: Properties, candleCount: Int) : BlockCandelabra(properties, candleCount) {
    init {
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Z))
    }

    override fun codec(): MapCodec<AxisBlockCandelabra> = simpleCodec { AxisBlockCandelabra(it, candleCount) }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(AXIS, blockPlaceContext.horizontalDirection.axis)

    override fun rotate(state: BlockState, rot: Rotation): BlockState {
        if (rot == Rotation.NONE || rot == Rotation.CLOCKWISE_180) {
            return state
        }

        return state.cycle(AXIS)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(AXIS)
    }

    companion object {
        @JvmField
        val AXIS: EnumProperty<Direction.Axis> = BlockStateProperties.HORIZONTAL_AXIS
    }
}
