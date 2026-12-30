package net.msrandom.witchery.dreams.client.renderer.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.dreams.entity.EntityNightmare
import kotlin.math.abs

class RenderNightmare(context: EntityRendererProvider.Context) : MobRenderer<EntityNightmare, ModelNightmare>(
    context,
    ModelNightmare(context.bakeLayer(ModelNightmare.MODEL_LAYER)),
    0.5f,
) {
    override fun render(
        entity: EntityNightmare,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        poseStack.pushPose()
        poseStack.translate(0.0, 0.25, 0.0)
        model.isDefended = entity.isDefended
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        poseStack.popPose()
    }

    override fun setupRotations(
        entity: EntityNightmare,
        poseStack: PoseStack,
        bob: Float,
        yBodyRot: Float,
        partialTick: Float,
        scale: Float,
    ) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)

        if (!entity.isTargeting) {
            return
        }

        val animationSpeed = entity.walkAnimation.speed(partialTick)

        if (animationSpeed >= 0.01) {
            val animationPosition = entity.walkAnimation.position(partialTick) + 6.0f
            val rotation = (abs(animationPosition % 30f - 15f) * 0.5f - 3.75f) / (3.75f)
            poseStack.mulPose(Axis.ZP.rotationDegrees(1.875f * rotation))
            poseStack.mulPose(Axis.XP.rotationDegrees(animationSpeed * -ModelNightmare.LEAN_ANGLE))
        }
    }

    override fun getTextureLocation(entity: EntityNightmare): ResourceLocation = TEXTURE

    companion object {
        private val TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitcheryDreams.MOD_ID, "textures/entity/nightmare.png")
    }
}
