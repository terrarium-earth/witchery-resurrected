package net.msrandom.witchery.vampires.data

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.item.VampireItems
import java.util.concurrent.CompletableFuture

class VampiresRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : RecipeProvider(output, registries) {
    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        SimpleCookingRecipeBuilder.smelting(
            Ingredient.of(VampireBlocks.bloodedWool),
            RecipeCategory.MISC,
            VampireItems.wovenCruor,
            0f,
            200,
        ).unlockedBy(getHasName(VampireBlocks.bloodedWool), has(VampireBlocks.bloodedWool)).save(recipeOutput)

        SimpleCookingRecipeBuilder.smelting(
            Ingredient.of(VampireItems.rawMeatyStew),
            RecipeCategory.FOOD,
            VampireItems.meatyStew,
            1f,
            200,
        )
            .unlockedBy(getHasName(VampireItems.rawMeatyStew), has(VampireItems.rawMeatyStew))
            .save(recipeOutput)

        SimpleCookingRecipeBuilder.smoking(
            Ingredient.of(VampireItems.rawMeatyStew),
            RecipeCategory.FOOD,
            VampireItems.meatyStew,
            1f,
            100,
        )
            .unlockedBy(getHasName(VampireItems.rawMeatyStew), has(VampireItems.rawMeatyStew))
            .save(recipeOutput, BuiltInRegistries.ITEM.getKey(VampireItems.meatyStew).withSuffix("_from_smoking"))

        SimpleCookingRecipeBuilder.campfireCooking(
            Ingredient.of(VampireItems.rawMeatyStew),
            RecipeCategory.FOOD,
            VampireItems.meatyStew,
            1f,
            600,
        )
            .unlockedBy(getHasName(VampireItems.rawMeatyStew), has(VampireItems.rawMeatyStew))
            .save(recipeOutput, BuiltInRegistries.ITEM.getKey(VampireItems.meatyStew).withSuffix("_from_campfire_cooking"))

        SmithingTransformRecipeBuilder.smithing(
            Ingredient.of(VampireItems.wovenCruor),
            Ingredient.of(Items.DIAMOND_SWORD),
            Ingredient.of(Items.GOLD_INGOT),
            RecipeCategory.COMBAT,
            VampireItems.sheathedCaneSword,
        )
            .unlocks(getHasName(VampireItems.wovenCruor), has(VampireItems.wovenCruor))
            .save(recipeOutput, BuiltInRegistries.ITEM.getKey(VampireItems.sheathedCaneSword))
    }
}
