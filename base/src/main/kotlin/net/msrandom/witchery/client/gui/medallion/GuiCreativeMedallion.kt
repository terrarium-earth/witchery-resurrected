package net.msrandom.witchery.client.gui.medallion

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated

class GuiCreativeMedallion(private val hand: InteractionHand) : Screen("".asComponent) {
    val textBoxes = mutableListOf<EditBox>()

    companion object {
        @JvmField
        val TABS = mutableListOf(::FormsMedallionEntry, ::TraitsMedallionEntry)

        internal val TEXTURE = WitcheryResurrected.identifier("textures/gui/creative_medallion.png")
    }

    private val tabs = TABS.map { it() }
    private var selectedTab = tabs.firstOrNull(CreativeMedallionEntry::isEnabled)

    public override fun repositionElements() {
        super.repositionElements()
    }

    override fun init() {
        super.init()

        val x = (width - 254) / 2
        val y = (height - 131) / 2

        for ((index, tab) in tabs.withIndex()) {
            addRenderableWidget(object : Button(x, y + 4 + (22 * index), 90, 20, "gui.medallion.button.${tab.name}".asTranslated, {
                selectedTab = tab
                clearWidgets()
                init()
            }, DEFAULT_NARRATION) {}).active = selectedTab != tab && tab.isEnabled
        }

        textBoxes.clear()
        selectedTab?.addButtons(this, x + 91, y, hand) { addRenderableWidget(it) }
    }

    override fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick)

        val i = (width - 254) / 2
        val j = (height - 131) / 2
        guiGraphics.blit(TEXTURE, i + 91, j, 0, 0, 163, 131)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)

        val i = (width - 254) / 2
        val j = (height - 131) / 2

        selectedTab?.draw(this, guiGraphics, mouseX, mouseY, partialTick, i + 91, j)
    }

    override fun charTyped(typedChar: Char, keyCode: Int): Boolean {
        textBoxes.forEach {
            it.charTyped(typedChar, keyCode)
            if (it.value.length > 64) {
                it.deleteChars(-1)
            }
        }
        return super.charTyped(typedChar, keyCode)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, mouseButton: Int): Boolean {
        if (mouseButton == 0) {
            return super.mouseClicked(mouseX, mouseY, mouseButton) || textBoxes.any { it.mouseClicked(mouseX, mouseY, mouseButton) }
        }

        return super.mouseClicked(mouseX, mouseY, mouseButton)
    }
}
