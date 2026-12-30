package net.msrandom.witchery.vampires.client.gui

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.util.getEntityHitResult
import net.msrandom.witchery.vampires.VampiresConfig
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits

object VampireBloodIndicatorOverlayRenderer {
    @JvmField
    val LAYER_ID = WitcheryVampires.identifier("victim_blood_indicator")

    @JvmField
    val BLOOD_DROPLET_FILL_OVERLAY = WitcheryVampires.identifier("blood_droplet_full")

    @JvmField
    val EMPTY_BLOOD_DROPLET = WitcheryVampires.identifier("blood_droplet_empty")

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || minecraft.options.hideGui || player.isSpectator) {
            return
        }

        if (!player.hasTrait(VampiresPlayerTraits.vampirism)) {
            return
        }

        val hit = player.getEntityHitResult(1.6667)

        if (hit?.entity == null) {
            return
        }

        val entity = hit.entity
        val bloodContainer = entity.getCapability(BloodContainer.CAPABILITY) ?: return

        val hoverBlood = if (entity is LivingEntity) {
            bloodContainer.currentQuantity
        } else {
            -1
        }

        if (hoverBlood < 0) {
            return
        }

        val bloodDropCount = Mth.ceil(bloodContainer.maxQuantity / 125f)
        val scale = 1f / bloodDropCount
        val percent = hoverBlood / bloodContainer.maxQuantity.toFloat()
        val midX = guiGraphics.guiWidth() / 2
        val midY = guiGraphics.guiHeight() / 2

        for (i in 0 until bloodDropCount) {
            guiGraphics.blitSprite(EMPTY_BLOOD_DROPLET, 9, 9, 0, 0, midX - 16 + i * 9, midY + 10, 9, 9)
        }

        val filledBloodDrops = (percent * bloodDropCount).toInt()
        var i = 0
        while (i < filledBloodDrops) {
            guiGraphics.blitSprite(BLOOD_DROPLET_FILL_OVERLAY, 9, 9, 0, 0, midX - 16 + i * 9, midY + 10, 9, 9)
            ++i
        }

        if (percent % scale > 0) {
            val remainder = 9 * (percent % scale) / scale
            val start = (9 - remainder).toInt()

            guiGraphics.blitSprite(
                BLOOD_DROPLET_FILL_OVERLAY,
                9,
                9,
                0,
                start,
                midX - 16 + i * 9,
                midY + 10 + start,
                9,
                remainder.toInt(),
            )
        }

        if (VampiresConfig.hudShowVampireTargetBloodText) {
            guiGraphics.pose().pushPose()
            guiGraphics.pose().scale(0.5f, 0.5f, 0.5f)
            val text = "$hoverBlood/${bloodContainer.maxQuantity}"
            val font = Minecraft.getInstance().font
            val width = font.width(text)

            guiGraphics.drawString(
                font,
                text,
                guiGraphics.guiWidth() - width / 2,
                guiGraphics.guiHeight() + 44,
                0xCC0000,
            )

            guiGraphics.pose().popPose()
        }
    }
}
