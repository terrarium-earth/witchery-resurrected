package net.msrandom.witchery.client.gui.medallion

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated

class GuiDropdownSelector<T>(x: Int, y: Int, width: Int, height: Int, val selections: List<Pair<Component, T>>, onSelect: (T?) -> Unit) : Button(x, y, width, height, "".asComponent, {
}, DEFAULT_NARRATION) {
    companion object {
        private val OPTION = WitcheryResurrected.identifier("dropdown_option")
        private val SELECTED = WitcheryResurrected.identifier("dropdown_selected")
        private val OUTLINE = WitcheryResurrected.identifier("dropdown_outline")

        private val DEFAULT_VALUE = "gui.medallion.text.none".asTranslated to null
    }

    var open = false
    var selected: T? = null

    override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        var currentY = y

        fun drawOption(selection: Pair<Component, T?>) {
            val sprite = if (selected == selection.second) {
                SELECTED
            } else {
                OPTION
            }

            guiGraphics.blitSprite(sprite, x + 1, currentY + 1, width - 2, height - 2)
            guiGraphics.drawString(Minecraft.getInstance().font, selection.first, x + 2, currentY + 2, 0, false)
            currentY += height - 2
        }

        guiGraphics.setColor(1f, 1f, 1f, 1f)

        val currentSelection = if (selected == null) {
            DEFAULT_VALUE
        } else {
            selections.first { it.second == selected }
        }

        drawOption(currentSelection)

        if (open) {
            guiGraphics.blitSprite(OUTLINE, x, y, width, height)

            drawOption(DEFAULT_VALUE)
            selections.forEach(::drawOption)
        }
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val actualHeight = height

        val logicalHeight = if (open) {
            (actualHeight - 2) * (selections.size + 2) + 1
        } else {
            actualHeight
        }

        height = logicalHeight
        val result = super.mouseClicked(mouseX, mouseY, button)
        height = actualHeight
        return result
    }
}
