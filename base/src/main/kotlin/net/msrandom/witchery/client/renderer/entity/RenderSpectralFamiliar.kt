package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.PigRenderer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.client.renderer.entity.model.ModelSpectralFamiliar
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.entity.EntitySpectralFamiliar

class RenderSpectralFamiliar(context: EntityRendererProvider.Context) : MobRenderer<EntitySpectralFamiliar, ModelSpectralFamiliar>(
    context,
    ModelSpectralFamiliar(context.bakeLayer(ModelLayers.PIG)),
    0.0f,
) {
    private var lightSource = false

    override fun render(
        entity: EntitySpectralFamiliar,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        model.color = if (entity.hasTarget) {
            -0x7d4c8801
        } else {
            -0x7f7f8801
        }

        lightSource = true
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        lightSource = false

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
    }

    override fun getRenderType(
        livingEntity: EntitySpectralFamiliar,
        bodyVisible: Boolean,
        translucent: Boolean,
        glowing: Boolean
    ): RenderType? {
        if (!translucent && bodyVisible) {
            return if (lightSource) {
                LIGHT_SOURCE_RENDER_TYPE
            } else {
                TRANSLUCENT_RENDER_TYPE
            }
        }

        return super.getRenderType(livingEntity, bodyVisible, translucent, glowing)
    }

    override fun scale(livingEntity: EntitySpectralFamiliar, poseStack: PoseStack, partialTickTime: Float) {
        super.scale(livingEntity, poseStack, partialTickTime)
        poseStack.scale(0.8f, 0.8f, 0.8f)
    }

    override fun getTextureLocation(entity: EntitySpectralFamiliar): ResourceLocation =
        PigRenderer.PIG_LOCATION

    companion object {
        private val LIGHT_SOURCE_RENDER_TYPE: RenderType = RenderType.create(
            "spectral_familiar_light",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState
                .builder()
                .setShaderState(RenderType.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                .setTextureState(RenderStateShard.TextureStateShard(PigRenderer.PIG_LOCATION, false, false))
                .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                .setOutputState(WitcheryShaderReloader.LIGHT_SOURCES_OUTPUT)
                .setCullState(RenderType.NO_CULL)
                .setLightmapState(RenderType.LIGHTMAP)
                .setOverlayState(RenderType.OVERLAY)
                .createCompositeState(true)
        )

        private val TRANSLUCENT_RENDER_TYPE: RenderType = RenderType.create(
            "spectral_familiar",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState
                .builder()
                .setShaderState(RenderType.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                .setTextureState(RenderStateShard.TextureStateShard(PigRenderer.PIG_LOCATION, false, false))
                .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderType.NO_CULL)
                .setLightmapState(RenderType.LIGHTMAP)
                .setOverlayState(RenderType.OVERLAY)
                .createCompositeState(true)
        )
    }
}
