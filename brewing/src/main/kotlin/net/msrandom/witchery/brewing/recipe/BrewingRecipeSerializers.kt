package net.msrandom.witchery.brewing.recipe

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object BrewingRecipeSerializers : ContentRegistrar<RecipeSerializer<*>>(Registries.RECIPE_SERIALIZER, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val repairEndlessWater by register("repair_endless_water", RepairEndlessWaterRecipe::Serializer)
}
