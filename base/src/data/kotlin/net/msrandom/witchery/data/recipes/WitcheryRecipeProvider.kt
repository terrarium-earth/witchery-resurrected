package net.msrandom.witchery.data.recipes

import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.*
import net.minecraft.tags.ItemTags
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.CookingBookCategory
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.data.WitcheryBlockFamilies
import net.msrandom.witchery.data.tags.KETTLE_BREW_TRAPPED_PLANT_EFFECT
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.recipe.OvenCookingByproduct
import net.msrandom.witchery.recipe.OvenCookingRecipe
import net.msrandom.witchery.recipe.crafting.BindPlantEffectRecipe
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.conditions.ModLoadedCondition
import java.util.concurrent.CompletableFuture


class WitcheryRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) :
    RecipeProvider(output, registries) {
    fun provideDistilleryRecipes(recipeOutput: RecipeOutput) {
        fun makeDistilleryRecipe(primary: ItemLike, secondary: ItemLike?, vararg results: ItemStack) {
            DistilleryRecipeBuilder.addDistilleryRecipes(recipeOutput, primary, secondary, *results)
        }

        makeDistilleryRecipe(
            WitcheryFumeItems.FOUL_FUME,
            WitcheryIngredientItems.QUICKLIME,
            ItemStack(WitcheryIngredientItems.GYPSUM),
            ItemStack(WitcheryFumeItems.VITRIOL_OIL),
            ItemStack(Items.SLIME_BALL)
        )

        makeDistilleryRecipe(
            Items.DIAMOND,
            WitcheryFumeItems.VITRIOL_OIL,
            ItemStack(WitcheryFumeItems.DIAMOND_VAPOR),
            ItemStack(WitcheryFumeItems.DIAMOND_VAPOR),
            ItemStack(WitcheryFumeItems.PURITY_ODOR)
        )

        makeDistilleryRecipe(
            WitcheryFumeItems.DIAMOND_VAPOR,
            Items.GHAST_TEAR,
            ItemStack(WitcheryFumeItems.PURITY_ODOR),
            ItemStack(WitcheryFumeItems.MISFORTUNE_REEK),
            ItemStack(WitcheryFumeItems.FOUL_FUME),
            ItemStack(WitcheryIngredientItems.REFINED_EVIL)
        )

        makeDistilleryRecipe(
            WitcheryBlocks.DEMON_HEART,
            WitcheryFumeItems.DIAMOND_VAPOR,
            ItemStack(WitcheryFumeItems.DEMONIC_BLOOD, 2),
            ItemStack(WitcheryFumeItems.DEMONIC_BLOOD, 2),
            ItemStack(WitcheryIngredientItems.REFINED_EVIL)
        )

        makeDistilleryRecipe(
            Items.BLAZE_POWDER,
            Items.GUNPOWDER,
            ItemStack(Items.GLOWSTONE_DUST),
            ItemStack(Items.GLOWSTONE_DUST),
            ItemStack(WitcheryFumeItems.MISFORTUNE_REEK)
        )

        makeDistilleryRecipe(
            Items.ENDER_PEARL,
            null,
            ItemStack(WitcheryFumeItems.ENDER_DEW, 2),
            ItemStack(WitcheryFumeItems.ENDER_DEW, 2),
            ItemStack(WitcheryFumeItems.ENDER_DEW),
            ItemStack(WitcheryFumeItems.MAGIC_WHIFF)
        )

        makeDistilleryRecipe(
            WitcheryFumeItems.GODDESS_BREATH,
            Items.LAPIS_LAZULI,
            ItemStack(WitcheryFumeItems.GODDESS_TEAR),
            ItemStack(WitcheryFumeItems.MAGIC_WHIFF),
            ItemStack(Items.SLIME_BALL),
            ItemStack(WitcheryFumeItems.FOUL_FUME)
        )

        makeDistilleryRecipe(
            WitcheryBlocks.DEMON_HEART,
            Blocks.NETHERRACK,
            ItemStack(Blocks.SOUL_SAND),
            ItemStack(WitcheryFumeItems.DEMONIC_BLOOD),
            ItemStack(WitcheryFumeItems.DEMONIC_BLOOD)
        )
    }

    fun provideOvenRecipes(recipeOutput: RecipeOutput) {
        fun makeOvenRecipe(sapling: ItemLike, byproduct: Item, suffix: String = "", modId: String? = null) {
            val itemKey = BuiltInRegistries.ITEM.getKey(byproduct)
            val fumeName = modId?.let { "${it}_" } ?: ""
            val id = itemKey.withPrefix("oven/$fumeName").withSuffix(suffix)

            val recipe = OvenCookingRecipe(
                "",
                CookingBookCategory.MISC,
                Ingredient.of(sapling),
                ItemStack(WitcheryIngredientItems.WOOD_ASH),
                0f,
                byproduct = OvenCookingByproduct(ItemStack(byproduct)),
            )

            val saplingKey = sapling.asItem().builtInRegistryHolder().key().location().path

            SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(sapling), RecipeCategory.BREWING, WitcheryIngredientItems.WOOD_ASH, 0f, 200)
                .unlockedBy("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .unlockedBy("has_sapling", has(sapling))
                .save(recipeOutput, WitcheryResurrected.identifier("smelting_wood_ash/$saplingKey"))

            val advancement = recipeOutput
                .advancement()
                .rewards(AdvancementRewards.Builder().addRecipe(id))
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .addCriterion("has_clay_jar", InventoryChangeTrigger.TriggerInstance.hasItems(WitcheryGeneralItems.CLAY_JAR))
                .addCriterion("has_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(sapling))
                .requirements(
                    AdvancementRequirements(
                        listOf(
                            listOf("has_the_recipe", "has_clay_jar"),
                            listOf("has_the_recipe", "has_sapling"),
                        ),
                    ),
                )
                .build(id.withPrefix("recipes/"))

            if (modId == null) {
                recipeOutput.accept(id, recipe, advancement)
            } else {
                recipeOutput.accept(id, recipe, advancement, ModLoadedCondition(modId))
            }
        }

        /*    fun forestryStack(definition: TreeDefinition) = ItemStack(ModuleArboriculture.getItems().sapling).apply {
                // Ideally this would be done via their API, but their API doesn't allow only setting the left part of the chromosome :(
                tag = CompoundTag().apply {
                    put("Genome", CompoundTag().apply {
                        put("Chromosomes", ListTag().apply {
                            add(CompoundTag().apply {
                                val allele = definition.template.first { it is IAlleleSpecies }
                                putString("UID0", allele.uid)
                            })
                        })
                    })
                }
            }*/

        makeOvenRecipe(Blocks.OAK_SAPLING, WitcheryFumeItems.HORNED_ONE_EXHALE)
        makeOvenRecipe(Blocks.DARK_OAK_SAPLING, WitcheryFumeItems.HORNED_ONE_EXHALE, suffix = "_from_dark_oak")
        // makeFumeRecipe(forestryStack(TreeDefinition.Oak), WitcheryFumeItems.HORNED_ONE_EXHALE, Constants.MOD_ID)

        makeOvenRecipe(Blocks.SPRUCE_SAPLING, WitcheryFumeItems.REBIRTH_HINT)
        // makeFumeRecipe(ItemStack(BOPBlocks.sapling_0, 1, BOPTrees.FIR.ordinal), WitcheryFumeItems.REBIRTH_HINT, BiomesOPlenty.MOD_ID)
        // makeFumeRecipe(forestryStack(TreeDefinition.Spruce), WitcheryFumeItems.REBIRTH_HINT, Constants.MOD_ID)

        makeOvenRecipe(Blocks.BIRCH_SAPLING, WitcheryFumeItems.GODDESS_BREATH)
        // fir sapling
        // makeFumeRecipe(forestryStack(TreeDefinition.Birch), WitcheryFumeItems.GODDESS_BREATH, Constants.MOD_ID)*/

        makeOvenRecipe(WitcheryWoodTypes.ROWAN.sapling, WitcheryFumeItems.MAGIC_WHIFF)
        makeOvenRecipe(WitcheryWoodTypes.HAWTHORN.sapling, WitcheryFumeItems.PURITY_ODOR)
        makeOvenRecipe(WitcheryWoodTypes.ALDER.sapling, WitcheryFumeItems.MISFORTUNE_REEK)

        SimpleCookingRecipeBuilder.generic(
            Ingredient.of(ItemTags.LOGS_THAT_BURN),
            RecipeCategory.MISC,
            ItemStack(Items.CHARCOAL),
            0.15F,
            TileEntityWitchesOven.BASELINE_COOK_TIME,
            WitcheryCustomRecipeTypes.ovenCooking.serializer,
            ::OvenCookingRecipe,
        )
            .unlockedBy("has_log", has(ItemTags.LOGS_THAT_BURN))
            .save(recipeOutput, WitcheryResurrected.identifier("oven/charcoal"))
    }

    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        provideOvenRecipes(recipeOutput)
        provideDistilleryRecipes(recipeOutput)

        SimpleCookingRecipeBuilder
            .smelting(
                Ingredient.of(WitcheryGeneralItems.SOFT_CLAY_JAR),
                RecipeCategory.MISC,
                WitcheryGeneralItems.CLAY_JAR,
                0f,
                200
            )
            .unlockedBy("has_soft_clay_jar", has(WitcheryGeneralItems.SOFT_CLAY_JAR))
            .save(recipeOutput)

        SimpleCookingRecipeBuilder
            .smelting(
                Ingredient.of(WitcheryIngredientItems.ODD_PORKCHOP),
                RecipeCategory.FOOD,
                WitcheryIngredientItems.COOKED_ODD_PORKCHOP,
                0f,
                200
            )
            .unlockedBy("has_raw_porkchop", has(WitcheryIngredientItems.ODD_PORKCHOP))
            .save(
                recipeOutput,
                BuiltInRegistries.ITEM.getKey(WitcheryIngredientItems.COOKED_ODD_PORKCHOP).withSuffix("_from_smelting")
            )

        SimpleCookingRecipeBuilder
            .smoking(
                Ingredient.of(WitcheryIngredientItems.ODD_PORKCHOP),
                RecipeCategory.FOOD,
                WitcheryIngredientItems.COOKED_ODD_PORKCHOP,
                0f,
                100
            )
            .unlockedBy("has_raw_porkchop", has(WitcheryIngredientItems.ODD_PORKCHOP))
            .save(
                recipeOutput,
                BuiltInRegistries.ITEM.getKey(WitcheryIngredientItems.COOKED_ODD_PORKCHOP).withSuffix("_from_smoking")
            )

        SimpleCookingRecipeBuilder
            .smelting(
                Ingredient.of(ItemTags.SAPLINGS),
                RecipeCategory.MISC,
                WitcheryIngredientItems.WOOD_ASH.defaultInstance,
                0f,
                200,
            )
            .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
            .save(recipeOutput)

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, WitcheryIngredientItems.ODD_PORKCHOP)
            .requires(WitcheryIngredientItems.mutandis)
            .requires(Items.ROTTEN_FLESH)
            .unlockedBy("has_mutandis", has(WitcheryIngredientItems.mutandis))
            .save(recipeOutput)

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, WitcheryIngredientItems.ODD_PORKCHOP)
            .requires(WitcheryIngredientItems.mutandisExtremis)
            .requires(Items.ROTTEN_FLESH)
            .unlockedBy("has_mutandis", has(WitcheryIngredientItems.mutandisExtremis))
            .save(
                recipeOutput,
                BuiltInRegistries.ITEM.getKey(WitcheryIngredientItems.ODD_PORKCHOP).withPrefix("extremis_")
            )

        for (family in arrayOf(
            WitcheryBlockFamilies.ROWAN,
            WitcheryBlockFamilies.ALDER,
            WitcheryBlockFamilies.HAWTHORN
        )) {
            generateRecipes(recipeOutput, family, FeatureFlags.DEFAULT_FLAGS)
        }

        for (type in arrayOf(
            WitcheryWoodTypes.ROWAN,
            WitcheryWoodTypes.ALDER,
            WitcheryWoodTypes.HAWTHORN,
        )) {
            Tags.Items.STRIPPED_LOGS
            ItemTags.CHERRY_LOGS
            planksFromLogs(recipeOutput, type.planks, type.logsItemTag, 4)
            woodFromLogs(recipeOutput, type.wood, type.log)
            woodFromLogs(recipeOutput, type.strippedWood, type.strippedLog)
            woodenBoat(recipeOutput, type.boat, type.planks)
            chestBoat(recipeOutput, type.chestBoat, type.boat)
            hangingSign(recipeOutput, type.hangingSign, type.strippedLog)
        }

        recipeOutput.accept(
            WitcheryResurrected.identifier("trapped_plant"),
            BindPlantEffectRecipe(
                CraftingBookCategory.MISC,
                ShapedRecipePattern.of(
                    mapOf(
                        'a' to Ingredient.of(WitcheryTags.CAN_BE_TRAPPED_PLANT_ITEM),
                        'c' to Ingredient.of(KETTLE_BREW_TRAPPED_PLANT_EFFECT),
                        'b' to Ingredient.of(Items.STONE_PRESSURE_PLATE),
                    ),
                    "ccc",
                    "bab",
                ),
                'a',
                'c',
                4,
            ),
            null,
        )

        MutandisConversionRecipeBuilder()
            .addMeatType(WitcheryIngredientItems.ODD_PORKCHOP, WitcheryIngredientItems.COOKED_ODD_PORKCHOP).convertsTo(Items.PORKCHOP)
            .addMeatType(Items.PORKCHOP, Items.COOKED_PORKCHOP).convertsTo(Items.BEEF)
            .addMeatType(Items.BEEF, Items.COOKED_BEEF).convertsTo(Items.CHICKEN)
            .addMeatType(Items.CHICKEN, Items.COOKED_CHICKEN).convertsTo(Items.RABBIT)
            .addMeatType(Items.RABBIT, Items.COOKED_RABBIT).convertsTo(Items.MUTTON)
            .addMeatType(Items.MUTTON, Items.COOKED_MUTTON).convertsTo(Items.PORKCHOP)
            .save(recipeOutput)

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.BREWING, WitcheryGeneralItems.anointingPaste)
            .requires(WitcheryBlocks.mandrakeCrop)
            .requires(WitcheryBlocks.snowbellCrop)
            .requires(WitcheryBlocks.belladonnaCrop)
            .requires(WitcheryBlocks.artichokeCrop)
            .unlockedBy(getHasName(WitcheryBlocks.mandrakeCrop), has(WitcheryBlocks.mandrakeCrop))
            .unlockedBy(getHasName(WitcheryBlocks.snowbellCrop), has(WitcheryBlocks.snowbellCrop))
            .unlockedBy(getHasName(WitcheryBlocks.belladonnaCrop), has(WitcheryBlocks.belladonnaCrop))
            .unlockedBy(getHasName(WitcheryBlocks.artichokeCrop), has(WitcheryBlocks.artichokeCrop))
            .save(recipeOutput)
    }
}
