@file:EventBusSubscriber(modid = WitcheryMutations.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.mutations.data

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.util.random.Weight
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.mutations.MutationPattern
import net.msrandom.witchery.mutations.WitcheryPlayerForms
import net.msrandom.witchery.mutations.block.BlockCritterSnare
import net.msrandom.witchery.mutations.data.client.MutationsAnimationProvider
import net.msrandom.witchery.mutations.data.client.MutationsLanguageProvider
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.mutations.entity.WingedMonkey
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import java.util.Optional
import java.util.concurrent.CompletableFuture

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(MutationPattern.REGISTRY, ::provideMutations)
            .add(PlayerForm.REGISTRY) {
                it.register(WitcheryPlayerForms.NEWT, PlayerForm(Optional.of(MutationEntities.newt.builtInRegistryHolder())))
            }
            .add(CreatureTrait.REGISTRY) {
                it.register(BlockCritterSnare.CAN_BE_ENSNARED, CreatureTrait())
            }
            .add(Owl.Variant.REGISTRY) {
                fun register(key: ResourceKey<Owl.Variant>, weight: Int) = it.register(
                    key,
                    Owl.Variant(
                        key.location().withPrefix("entity/owl/"),
                        Weight.of(weight)
                    )
                )

                val albinoKey = ResourceKey.create(Owl.Variant.REGISTRY, WitcheryMutations.identifier("albino"))
                val blackKey = ResourceKey.create(Owl.Variant.REGISTRY, WitcheryMutations.identifier("black"))

                register(Owl.Variant.DEFAULT, 66)
                register(blackKey, 33)
                register(albinoKey, 1)
            }
            .add(WingedMonkey.Variant.REGISTRY) {
                fun register(key: ResourceKey<Owl.Variant>, weight: Int) = it.register(
                    key,
                    Owl.Variant(
                        key.location().withPrefix("entity/winged_monkey/"),
                        Weight.of(weight)
                    )
                )

                val albinoKey = ResourceKey.create(WingedMonkey.Variant.REGISTRY, WitcheryMutations.identifier("albino"))

                register(WingedMonkey.Variant.DEFAULT, 99)
                register(albinoKey, 1)
            }
    )

    val packOutput = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.generator.addProvider(event.includeClient(), MutationsAnimationProvider(packOutput, lookupProvider))
    event.generator.addProvider(event.includeClient(), MutationsLanguageProvider(packOutput))

    event.addProvider(MutationCreatureTraitPredicateProvider(packOutput, lookupProvider))
    event.addProvider(MutationFamiliarInfoProvider(packOutput, lookupProvider))

    event.addProvider(WitcheryMutationEntityTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(MutationMobEffectTagsProvider(packOutput, lookupProvider, existingFileHelper))

    val blockTags = event.addProvider(MutationsBlockTagsProvider(packOutput, lookupProvider, existingFileHelper))

    event.addProvider(
        WitcheryMutationItemTagsProvider(
            packOutput,
            lookupProvider,
            blockTags.contentsGetter(),
            existingFileHelper,
        )
    )

    event.addProvider(LootTableProvider(
        packOutput,
        emptySet(),
        listOf(
            LootTableProvider.SubProviderEntry(::WitcheryMutationEntityLootSubProvider, LootContextParamSets.ENTITY),
            LootTableProvider.SubProviderEntry(::MutationsBlockLootSubProvider, LootContextParamSets.BLOCK),
        ),
        lookupProvider,
    ))

    event.addProvider(MutationsRecipeProvider(packOutput, lookupProvider))
}
