package net.msrandom.witchery.werewolves.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.werewolves.block.entity.TileEntityWolfAltar
import net.msrandom.witchery.werewolves.client.renderer.block.model.ModelWolfAltar

class RenderWolfAltar(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityWolfAltar> {
    companion object {
        private val TEXTURE = WitcheryWerewolves.identifier("textures/block/wolf_altar.png")
    }

    private val model = ModelWolfAltar(context.bakeLayer(ModelWolfAltar.LAYER_ID))

    override fun render(
        blockEntity: TileEntityWolfAltar,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        if (blockEntity.blockState.getValue(BlockStateProperties.HALF) == Half.TOP) {
            return
        }

        poseStack.pushPose()
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f))
        poseStack.translate(-0.5f, -1.5f, 0.5f)
        if (blockEntity.hasLevel()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.blockState.getValue(HorizontalDirectionalBlock.FACING).opposite.toYRot()))
        } else {
            poseStack.scale(0.6f, 0.6f, 0.6f)
            poseStack.mulPose(Axis.YP.rotationDegrees(180f))
            poseStack.translate(0.0f, 1.5f, 0.0f)
        }
        model.renderToBuffer(poseStack, bufferSource.getBuffer(model.renderType(TEXTURE)), packedLight, packedOverlay)
        poseStack.popPose()
    }

    override fun shouldRender(blockEntity: TileEntityWolfAltar, cameraPos: Vec3): Boolean {
        return super.shouldRender(blockEntity, cameraPos) || Vec3.atCenterOf(blockEntity.blockPos.above()).closerThan(cameraPos, this.viewDistance.toDouble())
    }
}
