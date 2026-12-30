package net.msrandom.witchery.block.entity

import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Unit
import com.mojang.serialization.Codec
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.AxisBlockCandelabra
import net.msrandom.witchery.block.BlockCandelabra
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
class CandelabraBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.candelabra, pos, state) {
    val candles = Int2ObjectArrayMap<BlockState>()

    private val candleShapes = ConcurrentHashMap<Int, VoxelShape>()
    private var fullShape = AtomicReference<VoxelShape?>(null)

    fun setCandle(index: Int, state: BlockState) {
        candles[index] = state
        candleShapes.clear()
        fullShape.store(null)
        setChanged()
    }

    fun removeCandle(index: Int) {
        candles.remove(index)
        candleShapes.clear()
        fullShape.store(null)
        setChanged()
    }

    override fun setChanged() {
        super.setChanged()
        level?.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL)
        level?.updateNeighborsAt(blockPos, blockState.block)
    }

    fun fullShape(): VoxelShape {
        fullShape.load()?.let {
            return it
        }

        var shape = BlockCandelabra.BASE_SHAPE

        for (index in 0 until (blockState.block as BlockCandelabra).candleCount) {
            shape = Shapes.or(shape, shape(index))
        }

        fullShape.store(shape)

        return shape
    }

    fun shape(index: Int): VoxelShape = candleShapes.computeIfAbsent(index) {
        val candleState = candles.get(it)

        val shape = if (candleState == null) {
            BASE_SHAPE
        } else {
            Shapes.or(BASE_SHAPE, candleState.getShape(level!!, blockPos))
        }

        val offset = offset(index)

        shape.move(
            offset.x() / 16.0,
            offset.y() / 16.0,
            offset.z() / 16.0,
        )
    }

    fun offset(candleIndex: Int): Vec3 {
        val axis = if (AxisBlockCandelabra.AXIS in blockState.properties) {
            blockState.getValue(AxisBlockCandelabra.AXIS)
        } else {
            Direction.Axis.Z
        }

        val count = (blockState.block as BlockCandelabra).candleCount

        return offset(candleIndex, count, axis)
    }

    private fun offset(candleIndex: Int, candleCount: Int, axis: Direction.Axis): Vec3 {
        if (candleIndex == 0) {
            return BASE_CANDLE_OFFSET
        }

        val offset = if (candleCount <= 3) {
            OFFSETS_3[candleIndex - 1]
        } else if (candleCount <= 5) {
            OFFSETS_5[candleIndex - 1]
        } else if (candleCount <= 7) {
            OFFSETS_7[candleIndex - 1]
        } else {
            OFFSETS_9[candleIndex - 1]
        }

        return if (axis == Direction.Axis.X) {
            Vec3(offset.y.toDouble(), SIDE_CANDLE_HEIGHT, offset.x.toDouble())
        } else {
            Vec3(offset.x.toDouble(), SIDE_CANDLE_HEIGHT, offset.y.toDouble())
        }
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)

        if (candles.isNotEmpty()) {
            tag.put("Candles", CANDLES_CODEC.encodeStart(NbtOps.INSTANCE, candles).orThrow)
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)

        candles.clear()
        candleShapes.clear()
        fullShape.store(null)

        if (tag.contains("Candles")) {
            candles.putAll(CANDLES_CODEC.parse(NbtOps.INSTANCE, tag.getList("Candles", Tag.TAG_COMPOUND.toInt())).orThrow)
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    companion object {
        private val BASE_CANDLE_OFFSET = Vec3(0.0, 8.0, 0.0)
        private const val SIDE_CANDLE_HEIGHT = 7.0

        private val BASE_SHAPE = Shapes.box(6.5 / 16.0, -1.0 / 16.0, 6.5 / 16.0, 9.5 / 16.0, 0.0, 9.5 / 16.0)

        private val CANDLES_CODEC: Codec<Int2ObjectMap<BlockState>> =
            Codec.either(BlockState.CODEC, Codec.EMPTY.codec())
                .xmap(
                    { either -> either.map(Optional<BlockState>::of) { Optional.empty() } },
                    { optional -> optional
                        .map { state -> Either.left<BlockState, Unit>(state) }
                        .orElseGet { Either.right(Unit.INSTANCE) }
                    }
                )
                .listOf()
                .xmap({ states ->
                    val candles = Int2ObjectArrayMap<BlockState>()

                    states.forEachIndexed { index, optional ->
                        if (optional.isPresent) {
                            candles.put(index, optional.get())
                        }
                    }

                    candles
                }, { candles ->
                    val states = mutableListOf<Optional<BlockState>>()

                    for (entry in candles) {
                        if (states.size <= entry.key) {
                            repeat(entry.key - states.size + 1) {
                                states.add(Optional.empty())
                            }
                        }

                        states[entry.key] = Optional.of(entry.value)
                    }

                    states
                })

        @JvmField
        val OFFSETS_3 = listOf(
            Vec2(6f, 0f),
            Vec2(-6f, 0f),
        )

        @JvmField
        val OFFSETS_5 = listOf(
            Vec2(6f, 0f),
            Vec2(0f, 6f),
            Vec2(-6f, 0f),
            Vec2(0f, -6f),
        )

        @JvmField
        val OFFSETS_7 = listOf(
            Vec2(6f, 0f),
            Vec2(3.25f, 5f),
            Vec2(-3.25f, 5f),
            Vec2(-6f, 0f),
            Vec2(-3.25f, -5f),
            Vec2(3.25f, -5f),
        )

        @JvmField
        val OFFSETS_9 = listOf(
            Vec2(6f, 0f),
            Vec2(4.25f, 4.25f),
            Vec2(0f, 6f),
            Vec2(-4.25f, 4.25f),
            Vec2(-6f, 0f),
            Vec2(-4.25f, -4.25f),
            Vec2(0f, -6f),
            Vec2(4.25f, -4.25f),
        )
    }
}
