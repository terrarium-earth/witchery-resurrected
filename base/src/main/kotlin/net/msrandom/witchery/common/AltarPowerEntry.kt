package net.msrandom.witchery.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.registries.datamaps.DataMapType

data class AltarPowerEntry(
    val power: Int,
    val limit: Int,
) {
    companion object {
        @JvmField
        val CODEC: Codec<AltarPowerEntry> = RecordCodecBuilder.create {
            it.group(
                Codec.INT.fieldOf("power").forGetter(AltarPowerEntry::power),
                Codec.INT.fieldOf("limit").forGetter(AltarPowerEntry::limit),
            ).apply(it, ::AltarPowerEntry)
        }

        @JvmField
        val DATA_MAP: DataMapType<Block, AltarPowerEntry> = DataMapType.builder(
            WitcheryResurrected.identifier("altar_power"),
            Registries.BLOCK,
            CODEC,
        ).build()
    }
}
