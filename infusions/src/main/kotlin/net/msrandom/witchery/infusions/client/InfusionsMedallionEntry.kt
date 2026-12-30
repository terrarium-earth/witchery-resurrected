package net.msrandom.witchery.infusions.client

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Checkbox
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.InventoryMenu
import net.msrandom.witchery.client.gui.medallion.CreativeMedallionEntry
import net.msrandom.witchery.client.gui.medallion.GuiCreativeMedallion
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.infusions.creature.CreaturePowerData
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import java.util.*
import kotlin.jvm.optionals.getOrNull

class InfusionsMedallionEntry : CreativeMedallionEntry("infusions") {
    override fun addButtons(
        gui: GuiCreativeMedallion,
        x: Int,
        y: Int,
        hand: InteractionHand,
        add: (AbstractWidget) -> Unit,
    ) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player!!

        val playerInfusion = InfusionsDataExtensions.INFUSION_TYPE[player].getOrNull()

        val defused = Checkbox.builder("".asComponent, minecraft.font).pos(x + 140, y + 7).selected(playerInfusion == null).onValueChange { _, _ ->
            displayChangeEffect()

            InfusionsDataExtensions.INFUSION_TYPE[player] = Optional.empty()
            InfusionsDataExtensions.CREATURE_POWER[player] = Optional.empty()

            gui.repositionElements()
        }.build()

        add(defused)

        var lastY = y + 27

        for ((_, infusion) in Infusion.REGISTRY.entrySet()) {
            add(Checkbox.builder("".asComponent, minecraft.font).pos(x + 140, lastY).selected(playerInfusion == infusion).onValueChange { _, _ ->
                displayChangeEffect()

                infusion.infuse(player)

                gui.repositionElements()
            }.build())

            lastY += 20
        }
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
        val x = xStart + 5
        var y = yStart + 5

        fun drawInfusion(key: ResourceLocation, iconLocation: ResourceLocation) {
            val blockAtlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            val iconSprite = blockAtlas.apply(iconLocation)

            if (iconSprite != null) {
                RenderSystem.setShaderTexture(0, iconSprite.atlasLocation())
                RenderSystem.setShader(GameRenderer::getPositionTexShader)
                val pose = guiGraphics.pose().last()
                val tesselator = Tesselator.getInstance()
                val buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)
                guiGraphics.setColor(1f, 1f, 1f, 1f)
                buffer.addVertex(pose, x.toFloat(), y.toFloat(), 0f).setUv(iconSprite.u0, iconSprite.v0)
                buffer.addVertex(pose, x.toFloat(), y + 16f, 0f).setUv(iconSprite.u0, iconSprite.v1)
                buffer.addVertex(pose, x + 16f, y + 16f, 0f).setUv(iconSprite.u1, iconSprite.v1)
                buffer.addVertex(pose, x + 16f, y.toFloat(), 0f).setUv(iconSprite.u1, iconSprite.v0)

                BufferUploader.drawWithShader(buffer.buildOrThrow())
            }

            guiGraphics.drawString(Minecraft.getInstance().font, makeDescriptionId("infusion", key).asTranslated, x + 18, y + 3, 0, false)
            y += 20
        }

        drawInfusion(Infusion.DEFUSED_KEY, DEFUSED_ICON)

        for ((key, value) in Infusion.REGISTRY.entrySet()) {
            drawInfusion(key.location(), value.iconSpriteLocation)
        }
    }

    companion object {
        private val DEFUSED_ICON = ResourceLocation.withDefaultNamespace("block/oak_planks")
    }
}
