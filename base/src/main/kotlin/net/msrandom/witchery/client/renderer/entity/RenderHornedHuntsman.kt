package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelHornedHuntsman
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import kotlin.math.abs

class RenderHornedHuntsman(context: EntityRendererProvider.Context) : MobRenderer<EntityHornedHuntsman, ModelHornedHuntsman>(
    context,
    ModelHornedHuntsman(context.bakeLayer(WitcheryModelLayers.HORNED_HUNTSMAN)),
    0.5f,
) {
    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/entity/horned_huntsman.png")
    }

    init {
        addLayer(ItemInHandLayer(this, context.itemInHandRenderer))
    }

    override fun setupRotations(entity: EntityHornedHuntsman, poseStack: PoseStack, ageInTicks: Float, yRot: Float, partialTick: Float, scale: Float) {
        super.setupRotations(entity, poseStack, ageInTicks, yRot, partialTick, scale)
        if (entity.walkAnimation.speed() >= 0.01) {
            val f = entity.walkAnimation.position(partialTick) + 6.0f
            val walkSway = (abs(f % 13.0f - 6.5f) - 3.25f) / (3.25f)
            poseStack.mulPose(Axis.ZP.rotationDegrees(5.5f * walkSway))
        }
    }

    override fun getTextureLocation(entity: EntityHornedHuntsman) = TEXTURE
}
