@file:EventBusSubscriber(modid = WitcheryResurrected.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.data

import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.DataGenerator
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.metadata.PackMetadataGenerator
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.wood.WoodFamily
import net.msrandom.witchery.common.AltarPowerEntry
import net.msrandom.witchery.data.client.CustomModelProvider
import net.msrandom.witchery.data.client.WitcheryLanguageProvider
import net.msrandom.witchery.data.loot.*
import net.msrandom.witchery.data.recipes.WitcheryRecipeProvider
import net.msrandom.witchery.data.tags.*
import net.msrandom.witchery.data.trades.MobMerchantInfoProvider
import net.msrandom.witchery.data.trades.bootstrapAnimalTrades
import net.msrandom.witchery.data.trades.bootstrapDemonTrades
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.features.WitcheryFeatureFlags
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.common.data.DataMapProvider
import net.neoforged.neoforge.data.event.GatherDataEvent
import kotlin.streams.asStream

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, ::provideDamageTypes)
            .add(Registries.STRUCTURE, ::provideStructures)
            .add(Registries.STRUCTURE_SET, ::provideStructureSets)
            .add(Rite.REGISTRY, ::provideRites)
            .add(WoodFamily.REGISTRY) {
                provideWoodFamily { id, value ->
                    it.register(ResourceKey.create(WoodFamily.REGISTRY, id), value)
                }
            }
            .add(Registries.CONFIGURED_FEATURE, ::provideConfiguredFeatures)
            .add(PlayerForm.REGISTRY) {}
            .add(CreatureTrait.REGISTRY, CreatureTraitProvider::bootstrap)
            .add(VillagerTrade.REGISTRY) {
                bootstrapAnimalTrades(it)
                bootstrapDemonTrades(it)
            }
    )

    val packOutput = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.addProvider(object : DataMapProvider(packOutput, lookupProvider) {
        override fun gather(provider: HolderLookup.Provider) {
            provideAltarPowerEntries(builder(AltarPowerEntry.DATA_MAP))
        }

        override fun getName() = "Altar Power"
    })

    event.addProvider(AltarArtifactProvider(packOutput, lookupProvider))
    event.addProvider(FamiliarInfoProvider(packOutput, lookupProvider))

    event.generator.addProvider(event.includeClient(), WitcheryLanguageProvider(packOutput, event.modContainer))

    event.addProvider(WitcheryRecipeProvider(packOutput, lookupProvider))

    event.generator.addProvider(event.includeClient(), object : CustomModelProvider(packOutput) {
        override fun provideBlockModels(generators: BlockModelGenerators) =
            net.msrandom.witchery.data.client.provideBlockModels(generators)

        override fun provideItemModels(generators: ItemModelGenerators) =
            net.msrandom.witchery.data.client.provideItemModels(generators)

        override fun requiredBlocks() = (
            WitcheryBlocks.entries.asSequence() +
            WitcheryWoodTypes.blockRegistrar.entries.asSequence()
        ).asStream()
    })

    val blockTags =
        WitcheryBlockTagsProvider(packOutput, lookupProvider, existingFileHelper)

    val itemTags =
        WitcheryItemTagsProvider(packOutput, lookupProvider, blockTags.contentsGetter(), existingFileHelper)

    event.addProvider(blockTags)
    event.addProvider(itemTags)

    event.addProvider(WitcheryGameEventTags(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryArmorMaterialTags(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryEntityTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryTraitTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryFormTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryBiomeTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryDamageTypeTags(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(MobMerchantTradeTagsProvider(packOutput, lookupProvider, existingFileHelper))

    event.addProvider(GameEventVibrationFrequencyProvider(packOutput, lookupProvider))

    event.addProvider(
        LootTableProvider(
            packOutput,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(::WitcheryEntityLootSubProvider, LootContextParamSets.ENTITY),
                LootTableProvider.SubProviderEntry(::WitcheryEntityInjectLootSubProvider, LootContextParamSets.ENTITY),
                LootTableProvider.SubProviderEntry(::WitcheryBlockLootSubProvider, LootContextParamSets.BLOCK),
                LootTableProvider.SubProviderEntry(::WitcheryGrassSeedLootSubProvider, LootContextParamSets.BLOCK),
            ),
            lookupProvider,
        )
    )

    event.addProvider(WitcheryLootModifierProvider(packOutput, lookupProvider))
    event.addProvider(CreatureTraitProvider(packOutput, lookupProvider))
    event.addProvider(HeatSourceProvider(packOutput, lookupProvider))
    event.addProvider(MutandisMutationProvider(packOutput, lookupProvider))
    event.addProvider(MobMerchantInfoProvider(packOutput, lookupProvider))
    event.addProvider(WitcheryCompostablesProvider(packOutput, lookupProvider))

    fun addFeature(id: ResourceLocation, addProviders: DataGenerator.PackGenerator.() -> Unit) {
        val generator = event.generator.getBuiltinDatapack(true, id.namespace, id.path)

        generator.addProvider {
            val descriptionId = ConfigurableFeatureManager.descriptionKey(id)

            PackMetadataGenerator.forFeaturePack(it, descriptionId.asTranslated)
        }

        generator.addProviders()
    }

    addFeature(WitcheryFeatureFlags.STATUE_OF_THE_GODDESS_RECIPE) {
        addProvider {
            object : RecipeProvider(it, lookupProvider) {
                override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
                    val recipeId = BuiltInRegistries.BLOCK.getKey(WitcheryBlocks.STATUE_GODDESS)

                    val advancement = recipeOutput
                        .advancement()
                        .addCriterion("has_demon_heart", has(WitcheryBlocks.DEMON_HEART))
                        .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                        .requirements(AdvancementRequirements.Strategy.AND)
                        .rewards(AdvancementRewards.Builder.recipe(recipeId))
                        .build(recipeId.withPrefix("recipes/misc/"))

                    val pattern = ShapedRecipePattern.of(
                        mapOf(
                            'h' to Ingredient.of(WitcheryBlocks.DEMON_HEART),
                            '#' to Ingredient.of(Blocks.STONE),
                            's' to Ingredient.of(Items.NETHER_STAR),
                        ),
                        "s#s",
                        "shs",
                        "###",
                    )

                    recipeOutput.accept(
                        recipeId,
                        ShapedRecipe(
                            "",
                            CraftingBookCategory.MISC,
                            pattern,
                            WitcheryBlocks.STATUE_GODDESS.asItem().defaultInstance,
                        ),
                        advancement,
                    )
                }
            }
        }
    }

    addFeature(WitcheryFeatureFlags.VOID_BRAMBLE_RECIPE) {
        addProvider {
            object : RecipeProvider(it, lookupProvider) {
                override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
                    val recipeId = BuiltInRegistries.BLOCK.getKey(WitcheryBlocks.VOID_BRAMBLE)

                    val advancement = recipeOutput
                        .advancement()
                        .addCriterion("has_demon_heart", has(WitcheryBlocks.DEMON_HEART))
                        .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                        .requirements(AdvancementRequirements.Strategy.AND)
                        .rewards(AdvancementRewards.Builder.recipe(recipeId))
                        .build(recipeId.withPrefix("recipes/misc/"))

                    val pattern = ShapedRecipePattern.of(
                        mapOf(
                            '#' to Ingredient.of(WitcheryBlocks.ENDER_BRAMBLE),
                            'r' to Ingredient.of(Items.NETHER_STAR),
                            'l' to Ingredient.of(WitcheryFumeItems.LUCK_DROP),
                            'm' to Ingredient.of(WitcheryIngredientItems.mutandisExtremis),
                        ),
                        "lml",
                        "r#r",
                        "lml",
                    )

                    recipeOutput.accept(
                        recipeId,
                        ShapedRecipe(
                            "",
                            CraftingBookCategory.MISC,
                            pattern,
                            WitcheryBlocks.VOID_BRAMBLE.asItem().defaultInstance,
                        ),
                        advancement,
                    )
                }
            }
        }
    }

    addFeature(WitcheryFeatureFlags.ENCHANTED_GOLDEN_APPLE_INFUSION_RITE) {
        addProvider {
            EnchantedGoldenAppleInfusionRiteProvider(it, lookupProvider)
        }
    }
}
