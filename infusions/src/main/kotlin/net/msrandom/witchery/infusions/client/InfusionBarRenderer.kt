package net.msrandom.witchery.infusions.client

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import kotlin.jvm.optionals.getOrNull

object InfusionBarRenderer {
    val LAYER_ID = WitcheryInfusions.identifier("infusion_bar")

    private val BAR = WitcheryInfusions.identifier("textures/gui/infusion_bar.png")

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val client = Minecraft.getInstance()

        if (client.player == null || client.options.hideGui || client.player!!.isSpectator) {
            return
        }

        val player = client.player!!

        val x = if (player.mainArm == HumanoidArm.RIGHT) {
            10
        } else {
            guiGraphics.guiWidth() - 37
        }

        val renderHeight = 64
        val y = guiGraphics.guiHeight() * 0.5f - renderHeight * 0.5f

        val infusion = InfusionsDataExtensions.INFUSION_TYPE[player].getOrNull() ?: return
        val barSprite = Infusion.REGISTRY.getKey(infusion)!!.withPrefix("infusions/")

        val currentPower = InfusionsDataExtensions.INFUSION_CHARGES[player]

        guiGraphics.blit(BAR, x, y.toInt(), 16, renderHeight, 0f, 0f, 32, 128, 32, 128)

        if (currentPower <= 0) {
            return
        }

        val fullHeight = 77
        val percentage = currentPower / Infusion.MAX_CHARGES.toFloat()
        val height = percentage * fullHeight

        guiGraphics.blitSprite(barSprite, 11/2, fullHeight/2, 0, 0, x + 3, (y + 85/2 - height).toInt(), 11/2, (height/2).toInt())
    }
}
