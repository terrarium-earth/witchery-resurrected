package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.msrandom.witchery.brewing.actions.EffectBrewAction
import net.msrandom.witchery.brewing.actions.effects.BrewEffect
import net.msrandom.witchery.brewing.actions.effects.CustomEffectBrewAction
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
    private val capacityTitle = if (effects.size == 1 && effects.first().second is CustomEffectBrewAction && (effects.first().second as CustomEffectBrewAction).brewEffect.type == BrewEffect.BrewEffectType.RITUAL) {
        null
    } else {
        translationComponent("${BrewingItems.witchesBrewsBook.descriptionId}.capacity_chapter", parent.formatNumber(capacity - 1))
    }

    override val pages: Iterable<Page> = effects.chunked(6).map { CapacityChapterPage(it, capacityTitle) }

    override val subchapters get() = emptyList<Chapter>()

    override val title = capacityTitle ?: effects.first().second.name
}

private class CapacityChapterPage(val effects: List<Pair<Item, EffectBrewAction>>, private val capacityTitle: Component?) : Page {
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

        if (capacityTitle != null) {
            guiGraphics.drawString(
                font,
                capacityTitle.copy().withStyle(ChatFormatting.ITALIC),
                x + font.width(capacityTitle) / 2 + 2,
                y,
                0,
                false
            )
        }

        var y = y + 9

        for ((item, effect) in effects) {
            screen.renderItem(guiGraphics, item.defaultInstance, x, y, mouseX, mouseY)

            val height = font.wordWrapHeight(effect.name, 93)

            y + 3

            guiGraphics.drawWordWrap(font, effect.name, x + 20, y + 3, 93, 0)

            y += 20
        }
    }
}
