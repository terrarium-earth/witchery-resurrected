package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.util.asTranslated

class CastingRituals : BrewingBookScreen.Chapter, BrewingBookScreen.Page {
    override val pages = listOf(this)
    override val title = "${BrewingItems.witchesBrewsBook.descriptionId}.casting_rituals".asTranslated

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
            "${BrewingItems.witchesBrewsBook.descriptionId}.casting_rituals.description",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}
