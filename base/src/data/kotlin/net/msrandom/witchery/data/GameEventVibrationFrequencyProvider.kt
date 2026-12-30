package net.msrandom.witchery.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.init.WitcheryGameEvents
import net.neoforged.neoforge.common.data.DataMapProvider
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps
import net.neoforged.neoforge.registries.datamaps.builtin.VibrationFrequency
import java.util.concurrent.CompletableFuture

class GameEventVibrationFrequencyProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        super.gather(provider)
        builder(NeoForgeDataMaps.VIBRATION_FREQUENCIES)
            .add(
                WitcheryGameEvents.MANDRAKE_SCREAM,
                VibrationFrequency(15),
                false,
            )
    }

    override fun getName() = "Vibration Frequency"
}
