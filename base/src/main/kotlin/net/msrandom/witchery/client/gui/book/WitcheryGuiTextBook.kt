package net.msrandom.witchery.client.gui.book

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.resources.language.I18n
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asTranslated

abstract class WitcheryGuiTextBook(stack: ItemStack, color: Int) : WitcheryGuiColoredBook(stack, color) {
    protected lateinit var firstPageButton: NavigationButton

    override fun init() {
        clearWidgets()
        val x = (width - 192) / 2
        nextPageButton = NavigationButton(page + 1, x + 125, 16, NEXT_BUTTON_SPRITES)
        previousPageButton = NavigationButton(page - 1, x + 36, 16, BACK_BUTTON_SPRITES)
        firstPageButton = NavigationButton(0, x + 81, 16, HOME_BUTTON_SPRITES)
        addRenderableWidget(nextPageButton)
        addRenderableWidget(previousPageButton)
        addRenderableWidget(firstPageButton)
    }

    companion object {
        const val WORD_WRAP = 113

        private val HOME_BUTTON = WitcheryResurrected.identifier("up_arrow")
        private val HOME_BUTTON_HIGHLIGHTED = WitcheryResurrected.identifier("up_arrow_highlighted")

        private val HOME_BUTTON_SPRITES = WidgetSprites(HOME_BUTTON, HOME_BUTTON, HOME_BUTTON_HIGHLIGHTED)

        /**
         * Allow resourcepacks devs to freely add or remove paragraphs from the translation mappings, by suffixing the keys with an index
         */
        fun GuiGraphics.drawMultilineText(font: Font, translationKey: String, x: Int, y: Int, wrapWidth: Int, color: Int): Int {
            var i = 1
            var offset = 0

            while (true) {
                val key = "$translationKey.$i"

                if (I18n.exists(key)) {
                    val component = key.asTranslated
                    drawWordWrap(font, component, x, y + offset, wrapWidth, color)
                    offset += font.wordWrapHeight(component, wrapWidth)
                } else if (i == 1) {
                    val component = translationKey.asTranslated
                    drawWordWrap(font, component, x, y, wrapWidth, color)
                    return font.wordWrapHeight(component, wrapWidth)
                } else {
                    break
                }

                ++offset
                ++i
            }

            return offset
        }
    }
}
