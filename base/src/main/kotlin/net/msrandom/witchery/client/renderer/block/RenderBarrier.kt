package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.world.inventory.InventoryMenu
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityBarrier
import net.msrandom.witchery.client.shaders.WitcheryRenderTypes

class RenderBarrier(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityBarrier> {
    override fun render(
        entity: TileEntityBarrier,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        combinedLight: Int,
        combinedOverlay: Int
    ) {
        val buffer = buffer.getBuffer(WitcheryRenderTypes.BARRIER_RENDER_TYPE)

        val atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
        val sprite = atlas.apply(WitcheryResurrected.identifier("block/barrier"))

        quad(buffer, poseStack.last(), sprite)

        poseStack.pushPose()
        poseStack.translate(0f, 0f, 1f)
        poseStack.mulPose(Axis.YP.rotationDegrees(90f))
        quad(buffer, poseStack.last(), sprite)
        poseStack.popPose()

        poseStack.pushPose()
        poseStack.translate(1f, 0f, 1f)
        poseStack.mulPose(Axis.YP.rotationDegrees(180f))
        quad(buffer, poseStack.last(), sprite)
        poseStack.popPose()

        poseStack.pushPose()
        poseStack.translate(1f, 0f, 0f)
        poseStack.mulPose(Axis.YP.rotationDegrees(270f))
        quad(buffer, poseStack.last(), sprite)
        poseStack.popPose()

        poseStack.pushPose()
        poseStack.translate(0f, 1f, 0f)
        poseStack.mulPose(Axis.XP.rotationDegrees(90f))
        quad(buffer, poseStack.last(), sprite)
        poseStack.popPose()

        poseStack.pushPose()
        poseStack.translate(0f, 0f, 1f)
        poseStack.mulPose(Axis.XP.rotationDegrees(270f))
        quad(buffer, poseStack.last(), sprite)
        poseStack.popPose()
    }

    private fun quad(buffer: VertexConsumer, pose: PoseStack.Pose, sprite: TextureAtlasSprite) {
        val minU = sprite.u0
        val minV = sprite.v0
        val maxU = sprite.u1
        val maxV = sprite.v1

        val x1 = 0f
        val x2 = 1f
        val y1 = 0f
        val y2 = 1f

        val blitOffset = 0f

        buffer
            .addVertex(pose, x1, y1, blitOffset)
            .setColor(1f, 1f, 1f, 1f)
            .setUv(minU, minV)
            .setLight(LightTexture.FULL_BRIGHT)
            .setNormal(pose, 0f, 0f, -1f)

        buffer
            .addVertex(pose, x1, y2, blitOffset)
            .setColor(1f, 1f, 1f, 1f)
            .setUv(minU, maxV)
            .setLight(LightTexture.FULL_BRIGHT)
            .setNormal(pose, 0f, 0f, -1f)

        buffer
            .addVertex(pose, x2, y2, blitOffset)
            .setColor(1f, 1f, 1f, 1f)
            .setUv(maxU, maxV)
            .setLight(LightTexture.FULL_BRIGHT)
            .setNormal(pose, 0f, 0f, -1f)

        buffer
            .addVertex(pose, x2, y1, blitOffset)
            .setColor(1f, 1f, 1f, 1f)
            .setUv(maxU, minV)
            .setLight(LightTexture.FULL_BRIGHT)
            .setNormal(pose, 0f, 0f, -1f)
    }
}
