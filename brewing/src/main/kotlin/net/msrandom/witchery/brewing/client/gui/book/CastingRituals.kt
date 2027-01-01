package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.util.asTranslated

class CastingRitualsPage(val index: Int) : BrewingBookScreen.Page {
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
            "${BrewingItems.witchesBrewsBook.descriptionId}.casting_rituals.${index + 1}.description",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}

class CastingRituals : BrewingBookScreen.Chapter {
    override val pages = (0..<5).map(::CastingRitualsPage)
    override val title = "${BrewingItems.witchesBrewsBook.descriptionId}.casting_rituals".asTranslated

}
