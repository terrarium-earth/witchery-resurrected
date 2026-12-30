package net.msrandom.witchery.werewolves.client.renderer.block

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.Direction
import net.minecraft.util.FastColor
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.werewolves.block.BlockBeartrap
import net.msrandom.witchery.werewolves.block.entity.TileEntityBeartrap
import net.msrandom.witchery.werewolves.client.renderer.block.model.ModelBeartrap

class RenderBeartrap(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityBeartrap> {
    companion object {
        private val TEXTURE = WitcheryWerewolves.identifier("textures/block/beartrap.png")
    }

    private val model = ModelBeartrap(context.bakeLayer(ModelBeartrap.LAYER_ID))

    override fun render(
        blockEntity: TileEntityBeartrap,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        poseStack.pushPose()
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f))
        poseStack.translate(-0.5f, -1.5f, 0.5f)

        if (blockEntity.hasLevel() && blockEntity.blockState.getValue(BlockBeartrap.CLOSED)) {
            model.northSide.xRot = -1.309f
            model.southSide.xRot = 1.309f
        } else {
            model.northSide.xRot = 0f
            model.southSide.xRot = 0f
        }

        var color = -1
        if (blockEntity.hasLevel()) {
            if (blockEntity.blockState.getValue(BlockBeartrap.AXIS) == Direction.Axis.Z) {
                poseStack.mulPose(Axis.YP.rotationDegrees(90f))
            }
            if (blockEntity.invisibleTo(Minecraft.getInstance().player)) {
                color = FastColor.ARGB32.colorFromFloat(WitcheryConfigOptions.beartrapAlpha.toFloat() / 100, 1f, 1f, 1f)
            }
        }

        model.renderToBuffer(poseStack, bufferSource.getBuffer(model.renderType(TEXTURE)), packedLight, packedOverlay, color)

        poseStack.popPose()
    }
}
