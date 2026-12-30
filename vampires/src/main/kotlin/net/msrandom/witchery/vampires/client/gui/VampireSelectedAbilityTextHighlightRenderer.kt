package net.msrandom.witchery.vampires.client.gui

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.translationComponent
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.traits.VampireAbility
import net.msrandom.witchery.vampires.traits.VampireUltimate
import kotlin.jvm.optionals.getOrNull

object VampireSelectedAbilityTextHighlightRenderer {
    @JvmField
    val LAYER_ID = WitcheryVampires.identifier("selected_ability_text")

    private var ticks = 0
    private var lastAbility: VampireAbility? = null

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || minecraft.options.hideGui || player.isSpectator) {
            return
        }

        val currentAbility = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        if (lastAbility != currentAbility) {
            lastAbility = currentAbility

            if (currentAbility == null) {
                ticks = 0
                return
            } else {
                ticks = (100 * minecraft.options.notificationDisplayTime().get()).toInt()
            }
        } else if (currentAbility == null) {
            return
        }

        if (ticks <= 0) {
            return
        }

        val name = when (currentAbility) {
            VampireAbility.DRINK -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_power.feed")
            VampireAbility.TRANSFIX -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_power.transfix")
            VampireAbility.NIGHT_VISION -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_power.night_vision")
            VampireAbility.SPEED -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_power.speed")
            VampireAbility.BAT -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_power.bat")
            VampireAbility.ULTIMATE -> {
                val currentUltimate = VampireDataExtensions.ULTIMATE[player].getOrNull()

                when (currentUltimate?.type) {
                    null -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_ultimate.none")
                    VampireUltimate.Type.TELEPORT -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_ultimate.teleport", currentUltimate.charges)
                    VampireUltimate.Type.BAT_SWARM -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_ultimate.bats", currentUltimate.charges)
                    VampireUltimate.Type.CALL_STORM -> translationComponent("${WitcheryVampires.MOD_ID}.vampire_ultimate.storm", currentUltimate.charges)
                }
            }
        }

        val opacity = (ticks * 256.0f / 10.0f).toInt().coerceAtMost(0xFF)

        if (opacity > 0) {
            val textHeight = guiGraphics.guiHeight() - 69

            val font = minecraft.font
            guiGraphics.drawStringWithBackdrop(font, name, ((guiGraphics.guiWidth() - font.width(name)) / 2), textHeight, font.width(name), 0xFFFFFF or (opacity shl 24))
        }

        --ticks
    }
}
