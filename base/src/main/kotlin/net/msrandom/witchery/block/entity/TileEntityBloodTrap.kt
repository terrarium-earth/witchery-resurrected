package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.BloodTrapHandler
import net.msrandom.witchery.init.WitcheryTileEntities

class TileEntityBloodTrap(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.bloodTrap, pos, state) {
    val bloodTrapHandler = BloodTrapHandler()

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        bloodTrapHandler.writePlayers(tag)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        bloodTrapHandler.readPlayers(tag)
    }
}
