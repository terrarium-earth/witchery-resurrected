package net.msrandom.witchery.integration.jei

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.registration.IRecipeRegistration
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityWitchesOven.Companion.OVEN_COOK_TIME_BOOST
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.recipe.OvenCookingByproduct
import net.msrandom.witchery.util.asTranslated
import kotlin.times

class WitchesOvenRecipeCategory(guiHelper: IGuiHelper) : IRecipeCategory<WitchesOvenRecipeCategory.OvenRecipe> {
    companion object {
        val RECIPE_TYPE: RecipeType<OvenRecipe> =
            RecipeType.create(WitcheryResurrected.MOD_ID, "witches_oven", OvenRecipe::class.java)

        fun addRecipes(registration: IRecipeRegistration) {
            val recipes = mutableListOf<OvenRecipe>()

            val level = Minecraft.getInstance().level!!

            val ovenCookingRecipes = level
                .recipeManager
                .getAllRecipesFor(WitcheryCustomRecipeTypes.ovenCooking)

            val smokingRecipes = level
                .recipeManager
                .getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMOKING)

            val defaultByproduct = OvenCookingByproduct.default

            for (recipe in ovenCookingRecipes) {
                val result = recipe.value.getResultItem(level.registryAccess())

                for (stack in recipe.value.ingredients[0].items) {
                    recipes += OvenRecipe(
                        recipe.value.cookingTime,
                        stack,
                        recipe.value.byproduct.jars,
                        result,
                        recipe.value.byproduct.result,
                    )
                }
            }

            for (holder in smokingRecipes) {
                val recipe = holder.value
                val result = recipe.getResultItem(level.registryAccess())

                for (stack in recipe.ingredients[0].items) {
                    recipes += OvenRecipe(
                        ((recipe.cookingTime * 2f) * (1 - OVEN_COOK_TIME_BOOST)).toInt(),
                        stack,
                        defaultByproduct.jars,
                        result,
                        defaultByproduct.result,
                    )
                }
            }

            registration.addRecipes(RECIPE_TYPE, recipes)
        }
    }

    private val icon = guiHelper.createDrawableItemLike(WitcheryBlocks.WITCHES_OVEN)

    override fun createRecipeExtras(builder: IRecipeExtrasBuilder, recipe: OvenRecipe, focuses: IFocusGroup) {
        val burnTime = if (recipe.burnTime <= 0) {
            200
        } else {
            recipe.burnTime
        }

        builder.addAnimatedRecipeArrow(burnTime).setPosition(50, 20)
        builder.addAnimatedRecipeFlame(300).setPosition(27, 20)
    }

    override fun getRecipeType() = RECIPE_TYPE
    override fun getTitle() = WitcheryBlocks.WITCHES_OVEN.descriptionId.asTranslated
    override fun getWidth() = 107
    override fun getHeight() = 54
    override fun getIcon(): IDrawable? = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: OvenRecipe, focuses: IFocusGroup) {
        builder.addInputSlot(26, 1).setStandardSlotBackground().addItemStack(recipe.ingredient)
        builder.addInputSlot(1, 37).setStandardSlotBackground().addItemStacks(recipe.jar.items.toList())

        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 26, 37).setStandardSlotBackground()

        builder.addOutputSlot(86, 5).setOutputSlotBackground().addItemStack(recipe.result)
        builder.addOutputSlot(86, 37).setStandardSlotBackground().addItemStack(recipe.byproduct)
    }

    data class OvenRecipe(
        val burnTime: Int,
        val ingredient: ItemStack,
        val jar: Ingredient,
        val result: ItemStack,
        val byproduct: ItemStack,
    )
}