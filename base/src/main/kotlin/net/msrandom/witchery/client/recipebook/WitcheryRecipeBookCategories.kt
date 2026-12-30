package net.msrandom.witchery.client.recipebook

import net.minecraft.client.RecipeBookCategories
import net.minecraft.world.item.Items
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.enums.EnumExtension
import net.msrandom.witchery.util.enums.enumExtension
import java.util.function.Supplier

object WitcheryRecipeBookCategories {
    @EnumExtension([Supplier::class])
    @JvmField
    val DISTILLERY =
        enumExtension<RecipeBookCategories>(Supplier { listOf(WitcheryIngredientItems.GYPSUM.defaultInstance) })

    @EnumExtension([Supplier::class])
    @JvmField
    val OVEN_SEARCH = enumExtension<RecipeBookCategories>(Supplier { listOf(Items.COMPASS.defaultInstance) })

    @EnumExtension([Supplier::class])
    @JvmField
    val OVEN_COOKING =
        enumExtension<RecipeBookCategories>(Supplier { listOf(WitcheryIngredientItems.WOOD_ASH.defaultInstance) })

    @JvmStatic
    val baseOvenCategories
        get() = listOf(
            OVEN_COOKING.value,
            RecipeBookCategories.SMOKER_FOOD,
        )

    @JvmStatic
    val allOvenCategories
        get() = listOf(OVEN_SEARCH.value) + baseOvenCategories
}
