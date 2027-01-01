package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.MutableComponent
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Chapter
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Companion.defaultNumberFormat
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen.Page
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.util.asComponent

class TitlePage : Page {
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

        val title = BrewingItems.witchesBrewsBook
            .description
            .copy()
            .withStyle(ChatFormatting.BOLD)
            .withStyle(ChatFormatting.ITALIC)

        guiGraphics.drawString(font,
            title,
            x + font.width(title) / 2 - 30,
            y,
            0,
            false
        )

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.introduction",
            x,
            y + 12,
            WORD_WRAP,
            0,
        )
    }
}

class TableOfContents(val chapters: List<Chapter>) : Page {
    private fun renderChapters(
        guiGraphics: GuiGraphics,
        font: Font,
        x: Int,
        y: Int,
        depth: Int,
        chapters: List<Chapter>,
        formatNumber: (Int) -> MutableComponent
    ): Int {
        var y = y

        for ((index, chapter) in chapters.withIndex()) {
            val prefix = " ".repeat(depth * 2).asComponent
            val text = prefix.append(formatNumber(index)).append(": ").append(chapter.title)
            guiGraphics.drawString(font, text, x, y, 0, false)

            y += font.lineHeight

            y = renderChapters(guiGraphics, font, x, y, depth + 1, chapter.subchapters, chapter::formatNumber)
        }

        return y
    }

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
        renderChapters(guiGraphics, font, x, y, 0, chapters, ::defaultNumberFormat)
    }
}
