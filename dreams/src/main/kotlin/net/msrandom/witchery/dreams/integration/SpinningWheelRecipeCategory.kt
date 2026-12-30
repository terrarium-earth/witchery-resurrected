package net.msrandom.witchery.dreams.integration

import net.msrandom.witchery.dreams.WitcheryDreams
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.drawable.IDrawableAnimated
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.registration.IRecipeRegistration
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.dreams.SpinningWheelRecipe
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.client.gui.GuiSpinningWheel
import net.msrandom.witchery.util.asTranslated

class SpinningWheelRecipeCategory(guiHelper: IGuiHelper) : IRecipeCategory<RecipeHolder<SpinningWheelRecipe>> {
    companion object {
        private val _recipeType = RecipeType.createFromDeferredVanilla(WitcheryDreams::spinningWheelType)
        val recipeType: RecipeType<RecipeHolder<SpinningWheelRecipe>> get() = _recipeType.get()

        fun addRecipes(registry: IRecipeRegistration) {
            val recipes = Minecraft.getInstance().level?.recipeManager?.getAllRecipesFor(WitcheryDreams.spinningWheelType) ?: emptyList()
            registry.addRecipes(recipeType, recipes)
        }
    }

    private val background = guiHelper.createDrawable(GuiSpinningWheel.TEXTURE, 37, 22, 100, 43)
    private val icon = guiHelper.createDrawableItemLike(DreamBlocks.spinningWheel)
    private val arrow = guiHelper.drawableBuilder(GuiSpinningWheel.TEXTURE, 177, 16, 24, 18).buildAnimated(48, IDrawableAnimated.StartDirection.LEFT, false)

    override fun draw(
        recipe: RecipeHolder<SpinningWheelRecipe>,
        recipeSlotsView: IRecipeSlotsView,
        guiGraphics: GuiGraphics,
        mouseX: Double,
        mouseY: Double
    ) {
        super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY)
        arrow.draw(guiGraphics, 43, 4)
    }

    override fun getRecipeType() = Companion.recipeType
    override fun getTitle() = DreamBlocks.spinningWheel.descriptionId.asTranslated
    override fun getBackground(): IDrawable = background
    override fun getIcon(): IDrawable? = icon

    override fun setRecipe(
        builder: IRecipeLayoutBuilder,
        recipe: RecipeHolder<SpinningWheelRecipe>,
        focuses: IFocusGroup,
    ) {
        builder.addInputSlot(19, 4).addIngredients(recipe.value().fiber)

        for ((index, modifier) in recipe.value().modifiers.withIndex()) {
            builder.addInputSlot(index * 18 + 1, 26).addIngredients(modifier)
        }

        builder.addOutputSlot(79, 5).addItemStack(recipe.value().result)
    }
}
