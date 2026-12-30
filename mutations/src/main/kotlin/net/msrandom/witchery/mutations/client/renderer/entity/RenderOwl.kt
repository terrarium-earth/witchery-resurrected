package net.msrandom.witchery.mutations.client.renderer.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.item.ItemDisplayContext
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.mutations.client.offsetColor
import net.msrandom.witchery.mutations.client.renderer.entity.model.ModelOwl
import net.msrandom.witchery.mutations.entity.Owl

class RenderOwl(context: EntityRendererProvider.Context) : MobRenderer<Owl, ModelOwl>(
    context,
    ModelOwl(context.bakeLayer(ModelOwl.MODEL_LAYER)),
    0.5f,
) {
    companion object {
        private val EYES = WitcheryMutations.identifier("textures/entity/owl/eyes.png")
    }

    init {
        val itemInHandRenderer = context.itemInHandRenderer

        addLayer(object : RenderLayer<Owl, ModelOwl>(this) {
            override fun render(
                poseStack: PoseStack,
                bufferSource: MultiBufferSource,
                packedLight: Int,
                livingEntity: Owl,
                limbSwing: Float,
                limbSwingAmount: Float,
                partialTick: Float,
                ageInTicks: Float,
                netHeadYaw: Float,
                headPitch: Float
            ) {
                val stack = livingEntity.mainHandItem

                if (stack.isEmpty) {
                    return
                }

                poseStack.pushPose()

                poseStack.translate(0.0, livingEntity.bbHeight * 1.75, 0.0)

                itemInHandRenderer.renderItem(
                    livingEntity,
                    stack,
                    ItemDisplayContext.GROUND,
                    false,
                    poseStack,
                    bufferSource,
                    packedLight,
                )

                poseStack.popPose()
            }
        })

        addLayer(object : RenderLayer<Owl, ModelOwl>(this) {
            private val renderType = RenderType.eyes(EYES)

            override fun render(
                poseStack: PoseStack,
                bufferSource: MultiBufferSource,
                packedLight: Int,
                entity: Owl,
                limbSwing: Float,
                limbSwingAmount: Float,
                partialTick: Float,
                ageInTicks: Float,
                netHeadYaw: Float,
                headPitch: Float,
            ) {
                if (!entity.isFamiliar) {
                    return
                }

                val eyeColor = offsetColor(entity.eyeColor, 0.33f, 0.07f, 0.4f, 0.44f)

                parentModel.renderToBuffer(
                    poseStack,
                    bufferSource.getBuffer(renderType),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    eyeColor,
                )
            }
        })
    }

    override fun getTextureLocation(entity: Owl) = entity.variant.value().texture
}
