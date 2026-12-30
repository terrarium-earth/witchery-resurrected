import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.client.gui.medallion.CreativeMedallionEntry
import net.msrandom.witchery.client.gui.medallion.GuiCreativeMedallion

// TODO
class CovenMedallionEntry : CreativeMedallionEntry("coven") {
    override fun addButtons(
        gui: GuiCreativeMedallion,
        x: Int,
        y: Int,
        hand: InteractionHand,
        add: (AbstractWidget) -> Unit
    ) {
    }

    override fun draw(
        gui: GuiCreativeMedallion,
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTicks: Float,
        xStart: Int,
        yStart: Int
    ) {
    }
}
