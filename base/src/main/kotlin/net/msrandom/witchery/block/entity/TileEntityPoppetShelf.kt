package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.Container
import net.minecraft.world.ContainerHelper
import net.minecraft.world.MenuProvider
import net.minecraft.world.Nameable
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.item.ItemPoppet
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.sendBlockUpdated

class TileEntityPoppetShelf(pos: BlockPos, state: BlockState) : BaseContainerBlockEntity(WitcheryTileEntities.POPPET_SHELF, pos, state) {
    private val clientItems = NonNullList.withSize(containerSize, ItemStack.EMPTY)

    override fun getContainerSize() = PoppetShelfData.CONTAINER_SIZE

    override fun isEmpty(): Boolean {
        if (level == null || level!!.isClientSide) {
            return clientItems.all { it.isEmpty }
        }

        return PoppetShelfData.isEmpty(level!! as ServerLevel, blockPos)
    }

    override fun getItem(slot: Int): ItemStack {
        if (level == null || level!!.isClientSide) {
            return clientItems.getOrElse(slot) { ItemStack.EMPTY }
        }

        return PoppetShelfData.getItem(level!! as ServerLevel, blockPos, slot)
    }

    override fun removeItem(slot: Int, size: Int): ItemStack {
        val stack = PoppetShelfData.removeItem(level!! as ServerLevel, blockPos, slot, size)

        sendBlockUpdated(level!!, blockPos)

        return stack
    }

    override fun removeItemNoUpdate(slot: Int): ItemStack {
        return PoppetShelfData.removeItemNoUpdate(level!! as ServerLevel, blockPos, slot)
    }

    override fun setItem(slot: Int, stack: ItemStack) {
        PoppetShelfData.setItem(level!! as ServerLevel, blockPos, slot, stack)
        sendBlockUpdated(level!!, blockPos)
    }

    override fun getDefaultName() = blockState.block.descriptionId.asTranslated

    override fun getItems(): NonNullList<ItemStack> {
        if (level == null || level!!.isClientSide) {
            return clientItems
        }

        return PoppetShelfData.getContents(level!! as ServerLevel, blockPos)
    }

    override fun setItems(items: NonNullList<ItemStack>) = PoppetShelfData.overrideContents(level!! as ServerLevel, blockPos, items)

    override fun getMaxStackSize() = 1

    override fun stillValid(player: Player): Boolean {
        return this.level!!.getBlockEntity(blockPos) === this && blockPos.distToCenterSqr(player.position()) <= 64.0
    }

    override fun startOpen(player: Player) {}
    override fun stopOpen(player: Player) {}

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
        return !stack.isEmpty && stack.item is ItemPoppet // TODO Tag
    }

    override fun clearContent() {
        PoppetShelfData.clear(level!! as ServerLevel, blockPos)
    }

    override fun createMenu(containerId: Int, inventory: Inventory) =
        ChestMenu(MenuType.GENERIC_9x1, containerId, inventory, this, 1)

    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag {
        return super.getUpdateTag(registries).apply {
            ContainerHelper.saveAllItems(this, getItems(), registries)
        }
    }

    override fun onDataPacket(
        net: Connection,
        pkt: ClientboundBlockEntityDataPacket,
        lookupProvider: HolderLookup.Provider
    ) {
        handleUpdateTag(pkt.tag, lookupProvider)
    }

    override fun handleUpdateTag(tag: CompoundTag, lookupProvider: HolderLookup.Provider) {
        clientItems.clear()
        ContainerHelper.loadAllItems(tag, clientItems, lookupProvider)
    }
}
