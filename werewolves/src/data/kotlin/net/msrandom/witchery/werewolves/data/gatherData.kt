@file:EventBusSubscriber(modid = WitcheryWerewolves.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.werewolves.data

import net.minecraft.core.HolderLookup
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.metadata.PackMetadataGenerator
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.ItemTags
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Items
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.biome.MobSpawnSettings
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.werewolves.block.BlockBeartrap
import net.msrandom.witchery.werewolves.data.loot.WerewolvesBlockLootSubProvider
import net.msrandom.witchery.werewolves.data.loot.WerewolvesEntityInjectLootSubProvider
import net.msrandom.witchery.werewolves.data.loot.WerewolvesEntityLootSubProvider
import net.msrandom.witchery.werewolves.data.loot.WerewolvesGrassSeedLootSubProvider
import net.msrandom.witchery.werewolves.data.loot.WerewolvesLootModifierProvider
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.Optional
import java.util.concurrent.CompletableFuture

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS) {
                val biomes = it.lookup(Registries.BIOME)

                it.register(
                    ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, WitcheryWerewolves.identifier("spawns/hellhound")),
                    AddSpawnsBiomeModifier.singleSpawn(
                        HolderSet.direct(biomes.getOrThrow(Biomes.NETHER_WASTES)),
                        MobSpawnSettings.SpawnerData(WerewolvesEntities.hellhound, 20, 1, 3),
                    ),
                )

                it.register(
                    ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, WitcheryWerewolves.identifier("spawns/soul_sand_valley_hellhound")),
                    AddSpawnsBiomeModifier.singleSpawn(
                        HolderSet.direct(biomes.getOrThrow(Biomes.SOUL_SAND_VALLEY)),
                        MobSpawnSettings.SpawnerData(WerewolvesEntities.hellhound, 30, 1, 3),
                    ),
                )
            }
            .add(Registries.DAMAGE_TYPE) {
                it.register(BlockBeartrap.DAMAGE_TYPE, DamageType("beartrap", 0.1F))
            }
            .add(PlayerForm.REGISTRY) {
                it.register(WerewolvesPlayerForms.WOLF, PlayerForm(Optional.of(EntityType.WOLF.builtInRegistryHolder())))
                it.register(WerewolvesPlayerForms.WOLFMAN, PlayerForm(Optional.of(WerewolvesEntities.werewolf.builtInRegistryHolder())))
            }
            .add(CreatureTrait.REGISTRY) {
                it.register(WitcheryWerewolves.LYCANTHROPE, CreatureTrait())
                it.register(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE, CreatureTrait())
            }
    )

    val output = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    val blockTags = WerewolvesBlockTagsProvider(output, lookupProvider, existingFileHelper)
    val itemTags = WerewolvesItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper)

    event.addProvider(blockTags)
    event.addProvider(itemTags)
    event.addProvider(WerewolvesEntityTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(WerewolvesDamageTypeTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(WerewolvesPlayerFormTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(WerewolvesPlayerTraitTagsProvider(output, lookupProvider, existingFileHelper))

    event.addProvider(
        LootTableProvider(
            output,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(::WerewolvesEntityLootSubProvider, LootContextParamSets.ENTITY),
                LootTableProvider.SubProviderEntry(
                    ::WerewolvesEntityInjectLootSubProvider,
                    LootContextParamSets.ENTITY,
                ),
                LootTableProvider.SubProviderEntry(::WerewolvesGrassSeedLootSubProvider, LootContextParamSets.BLOCK),
                LootTableProvider.SubProviderEntry(::WerewolvesBlockLootSubProvider, LootContextParamSets.BLOCK),
            ),
            lookupProvider,
        )
    )

    event.addProvider(WerewolvesLootModifierProvider(output, lookupProvider))
    event.addProvider(WerewolfCreatureTraitPredicateProvider(output, lookupProvider))
    event.addProvider(WerewolvesStatProvider(output, lookupProvider))

    event.addProvider(WerewolfVariantProvider(output, lookupProvider))

    val wolfArmorEnchantsProvider = event.generator.getBuiltinDatapack(true, WitcheryWerewolves.WOLF_ARMOR_ENCHANTS.namespace, WitcheryWerewolves.WOLF_ARMOR_ENCHANTS.path)

    wolfArmorEnchantsProvider.addProvider {
        val descriptionId = ConfigurableFeatureManager.descriptionKey(WitcheryWerewolves.WOLF_ARMOR_ENCHANTS)

        PackMetadataGenerator.forFeaturePack(it, descriptionId.asTranslated)
    }

    wolfArmorEnchantsProvider.addProvider { output ->
        object : ItemTagsProvider(output, lookupProvider, CompletableFuture.completedFuture(TagLookup.empty()),
            WitcheryWerewolves.MOD_ID, existingFileHelper) {
            override fun addTags(provider: HolderLookup.Provider) {
                tag(ItemTags.CHEST_ARMOR_ENCHANTABLE).add(Items.WOLF_ARMOR)
            }
        }
    }
}
