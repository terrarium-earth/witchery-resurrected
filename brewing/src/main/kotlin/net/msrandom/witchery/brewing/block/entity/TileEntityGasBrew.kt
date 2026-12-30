package net.msrandom.witchery.brewing.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.world.entity.Entity
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.SplashBrewData

class TileEntityGasBrew(pos: BlockPos, state: BlockState) : TileEntityFluidBrew<TileEntityGasBrew>(BrewingTileEntities.gasBrew, pos, state) {
    override val lifetime get() = 120

    var expansion = 0
        private set

    override fun setData(brewData: SplashBrewData, thrower: Entity?) {
        super.setData(brewData, thrower)
        expansion = (brewData.extent + 4).coerceAtMost(10)
    }

    override fun copy(from: TileEntityGasBrew) {
        super.copy(from)
        expansion = from.expansion
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putInt("Expansion", expansion)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        expansion = tag.getInt("Expansion")
    }
}
