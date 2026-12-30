package net.msrandom.witchery.client.gui.medallion

import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.client.transformation.PlayerFormRenderingRegistry
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.network.SyncSelfExtendedDataPacket
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class FormsMedallionEntry : CreativeMedallionEntry("forms") {
    companion object {
        private var formIndex = 0
    }

    private val formList: List<Holder<PlayerForm>> = Minecraft
        .getInstance()
        .level!!
        .registryAccess()
        .registry(PlayerForm.REGISTRY)
        .getOrNull()
        ?.holders()
        ?.filter { it.value().baseEntity.isPresent }
        ?.toList()
        ?: emptyList()

    override val isEnabled get() = formList.isNotEmpty()

    override fun addButtons(gui: GuiCreativeMedallion, x: Int, y: Int, hand: InteractionHand, add: (AbstractWidget) -> Unit) {
        val player = Minecraft.getInstance().player!!
        val form = WitcheryDataExtensions.playerForm[player].getOrNull()

        add(GuiMoveButton(x + 46, y + 103, "".asComponent) {
            displayChangeEffect()

            val form = Optional.of(formList[formIndex])

            WitcheryDataExtensions.playerForm[player] = form

            gui.repositionElements()
        }.apply { active = form != formList[formIndex] })

        add(GuiMoveButton(x + 16, y + 106, "<".asComponent) {
            formIndex -= 1
            gui.repositionElements()
        }.apply { active = formIndex > 0 })

        add(GuiMoveButton(x + 128, y + 106, ">".asComponent) {
            formIndex += 1
            gui.repositionElements()
        }.apply { active = formIndex < formList.size - 1 })

        add(GuiMoveButton(x + 16, y + 6, "gui.${WitcheryResurrected.MOD_ID}.reset".asTranslated, width = 35) {
            displayChangeEffect()
            WitcheryDataExtensions.playerForm[player] = Optional.empty()
        }.apply { active = form != null })
    }

    override fun draw(gui: GuiCreativeMedallion, guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float, xStart: Int, yStart: Int) {
        val poseStack = guiGraphics.pose()
        RenderSystem.setShaderTexture(0, GuiCreativeMedallion.TEXTURE)
        val entity = formList[formIndex].value().baseEntity.get()
        // RenderSystem.enableColorMaterial()
        poseStack.pushPose()
        poseStack.translate(xStart + 78.0, yStart + 96.0, 50.0)
        poseStack.scale(-45f, 45f, 45f)
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f))
        poseStack.mulPose(Axis.YP.rotationDegrees(30.0f))
        poseStack.mulPose(Axis.YP.rotationDegrees(135.0f))
        Lighting.setupForEntityInInventory()
        poseStack.mulPose(Axis.YN.rotationDegrees(135.0f))
        val minecraft = Minecraft.getInstance()
        val entityRenderDispatcher = minecraft.entityRenderDispatcher
        entityRenderDispatcher.overrideCameraOrientation(Axis.YP.rotationDegrees(180f))
        entityRenderDispatcher.setRenderShadow(false)
        PlayerFormRenderingRegistry[formList[formIndex]].render(
            minecraft.player!!,
            entityRenderDispatcher.getRenderer(minecraft.player) as PlayerRenderer,
            guiGraphics.pose(),
            partialTicks,
            LightTexture.FULL_BRIGHT,
            Minecraft.getInstance().renderBuffers().bufferSource(),
            gui = true,
            fakeMovement = true,
        )
        entityRenderDispatcher.setRenderShadow(true)
        poseStack.popPose()
        guiGraphics.flush()
        Lighting.setupFor3DItems()
        guiGraphics.drawString(minecraft.font, entity.value().description, xStart + 73, yStart + 110, 0, false)
    }

    private class GuiMoveButton(x: Int, y: Int, text: Component, width: Int = 20, onPress: OnPress) : Button(x, y, width, 20, text, onPress, DEFAULT_NARRATION)
}
