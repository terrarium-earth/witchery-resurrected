package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.block.model.ItemTransforms
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.msrandom.witchery.block.BlockPlacedItem
import net.msrandom.witchery.block.entity.TileEntityPlacedItem
import org.joml.Quaternionf

class RenderPlacedItem(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityPlacedItem> {
    override fun render(entity: TileEntityPlacedItem, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        val state = entity.blockState

        if (state.block !is BlockPlacedItem || !entity.hasLevel()) {
            return
        }

        poseStack.pushPose()
        poseStack.translate(0.5, 0.05, 0.5)
        poseStack.mulPose(Axis.YP.rotationDegrees(state.getValue(HorizontalDirectionalBlock.FACING).opposite.toYRot()))
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0f))
        poseStack.translate(0.0, -0.1, 0.0)
        Minecraft.getInstance().itemRenderer.renderStatic(entity.stack, ItemDisplayContext.GROUND, combinedLight, combinedOverlay, poseStack, buffer, entity.level, 0)
        poseStack.popPose()
    }
}
