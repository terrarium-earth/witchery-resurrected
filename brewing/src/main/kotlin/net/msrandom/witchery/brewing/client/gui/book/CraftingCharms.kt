package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Chapter
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Page
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.recipe.CauldronRecipeInput
import net.msrandom.witchery.util.WitcheryBookUtils
import net.msrandom.witchery.util.asTranslated

private val ARROW = WitcheryResurrected.identifier("arrow")
private val SLOT = WitcheryResurrected.identifier("slot")

class CraftingCharmsChapter(recipes: Map<String, List<CauldronRecipe>>) : Chapter, Page {
    override val pages: Iterable<Page> = (sequenceOf<Page>(this) + buildList {
        for ((group, recipes) in recipes) {
            add(RecipePage(listOf(group to recipes)))
        }
    }.asSequence()).asIterable()

    override val title: Component
        get() = "${BrewingItems.witchesBrewsBook.descriptionId}.crafting_charms".asTranslated

    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.crafting_charms.description",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}

private class RecipePage(val recipes: List<Pair<String, List<CauldronRecipe>>>) : Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int,
    ) {
        val initialX = x
        var x = x
        var y = y
        val minecraft = Minecraft.getInstance()
        val registries = minecraft.level!!.registryAccess()

        for ((group, groupedRecipes) in recipes) {
            x = initialX

            val groupTranslationKey = "brew_recipe_group.${WitcheryBrewing.MOD_ID}.${group}"
            guiGraphics.drawString(minecraft.font, groupTranslationKey.asTranslated.withStyle(ChatFormatting.BOLD), x, y, 0, false)

            y += minecraft.font.lineHeight

            y += guiGraphics.drawMultilineText(minecraft.font, "$groupTranslationKey.description", x, y, 98, 0)
            y += minecraft.font.lineHeight / 2

            val startY = y

            for (recipe in groupedRecipes) {
                var recipeX = x

                val items = recipe.ingredients.map {
                    val currentItem = when (val item = WitcheryBookUtils.pickTimed(it.items.toList(), screen.time)) {
                        WitcheryBookUtils.TimedState.Empty -> throw UnsupportedOperationException("Empty ingredient in cauldron recipe")
                        is WitcheryBookUtils.TimedState.Solid<ItemStack> -> item.value
                        is WitcheryBookUtils.TimedState.Transitioning<ItemStack> -> item.to
                    }

                    currentItem
                }

                var itemsRendered = 0
                for (currentItem in items) {
                    screen.renderItem(guiGraphics, currentItem, recipeX, y, mouseX, mouseY)
                    recipeX += 20
                    ++itemsRendered

                    if (itemsRendered > 4) {
                        recipeX -= (20 * 3.5).toInt()
                        y += 20
                        itemsRendered = 0
                    }
                }

                val input = CauldronRecipeInput(
                    recipe.block.defaultBlockState(),
                    items,
                )

                guiGraphics.blitSprite(ARROW, recipeX - 6, y + 2, 25, 15)

                val result = recipe.assemble(input, registries)
                screen.renderItem(guiGraphics, result, recipeX + 20, y, mouseX, mouseY)
                guiGraphics.renderItemDecorations(minecraft.font, result.copyWithCount(recipe.stacks), recipeX + 20, y)
                guiGraphics.blitSprite(SLOT, recipeX + 17, y - 3, 22, 22)

                y += 20

                if (y > 150 && items.size == 1) {
                    y = startY
                    x += 22+25+12
                }
            }
        }
    }
}
