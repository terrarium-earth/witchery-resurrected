package net.msrandom.witchery.dreams.client.renderer.block

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.dreams.block.BlockSpinningWheel
import net.msrandom.witchery.dreams.block.entity.TileEntitySpinningWheel

class RenderSpinningWheel(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntitySpinningWheel> {
    companion object {
        private val TEXTURE = WitcheryDreams.identifier("textures/block/spinning_wheel.png")
    }

    private val model = ModelSpinningWheel(context.bakeLayer(ModelSpinningWheel.MODEL_LAYER))

    override fun render(
        blockEntity: TileEntitySpinningWheel,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        poseStack.pushPose()
        poseStack.translate(0.5, 0.5, 0.5)
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f))
        poseStack.translate(0.0f, -1.0f, 0.0f)

        if (blockEntity.hasLevel()) {
            val direction = blockEntity.blockState.getValue(BlockSpinningWheel.FACING)
            poseStack.mulPose(Axis.YP.rotationDegrees(direction.opposite.toYRot()))
        }

        val spinning = blockEntity.recipeProgress > 0 && blockEntity.recipeProgress < TileEntitySpinningWheel.TOTAL_RECIPE_TIME && blockEntity.powered

        model.wheel.zRot = if (spinning) {
            blockEntity.ticks / -2.25f % 360f
        } else {
            0.0f
        }

        model.wool.yRot = if (spinning) {
            blockEntity.ticks / 2.25f % 360f
        } else {
            0.0f
        }

        model.renderToBuffer(
            poseStack,
            bufferSource.getBuffer(model.renderType(TEXTURE)),
            packedLight,
            packedOverlay,
        )

        poseStack.popPose()
    }
}
