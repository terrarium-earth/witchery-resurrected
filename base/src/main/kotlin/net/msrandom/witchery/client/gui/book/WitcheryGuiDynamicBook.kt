package net.msrandom.witchery.client.gui.book

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.network.book.PacketSyncDynamicBook
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent
import java.util.*

abstract class WitcheryGuiDynamicBook(stack: ItemStack, protected val hand: InteractionHand, double: Boolean = false) : WitcheryGuiColoredBook(stack, double = double) {
    override var page = getPage(stack)

    protected abstract val lastPage: Int

    override fun init() {
        super.init()
        clearWidgets()

        val x = (width - 192) / 2
        if (double) {
            nextPageButton = NavigationButton(page + 1, x + 180, 156, NEXT_BUTTON_SPRITES)
            previousPageButton = NavigationButton(page - 1, x + 110, 156, BACK_BUTTON_SPRITES)
        } else {
            nextPageButton = NavigationButton(page + 1, x + 120, 156, NEXT_BUTTON_SPRITES)
            previousPageButton = NavigationButton(page - 1, x + 38, 156, BACK_BUTTON_SPRITES)
        }

        nextPageButton.visible = page < lastPage
        previousPageButton.visible = page > 0

        arrayOf(
            object : Button(width / 2 - 100, 196, 200, 20, "gui.done".asTranslated, {
                minecraft!!.setScreen(null)
            }, DEFAULT_NARRATION) {},
            nextPageButton,
            previousPageButton
        ).forEach(::addRenderableWidget)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        val pageIndicator = translationComponent("book.pageIndicator", page + 1, lastPage + 1)
        val i = font.width(pageIndicator)
        guiGraphics.drawString(font, pageIndicator, (width - 192) / 2 - i + if (double) 208 else 148, 18, 0, false)
    }

    override fun removed() {
        super.removed()
        sendToServer(PacketSyncDynamicBook(hand, page))
    }

    protected open fun getPage(stack: ItemStack): Int = stack.getOrDefault(WitcheryComponents.page, 0)
}
