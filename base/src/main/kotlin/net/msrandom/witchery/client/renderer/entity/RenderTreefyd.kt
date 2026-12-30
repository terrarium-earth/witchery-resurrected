package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.renderer.entity.model.ModelTreefyd
import net.msrandom.witchery.entity.EntityTreefyd
import kotlin.math.abs

class RenderTreefyd(context: EntityRendererProvider.Context) : MobRenderer<EntityTreefyd, ModelTreefyd>(
    context,
    ModelTreefyd(context.bakeLayer(ModelTreefyd.MODEL_LAYER)),
    0.5f,
) {
    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/entity/treefyd.png")
    }

    override fun setupRotations(
        entity: EntityTreefyd,
        poseStack: PoseStack,
        bob: Float,
        yBodyRot: Float,
        partialTick: Float,
        scale: Float,
    ) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)

        if (entity.walkAnimation.speed() < 0.01f) {
            return
        }

        val walkAnimationPosition = entity.walkAnimation.position(partialTick) + 6.0f
        val rotation = (abs(walkAnimationPosition % 13.0f - 6.5f) - 3.25f) / 3.25f

        poseStack.mulPose(Axis.ZP.rotationDegrees(5F * rotation))
    }

    override fun getTextureLocation(entity: EntityTreefyd) = TEXTURE
}
