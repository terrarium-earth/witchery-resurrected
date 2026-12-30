package net.msrandom.witchery.brewing.client.renderer.layer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.EntityModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.Holder
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.client.renderer.entity.RenderDemon

class LayerPotionOverlay<E : LivingEntity, M : EntityModel<E>>(
    renderer: LivingEntityRenderer<E, M>,
    private val potion: Holder<MobEffect>,
    private val texture: ResourceLocation,
) : RenderLayer<E, M>(renderer) {
    override fun render(
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        entity: E,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTick: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float,
    ) {
        if (!entity.isInvisible && entity.hasEffect(potion)) {
            parentModel.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight, OverlayTexture.NO_OVERLAY)
        }
    }
}
