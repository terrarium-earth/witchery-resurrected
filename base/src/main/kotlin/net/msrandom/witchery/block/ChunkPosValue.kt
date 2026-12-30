package net.msrandom.witchery.block

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.neoforged.bus.api.Event
import net.neoforged.neoforge.attachment.AttachmentType

data class ChunkPosValue<T : Any>(val compressedPos: Int, val value: T) {
    companion object {
        private val Y_BITS = BlockPos.PACKED_Y_LENGTH
        private val X_BITS = Mth.log2(SectionPos.SECTION_SIZE)
        private val Z_BITS = X_BITS

        private const val X_MASK = SectionPos.SECTION_SIZE - 1
        private val Y_MASK = (1 shl Y_BITS) - 1
        private const val Z_MASK = SectionPos.SECTION_SIZE - 1

        private const val Y_OFFSET = 0
        private val X_OFFSET = Y_BITS
        private val Z_OFFSET = X_OFFSET + X_BITS

        @JvmStatic
        fun <T : Any> codec(valueCodec: Codec<T>): Codec<ChunkPosValue<T>> = RecordCodecBuilder.create {
            it.group(
                Codec.intRange(0, compressPos(X_MASK, Y_MASK, Z_MASK)).fieldOf("Pos").forGetter(ChunkPosValue<T>::compressedPos),
                valueCodec.fieldOf("Value").forGetter(ChunkPosValue<T>::value),
            ).apply(it, ::ChunkPosValue)
        }

        @JvmStatic
        fun <T : Any> attachmentType(valueCodec: Codec<T>): AttachmentType.Builder<Int2ObjectMap<T>> {
            val codec: Codec<Int2ObjectMap<T>> = codec(valueCodec)
                .listOf()
                .xmap({ list ->
                    Int2ObjectOpenHashMap<T>().apply {
                        for ((compressedPos, value) in list) {
                            put(compressedPos, value)
                        }
                    }
                }, {
                    it.int2ObjectEntrySet().map { entry ->
                        ChunkPosValue(entry.intKey, entry.value)
                    }
                })

            return AttachmentType.builder<Int2ObjectMap<T>>(::Int2ObjectOpenHashMap).serialize(codec)
        }

        private fun emptyChunk(level: LevelReader, pos: BlockPos) =
            level.getChunk(
                SectionPos.blockToSectionCoord(pos.x),
                SectionPos.blockToSectionCoord(pos.z),
                ChunkStatus.EMPTY,
                false,
            )

        fun <T> AttachmentType<Int2ObjectMap<T>>.remove(level: LevelReader, pos: BlockPos) {
            val chunk = emptyChunk(level, pos) ?: return
            val data = chunk.getExistingDataOrNull(this) ?: return

            if (data.remove(compressPos(pos)) != null) {
                chunk.isUnsaved = true
                chunk.syncData(this)
            }
        }

        fun <T> AttachmentType<Int2ObjectMap<T>>.pop(level: LevelReader, pos: BlockPos): T? {
            val chunk = emptyChunk(level, pos)
            val data = chunk?.getExistingDataOrNull(this) ?: return null
            val compressedPos = compressPos(pos)
            val value = data[compressedPos] ?: return null

            if (data.remove(compressedPos) != null) {
                chunk.isUnsaved = true
                chunk.syncData(this)
            }

            return value
        }

        operator fun <T> AttachmentType<Int2ObjectMap<T>>.set(level: LevelReader, pos: BlockPos, value: T) {
            val chunk = level.getChunk(pos)

            chunk.getData(this).put(compressPos(pos), value)
            chunk.isUnsaved = true
            chunk.syncData(this)
        }

        operator fun <T> AttachmentType<Int2ObjectMap<T>>.get(level: LevelReader, pos: BlockPos) = emptyChunk(level, pos)
            ?.getExistingDataOrNull(this)
            ?.get(compressPos(pos))

        private fun compressAxis(value: Int, mask: Int, offset: Int) = (value and mask) shl offset

        fun compressPos(x: Int, y: Int, z: Int) =
            compressAxis(x, X_MASK, X_OFFSET) or
                    compressAxis(y, Y_MASK, Y_OFFSET) or
                    compressAxis(z, Z_MASK, Z_OFFSET)

        fun compressPos(pos: BlockPos) = compressPos(pos.x, pos.y, pos.z)
    }
}

class BlockPlacedEvent(
    val state: BlockState,
    val level: Level,
    val pos: BlockPos,
    val oldState: BlockState,
) : Event()

class BlockRemovedEvent(val level: Level, val pos: BlockPos, val state: BlockState) : Event()

class SetBlockDataEvent(
    val pos: BlockPos,
    val level: Level,
    val player: Player?,
    val stack: ItemStack,
    val state: BlockState,
) : Event()
