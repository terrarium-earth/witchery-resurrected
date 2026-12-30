package net.msrandom.witchery.mutations.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.Direction
import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.mutations.block.BlockLeechChest
import net.msrandom.witchery.mutations.block.entity.TileEntityLeechChest
import net.msrandom.witchery.mutations.client.ModelLeechChest

class RenderLeechChest(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityLeechChest> {
    private val model = ModelLeechChest(context.bakeLayer(ModelLeechChest.Companion.MODEL_LAYER))

    override fun render(
        blockEntity: TileEntityLeechChest,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        var direction = Direction.NORTH

        if (blockEntity.hasLevel()) {
            direction = blockEntity.blockState.getValue(BlockLeechChest.FACING)
        }

        poseStack.pushPose()
        poseStack.translate(0f, 1.0f, 1.0f)
        poseStack.scale(1.0f, -1.0f, -1.0f)
        poseStack.translate(0.5f, 0.5f, 0.5f)

        poseStack.mulPose(Axis.YP.rotationDegrees(direction.toYRot()))
        poseStack.translate(0f, -1f, 0f)

        var rot = blockEntity.getOpenNess(partialTick)

        rot = 1.0f - rot
        rot = 1.0f - rot * rot * rot

        model.lid.xRot = -rot

        model.renderToBuffer(poseStack, bufferSource.getBuffer(model.renderType(TEXTURE)), packedLight, packedOverlay)
        poseStack.popPose()
    }

    companion object {
        private val TEXTURE = WitcheryMutations.identifier("textures/block/leech_chest.png")
    }
}
