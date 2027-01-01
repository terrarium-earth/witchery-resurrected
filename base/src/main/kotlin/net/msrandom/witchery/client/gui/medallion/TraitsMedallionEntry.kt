package net.msrandom.witchery.client.gui.medallion

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.transformation.PlayerTrait.Companion.infect
import net.msrandom.witchery.transformation.PlayerTrait.Companion.resetTrait
import net.msrandom.witchery.transformation.PlayerTrait.Companion.setTraitLevel
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import kotlin.streams.asSequence

class TraitsMedallionEntry : CreativeMedallionEntry("traits") {
    override val isEnabled = PlayerTrait.REGISTRY.count() > 0

    override fun addButtons(gui: GuiCreativeMedallion, x: Int, y: Int, hand: InteractionHand, add: (AbstractWidget) -> Unit) {
        val player = Minecraft.getInstance().player!!

        for ((index, traitType) in PlayerTrait.REGISTRY.holders().asSequence().withIndex()) {
            val existingLevel = player.getTraitLevel(traitType)
            var level = existingLevel

            val slider = object : AbstractSliderButton(x + 8, y + 25 + 42 * index, 150, 20, "".asComponent, existingLevel.toDouble() / traitType.value().maxLevel) {
                override fun updateMessage() {
                    message = level.toString().asComponent
                }

                override fun applyValue() {
                    level = (value * traitType.value().maxLevel).toInt()
                }

                override fun onRelease(mouseX: Double, mouseY: Double) {
                    super.onRelease(mouseX, mouseY)

                    if (player.setTraitLevel(traitType, level)) {
                        displayChangeEffect()
                    }
                }
            }

            add(slider)
        }
    }

    override fun draw(gui: GuiCreativeMedallion, guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float, xStart: Int, yStart: Int) {
        for ((index, holder) in PlayerTrait.REGISTRY.holders().asSequence().withIndex()) {
            val key = holder.key!!.location()

            guiGraphics.drawString(Minecraft.getInstance().font, makeDescriptionId("player_trait", key).asTranslated, xStart + 5, yStart + index * 42 + 12, 0, false)
        }
    }
}
