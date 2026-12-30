package net.msrandom.witchery.client.gui.inventory

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.recipebook.GhostRecipe
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.block.entity.TileEntityDistillery
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.recipe.DistilleryRecipe
import kotlin.jvm.optionals.getOrNull

class DistilleryRecipeBookComponent : RecipeBookComponent() {
    override fun setupGhostRecipe(recipe: RecipeHolder<*>, slots: List<Slot>) {
        val registryAccess = minecraft.level!!.registryAccess()

        for (witcheryRecipe in recipeBookPage.lastClickedRecipeCollection!!.recipes) {
            val slot = slots[(witcheryRecipe.value as DistilleryRecipe).slot + 3]
            val resultItem = witcheryRecipe.value.getResultItem(registryAccess)
            ghostRecipe.addIngredient(Ingredient.of(resultItem), slot.x, slot.y)
        }

        ghostRecipe.recipe = recipe

        placeRecipe(menu.gridWidth, menu.gridHeight, menu.resultSlotIndex, recipe, recipe.value.ingredients.iterator(), 0)
    }

    override fun renderGhostRecipe(
        guiGraphics: GuiGraphics,
        leftPos: Int,
        topPos: Int,
        offset: Boolean,
        partialTick: Float,
    ) {
        super.renderGhostRecipe(guiGraphics, leftPos, topPos, offset, partialTick)

        if (ghostRecipe.recipe != null) {
            val recipe = ghostRecipe.recipe!!.value as DistilleryRecipe
            val jarCount = recipe.jars.getOrNull()?.count?.toInt() ?: 0
            val slots = minecraft.player!!.containerMenu.slots
            val jarsSlot = slots[TileEntityDistillery.JARS_SLOT]

            for (witcheryRecipe in recipeBookPage.lastClickedRecipeCollection!!.recipes) {
                val slot = slots[(witcheryRecipe.value as DistilleryRecipe).slot + 3]
                val resultItem = witcheryRecipe.value.getResultItem(minecraft.level!!.registryAccess())

                guiGraphics.renderItemDecorations(minecraft.font, resultItem, slot.x + leftPos, slot.y + topPos)
            }

            // TODO Use jar ingredient
            guiGraphics.renderItemDecorations(
                minecraft.font,
                ItemStack(WitcheryGeneralItems.CLAY_JAR, jarCount),
                jarsSlot.x + leftPos,
                jarsSlot.y + topPos
            )
        }
    }
}
