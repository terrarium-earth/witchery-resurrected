package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.msrandom.witchery.block.entity.CandelabraBlockEntity

class CandelabraRenderer(private val context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<CandelabraBlockEntity> {
    override fun render(
        blockEntity: CandelabraBlockEntity,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        for ((index, state) in blockEntity.candles) {
            if (state != null) {
                val offset = blockEntity.offset(index)

                poseStack.pushPose()

                poseStack.translate(offset.x() / 16.0, offset.y() / 16.0, offset.z() / 16.0)

                context.blockRenderDispatcher
                    .renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay)

                poseStack.popPose()
            }
        }
    }
}
