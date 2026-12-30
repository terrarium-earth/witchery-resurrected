package net.msrandom.witchery.vampires.client.renderer.entity

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.ThrownItemRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.item.ItemDisplayContext
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.vampires.entity.EntitySunGrenade

class RenderSunGrenade(context: EntityRendererProvider.Context) : ThrownItemRenderer<EntitySunGrenade>(context) {
    override fun render(
        entity: EntitySunGrenade,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
    ) {
        val scale = entity.explosionRadius

        poseStack.pushPose()
        poseStack.scale(scale, 1 + (scale - 1) / 3f, scale)
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation())

        if (entity.exploded) {
            val consumer = buffer.getBuffer(RENDER_TYPE)
            val alpha = (scale - 1) / 2
            val pose = poseStack.last()

            val radius = 0.5f
            consumer.addVertex(pose, -radius, -radius, 0f).setUv(0f, 0f).setColor(1f, 1f, 1f, alpha)
            consumer.addVertex(pose, radius, -radius, 0f).setUv(1f, 0f).setColor(1f, 1f, 1f, alpha)
            consumer.addVertex(pose, radius, radius, 0f).setUv(1f, 1f).setColor(1f, 1f, 1f, alpha)
            consumer.addVertex(pose, -radius, radius, 0f).setUv(0f, 1f).setColor(1f, 1f, 1f, alpha)
        } else {
            poseStack.mulPose(Axis.YP.rotationDegrees(180f))

            RenderSystem.runAsFancy {
                val bufferSource = Minecraft.getInstance().renderBuffers().bufferSource()

                WitcheryShaderReloader.lightSourcesRenderTarget?.let {
                    it.bindWrite(true)

                    Minecraft.getInstance().itemRenderer.renderStatic(
                        (entity as ItemSupplier).item,
                        ItemDisplayContext.GROUND,
                        packedLight,
                        OverlayTexture.NO_OVERLAY,
                        poseStack,
                        bufferSource,
                        entity.level(),
                        entity.id,
                    )

                    bufferSource.endBatch()

                    Minecraft.getInstance().mainRenderTarget.bindWrite(true)
                }
            }
        }

        poseStack.popPose()

        if (!entity.exploded) {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        }
    }

    companion object {
        private val RENDER_TYPE = RenderType.create(
            "sun_grenade_explosion",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            RenderType.CompositeState
                .builder()
                .setCullState(RenderType.NO_CULL)
                .setTransparencyState(RenderType.LIGHTNING_TRANSPARENCY)
                .setShaderState(RenderStateShard.ShaderStateShard(WitcheryShaderReloader::sunGrenadeExplosionShader))
                .setOutputState(WitcheryShaderReloader.LIGHT_SOURCES_OUTPUT)
                .createCompositeState(false)
        )
    }
}
