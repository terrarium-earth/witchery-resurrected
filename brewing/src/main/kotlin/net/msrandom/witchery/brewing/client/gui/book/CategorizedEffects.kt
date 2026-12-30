package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.Item
import net.msrandom.witchery.brewing.actions.EffectBrewAction
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Chapter
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Page
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent

class CategorizedEffects(effects: List<Pair<Item, EffectBrewAction>>) : Chapter, Page {
    override val pages = listOf(this)

    override val subchapters: List<Chapter> = effects
        .groupBy { it.second.capacityRequired }
        .asSequence()
        .sortedBy { it.key }
        .map { (capacity, effects) ->
            CapacityChapter(this, capacity, effects)
        }
        .toList()

    override val title = "${BrewingItems.witchesBrewsBook.descriptionId}.catagorized_effects".asTranslated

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
        guiGraphics.drawMultilineText(font, "${BrewingItems.witchesBrewsBook.descriptionId}.catagorized_effects.description", x, y, WORD_WRAP, 0)
    }

    override fun formatNumber(number: Int) = if (number == 0) {
        "${BrewingItems.witchesBrewsBook.descriptionId}.capacity_chapter.first".asTranslated
    } else {
        "potion.potency.$number".asTranslated
    }
}

private class CapacityChapter(parent: CategorizedEffects, capacity: Int, effects: List<Pair<Item, EffectBrewAction>>) : Chapter {
    override val pages: Iterable<Page> = effects.chunked(6).map(::CapacityChapterPage)

    override val subchapters get() = emptyList<Chapter>()

    override val title = if (effects.size == 1) {
        effects.first().second.name
    } else {
        translationComponent("${BrewingItems.witchesBrewsBook.descriptionId}.capacity_chapter", parent.formatNumber(capacity - 1))
    }
}

private class CapacityChapterPage(val effects: List<Pair<Item, EffectBrewAction>>) : Page {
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
        val font = Minecraft.getInstance().font
        var y = y

        for ((item, effect) in effects) {
            screen.renderItem(guiGraphics, item.defaultInstance, x, y, mouseX, mouseY)
            guiGraphics.drawString(font, effect.name, x + 20, y, 0, false)
            y += 20
        }
    }
}
