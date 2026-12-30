package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Chapter
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Page
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.recipe.CauldronRecipeInput
import net.msrandom.witchery.util.WitcheryBookUtils
import net.msrandom.witchery.util.asTranslated

class CraftingCharmsChapter(recipes: Collection<List<CauldronRecipe>>) : Chapter, Page {
    override val pages: Iterable<Page> = (sequenceOf(this) + recipes.asSequence().flatMap {
        it.asSequence().chunked(4).map(::RecipePage)
    }).asIterable()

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

private class RecipePage(val recipes: List<CauldronRecipe>) : Page {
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
        var y = y
        val minecraft = Minecraft.getInstance()
        val registries = minecraft.level!!.registryAccess()

        for (recipe in recipes) {
            var x = x

            val items = recipe.ingredients.map {
                val currentItem = when (val item = WitcheryBookUtils.pickTimed(it.items.toList(), screen.time)) {
                    WitcheryBookUtils.TimedState.Empty -> throw UnsupportedOperationException("Empty ingredient in cauldron recipe")
                    is WitcheryBookUtils.TimedState.Solid<ItemStack> -> item.value
                    is WitcheryBookUtils.TimedState.Transitioning<ItemStack> -> item.to
                }

                currentItem
            }

            for (currentItem in items) {
                screen.renderItem(guiGraphics, currentItem, x, y, mouseX, mouseY)
                x += 20
            }

            val input = CauldronRecipeInput(
                recipe.block.defaultBlockState(),
                items,
            )

            val result = recipe.assemble(input, registries)
            screen.renderItem(guiGraphics, result, x + 20, y, mouseX, mouseY)
            guiGraphics.renderItemDecorations(minecraft.font, result.copyWithCount(recipe.stacks), x + 20, y)

            y += 20
        }
    }
}
