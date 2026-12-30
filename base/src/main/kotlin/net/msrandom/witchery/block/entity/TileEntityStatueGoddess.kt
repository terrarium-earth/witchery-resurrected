package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*

class TileEntityStatueGoddess(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.GODDESS_STATUE, pos, state) {
    var ownerUUID: UUID? = null
        private set

    fun setOwner(player: Player) {
        ownerUUID = player.uuid
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        val ownerUUID = ownerUUID
        if (ownerUUID != null) {
            tag.putUUID("Owner", ownerUUID)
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
}
