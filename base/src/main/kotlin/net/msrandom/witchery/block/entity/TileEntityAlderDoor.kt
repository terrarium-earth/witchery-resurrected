package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcheryTileEntities

class TileEntityAlderDoor(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.ALDER_DOOR, pos, state) {
    var disguiseItem: Item? = null
        private set

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        disguiseItem?.let {
            tag.putString("DisguiseItem", BuiltInRegistries.ITEM.getNonDefaultedKey(it).toString())
        }

        super.saveAdditional(tag, registries)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)

        if (tag.contains("DisguiseItem")) {
            disguiseItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("DisguiseItem")))
        }
    }

    override fun applyImplicitComponents(componentInput: DataComponentInput) {
        super.applyImplicitComponents(componentInput)

        disguiseItem = componentInput.get(WitcheryComponents.itemBinding)
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)

        if (disguiseItem != null) {
            components.set(WitcheryComponents.itemBinding, disguiseItem)
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
}
