package net.msrandom.witchery.recipe

import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeInput

abstract class WitcheryRecipe<I : RecipeInput>(private val serializer: WitcheryRecipeSerializer<*>) : Recipe<I> {
    override fun getType() = serializer.type
    override fun getSerializer() = serializer
}
