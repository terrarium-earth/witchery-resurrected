package net.msrandom.witchery.vampires.client.gui

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.traits.VampireAbility
import net.msrandom.witchery.vampires.traits.VampireUltimate
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import kotlin.jvm.optionals.getOrNull

object VampireAbilitiesRenderer {
    @JvmField
    val LAYER_ID = WitcheryVampires.identifier("vampire_abilities")

    private val TEETH = WitcheryVampires.identifier("ability/drink_blood")
    private val EYE = WitcheryVampires.identifier("ability/night_vision")
    private val TRANSFIX = WitcheryVampires.identifier("ability/transfix")
    private val BAT = WitcheryVampires.identifier("ability/bat")
    private val RUN = WitcheryVampires.identifier("ability/speed")
    private val BAT_SWARM = WitcheryVampires.identifier("ability/ultimate/bat_swarm")
    private val CALL_STORM = WitcheryVampires.identifier("ability/ultimate/call_storm")
    private val TELEPORT = WitcheryVampires.identifier("ability/ultimate/teleport")
    private val SLOT = WitcheryVampires.identifier("ability/slot")
    private val START = WitcheryVampires.identifier("ability/slots_start")
    private val END = WitcheryVampires.identifier("ability/slots_end")
    private val ULTIMATE_SLOT = WitcheryVampires.identifier("ability/ultimate/slot")
    private val ULTIMATE_START = WitcheryVampires.identifier("ability/ultimate/start")
    private val ULTIMATE_END = WitcheryVampires.identifier("ability/ultimate/end")
    private val HOTBAR_SELECTION = ResourceLocation.withDefaultNamespace("hud/hotbar_selection")

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || minecraft.options.hideGui || player.isSpectator) {
            return
        }

        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)

        if (vampireLevel <= 0) {
            return
        }

        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        val stack = player.offhandItem
        val centerX = guiGraphics.guiWidth() / 2
        val xSize = 90
        var offset = 2

        if (!stack.isEmpty) {
            offset += 29
        }

        var x = centerX - xSize - offset - 8
        val y = guiGraphics.guiHeight() - 23

        var boxStart = x - 2
        var slotX = x
        var side = 1

        val isUltimate = vampireLevel >= 10 && VampireDataExtensions.ULTIMATE[player].isPresent

        var startTexture = if (isUltimate) {
            ULTIMATE_START
        } else {
            START
        }

        var endTexture = if (isUltimate) {
            ULTIMATE_END
        } else {
            END
        }

        if (player.mainArm == HumanoidArm.LEFT) {
            x = centerX + xSize + offset + 2
            boxStart = x - 15
            side = -1
            slotX = x - 11

            val temp = endTexture
            endTexture = startTexture
            startTexture = temp
        }

        val power = VampireDataExtensions.SELECTED_ABILITY[player].getOrNull()

        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 0.8f)

        guiGraphics.blitSprite(startTexture, 9, 24, 0, 0, x, y, 9, 24)
        slotX -= 20 * side

        for (ability in VampireAbility.entries) {
            if (vampireLevel >= ability.levelCap) {
                val slot = if (isUltimate) {
                    ULTIMATE_SLOT
                } else {
                    SLOT
                }

                guiGraphics.setColor(1.0f, 1.0f, 1.0f, 0.8f)
                guiGraphics.blitSprite(slot, 20, 24, 0, 0, slotX, y, 20, 24)
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

                val texture = when (ability) {
                    VampireAbility.DRINK -> TEETH
                    VampireAbility.TRANSFIX -> TRANSFIX
                    VampireAbility.NIGHT_VISION -> EYE
                    VampireAbility.SPEED -> RUN
                    VampireAbility.BAT -> BAT
                    VampireAbility.ULTIMATE -> {
                        val ultimate = VampireDataExtensions.ULTIMATE[player].getOrNull()

                        if (ultimate == null) {
                            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 0.2f)
                            CALL_STORM
                        } else {
                            when (ultimate.type) {
                                VampireUltimate.Type.CALL_STORM -> CALL_STORM
                                VampireUltimate.Type.BAT_SWARM -> BAT_SWARM
                                VampireUltimate.Type.TELEPORT -> TELEPORT
                            }
                        }
                    }
                }

                guiGraphics.blitSprite(texture, 16, 16, 0, 0, slotX + 2, y + 4, 16, 16)
                slotX -= 20 * side
            } else {
                break
            }
        }

        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 0.8f)

        var boxEnd = slotX + 11

        if (player.mainArm == HumanoidArm.LEFT) {
            boxEnd = slotX
            boxStart += 2
        }

        guiGraphics.blitSprite(endTexture, 9, 24, 0, 0, boxEnd, y, 9, 24)

        if (power != null) {
            guiGraphics.setColor(0.8f, 0.05f, 0.2f, 1f)
            guiGraphics.blitSprite(
                HOTBAR_SELECTION,
                boxStart - (power.ordinal + 1) * 20 * side,
                guiGraphics.guiHeight() - 23,
                24,
                23
            )
            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        }
    }
}
