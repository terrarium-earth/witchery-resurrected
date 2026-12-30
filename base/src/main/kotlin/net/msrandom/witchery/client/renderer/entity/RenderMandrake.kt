package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelMandrake
import net.msrandom.witchery.entity.monster.EntityMandrake
import org.joml.Quaternionf
import kotlin.math.abs

class RenderMandrake(context: EntityRendererProvider.Context) : MobRenderer<EntityMandrake, ModelMandrake>(
    context,
    ModelMandrake(context.bakeLayer(WitcheryModelLayers.MANDRAKE)),
    0.5f,
) {
    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/entity/mandrake.png")
    }

    override fun setupRotations(
        entity: EntityMandrake,
        poseStack: PoseStack,
        bob: Float,
        yBodyRot: Float,
        partialTick: Float,
        scale: Float
    ) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale)

        if (entity.walkAnimation.speed() >= 0.01f) {
            val f = entity.walkAnimation.position(partialTick) + 6f
            val walkSway = (abs(f % 13.0f - 6.5f) - 3.25f) / 3.25f
            poseStack.mulPose(Axis.ZP.rotationDegrees(6.5f * walkSway))
        }
    }

    override fun getTextureLocation(entity: EntityMandrake): ResourceLocation = TEXTURE
}
