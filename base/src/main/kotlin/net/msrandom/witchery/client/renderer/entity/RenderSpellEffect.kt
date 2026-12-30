package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.block.model.ItemTransforms
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.msrandom.witchery.client.ClientEvents
import net.msrandom.witchery.entity.EntitySpellEffect

class RenderSpellEffect(context: EntityRendererProvider.Context) : EntityRenderer<EntitySpellEffect>(context) {
    override fun render(entity: EntitySpellEffect, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
        poseStack.pushPose()
        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
        RenderSystem.depthMask(false)
        val effect = entity.effect
        val color = effect!!.color
        val scale = effect.size * 0.325f
        val stack = ItemStack(Items.SNOWBALL)
        poseStack.scale(scale, scale, scale)
        val red = color shr 16 and 0xFF
        val green = color shr 8 and 0xFF
        val blue = color and 0xFF

        val brightColor = brightenColor(red) shl 16 or (brightenColor(green) shl 8) or brightenColor(blue)

        poseStack.mulPose(entityRenderDispatcher.cameraOrientation())

        ClientEvents.withItemColor(stack, brightColor) {
            Minecraft.getInstance().itemRenderer.renderStatic(
                it,
                ItemDisplayContext.GROUND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                0
            )
        }

        RenderSystem.disableBlend()
        RenderSystem.depthMask(true)
        poseStack.popPose()
    }

    override fun getTextureLocation(effect: EntitySpellEffect): ResourceLocation = TextureAtlas.LOCATION_BLOCKS

    companion object {
        private fun brightenColor(color: Int) = (color + color * 0.55f).toInt() and 0xFF
    }
}
