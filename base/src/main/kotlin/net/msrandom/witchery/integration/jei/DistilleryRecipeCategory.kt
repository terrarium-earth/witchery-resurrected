package net.msrandom.witchery.integration.jei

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
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.gui.inventory.GuiDistillery
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.DistilleryRecipe
import net.msrandom.witchery.util.asTranslated
import kotlin.jvm.optionals.getOrNull

class DistilleryRecipeCategory(guiHelper: IGuiHelper) : IRecipeCategory<DistilleryRecipeCategory.DistillingRecipe> {
    companion object {
        val RECIPE_TYPE: RecipeType<DistillingRecipe> =
            RecipeType.create(WitcheryResurrected.MOD_ID, "distillery", DistillingRecipe::class.java)

        fun addRecipes(registry: IRecipeRegistration) {
            val level = Minecraft.getInstance().level!!

            val recipes = level
                .recipeManager
                .getAllRecipesFor(WitcheryCustomRecipeTypes.distillery)
                .map(RecipeHolder<DistilleryRecipe>::value)

            // TODO We have a choice here,
            //   We either group via the actual DistilleryRecipe::group(what we do in the vanilla recipe book)
            //    (fallible by virtue of datapack devs misusing the group field)
            //   We group by the ingredients(what the block entity inherently does when checking which recipes match)
            //    (fragile because comparing ingredients is not very well-defined)
            //  For now, the choice will be by group as that will work with all properly defined recipes, while grouping by ingredients would not.
            //  But this decision will be revisited.
            val groupedRecipes = recipes
                .groupBy { it.group }
                .values
                .map { it.sortedBy { it.slot } }

            registry.addRecipes(
                RECIPE_TYPE,
                groupedRecipes
                    .map { recipeGroup ->
                        val base = recipeGroup.first()
                        val outputs = recipeGroup.map { it.getResultItem(level.registryAccess()) }

                        DistillingRecipe(
                            base.primaryIngredient,
                            base.secondaryIngredient,
                            base.jars.getOrNull(),
                            outputs,
                        )
                    },
            )
        }
    }

    private val background = guiHelper.createDrawable(GuiDistillery.TEXTURE, 42, 14, 106, 58)
    private val icon = guiHelper.createDrawableItemLike(WitcheryBlocks.DISTILLERY)

    private val bubbles = guiHelper.drawableBuilder(GuiDistillery.TEXTURE, 185, -2, 12, 30)
        .buildAnimated(35, IDrawableAnimated.StartDirection.BOTTOM, false)

    private val arrow = guiHelper.drawableBuilder(GuiDistillery.TEXTURE, 176, 29, 39, 35)
        .buildAnimated(200, IDrawableAnimated.StartDirection.LEFT, false)

    override fun draw(
        recipe: DistillingRecipe,
        recipeSlotsView: IRecipeSlotsView,
        guiGraphics: GuiGraphics,
        mouseX: Double,
        mouseY: Double
    ) {
        background.draw(guiGraphics)

        bubbles.draw(guiGraphics, -2, 2)
        arrow.draw(guiGraphics, 35, 23)
    }

    override fun getRecipeType() = RECIPE_TYPE
    override fun getTitle() = WitcheryBlocks.DISTILLERY.descriptionId.asTranslated
    override fun getWidth() = 106
    override fun getHeight() = 58
    override fun getIcon(): IDrawable? = icon

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: DistillingRecipe, focuses: IFocusGroup) {
        val jarStacks = if (recipe.jars == null) {
            emptyList()
        } else {
            recipe.jars.ingredient.items.map {
                it.copyWithCount(recipe.jars.count.toInt())
            }
        }

        builder.addInputSlot(14, 1).addItemStacks(recipe.primaryIngredient.items.toList())
        builder.addInputSlot(14, 19).addItemStacks(recipe.secondaryIngredient.items.toList())
        builder.addInputSlot(14, 41).addItemStacks(jarStacks)

        val outputs = listOf(
            builder.addOutputSlot(70, 12),
            builder.addOutputSlot(88, 12),
            builder.addOutputSlot(70, 30),
            builder.addOutputSlot(88, 30)
        )

        for ((index, outputBuilder) in outputs.withIndex()) {
            val stack = recipe.outputs.getOrNull(index)

            if (stack != null) {
                outputBuilder.addItemStack(stack)
            }
        }
    }

    data class DistillingRecipe(
        val primaryIngredient: Ingredient,
        val secondaryIngredient: Ingredient,
        val jars: DistilleryRecipe.Jars?,
        val outputs: List<ItemStack>,
    )
}
