package net.msrandom.witchery.integration.jei

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.registration.IRecipeRegistration
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.util.asTranslated

class CauldronRecipeCategory(guiHelper: IGuiHelper) : IRecipeCategory<RecipeHolder<CauldronRecipe>> {
    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/gui/cauldron_screen.png")

        private val _recipeType = RecipeType.createFromDeferredVanilla(WitcheryCustomRecipeTypes::cauldron)

        val recipeType: RecipeType<RecipeHolder<CauldronRecipe>> get() = _recipeType.get()

        @JvmField
        val TYPE: RecipeType<RecipeHolder<CauldronRecipe>> = RecipeType.createFromVanilla(WitcheryCustomRecipeTypes.cauldron)

        fun addRecipes(registry: IRecipeRegistration) {
            Minecraft.getInstance().level?.let { world ->
                registry.addRecipes(recipeType, world.recipeManager.getAllRecipesFor(WitcheryCustomRecipeTypes.cauldron))
            }
        }
    }

    private val background = guiHelper.createDrawable(TEXTURE, 0, 0, 123, 48)
    private val icon = guiHelper.createDrawableItemStack(ItemStack(WitcheryBlocks.fluidCauldron))

    override fun getRecipeType() = Companion.recipeType
    override fun getTitle(): Component = WitcheryBlocks.fluidCauldron.descriptionId.asTranslated
    override fun getBackground(): IDrawable = background
    override fun getIcon(): IDrawable? = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: RecipeHolder<CauldronRecipe>, focuses: IFocusGroup) {
        val minecraft = Minecraft.getInstance()
        val registryAccess = minecraft.level!!.registryAccess()

        builder.addOutputSlot(108, 26).addItemStack(recipe.value().getResultItem(registryAccess))

        for ((index, ingredient) in recipe.value().ingredients.withIndex()) {
            builder.addInputSlot(index * 18 - 2, 0).addItemStacks(ingredient.items.toList())
        }
    }
}
