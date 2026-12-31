package net.msrandom.witchery.brewing.client

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.brewing.item.ComponentPouchItem
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.sqrt

class ClientPouchTooltip(component: ComponentPouchItem.PouchTooltipComponent) : ClientTooltipComponent {
    private val contents = component.container
    private val selectedSlot = component.selectedSlot

    override fun getHeight(): Int {
        return this.backgroundHeight() + MARGIN_Y
    }

    override fun getWidth(font: Font): Int {
        return this.backgroundWidth()
    }

    private fun backgroundWidth(): Int {
        return this.gridSizeX() * SLOT_SIZE_X + 2
    }

    private fun backgroundHeight(): Int {
        return this.gridSizeY() * SLOT_SIZE_Y
    }

    override fun renderImage(font: Font, x: Int, y: Int, guiGraphics: GuiGraphics) {
        val gridSizeX = this.gridSizeX()
        val gridSizeY = this.gridSizeY()
        guiGraphics.blitSprite(BACKGROUND_SPRITE, x, y, this.backgroundWidth(), this.backgroundHeight())
        var index = 0

        for (slotY in 0..<gridSizeY) {
            for (slotX in 0..<gridSizeX) {
                val itemX: Int = x + slotX * SLOT_SIZE_X + 1
                val itemY: Int = y + slotY * SLOT_SIZE_Y + 1
                this.renderSlot(itemX, itemY, index++, guiGraphics, font)
            }
        }
    }

    private fun renderSlot(x: Int, y: Int, itemIndex: Int, guiGraphics: GuiGraphics, font: Font) {
        if (itemIndex >= this.contents.slots) {
            return
        }

        val stack = this.contents.getStackInSlot(itemIndex)
        guiGraphics.blitSprite(SLOT, x, y, 0, SLOT_SIZE_X, SLOT_SIZE_Y)
        guiGraphics.renderItem(stack, x + 1, y + 1, itemIndex)
        guiGraphics.renderItemDecorations(font, stack, x + 1, y + 1)
        if (itemIndex == selectedSlot) {
            AbstractContainerScreen.renderSlotHighlight(guiGraphics, x + 1, y + 1, 0)
        }
    }

    private fun gridSizeX(): Int {
        return ceil(sqrt(this.contents.slots.toDouble())).toInt()
    }

    private fun gridSizeY(): Int {
        return ceil((this.contents.slots.toDouble()) / this.gridSizeX().toDouble()).toInt()
    }

    companion object {
        private val SLOT = ResourceLocation.withDefaultNamespace("container/bundle/slot")
        private val BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/background")
        private const val MARGIN_Y = 4
        private const val SLOT_SIZE_X = 18
        private const val SLOT_SIZE_Y = 20
    }
}
