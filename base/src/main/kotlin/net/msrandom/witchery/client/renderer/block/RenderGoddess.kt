package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityStatueGoddess
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.block.model.ModelGoddessStatue
import org.joml.Quaternionf

class RenderGoddess(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityStatueGoddess> {
    private val model = ModelGoddessStatue(context.bakeLayer(WitcheryModelLayers.STATUE_OF_THE_GODDESS))

    override fun render(entity: TileEntityStatueGoddess, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        if (entity.blockState.getValue(BlockStateProperties.HALF) == Half.TOP) {
            return
        }

        poseStack.pushPose()
        poseStack.translate(0.5, 0.5, 0.5)
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f))
        poseStack.translate(0.0, -1.0, 0.0)

        if (entity.hasLevel()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.blockState.getValue(HorizontalDirectionalBlock.FACING).opposite.toYRot()))
        } else {
            poseStack.scale(0.6f, 0.6f, 0.6f)
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0f))
            poseStack.translate(0.0, 1.5, 0.0)
        }

        model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(TEXTURE)), combinedLight, combinedOverlay)
        poseStack.popPose()
    }

    override fun shouldRender(blockEntity: TileEntityStatueGoddess, cameraPos: Vec3): Boolean {
        return super.shouldRender(blockEntity, cameraPos) || Vec3.atCenterOf(blockEntity.blockPos.above()).closerThan(cameraPos, this.viewDistance.toDouble())
    }

    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/block/statue_of_the_goddess.png")
    }
}
