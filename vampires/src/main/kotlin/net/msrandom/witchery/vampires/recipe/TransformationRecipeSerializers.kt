package net.msrandom.witchery.vampires.recipe

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue

object TransformationRecipeSerializers : ContentRegistrar<RecipeSerializer<*>>(Registries.RECIPE_SERIALIZER, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val updateVampireBook by register("update_immortals_observations_book", UpdateVampireBookRecipe::Serializer)
}
