package net.msrandom.witchery.recipe

import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import java.util.function.Supplier

class WitcheryRecipeType<T : Recipe<*>>(private val serializerSupplier: Supplier<out WitcheryRecipeSerializer<T>>) : RecipeType<T> {
    val serializer
        get() = serializerSupplier.get()
}

interface WitcheryRecipeSerializer<T : Recipe<*>> : RecipeSerializer<T> {
    val type: RecipeType<out Recipe<*>>
        get() = RecipeType.CRAFTING
}
