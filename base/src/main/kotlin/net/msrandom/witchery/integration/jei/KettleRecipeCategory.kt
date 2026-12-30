package net.msrandom.witchery.integration.jei

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.registration.IRecipeRegistration
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.KettleRecipe
import net.msrandom.witchery.util.asTranslated

class KettleRecipeCategory(private val guiHelper: IGuiHelper) : IRecipeCategory<RecipeHolder<KettleRecipe>> {
    companion object {
        private val _recipeType = RecipeType.createFromDeferredVanilla(WitcheryCustomRecipeTypes::kettle)
        val recipeType: RecipeType<RecipeHolder<KettleRecipe>> get() = _recipeType.get()

        fun addRecipes(registration: IRecipeRegistration) = registration.addRecipes(recipeType, Minecraft
            .getInstance()
            .level!!
            .recipeManager
            .getAllRecipesFor(WitcheryCustomRecipeTypes.kettle)
        )
    }

    private val icon = guiHelper.createDrawableItemLike(WitcheryBlocks.KETTLE)

    override fun draw(
        recipe: RecipeHolder<KettleRecipe>,
        recipeSlotsView: IRecipeSlotsView,
        guiGraphics: GuiGraphics,
        mouseX: Double,
        mouseY: Double,
    ) {
        val recipeArrow = guiHelper.recipeArrow

        recipeArrow.draw(guiGraphics, 43, (height - recipeArrow.height) / 2)
    }

    override fun getRecipeType() = Companion.recipeType
    override fun getTitle() = WitcheryBlocks.KETTLE.descriptionId.asTranslated
    override fun getWidth() = 98
    override fun getHeight() = 54
    override fun getIcon(): IDrawable = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: RecipeHolder<KettleRecipe>, focuses: IFocusGroup) {
        builder.setShapeless()

        for (i in 0 until 6) {
            val x = if (i < 3) {
                0
            } else {
                18
            }

            val y = i * 18 % 54

            builder.addInputSlot(x, y).setStandardSlotBackground().addItemStacks(recipe.value.inputs.getOrNull(i)?.items?.toList() ?: emptyList())
        }

        builder.addOutputSlot(76, 18).setOutputSlotBackground().addItemStack(recipe.value.result)
    }
}