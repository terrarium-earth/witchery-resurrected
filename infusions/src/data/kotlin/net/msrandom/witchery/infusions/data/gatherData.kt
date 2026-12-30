@file:EventBusSubscriber(modid = WitcheryInfusions.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.infusions.data

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.infusions.data.tags.WitcheryInfusionsDamageTypeTagProvider
import net.msrandom.witchery.infusions.data.tags.WitcheryInfusionsItemTagsProvider
import net.msrandom.witchery.infusions.rite.RiteEffectInfusePlayers
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import java.util.concurrent.CompletableFuture

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(RegistrySetBuilder().add(Registries.DAMAGE_TYPE) {
        it.register(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE, DamageType("magic", 0f))
    })

    val output = event.generator.packOutput
    val lookupProvider = event.lookupProvider // Have to get lookup provider *after* registering custom registry entries
    val existingFileHelper = event.existingFileHelper

    val itemTagsProvider = WitcheryInfusionsItemTagsProvider(
        output,
        lookupProvider,
        CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()),
        existingFileHelper,
    )

    event.addProvider(itemTagsProvider)
    event.addProvider(WitcheryInfusionsDamageTypeTagProvider(output, lookupProvider, existingFileHelper))

    event.addProvider(
        LootTableProvider(
            output,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(
                    ::WitcheryInfusionsEntityLootInjectProvider,
                    LootContextParamSets.ENTITY,
                )
            ),
            lookupProvider,
        )
    )

    event.addProvider(WitcheryInfusionsLootModifierProvider(output, lookupProvider))
    event.addProvider(WitcheryInfusionsDataMapProvider(output, lookupProvider))

    event.generator.addProvider(event.includeClient(), InfusionsLanguageProvider(output))
}
