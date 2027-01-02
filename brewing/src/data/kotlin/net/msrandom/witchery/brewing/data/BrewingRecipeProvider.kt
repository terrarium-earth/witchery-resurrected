package net.msrandom.witchery.brewing.data

import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.tags.BlockTags
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import java.util.concurrent.CompletableFuture

class BrewingRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : RecipeProvider(output, registries) {
    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        stairBuilder(BrewingBlocks.perpetualIceStairs, Ingredient.of(Blocks.ICE))
            .unlockedBy(getHasName(Blocks.ICE), has(Blocks.ICE))
            .save(recipeOutput)

        slab(recipeOutput, RecipeCategory.BUILDING_BLOCKS, BrewingBlocks.perpetualIceSlab, Blocks.ICE)

        ShapedRecipeBuilder
            .shaped(RecipeCategory.BREWING, BrewingItems.witchesBrewsBook)
            .define('#', Items.BOOK)
            .define('a', Items.INK_SAC)
            .define('b', Items.FEATHER)
            .define('c', Items.DIRT)
            .pattern(" c ")
            .pattern("a#b")
            .unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
            .unlockedBy(getHasName(Items.INK_SAC), has(Items.INK_SAC))
            .unlockedBy(getHasName(Items.FEATHER), has(Items.FEATHER))
            .unlockedBy(
                "created_witch_cauldron",
                ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                    LocationPredicate.Builder.location()
                        .setBlock(
                            BlockPredicate.Builder
                                .block()
                                .of(BlockTags.CAULDRONS)
                        ),
                    ItemPredicate.Builder.item().of(WitcheryGeneralItems.anointingPaste)
                )
            )
            .save(recipeOutput)
    }
}
