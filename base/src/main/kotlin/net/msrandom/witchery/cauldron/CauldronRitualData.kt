package net.msrandom.witchery.cauldron

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps

class CauldronRitualData(val data: RitualBrewData) {
    var stage = 0

    fun save(lookupProvider: HolderLookup.Provider) = CompoundTag().apply {
        putInt("Stage", stage)

        val ops = lookupProvider.createSerializationContext(NbtOps.INSTANCE)
        val data = RITUAL_DATA_CODEC.encode(data, ops, ops.mapBuilder()).build(CompoundTag()).orThrow

        merge(data as CompoundTag)
    }

    companion object {
        private val RITUAL_DATA_CODEC = TriggeredCauldronRitual.REGISTRY
            .byNameCodec()
            .dispatchMap(RitualBrewData::ritual, TriggeredCauldronRitual<*>::codec)

        fun load(tag: CompoundTag, lookupProvider: HolderLookup.Provider): CauldronRitualData {
            val ops = lookupProvider.createSerializationContext(NbtOps.INSTANCE)

            val data = ops.getMap(tag).flatMap {
                RITUAL_DATA_CODEC.decode(ops, it)
            }.orThrow

            return CauldronRitualData(data).apply {
                stage = tag.getInt("Stage")
            }
        }
    }
}
