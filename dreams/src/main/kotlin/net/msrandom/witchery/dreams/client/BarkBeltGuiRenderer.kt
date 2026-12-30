package net.msrandom.witchery.dreams.client

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Items
import net.msrandom.witchery.dreams.item.BarkBelt
import net.msrandom.witchery.dreams.item.DreamItems

object BarkBeltGuiRenderer {
    @JvmField
    val LAYER_ID = WitcheryDreams.identifier("bark_belt")

    @JvmStatic
    fun render(graphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || minecraft.options.hideGui || minecraft.gameMode?.canHurtPlayer() != true) {
            return
        }

        val window = minecraft.window
        val belt = player.getItemBySlot(EquipmentSlot.LEGS)

        if (!belt.`is`(BarkBelt.BARK_BELT)) {
            return
        }

        val beltCharges = belt
            .getOrDefault(WitcheryDreams.barkCharges, 0)
            .coerceAtMost(BarkBelt.getMaxChargeLevel(player))

        if (beltCharges <= 0) {
            return
        }

        val x = window.guiScaledWidth / 2 - 91
        val y = window.guiScaledHeight - minecraft.gui.leftHeight

        graphics.pose().pushPose()
        // graphics.pose().scale(0.5f, 0.5f, 0.5f)

        for (charge in 0..<beltCharges) {
            val left = x + charge * 8
            graphics.renderItem(Items.STICK.defaultInstance, left, y)
        }

        graphics.pose().popPose()
    }
}
