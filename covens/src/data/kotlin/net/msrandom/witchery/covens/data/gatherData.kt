@file:EventBusSubscriber(modid = WitcheryCovens.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.util.random.Weight
import net.minecraft.util.valueproviders.ConstantFloat
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.covens.entity.CovenQuest
import net.msrandom.witchery.covens.entity.CovenWitchVariant
import net.msrandom.witchery.init.data.world.FilterEntitiesStructureProcessor
import net.msrandom.witchery.util.asComponent
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.Optional

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ::provideBiomeModifiers)
            .add(Registries.PROCESSOR_LIST) {
                it.register(WITCH_SHACK_PROCESSOR_LIST, StructureProcessorList(listOf(FilterEntitiesStructureProcessor(ConstantFloat.of(0.75f)))))
            }
            .add(Registries.STRUCTURE, ::provideStructures)
            .add(Registries.STRUCTURE_SET, ::overrideBaseStructures)
            .add(CovenQuest.REGISTRY, ::provideCovenQuests)
            .add(CovenWitchVariant.REGISTRY) {
                it.register(CovenWitchVariant.AUGUR, CovenWitchVariant(
                    WitcheryCovens.identifier("entity/coven_witch/augur"),
                    CovenWitchLastNames.LAST_NAMES.map(String::asComponent),
                    Optional.of(CovenWitchVariant.AUGUR_MODEL),
                ))

                it.register(CovenWitchVariant.GRANNY, CovenWitchVariant(
                    WitcheryCovens.identifier("entity/coven_witch/granny"),
                    CovenWitchLastNames.LAST_NAMES.map(String::asComponent),
                    Optional.empty(),
                    Weight.of(3),
                ))

                it.register(CovenWitchVariant.HERMIT, CovenWitchVariant(
                    WitcheryCovens.identifier("entity/coven_witch/hermit"),
                    CovenWitchLastNames.LAST_NAMES.map(String::asComponent),
                    Optional.of(CovenWitchVariant.HERMIT_MODEL),
                ))
            },
        setOf(event.modContainer.modId, WitcheryResurrected.MOD_ID),
    )

    val packOutput = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.addProvider(CovensEntityTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(CovensBiomeTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(CovensStructureTagsProvider(packOutput, lookupProvider, existingFileHelper))

    event.addProvider(CovensStructureTemplatePoolModifierProvider(packOutput, lookupProvider))

    event.addProvider(LootTableProvider(
        packOutput,
        emptySet(),
        listOf(
            LootTableProvider.SubProviderEntry(::CovensChestLootSubProvider, LootContextParamSets.CHEST),
            LootTableProvider.SubProviderEntry(::CovenQuestRewardsLootTableSubProvider, LootContextParamSets.ADVANCEMENT_REWARD)
        ),
        lookupProvider,
    ))
}
