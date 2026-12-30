package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*

class TileEntityBarrier(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.BARRIER, pos, state) {
    @JvmField
    var blocksPlayers = false

    private var ownerUUID: UUID? = null

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putBoolean(BLOCKS_PLAYERS_KEY, blocksPlayers)
        ownerUUID?.let { tag.putUUID(OWNER_ID_KEY, it)}
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        blocksPlayers = tag.getBoolean(BLOCKS_PLAYERS_KEY)

        if (tag.hasUUID(OWNER_ID_KEY)) {
            ownerUUID = tag.getUUID(OWNER_ID_KEY)
        }
    }

    fun setOwner(owner: Player?) {
        ownerUUID = owner?.uuid
    }

    fun isOwner(player: Player) = player.uuid == ownerUUID

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveCustomOnly(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    companion object {
        private const val BLOCKS_PLAYERS_KEY = "BlocksPlayers"
        private const val OWNER_ID_KEY = "Owner"
    }
}
