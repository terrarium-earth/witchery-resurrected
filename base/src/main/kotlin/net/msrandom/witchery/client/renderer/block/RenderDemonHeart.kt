package net.msrandom.witchery.client.renderer.block

import net.minecraft.client.Minecraft
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.block.model.ItemTransforms
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.msrandom.witchery.block.BlockDemonHeart
import net.msrandom.witchery.init.WitcheryBlocks
import org.joml.Quaternionf

class RenderDemonHeart(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<BlockDemonHeart.Entity> {
    override fun render(entity: BlockDemonHeart.Entity, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        val direction = entity.blockState.getValue(HorizontalDirectionalBlock.FACING)
        val angle = if (direction.axis == Direction.Axis.Z) (direction.toYRot() + 180) % 360 else direction.toYRot()

        poseStack.pushPose()
        poseStack.translate(0.5, 0.0, 0.5)
        poseStack.mulPose(Axis.YP.rotationDegrees(angle))

        if ((entity.blockState.block as BlockDemonHeart).isWall) {
            poseStack.translate(0.0, 0.5, 0.46875)
        } else {
            poseStack.mulPose(Axis.XP.rotationDegrees(90f))
            poseStack.translate(0.0, -0.25, 0.0)
        }

        poseStack.scale(1.5f, 1.5f, 1.5f)
        Minecraft.getInstance().itemRenderer.renderStatic(STACK, ItemDisplayContext.GROUND, combinedLight, combinedOverlay, poseStack, buffer, entity.level, 0)
        poseStack.popPose()
    }

    companion object {
        private val STACK = ItemStack(WitcheryBlocks.DEMON_HEART)
    }
}
