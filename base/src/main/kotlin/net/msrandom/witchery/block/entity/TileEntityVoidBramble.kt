package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*

class TileEntityVoidBramble(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.VOID_BRAMBLE, pos, state) {
    var ownerUUID: UUID? = null
        private set

    fun setOwner(player: Player) {
        ownerUUID = player.uuid
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        val owner = ownerUUID
        if (owner != null) {
            tag.putUUID("Owner", owner)
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        ownerUUID = if (tag.contains("Owner")) {
            tag.getUUID("Owner")
        } else {
            null
        }
    }

    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveCustomOnly(registries)
}
