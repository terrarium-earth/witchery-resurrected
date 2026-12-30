@file:EventBusSubscriber(modid = WitcheryDreams.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.dreams.data

import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.worldgen.placement.PlacementUtils
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.biome.Climate
import net.minecraft.world.level.biome.MobSpawnSettings
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.placement.BiomeFilter
import net.minecraft.world.level.levelgen.placement.InSquarePlacement
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.minecraft.world.level.levelgen.placement.RarityFilter
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.dreams.NightmareType
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.block.entity.TileEntityDreamWeaver
import net.msrandom.witchery.dreams.data.client.DreamFogColorProvider
import net.msrandom.witchery.dreams.data.client.DreamsAnimationProvider
import net.msrandom.witchery.dreams.data.client.DreamsLanguageProvider
import net.msrandom.witchery.dreams.data.client.DreamsModelProvider
import net.msrandom.witchery.dreams.world.DimensionFilter
import net.msrandom.witchery.dreams.world.SpiritWorldBiomeSourceTarget
import net.msrandom.witchery.dreams.world.SpiritWorldChunkGenerator
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.mutations.MutationPattern
import net.msrandom.witchery.tags.CreatureTrait
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.world.BiomeModifiers
import net.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import net.neoforged.neoforge.registries.holdersets.OrHolderSet
import java.util.*

private val SPIRIT_WORLD_TYPE: ResourceKey<DimensionType> =
    ResourceKey.create(Registries.DIMENSION_TYPE, WitcheryDreams.identifier("spirit_world"))

private val WISPY_COTTON = WitcheryDreams.identifier("wispy_cotton")
private val WISPY_COTTON_CONFIGURED_FEATURE = ResourceKey.create(Registries.CONFIGURED_FEATURE, WISPY_COTTON)
private val WISPY_COTTON_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, WISPY_COTTON)

@JvmField
val ALLOWED_SPIRIT_WORLD_STRUCTURES: TagKey<Structure> =
    TagKey.create(Registries.STRUCTURE, WitcheryDreams.identifier("allowed_in_spirit_world"))

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(MutationPattern.REGISTRY, ::provideMutations)
            .add(NightmareType.REGISTRY, ::provideNightmareTypes)
            .add(CreatureTrait.REGISTRY) {
                it.register(TileEntityDreamWeaver.NIGHT_CREATURE, CreatureTrait())
            }
            .add(Registries.CONFIGURED_FEATURE) {
                it.register(
                    WISPY_COTTON_CONFIGURED_FEATURE,
                    ConfiguredFeature(
                        Feature.NO_BONEMEAL_FLOWER,
                        RandomPatchConfiguration(
                            64,
                            6,
                            2,
                            PlacementUtils.onlyWhenEmpty(
                                Feature.SIMPLE_BLOCK,
                                SimpleBlockConfiguration(
                                    BlockStateProvider.simple(DreamBlocks.wispyCotton),
                                ),
                            ),
                        )
                    )
                )
            }
            .add(Registries.PLACED_FEATURE) {
                val configuredFeatures = it.lookup(Registries.CONFIGURED_FEATURE)

                it.register(
                    WISPY_COTTON_PLACED_FEATURE,
                    PlacedFeature(
                        configuredFeatures.getOrThrow(WISPY_COTTON_CONFIGURED_FEATURE),
                        listOf(
                            DimensionFilter(WitcheryDreams.SPIRIT_WORLD),
                            RarityFilter.onAverageOnceEvery(32),
                            InSquarePlacement.spread(),
                            PlacementUtils.HEIGHTMAP,
                            BiomeFilter.biome(),
                        ),
                    ),
                )
            }
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS) {
                val biomes = it.lookup(Registries.BIOME)
                val placedFeatures = it.lookup(Registries.PLACED_FEATURE)

                it.register(
                    ResourceKey.create(
                        NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                        WitcheryDreams.identifier("features/wispy_cotton"),
                    ),
                    BiomeModifiers.AddFeaturesBiomeModifier(
                        NotHolderSet(null, biomes.getOrThrow(DISALLOWS_WISPY_COTTON)),
                        HolderSet.direct(placedFeatures.getOrThrow(WISPY_COTTON_PLACED_FEATURE)),
                        GenerationStep.Decoration.VEGETAL_DECORATION,
                    )
                )

                it.register(
                    ResourceKey.create(
                        NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                        WitcheryDreams.identifier("spawns/spirit")
                    ),
                    AddSpawnsBiomeModifier.singleSpawn(
                        OrHolderSet(
                            biomes.getOrThrow(Tags.Biomes.IS_BADLANDS),
                            biomes.getOrThrow(Tags.Biomes.IS_FOREST),
                            biomes.getOrThrow(Tags.Biomes.IS_PLAINS),
                            biomes.getOrThrow(Tags.Biomes.IS_MOUNTAIN),
                            biomes.getOrThrow(Tags.Biomes.IS_HILL),
                            biomes.getOrThrow(Tags.Biomes.IS_SWAMP),
                            biomes.getOrThrow(Tags.Biomes.IS_SANDY),
                            biomes.getOrThrow(Tags.Biomes.IS_SNOWY),
                            biomes.getOrThrow(Tags.Biomes.IS_WASTELAND),
                        ),
                        MobSpawnSettings.SpawnerData(WitcheryEntities.wanderingSpirit, 1, 2, 5),
                    ),
                )
            }
            .add(Registries.DIMENSION_TYPE) {
                it.register(
                    SPIRIT_WORLD_TYPE,
                    DimensionType(
                        OptionalLong.empty(),
                        true,
                        false,
                        false,
                        false,
                        1.0,
                        false,
                        false,
                        -64,
                        384,
                        384,
                        BlockTags.INFINIBURN_OVERWORLD,
                        WitcheryDreams.SPIRIT_WORLD_SPECIAL_EFFECTS,
                        0.0F,
                        DimensionType.MonsterSettings(
                            true,
                            true,
                            UniformInt.of(0, 7),
                            0,
                        ),
                    )
                )
            }
            .add(Registries.LEVEL_STEM) {
                val biomes = it.lookup(Registries.BIOME)
                val type = it.lookup(Registries.DIMENSION_TYPE).getOrThrow(SPIRIT_WORLD_TYPE)
                val allowed = it.lookup(Registries.STRUCTURE).getOrThrow(ALLOWED_SPIRIT_WORLD_STRUCTURES)

                val crimsonForest: Holder<Biome> = biomes.getOrThrow(Biomes.CRIMSON_FOREST)
                val netherWastes: Holder<Biome> = biomes.getOrThrow(Biomes.NETHER_WASTES)

                val netherBiomes = Climate.ParameterList(
                    listOf(
                        Pair.of(
                            Climate.parameters(
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.span(0.1f, 0.3f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.point(0.0f),
                                Climate.Parameter.span(-0.1f, 1.0f),
                                0f,
                            ),
                            netherWastes,
                        ),
                        Pair.of(
                            Climate.parameters(
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.point(0.0f),
                                Climate.Parameter.span(-0.1f, 1.0f),
                                0f,
                            ),
                            crimsonForest,
                        ),
                        Pair.of(
                            Climate.parameters(
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.span(0.1f, 0.3f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.point(1.0f),
                                Climate.Parameter.span(-0.1f, 1.0f),
                                0f,
                            ),
                            netherWastes,
                        ),
                        Pair.of(
                            Climate.parameters(
                                Climate.Parameter.span(0.0f, 1.0f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(0.3f, 1.0f),
                                Climate.Parameter.span(-1.0f, 1.0f),
                                Climate.Parameter.point(1.0f),
                                Climate.Parameter.span(-0.1f, 1.0f),
                                0f,
                            ),
                            crimsonForest,
                        )
                    )
                )

                it.register(
                    Registries.levelToLevelStem(WitcheryDreams.SPIRIT_WORLD),
                    LevelStem(
                        type,
                        SpiritWorldChunkGenerator(
                            LevelStem.OVERWORLD,
                            listOf(
                                SpiritWorldBiomeSourceTarget(
                                    LevelStem.NETHER,
                                    mapOf(
                                        Blocks.SOUL_SAND.defaultBlockState() to Blocks.NETHERRACK.defaultBlockState()
                                    ),
                                    netherBiomes,
                                    Blocks.LAVA.defaultBlockState(),
                                ),
                            ),
                            allowed,
                        ),
                    )
                )
            })

    val output = event.generator.packOutput
    val registries = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    val blockTagsProvider = DreamsBlockTagsProvider(output, registries, existingFileHelper)

    val itemTagsProvider = DreamsItemTagsProvider(
        output,
        registries,
        blockTagsProvider.contentsGetter(),
        existingFileHelper
    )

    event.addProvider(DreamsLootTableModifierProvider(output, registries))
    event.addProvider(DreamsRecipeProvider(output, registries))
    event.addProvider(DreamsMutandisMutationProvider(output, registries))
    event.addProvider(DreamsPreservedSpiritWorldAttachmentTagsProvider(output, registries, existingFileHelper))
    event.addProvider(DreamsBiomeTagsProvider(output, registries, existingFileHelper))
    event.addProvider(DreamsEntityTagsProvider(output, registries, existingFileHelper))
    event.addProvider(DreamStructureTagsProvider(output, registries, existingFileHelper))
    event.addProvider(blockTagsProvider)
    event.addProvider(itemTagsProvider)

    event.generator.addProvider(event.includeClient(), DreamFogColorProvider(output, registries))
    event.generator.addProvider(event.includeClient(), DreamsAnimationProvider(output, registries))
    event.generator.addProvider(event.includeClient(), DreamsModelProvider(output))
    event.generator.addProvider(event.includeClient(), DreamsLanguageProvider(output))

    event.addProvider(
        LootTableProvider(
            output,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(::DreamsBlockLootSubProvider, LootContextParamSets.BLOCK),
                LootTableProvider.SubProviderEntry(::DreamsEntityLootSubProvider, LootContextParamSets.ENTITY),
            ),
            registries,
        ),
    )
}
