package net.msrandom.witchery.brewing.client

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.preparedSlot
import net.msrandom.witchery.brewing.client.gui.inventory.GuiLeonardsUrn
import net.msrandom.witchery.brewing.item.BrewBagSlot
import net.msrandom.witchery.brewing.item.BrewBagSlot.Companion.byIndex
import net.msrandom.witchery.brewing.item.BrewingItems.brewBag
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions

object BrewBagSlotRenderer {
    @JvmField
    val LAYER_ID = WitcheryBrewing.identifier("brew_bag")

    private fun drawItem(guiGraphics: GuiGraphics, x: Int, y: Int, stack: ItemStack) {
        val font = IClientItemExtensions.of(stack).getFont(stack, IClientItemExtensions.FontContext.ITEM_COUNT) ?: Minecraft.getInstance().font

        guiGraphics.renderFakeItem(stack, x, y)
        guiGraphics.renderItemDecorations(font, stack, x, y, null)
    }

    private fun drawBrewInSlot(
        guiGraphics: GuiGraphics,
        brew: ItemStack,
        font: Font,
        slot: BrewBagSlot,
        stroke: Int,
        x: Int,
        y: Int,
        textOffsetX: Double,
        textOffsetY: Double,
    ) {
        val prepared = stroke == slot.ordinal

        if (stroke != -1 && !prepared) {
            return
        }

        guiGraphics.blitSprite(GuiLeonardsUrn.SLOT_SPRITE, x - 2, y - 2, 18, 18)

        if (prepared) {
            guiGraphics.fill(x - 1, y - 1, x + 15, y + 15, -0x7F000001)
        }

        if (!brew.isEmpty) {
            val name = brew.hoverName
            val textX = (x + textOffsetX).toInt()
            val textY = (y + textOffsetY).toInt()

            drawItem(guiGraphics, x, y, brew)
            guiGraphics.drawString(font, name, textX, textY, 0x77FFFFFF, true)
        }
    }

    @JvmStatic
    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || player.isSpectator) {
            return
        }

        val bagStack = player.getUseItem()

        if (bagStack.item !== brewBag || player.isShiftKeyDown) {
            return
        }

        val poseStack = guiGraphics.pose()
        val inv = bagStack.get(DataComponents.CONTAINER) ?: ItemContainerContents.EMPTY
        poseStack.pushPose()
        val x: Int = guiGraphics.guiWidth() / 2 - 8
        val y: Int = guiGraphics.guiHeight() / 2 - 8

        val slot = player.preparedSlot()
        val index = slot?.index ?: -1

        for (i in 0..<8) {
            val slot = byIndex(i)

            val brew = if (slot.index >= inv.slots) {
                ItemStack.EMPTY
            } else {
                inv.getStackInSlot(slot.index)
            }

            val font = IClientItemExtensions.of(brew).getFont(brew, IClientItemExtensions.FontContext.SELECTED_ITEM_NAME) ?: Minecraft.getInstance().font

            val width = if (!brew.isEmpty) {
                font.width(brew.hoverName)
            } else {
                0
            }

            val side = i / 4
            val orthogonal = i % 4 == 0

            if (orthogonal) {
                drawBrewInSlot(
                    guiGraphics,
                    brew,
                    font,
                    slot,
                    index,
                    x + slot.x,
                    y + slot.y,
                    width * -0.5,
                    side * 30 - 11.0,
                )
            } else {
                drawBrewInSlot(
                    guiGraphics,
                    brew,
                    font,
                    slot,
                    index,
                    x + slot.x,
                    y + slot.y,
                    side * (-28 - width) + 23.0,
                    6.0,
                )
            }
        }

        poseStack.popPose()
    }
}
