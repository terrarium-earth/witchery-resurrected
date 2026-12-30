package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelDemon
import net.msrandom.witchery.entity.EntityDemon
import kotlin.math.abs

class RenderDemon(context: EntityRendererProvider.Context) : HumanoidMobRenderer<EntityDemon, ModelDemon>(
    context,
    ModelDemon(context.bakeLayer(WitcheryModelLayers.DEMON)),
    0.5f,
) {
    companion object {
        @JvmField
        val TEXTURE: ResourceLocation = WitcheryResurrected.identifier("textures/entity/demon.png")
    }

    override fun setupRotations(entity: EntityDemon, poseStack: PoseStack, ageInTicks: Float, rotationYaw: Float, partialTick: Float, scale: Float) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick, scale)
        if (entity.walkAnimation.speed() >= 0.01) {
            val f = entity.walkAnimation.position(partialTick) + 6.0f
            val walkSway = (abs(f % 13.0f - 6.5f) - 3.25f) / (3.25f)
            poseStack.mulPose(Axis.ZP.rotationDegrees(6.5f * walkSway))
        }
    }

    override fun getTextureLocation(entity: EntityDemon): ResourceLocation = TEXTURE
}
