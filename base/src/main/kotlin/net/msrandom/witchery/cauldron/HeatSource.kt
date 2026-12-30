package net.msrandom.witchery.cauldron

import com.mojang.serialization.MapCodec
import net.minecraft.core.registries.Registries
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.registries.datamaps.DataMapType

data class HeatSource(val boilTicks: Int) {
    companion object {
        val CODEC: MapCodec<HeatSource> = ExtraCodecs.NON_NEGATIVE_INT.fieldOf("boil_ticks").xmap(::HeatSource, HeatSource::boilTicks)

        @JvmField
        val DATA_MAP: DataMapType<Block, HeatSource> = DataMapType
            .builder(WitcheryResurrected.identifier("heat_source"), Registries.BLOCK, CODEC.codec())
            .build()
    }
}
