package net.msrandom.witchery.werewolves.client.renderer.entity

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.msrandom.witchery.werewolves.client.HellhoundModel
import net.msrandom.witchery.werewolves.entity.EntityHellhound

class RenderHellhound(context: EntityRendererProvider.Context) : MobRenderer<EntityHellhound, HellhoundModel>(
    context,
    HellhoundModel(context.bakeLayer(HellhoundModel.LAYER_LOCATION)),
    0.5f
) {
    companion object {
        @JvmField
        val TEXTURE: ResourceLocation =
            ResourceLocation.fromNamespaceAndPath(WitcheryWerewolves.MOD_ID, "textures/entity/hellhound.png")
    }

    override fun render(
        entity: EntityHellhound,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        poseStack.pushPose()
        poseStack.scale(1.1111f, 1.1111f, 1.1111f)
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        poseStack.popPose()
    }

    override fun getBob(entity: EntityHellhound, partialTicks: Float) = if (entity.target == null) {
        Mth.PI / 5f
    } else {
        1.5393804F
    }

    override fun getTextureLocation(entity: EntityHellhound) = TEXTURE
}
