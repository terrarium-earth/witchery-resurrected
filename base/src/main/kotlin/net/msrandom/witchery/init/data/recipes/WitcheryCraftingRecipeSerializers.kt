package net.msrandom.witchery.init.data.recipes

import net.minecraft.core.registries.Registries
import net.minecraft.world.item.crafting.RecipeSerializer
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.recipe.crafting.*

object WitcheryCraftingRecipeSerializers : ContentRegistrar<RecipeSerializer<*>>(Registries.RECIPE_SERIALIZER, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val bindTaglock by register("bind_taglock", BindTaglockRecipe::Serializer)

    @JvmStatic
    val impregnatedLeatherRepair by register("impregnated_leather_repair", ImpregnatedLeatherRepairRecipe::Serializer)

    @JvmStatic
    val bindDoor by register("bind_door", BindAlderDoorRecipe::Serializer)

    @JvmStatic
    val bindPlantEffect by register("bind_plant_effect", BindPlantEffectRecipe::Serializer)

    @JvmStatic
    val copyBiomeRecipe by register("copy_biome", CopyBiomeRecipe::Serializer)
}
