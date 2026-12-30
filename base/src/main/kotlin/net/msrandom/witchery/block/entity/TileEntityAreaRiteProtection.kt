package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.*

class TileEntityAreaRiteProtection(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.AREA_RITE_PROTECTION, pos, state) {
    private val killers: MutableSet<UUID> = HashSet()

    var ownerUUID: UUID? = null

    fun addKiller(player: Player) {
        killers.add(player.uuid)
    }

    fun isKiller(player: Player) = killers.contains(player.uuid)

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        if (ownerUUID != null) {
            tag.putUUID("Owner", ownerUUID)
        }
        val nbtKillers = ListTag()
        for (killer in killers) {
            nbtKillers.add(StringTag.valueOf(killer.toString()))
        }
        tag.put("Killers", nbtKillers)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        ownerUUID = if (tag.contains("Owner")) {
            tag.getUUID("Owner")
        } else {
            null
        }

        val killersTag = tag.getList("Killers", 8)
        var i = 0
        val count = killersTag.size
        while (i < count) {
            killers.add(UUID.fromString(killersTag.getString(i)))
            ++i
        }
    }
}
