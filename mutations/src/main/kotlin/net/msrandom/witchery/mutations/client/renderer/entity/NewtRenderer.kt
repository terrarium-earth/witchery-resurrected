package net.msrandom.witchery.mutations.client.renderer.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.mutations.client.NewtModel
import net.msrandom.witchery.mutations.client.offsetColor
import net.msrandom.witchery.mutations.entity.Newt

class NewtRenderer(context: EntityRendererProvider.Context) : MobRenderer<Newt, NewtModel>(
    context,
    NewtModel(context.bakeLayer(NewtModel.LAYER_LOCATION)),
    0.3f,
) {
    companion object {
        private val TEXTURE = WitcheryMutations.identifier("textures/entity/newt/body.png")
        private val EYES_TEXTURE = WitcheryMutations.identifier("textures/entity/newt/eyes.png")
    }

    init {
        addLayer(object : RenderLayer<Newt, NewtModel>(this) {
            val renderType = RenderType.eyes(EYES_TEXTURE)

            override fun render(
                poseStack: PoseStack,
                bufferSource: MultiBufferSource,
                packedLight: Int,
                livingEntity: Newt,
                limbSwing: Float,
                limbSwingAmount: Float,
                partialTicks: Float,
                ageInTicks: Float,
                netHeadYaw: Float,
                headPitch: Float
            ) {
                val vertexConsumer = bufferSource.getBuffer(renderType)
                val color = offsetColor(livingEntity.eyeColor, 0.65f, 0.5f, 0.38f, 0.3f)

                parentModel.renderToBuffer(
                    poseStack,
                    vertexConsumer,
                    LightTexture.FULL_SKY,
                    OverlayTexture.NO_OVERLAY,
                    color,
                )
            }
        })
    }

    override fun getTextureLocation(entity: Newt) = TEXTURE
}
