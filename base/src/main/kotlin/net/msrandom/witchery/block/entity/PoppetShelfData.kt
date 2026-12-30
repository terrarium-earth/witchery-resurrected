package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.ContainerHelper
import net.minecraft.world.SimpleContainer
import net.minecraft.world.item.ItemStack
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.attachment.AttachmentSyncHandler
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.attachment.IAttachmentSerializer
import net.neoforged.neoforge.registries.NeoForgeRegistries

object PoppetShelfData : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryResurrected.MOD_ID) {
    const val CONTAINER_SIZE = 9

    private val poppetShelves = register("poppet_shelves") {
        AttachmentType.builder<MutableMap<GlobalPos, SimpleContainer>>(::hashMapOf)
            .serialize(Serializer())
            .sync(SyncHandler())
            .build()
    }

    fun ServerLevel.getPoppetShelfData() =
        getExistingDataOrNull(poppetShelves)

    fun getItem(level: ServerLevel, pos: BlockPos, slot: Int): ItemStack {
        if (slot !in 0..<CONTAINER_SIZE) {
            return ItemStack.EMPTY
        }

        return level
            .server
            .overworld()
            .getExistingDataOrNull(poppetShelves)
            ?.get(GlobalPos.of(level.dimension(), pos))
            ?.getItem(slot)
            ?: ItemStack.EMPTY
    }

    fun removeItem(level: ServerLevel, pos: BlockPos, slot: Int, size: Int): ItemStack {
        val overworld = level
            .server
            .overworld()

        val container = overworld
            .getExistingDataOrNull(poppetShelves)
            ?.get(GlobalPos.of(level.dimension(), pos))
            ?: return ItemStack.EMPTY

        val result = ContainerHelper.removeItem(container.items, slot, size)

        if (!result.isEmpty) {
            overworld.syncData(poppetShelves)
        }

        return result
    }

    fun removeItemNoUpdate(level: ServerLevel, pos: BlockPos, slot: Int): ItemStack {
        val container = level
            .server
            .overworld()
            .getExistingDataOrNull(poppetShelves)
            ?.get(GlobalPos.of(level.dimension(), pos))
            ?: return ItemStack.EMPTY

        return ContainerHelper.takeItem(container.items, slot)
    }

    fun setItem(level: ServerLevel, pos: BlockPos, slot: Int, item: ItemStack) {
        if (slot !in 0..<CONTAINER_SIZE) {
            return
        }

        val overworld = level.server.overworld()

        overworld
            .getData(poppetShelves)
            .computeIfAbsent(GlobalPos.of(level.dimension(), pos)) { SimpleContainer(CONTAINER_SIZE) }
            .setItem(slot, item)

        overworld.syncData(poppetShelves)
    }

    fun clear(level: ServerLevel, pos: BlockPos) {
        val overworld = level.server.overworld()
        val removed = overworld.getPoppetShelfData()?.remove(GlobalPos.of(level.dimension(), pos))

        if (removed != null) {
            overworld.syncData(poppetShelves)
        }
    }

    fun isEmpty(level: ServerLevel, pos: BlockPos) = level
        .server
        .overworld()
        .getExistingDataOrNull(poppetShelves)
        ?.get(GlobalPos.of(level.dimension(), pos))
        ?.isEmpty
        ?: true

    fun getContents(level: ServerLevel, pos: BlockPos): NonNullList<ItemStack> = level
        .server
        .overworld()
        .getExistingDataOrNull(poppetShelves)
        ?.get(GlobalPos.of(level.dimension(), pos))
        ?.items
        ?: NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY)

    fun overrideContents(level: ServerLevel, pos: BlockPos, contents: NonNullList<ItemStack>) {
        val overworld = level.server.overworld()

        overworld.getData(poppetShelves)[GlobalPos.of(level.dimension(), pos)] = SimpleContainer(*contents.toTypedArray())

        overworld.syncData(poppetShelves)
    }

    class SyncHandler : AttachmentSyncHandler<MutableMap<GlobalPos, SimpleContainer>> {
        override fun write(
            registryFriendlyByteBuf: RegistryFriendlyByteBuf,
            shelves: MutableMap<GlobalPos, SimpleContainer>,
            initial: Boolean,
        ) {
            registryFriendlyByteBuf.writeVarInt(shelves.size)

            for ((pos, container) in shelves) {
                var size = 0

                for (i in container.containerSize - 1 downTo 0) {
                    if (!container.getItem(i).isEmpty) {
                        size = i + 1
                        break
                    }
                }

                GlobalPos.STREAM_CODEC.encode(registryFriendlyByteBuf, pos)

                registryFriendlyByteBuf.writeByte(size)

                repeat(size) {
                    val item = container.getItem(it)

                    ItemStack.OPTIONAL_STREAM_CODEC.encode(registryFriendlyByteBuf, item)
                }
            }
        }

        override fun read(
            iAttachmentHolder: IAttachmentHolder,
            registryFriendlyByteBuf: RegistryFriendlyByteBuf,
            existing: MutableMap<GlobalPos, SimpleContainer>?,
        ): MutableMap<GlobalPos, SimpleContainer>? {
            val mapSize = registryFriendlyByteBuf.readVarInt()

            if (mapSize <= 0) {
                return null
            }

            val result = hashMapOf<GlobalPos, SimpleContainer>()

            repeat(mapSize) {
                val pos = GlobalPos.STREAM_CODEC.decode(registryFriendlyByteBuf)

                val container = SimpleContainer(CONTAINER_SIZE)
                val size = registryFriendlyByteBuf.readByte().toInt().coerceAtMost(CONTAINER_SIZE)

                repeat(size) {
                    val item = ItemStack.OPTIONAL_STREAM_CODEC.decode(registryFriendlyByteBuf)

                    container.setItem(it, item)
                }

                result[pos] = container
            }

            return result
        }
    }

    class Serializer : IAttachmentSerializer<ListTag, MutableMap<GlobalPos, SimpleContainer>> {
        override fun read(
            iAttachmentHolder: IAttachmentHolder,
            tag: ListTag,
            provider: HolderLookup.Provider,
        ) = hashMapOf<GlobalPos, SimpleContainer>().apply {
            repeat(tag.size) {
                val compound = tag.getCompound(it)

                val pos = NbtOps.INSTANCE.getMap(compound).flatMap {
                    GlobalPos.MAP_CODEC.decode(NbtOps.INSTANCE, it)
                }.orThrow

                val container = SimpleContainer(9)

                ContainerHelper.loadAllItems(compound, container.items, provider)

                put(pos, container)
            }
        }

        override fun write(
            shelves: MutableMap<GlobalPos, SimpleContainer>,
            provider: HolderLookup.Provider,
        ): ListTag? {
            if (shelves.isEmpty()) {
                return null
            }

            val tag = ListTag()

            for ((key, value) in shelves) {
                tag.add(CompoundTag().apply {
                    val encodedPos: Tag = GlobalPos.MAP_CODEC.encode(key, NbtOps.INSTANCE, NbtOps.INSTANCE.mapBuilder()).build(CompoundTag()).orThrow

                    merge(encodedPos as CompoundTag)
                    ContainerHelper.saveAllItems(this, value.items, provider)
                })
            }

            return tag
        }
    }
}
