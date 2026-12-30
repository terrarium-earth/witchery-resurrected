package net.msrandom.witchery.client.renderer.entity.layer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.EntityModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.client.renderer.entity.RenderDemon
import net.msrandom.witchery.client.renderer.entity.model.ModelGrotesque
import net.msrandom.witchery.init.WitcheryMobEffects
import kotlin.math.sin

class LayerGrotesque<E : LivingEntity, M : EntityModel<E>>(
    renderer: LivingEntityRenderer<E, M>,
    model: ModelGrotesque<LivingEntity>,
) : RenderLayer<E, M>(renderer) {
    @Suppress("UNCHECKED_CAST")
    private val model: ModelGrotesque<E> = model as ModelGrotesque<E>

    override fun render(
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        entity: E,
        limbSwing: Float,
        limbSwingAmount: Float,
        partialTicks: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float,
    ) {
        if (!entity.hasEffect(WitcheryMobEffects.GROTESQUE)) {
            return
        }

        if (entity.isInvisible) {
            return
        }

        parentModel.copyPropertiesTo(model)

        model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch)
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(RenderDemon.TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY)
    }
}
