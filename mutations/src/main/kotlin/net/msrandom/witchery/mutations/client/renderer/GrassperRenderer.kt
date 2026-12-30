package net.msrandom.witchery.mutations.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.BlockPos
import net.minecraft.world.item.ItemDisplayContext
import net.msrandom.witchery.mutations.block.BlockGrassper
import net.msrandom.witchery.mutations.block.entity.TileEntityGrassper

class GrassperRenderer(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityGrassper> {
    private val itemRenderer = context.itemRenderer

    override fun render(
        blockEntity: TileEntityGrassper,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        val stack = blockEntity.getItem(0)

        if (stack.isEmpty) {
            return
        }

        poseStack.pushPose()
        poseStack.translate(0.5, 0.5 - 0.025, 0.5)

        val facing = blockEntity.blockState.getValue(BlockGrassper.FACING)
        poseStack.translate(facing.stepX * 0.06, 0.0, facing.stepZ * 0.06)
        poseStack.scale(0.8f, 0.8f, 0.8f)

        itemRenderer.renderStatic(
            stack,
            ItemDisplayContext.GROUND,
            packedLight,
            packedOverlay,
            poseStack,
            bufferSource,
            blockEntity.level,
            0,
        )

        poseStack.popPose()
    }
}
