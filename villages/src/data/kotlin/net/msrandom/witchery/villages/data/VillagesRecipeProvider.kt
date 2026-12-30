package net.msrandom.witchery.villages.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.villages.block.VillageBlocks
import java.util.concurrent.CompletableFuture

class VillagesRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : RecipeProvider(output, registries) {
    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        for (stockade in VillageBlocks.stockades.values) {
            ShapedRecipeBuilder
                .shaped(RecipeCategory.BUILDING_BLOCKS, ItemStack(stockade, 9))
                .pattern(" w ")
                .pattern("wfw")
                .pattern("www")
                .define('f', WitcheryFumeItems.HORNED_ONE_EXHALE)
                .define('w', stockade.base)
                .unlockedBy("has_exhale", has(WitcheryFumeItems.HORNED_ONE_EXHALE))
                .save(recipeOutput)
        }
    }
}
