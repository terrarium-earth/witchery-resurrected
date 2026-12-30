package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelBroom
import net.msrandom.witchery.entity.EntityEnchantedBroom

class RenderBroom(context: EntityRendererProvider.Context) : EntityRenderer<EntityEnchantedBroom>(context) {
    private val modelBroom = ModelBroom(context.bakeLayer(WitcheryModelLayers.BROOM))

    init {
        shadowRadius = 0.125f
    }

    override fun getTextureLocation(broom: EntityEnchantedBroom): ResourceLocation = TEXTURE

    override fun render(entity: EntityEnchantedBroom, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
        poseStack.pushPose()
        poseStack.translate(0.0, 1.55, 0.0)
        poseStack.mulPose(Axis.YP.rotationDegrees(90 - entityYaw))
        val remainingHurtTime = entity.hurtTime - partialTicks
        var remainingDamage = entity.damage - partialTicks
        if (remainingDamage < 0.0f) {
            remainingDamage = 0.0f
        }
        if (remainingHurtTime > 0.0f) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(remainingHurtTime) * remainingHurtTime * remainingDamage / 10.0f * entity.hurtDir))
        }
        val modelScale = 0.75f
        poseStack.scale(modelScale, modelScale, modelScale)
        poseStack.scale(1.0f / modelScale, 1.0f / modelScale, 1.0f / modelScale)
        poseStack.scale(-1.0f, -1.0f, 1.0f)
        val vertexConsumer = buffer.getBuffer(modelBroom.renderType(getTextureLocation(entity)))
        modelBroom.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, (0xFF996E4Du).toInt())
        modelBroom.brushWood.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, entity.brushColor.textureDiffuseColor)
        poseStack.popPose()
    }

    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/entity/broom.png")
    }
}
