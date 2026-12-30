package net.msrandom.witchery.mutations.data

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.*
import net.minecraft.tags.TagKey
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.item.AugmentLouseContents
import net.msrandom.witchery.mutations.item.MutationItems
import java.util.concurrent.CompletableFuture

val PARASYTIC_LOUSE_APPLY_AFTER_DAMAGE: TagKey<MobEffect> = TagKey.create(
    Registries.MOB_EFFECT,
    WitcheryMutations.identifier(
        "parasytic_louse_apply_after_damage",
    ),
)

fun standardLouseContentRecipeBuilder(item: ItemLike, count: Int, holderLookup: HolderLookup.Provider): SpecialRecipeBuilder {
    val effects = holderLookup.lookupOrThrow(Registries.MOB_EFFECT)

    return SpecialRecipeBuilder.special {
        AugmentLouseContents(
            it,
            Ingredient.of(item),
            Ingredient.of(Items.POTION), // TODO Add a data component predicate
            count,
            effects.getOrThrow(PARASYTIC_LOUSE_APPLY_AFTER_DAMAGE),
        )
    }
}

class MutationsRecipeProvider(output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>) : RecipeProvider(output, registries) {
    override fun buildRecipes(recipeOutput: RecipeOutput, holderLookup: HolderLookup.Provider) {
        ShapedRecipeBuilder
            .shaped(RecipeCategory.COMBAT, MutationItems.wingedMonkeyFez)
            .pattern(" L ")
            .pattern("X X")
            .define('X', Items.ARMADILLO_SCUTE)
            .define('L', WitcheryIngredientItems.IMPREGNATED_LEATHER)
            .unlockedBy("impregnated_leather", has(WitcheryIngredientItems.IMPREGNATED_LEATHER))
            .unlockedBy("has_scute", has(Items.ARMADILLO_SCUTE))
            .save(recipeOutput, MutationItems.wingedMonkeyFez.builtInRegistryHolder().key().location())

        standardLouseContentRecipeBuilder(MutationItems.parasyticLouse, 1, holderLookup)
            .save(recipeOutput, WitcheryMutations.identifier("add_parasytic_louse_effects"))
    }
}
