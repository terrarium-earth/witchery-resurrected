package net.msrandom.witchery.mutations.client.renderer.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.FastColor
import net.minecraft.world.item.DyeColor
import net.msrandom.witchery.mutations.client.WingedMonkeyModel
import net.msrandom.witchery.mutations.entity.WingedMonkey

class WingedMonkeyVestLayer(
    renderer: RenderLayerParent<WingedMonkey, WingedMonkeyModel>,
    models: EntityModelSet
) : RenderLayer<WingedMonkey, WingedMonkeyModel>(renderer) {
    private val model = WingedMonkeyModel(models.bakeLayer(WingedMonkeyModel.VEST_LOCATION))

    override fun render(
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        livingEntity: WingedMonkey,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTick: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        if (!livingEntity.isTame) {
            return
        }

        val vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(VEST_TEXTURE))

        this.parentModel.copyPropertiesTo(this.model)
        this.model.prepareMobModel(livingEntity, limbSwing, limbSwingAmount, partialTick)
        this.model.setupAnim(livingEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY)
        //this.maybeRenderColoredLayer(poseStack, bufferSource, packedLight, livingEntity.vestColor) TODO (release)
    }

    private fun maybeRenderColoredLayer(
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        color: DyeColor,
    ) {
        this.model.renderToBuffer(
            poseStack,
            buffer.getBuffer(RenderType.entityCutoutNoCull(OVERLAY_TEXTURE)),
            packedLight,
            OverlayTexture.NO_OVERLAY,
            FastColor.ARGB32.opaque(color.textureDiffuseColor),
        )
    }

    companion object {
        private val VEST_TEXTURE = WitcheryMutations.identifier("textures/entity/winged_monkey/vest/base.png")
        private val OVERLAY_TEXTURE = WitcheryMutations.identifier("textures/entity/winged_monkey/vest/overlay.png")
    }
}
