package net.msrandom.witchery.client.gui.book

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.KettleRecipe
import net.msrandom.witchery.util.*

class GuiKettleBrewingBook(stack: ItemStack, hand: InteractionHand) : WitcheryGuiDynamicBook(stack, hand) {
    private val recipes = Minecraft.getInstance()
        .level!!
        .recipeManager
        .getAllRecipesFor(WitcheryCustomRecipeTypes.kettle)

    private var time = 0f
    override val lastPage get() = recipes.size

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        time += partialTick
        val xStart = (width - 192) / 2
        if (page == 0) {
            val name = stack.hoverName.copy().withStyle(ChatFormatting.BLACK)

            val height = font.wordWrapHeight(name, 116)

            guiGraphics.drawWordWrap(font, name, xStart + 36, 34, 116, 0)

            guiGraphics.drawWordWrap(
                font,
                translationComponent(stack.descriptionId + ".description", "\n"),
                xStart + 36,
                42 + height,
                116,
                0
            )
        } else {
            guiGraphics.drawWordWrap(font, getDescription(recipes[page - 1]), xStart + 36, 34, 116, 0)
        }
    }

    private fun getDescription(recipe: RecipeHolder<KettleRecipe>): Component {
        val component = "".asComponent
        component.append(
            recipe.value.getResultItem(minecraft!!.level!!.registryAccess()).hoverName.copy()
                .withStyle(ChatFormatting.UNDERLINE)
        )
        component.append("\n\n")

        if (recipe.value.special) {
            component.append(makeDescriptionId("kettle_recipe", recipe.id).asTranslated).append("\n\n")
        }

        for (ingredient in recipe.value.inputs) {
            component.append(">".asComponent.withStyle(ChatFormatting.DARK_GRAY)).append(" ")
            component.append(WitcheryBookUtils.getCurrentName(ingredient, time))
            component.append("\n")
        }

        if (recipe.value.requirements.altarPower > 0.0f) {
            component.append("\n")
            component.append((WitcheryResurrected.MOD_ID + ".book.altar_power").asTranslated.withStyle(ChatFormatting.DARK_GRAY))
            component.append(" ")
            component.append(recipe.value.requirements.altarPower.toString())
        }

        if (recipe.value.heatSources.size() > 0) {
            val names = recipe.value.heatSources.map { { it.value().descriptionId.asTranslated } }

            component.append("\n")
            component.append((WitcheryResurrected.MOD_ID + ".book.heat_source").asTranslated.withStyle(ChatFormatting.DARK_GRAY))
            component.append(" ")
            component.append(WitcheryBookUtils.getCurrentName(names, time))
        }

        return component
    }
}
