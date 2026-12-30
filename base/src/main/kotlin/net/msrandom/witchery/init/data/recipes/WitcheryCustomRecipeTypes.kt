package net.msrandom.witchery.init.data.recipes

import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SimpleCookingSerializer
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.recipe.DistilleryRecipe
import net.msrandom.witchery.recipe.KettleRecipe
import net.msrandom.witchery.recipe.OvenCookingRecipe
import net.msrandom.witchery.recipe.SimpleCauldronRecipe
import net.msrandom.witchery.recipe.WitcheryRecipe
import net.msrandom.witchery.recipe.WitcheryRecipeSerializer
import net.msrandom.witchery.recipe.WitcheryRecipeType
import net.neoforged.neoforge.registries.DeferredHolder

object WitcheryCustomRecipeTypes : ContentRegistrar<RecipeType<*>>(Registries.RECIPE_TYPE, WitcheryResurrected.MOD_ID) {
    val serializerRegistrar = ContentRegistrar(Registries.RECIPE_SERIALIZER, WitcheryResurrected.MOD_ID)

    @JvmStatic
    val distillery by addSerializer("distillery", DistilleryRecipe::Serializer)

    @JvmStatic
    val ovenCooking by addSerializer("oven_cooking", OvenCookingRecipe::Serializer)

    @JvmStatic
    val kettle by addSerializer("kettle", KettleRecipe::Serializer)

    @JvmStatic
    val cauldron: RecipeType<CauldronRecipe> by register("witch_cauldron") {
        RecipeType.simple(WitcheryResurrected.identifier("witch_cauldron"))
    }

    @JvmStatic
    val cauldronSerializer by serializerRegistrar.register("witch_cauldron", SimpleCauldronRecipe::Serializer)

    private fun <T : Recipe<*>> addSerializer(name: String, serializer: () -> WitcheryRecipeSerializer<T>): DeferredHolder<RecipeType<*>, WitcheryRecipeType<T>> {
        val serializerSupplier = serializerRegistrar.register(name, serializer)

        return register(name) { WitcheryRecipeType(serializerSupplier) }
    }
}
