package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.item.ItemDisplayContext
import net.msrandom.witchery.block.entity.PoppetShelfData
import net.msrandom.witchery.block.entity.TileEntityPoppetShelf
import kotlin.math.PI
import kotlin.math.sqrt

class RenderPoppetShelf(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityPoppetShelf> {
    override fun render(blockEntity: TileEntityPoppetShelf, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        poseStack.pushPose()
        poseStack.translate(ROW_OFFSET, 0.6, ROW_OFFSET)
        poseStack.scale(0.5f, 0.5f, 0.5f)
        val fancy = Minecraft.useFancyGraphics()

        var i = 0
        while (i < blockEntity.containerSize) {
            val stack = blockEntity.getItem(i)
            if (!stack.isEmpty) {
                val x = (i % ROW_SIZE) * ROW_FACTOR
                val z = (i / ROW_SIZE) * ROW_FACTOR

                poseStack.pushPose()
                poseStack.translate(x * 0.0625, 0.0, z * 0.0625)

                if (fancy) {
                    val rotational: Float = Util.getMillis() / 3000.0f * 300.0f
                    val factor = i / blockEntity.containerSize.toFloat()
                    val offset = factor * PI.toFloat() * 2
                    poseStack.mulPose(Axis.YP.rotationDegrees(rotational * 0.5f + offset))
                }

                Minecraft.getInstance().itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, combinedLight, combinedOverlay, poseStack, buffer, blockEntity.level!!, 0)
                poseStack.popPose()
            }

            ++i
        }

        poseStack.popPose()
    }

    private companion object {
        private val ROW_SIZE = sqrt(PoppetShelfData.CONTAINER_SIZE.toDouble())
        private val ROW_OFFSET = 1.0 / ROW_SIZE
        private val ROW_FACTOR = 2.0 * ROW_SIZE
    }
}
