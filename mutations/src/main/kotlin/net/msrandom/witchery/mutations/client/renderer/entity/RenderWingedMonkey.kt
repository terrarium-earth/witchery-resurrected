package net.msrandom.witchery.mutations.client.renderer.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.msrandom.witchery.mutations.client.WingedMonkeyModel
import net.msrandom.witchery.mutations.entity.WingedMonkey

class RenderWingedMonkey(context: EntityRendererProvider.Context) : MobRenderer<WingedMonkey, WingedMonkeyModel>(
    context,
    WingedMonkeyModel(context.bakeLayer(WingedMonkeyModel.LAYER_LOCATION)),
    0.5f,
) {
    init {
        val fezModel = WingedMonkeyModel(context.bakeLayer(WingedMonkeyModel.FEZ_LOCATION))

        addLayer(WingedMonkeyVestLayer(this, context.modelSet))

        addLayer(object : RenderLayer<WingedMonkey, WingedMonkeyModel>(this) {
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
                headPitch: Float,
            ) {
                if (!livingEntity.hasFez()) {
                    return
                }

                parentModel.copyPropertiesTo(fezModel)
                fezModel.prepareMobModel(livingEntity, limbSwing, limbSwingAmount, partialTick)
                fezModel.setupAnim(livingEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
                fezModel.renderToBuffer(
                    poseStack,
                    bufferSource.getBuffer(RenderType.armorCutoutNoCull(FEZ_TEXTURE)),
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                )
            }
        })
    }

    override fun getTextureLocation(entity: WingedMonkey) = entity.variant.value().texture

    companion object {
        private val FEZ_TEXTURE = WitcheryMutations.identifier("textures/entity/winged_monkey/fez.png")
    }
}
