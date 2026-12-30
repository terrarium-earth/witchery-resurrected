package net.msrandom.witchery.client.renderer.entity.layer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.model.WolfModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.item.ItemDisplayContext
import org.joml.Quaternionf

class LayerWolfItem(private val renderer: LivingEntityRenderer<Wolf, WolfModel<Wolf>>) : RenderLayer<Wolf, WolfModel<Wolf>>(renderer) {
    override fun render(
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        entity: Wolf,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTicks: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        if (!entity.isInvisible) {
            val stack = entity.mainHandItem
            if (!stack.isEmpty) {
                val model = renderer.model
                if (model is WolfModel<*>) {
                    val head = model.head
                    poseStack.pushPose()
                    poseStack.translate(head.x / 16.0, head.y / 16.0, head.z / 16.0)
                    val interestedAngle = entity.getHeadRollAngle(partialTicks)
                    poseStack.mulPose(Axis.ZP.rotationDegrees(interestedAngle))
                    poseStack.mulPose(Axis.YP.rotationDegrees(netHeadYaw))
                    poseStack.mulPose(Axis.XP.rotationDegrees(headPitch))
                    poseStack.translate(0.06, 0.135, -0.5)
                    poseStack.mulPose(Axis.XP.rotationDegrees(90f))
                    Minecraft.getInstance().itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), 0)
                    poseStack.popPose()
                }
            }
        }
    }
}
