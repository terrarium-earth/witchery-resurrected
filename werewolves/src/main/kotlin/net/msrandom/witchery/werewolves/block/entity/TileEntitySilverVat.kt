package net.msrandom.witchery.werewolves.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.util.sendBlockUpdated
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import java.util.EnumMap

class TileEntitySilverVat(pos: BlockPos, state: BlockState) : BlockEntity(
    TransformationTileEntities.silverVat,
    pos,
    state
), Container {
    private val lastObservedGoldCount = EnumMap<Direction, Int>(Direction::class.java)
    private var generatedSilver = 0

    override fun getContainerSize() = 1
    override fun isEmpty() = generatedSilver == 0

    fun setLastObservedGoldCount(side: Direction, stackSize: Int) {
        lastObservedGoldCount[side] = stackSize
    }

    fun canGenerateSilver(gold: Int, side: Direction) = gold > lastObservedGoldCount.getOrDefault(side, 0)

    fun generateSilver() {
        if (generatedSilver < maxStackSize) {
            ++generatedSilver
        }
    }

    override fun getItem(slot: Int): ItemStack = if (slot == 0 && generatedSilver > 0) ItemStack(WerewolvesItems.silverDeposits, generatedSilver) else ItemStack.EMPTY

    override fun removeItem(slot: Int, quantity: Int): ItemStack {
        if (slot == 0) {
            if (generatedSilver == 0) {
                return ItemStack.EMPTY
            }
            val i = quantity.coerceAtMost(generatedSilver)
            val stack = ItemStack(WerewolvesItems.silverDeposits, i)
            generatedSilver -= i
            return stack
        }
        return ItemStack.EMPTY
    }

    override fun removeItemNoUpdate(slot: Int): ItemStack {
        if (slot == 0 && generatedSilver > 0) {
            val stack = ItemStack(WerewolvesItems.silverDeposits, generatedSilver)
            generatedSilver = 0
            return stack
        }

        return ItemStack.EMPTY
    }

    override fun setItem(slot: Int, stack: ItemStack) {
        if (slot == 0 && stack.item === WerewolvesItems.silverDeposits) {
            generatedSilver = stack.count
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        generatedSilver = tag.getInt("SilverAmount")
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putInt("SilverAmount", generatedSilver)
    }

    override fun getMaxStackSize() = 64

    override fun setChanged() {
        super.setChanged()
        if (!level!!.isClientSide) {
            sendBlockUpdated(level!!, blockPos)
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveCustomOnly(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    override fun stillValid(player: Player) = blockPos.distToCenterSqr(player.position()) < 64
    override fun startOpen(player: Player) {}
    override fun stopOpen(player: Player) {}
    override fun canPlaceItem(slot: Int, stack: ItemStack) = slot == 0 && stack.item == WerewolvesItems.silverDeposits

    override fun clearContent() {
        generatedSilver = 0
    }
}
