package net.msrandom.witchery.client.gui

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityAltar
import java.text.DecimalFormat

class GuiAltar(private val tileEntity: TileEntityAltar) : Screen(tileEntity.blockState.block.name) {
    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        this.renderBackground(guiGraphics, mouseY, mouseY, partialTick)

        val recharge = FORMAT.format(tileEntity.rechargeScale)
        val power = "${tileEntity.power} / ${tileEntity.getMaxPower()} (x$recharge)"
        val posX = (width - SIZE_OF_TEXTURE_X) / 2
        val posY = (height - SIZE_OF_TEXTURE_Y) / 2

        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        guiGraphics.blit(TEXTURE, posX, posY, 0, 0, SIZE_OF_TEXTURE_X, SIZE_OF_TEXTURE_Y)
        guiGraphics.drawCenteredString(font, title, width / 2, height / 2 - 20, 0xFFFFFF)
        guiGraphics.drawCenteredString(font, power, width / 2, height / 2, 0xFFFFFF)
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (minecraft!!.options.keyInventory.isActiveAndMatches(InputConstants.Type.KEYSYM.getOrCreate(keyCode))) {
            onClose()
            return true
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/gui/altar.png")
        private val FORMAT = DecimalFormat("0.##")
        private const val SIZE_OF_TEXTURE_X = 176
        private const val SIZE_OF_TEXTURE_Y = 88
    }
}
