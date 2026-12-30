package net.msrandom.witchery.client.gui.medallion

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.util.randomPitch

abstract class CreativeMedallionEntry(val name: String) {
    open val isEnabled get() = true

    abstract fun addButtons(gui: GuiCreativeMedallion, x: Int, y: Int, hand: InteractionHand, add: (button: AbstractWidget) -> Unit)
    abstract fun draw(gui: GuiCreativeMedallion, guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float, xStart: Int, yStart: Int)

    fun displayChangeEffect() {
        val minecraft = Minecraft.getInstance()
        val world = minecraft.level!!
        val player = minecraft.player!!
        player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, player.randomPitch)

        repeat(30) {
            world.addParticle(ParticleTypes.POOF, player.x + world.random.nextDouble() * 0.75, player.y + world.random.nextDouble() * 1.5, player.z + world.random.nextDouble() * 0.75, 0.0, 0.0, 0.0)
        }
    }
}
