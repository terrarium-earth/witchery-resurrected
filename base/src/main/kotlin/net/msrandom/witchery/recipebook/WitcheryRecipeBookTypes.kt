package net.msrandom.witchery.recipebook

import net.minecraft.world.inventory.RecipeBookType
import net.msrandom.witchery.util.enums.EnumExtension
import net.msrandom.witchery.util.enums.enumExtension

object WitcheryRecipeBookTypes {
    @EnumExtension([])
    @JvmField
    val DISTILLERY = enumExtension<RecipeBookType>()

    @EnumExtension([])
    @JvmField
    val WITCHES_OVEN = enumExtension<RecipeBookType>()
}
