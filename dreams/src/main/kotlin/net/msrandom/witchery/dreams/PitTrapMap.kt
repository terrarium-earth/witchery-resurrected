package net.msrandom.witchery.dreams

import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.util.Unit
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.block.ChunkPosValue
import net.msrandom.witchery.block.ChunkPosValue.Companion.get
import net.msrandom.witchery.block.ChunkPosValue.Companion.remove
import net.msrandom.witchery.block.ChunkPosValue.Companion.set
import net.msrandom.witchery.util.getValue
import net.neoforged.neoforge.attachment.AttachmentSyncHandler
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.registries.NeoForgeRegistries

object PitTrapMap {
    val attachmentTypeRegistrar = ContentRegistrar(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryDreams.MOD_ID)

    private val traps by attachmentTypeRegistrar.register("pit_traps") {
        ChunkPosValue.attachmentType(Unit.CODEC).sync(object : AttachmentSyncHandler<Int2ObjectMap<Unit>> {
            override fun write(
                registryFriendlyByteBuf: RegistryFriendlyByteBuf,
                map: Int2ObjectMap<Unit>,
                initial: Boolean,
            ) {
                registryFriendlyByteBuf.writeVarInt(map.size)

                if (map.isEmpty()) {
                    return
                }

                val iterator = map.keys.intIterator()
                while (iterator.hasNext()) {
                    registryFriendlyByteBuf.writeVarInt(iterator.nextInt())
                }
            }

            override fun read(
                chunk: IAttachmentHolder,
                registryFriendlyByteBuf: RegistryFriendlyByteBuf,
                original: Int2ObjectMap<Unit>?
            ): Int2ObjectMap<Unit> {
                val size = registryFriendlyByteBuf.readVarInt()
                val map = Int2ObjectOpenHashMap<Unit>(size)

                if (size == 0) {
                    return map
                }

                repeat(size) {
                    map[registryFriendlyByteBuf.readVarInt()] = Unit.INSTANCE
                }

                return map
            }
        }).build()
    }

    fun getNewCollisionShape(level: BlockGetter, pos: BlockPos): VoxelShape? {
        if (level !is LevelReader) {
            return null
        }

        if (traps[level, pos] == null) {
            return null
        }

        return Shapes.empty()
    }

    fun onBlockPlaced(level: LevelReader, pos: BlockPos, stack: ItemStack) {
        if (stack.has(WitcheryDreams.pitTrap)) {
            traps[level, pos] = Unit.INSTANCE
        }
    }

    fun reset(level: LevelReader, pos: BlockPos) {
        traps.remove(level, pos)
    }

    fun handleDrops(
        level: Level,
        pos: BlockPos,
        drops: List<ItemEntity>,
    ) {
        if (traps[level, pos] == null) {
            return
        }

        for (entity in drops) {
            if (entity.item.item is BlockItem) {
                entity.item.set(WitcheryDreams.pitTrap, Unit.INSTANCE)
            }
        }
    }
}
