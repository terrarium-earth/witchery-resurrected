package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.data.recipes.DistilleryRecipeBuilder
import net.msrandom.witchery.dreams.PitTrapCauldronRecipe
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.data.standardLouseContentRecipeBuilder
import net.msrandom.witchery.mutations.item.MutationItems
import java.util.Optional
import java.util.concurrent.CompletableFuture

class DreamsRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : RecipeProvider(output, registries) {
    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        DistilleryRecipeBuilder.addDistilleryRecipes(
            recipeOutput,
            DreamItems.flowingSpiritBrew,
            WitcheryFumeItems.VITRIOL_OIL,
            ItemStack(DreamItems.focusedWill),
            ItemStack(DreamItems.condensedFear),
            ItemStack(DreamItems.hollowTearsBrew, 4),
            ItemStack(DreamItems.hollowTearsBrew, 4),
            jars = 2,
        )

        SimpleCookingRecipeBuilder
            .smelting(
                Ingredient.of(DreamItems.goldenThread),
                RecipeCategory.MISC,
                Items.GOLD_NUGGET,
                0f,
                200
            )
            .unlockedBy(getHasName(DreamItems.goldenThread), has(DreamItems.goldenThread))
            .save(
                recipeOutput,
                BuiltInRegistries.ITEM.getNonDefaultedKey(DreamItems.goldenThread).withPrefix("${getItemName(Items.GOLD_NUGGET)}_from_"),
            )

        recipeOutput.accept(
            WitcheryDreams.identifier("pit_trap"),
            PitTrapCauldronRecipe(
                Optional.empty(),
                WitcheryBlocks.fluidCauldron,
                listOf(Ingredient.of(WitcheryIngredientItems.MANDRAKE_ROOT)),
                Ingredient.of(DreamItems.tormentedTwine),
                Ingredient.of(CAN_BE_PIT_TRAP),
            ),
            null,
        )

        standardLouseContentRecipeBuilder(DreamItems.bitingBelt, 2, holderLookup)
            .save(recipeOutput, WitcheryMutations.identifier("add_biting_belt_effects"))
    }
}
