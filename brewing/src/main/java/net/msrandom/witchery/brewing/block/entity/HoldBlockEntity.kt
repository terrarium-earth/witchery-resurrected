package net.msrandom.witchery.brewing.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities.hold

class HoldBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(hold, pos, state) {
    private var saved: BlockState? = null

    fun saveBlock(timeoutTicks: Int, block: BlockState?) {
        this.saved = block
        getLevel()!!.scheduleTick(blockPos, blockState.block, timeoutTicks)
    }

    fun heldBlock() = saved

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)

        if (this.saved != null) {
            tag.put("Block", NbtUtils.writeBlockState(saved))
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)

        if (tag.contains("Block")) {
            this.saved = NbtUtils.readBlockState(
                registries.asGetterLookup().lookupOrThrow(Registries.BLOCK),
                tag.getCompound("Block")
            )
        }
    }
}
