package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.model.EntityModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.entity.EntityIllusion

class RenderIllusion<E : EntityIllusion, M : EntityModel<E>>(context: EntityRendererProvider.Context, model: M, resource: ResourceLocation) :
    MobRenderer<E, M>(context, model, 0.5f) {
    private val texture: ResourceLocation

    init {
        shadowRadius = 0.0f
        texture = resource
    }

    override fun render(entity: E, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
        if (Minecraft.getInstance().player!!.uuid == entity.victimId) {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        }
    }

    override fun getTextureLocation(entity: E): ResourceLocation {
        return texture
    }
}
