@file:EventBusSubscriber(modid = WitcherySymbology.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.symbology.data

import net.msrandom.witchery.symbology.WitcherySymbology
import net.msrandom.witchery.symbology.data.client.SymbologyLanguageProvider
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    val packOutput = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.addProvider(SymbologyAltarArtifactProvider(packOutput, lookupProvider))
    event.addProvider(SymbologyDataMapProvider(packOutput, lookupProvider))
    val blockTagsProvider = event.addProvider(SymbologyBlockTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(SymbologyItemTagsProvider(packOutput, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper))
    event.generator.addProvider(event.includeClient(), SymbologyLanguageProvider(packOutput))
}
