package net.msrandom.witchery.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.cauldron.HeatSource
import net.msrandom.witchery.data.tags.HIGH_HEAT_SOURCE
import net.msrandom.witchery.data.tags.LOW_HEAT_SOURCE
import net.msrandom.witchery.data.tags.NORMAL_HEAT_SOURCE
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class HeatSourceProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        builder(HeatSource.DATA_MAP)
            .add(LOW_HEAT_SOURCE, HeatSource(200), false)
            .add(NORMAL_HEAT_SOURCE, HeatSource(100), false)
            .add(HIGH_HEAT_SOURCE, HeatSource(50), false)
    }

    override fun getName() = "Cauldron heat sources"
}
