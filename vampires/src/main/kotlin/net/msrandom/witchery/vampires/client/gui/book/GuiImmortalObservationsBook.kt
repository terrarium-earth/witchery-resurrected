package net.msrandom.witchery.vampires.client.gui.book

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent
import net.msrandom.witchery.vampires.item.ItemImmortalObservationsBook
import net.msrandom.witchery.vampires.item.VampireComponents
import net.msrandom.witchery.vampires.network.PacketSyncImmortalObservationsBook

class GuiImmortalObservationsBook(stack: ItemStack, private val hand: InteractionHand) : WitcheryGuiTextBook(stack, 0xA80000) {
    companion object {
        val RITUAL_TEXTURE = WitcheryVampires.identifier("vampire_ritual")
        val CAGE_TEXTURE = WitcheryVampires.identifier("vampire_cage")
    }

    override var page: Int = stack.getOrDefault(WitcheryComponents.page, 0)

    override fun init() {
        super.init()

        val bookLevel = stack.getOrDefault(VampireComponents.level, 0)

        nextPageButton.visible = page < ItemImmortalObservationsBook.maxPage(bookLevel)
        previousPageButton.visible = page > 0
        firstPageButton.visible = previousPageButton.visible
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        val xStart = (width - bookWidth) / 2 + 35

        when (page) {
            0 -> {
                val title = stack.descriptionId.asTranslated.withStyle(ChatFormatting.ITALIC)
                val offset = font.wordWrapHeight(title, WORD_WRAP)
                guiGraphics.drawWordWrap(font, title, xStart, 32, WORD_WRAP, 0xAA0000)
                guiGraphics.drawMultilineText(font, "${stack.descriptionId}.tip", xStart, font.lineHeight + offset + 26, WORD_WRAP, 0xAA0000)
            }
            3 -> {
                val baseHeight = 32
                val offset = guiGraphics.drawMultilineText(font, "${stack.descriptionId}.page_$page", xStart, baseHeight, WORD_WRAP, 0xAA0000)
                guiGraphics.setColor(1f, 1f, 1f, 1f)
                guiGraphics.blitSprite(RITUAL_TEXTURE, xStart + 23, baseHeight + offset + 13, 64, 64)
            }
            13 -> {
                guiGraphics.setColor(1f, 1f, 1f, 1f)
                guiGraphics.blitSprite(CAGE_TEXTURE, xStart + 23, 64, 64, 64)
                guiGraphics.drawMultilineText(font, "${stack.descriptionId}.page_$page", xStart, 32, WORD_WRAP, 0xAA0000)
            }
            else -> {
                guiGraphics.drawMultilineText(font, "${stack.descriptionId}.page_$page", xStart, 32, WORD_WRAP, 0xAA0000)
            }
        }
    }

    override fun removed() {
        super.removed()
        sendToServer(PacketSyncImmortalObservationsBook(hand, page))
    }
}
