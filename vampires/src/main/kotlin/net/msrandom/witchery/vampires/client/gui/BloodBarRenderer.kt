package net.msrandom.witchery.vampires.client.gui

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.Mth
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.maxBloodPower
import kotlin.math.abs

object BloodBarRenderer {
    @JvmField
    val LAYER_ID = WitcheryVampires.identifier("blood_bar")

    @JvmField
    val BLOOD_ORB_FILL_OVERLAY_1 = WitcheryVampires.identifier("blood_orb_full_1")

    @JvmField
    val BLOOD_ORB_FILL_OVERLAY_2 = WitcheryVampires.identifier("blood_orb_full_2")

    @JvmField
    val EMPTY_BLOOD_ORB = WitcheryVampires.identifier("blood_orb_empty")

    @JvmField
    val BLOOD_POWER_TICK = WitcheryVampires.identifier("blood_power_tick")

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || minecraft.options.hideGui || minecraft.gameMode?.canHurtPlayer() != true) {
            return
        }

        val level = player.getTraitLevel(VampiresPlayerTraits.vampirism)
        if (level > 0) {
            val left = guiGraphics.guiWidth() / 2
            val top = guiGraphics.guiHeight() - minecraft.gui.rightHeight

            val bloodPower = player.bloodPower
            val powerPerLevel = 250f
            val totalDrops = Mth.ceil(player.maxBloodPower / powerPerLevel)
            val drops = Mth.ceil(bloodPower / powerPerLevel)

            if (drops > 10) {
                minecraft.gui.rightHeight += 15
            } else {
                minecraft.gui.rightHeight += 10
            }

            repeat(drops / 10) {
                val x = left + 83 - it * 4

                guiGraphics.blitSprite(BLOOD_POWER_TICK, x, top - 8, 4, 5)
            }

            repeat(totalDrops) {
                val x = left + 81 - (it % 10) * 8
                val variant = (it / 10) % 2

                if (variant == 0) {
                    guiGraphics.blitSprite(EMPTY_BLOOD_ORB, x, top, 8, 8)
                }

                if (it < drops) {
                    val power = abs(bloodPower - it * powerPerLevel).coerceAtMost(powerPerLevel)
                    val fill = power / powerPerLevel

                    val texture = if (variant == 1) {
                        BLOOD_ORB_FILL_OVERLAY_2
                    } else {
                        BLOOD_ORB_FILL_OVERLAY_1
                    }

                    val drawWidth = (fill * 7 + 1).toInt()
                    val start = 8 - drawWidth

                    guiGraphics.blitSprite(
                        texture,
                        8,
                        8,
                        start,
                        0,
                        x + start,
                        top,
                        drawWidth,
                        8
                    )
                }
            }
        }
    }
}
