package net.msrandom.witchery.vampires.client.renderer.block

import net.msrandom.witchery.vampires.WitcheryVampires
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.state.properties.BedPart
import net.msrandom.witchery.vampires.block.BlockCoffin
import net.msrandom.witchery.vampires.block.entity.TileEntityCoffin
import net.msrandom.witchery.vampires.client.model.ModelCoffin

class RenderCoffin(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityCoffin> {
    companion object {
        private val TEXTURE_HEAD = ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/block/coffin/coffin_head.png")
        private val TEXTURE_HEAD_INSIDE = ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/block/coffin/coffin_head_inside.png")
        private val TEXTURE_BOTTOM = ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/block/coffin/coffin_bottom.png")
        private val TEXTURE_BOTTOM_INSIDE = ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/block/coffin/coffin_bottom_inside.png")
    }

    private val head = ModelCoffin.Head(context.bakeLayer(ModelCoffin.Head.LAYER_LOCATION))
    private val foot = ModelCoffin.Foot(context.bakeLayer(ModelCoffin.Foot.LAYER_LOCATION))

    override fun render(
        coffin: TileEntityCoffin,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        poseStack.pushPose()
        val color = (coffin.blockState.block as BlockCoffin).color.textureDiffuseColor
        poseStack.translate(0.5, 1.5, 0.5)
        poseStack.mulPose(Axis.ZP.rotationDegrees(180f))
        if (coffin.hasLevel()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(coffin.blockState.getValue(BedBlock.FACING).toYRot()))

            val lidClosedAmount = 1 - (coffin.prevLidAngle + (coffin.lidAngle - coffin.prevLidAngle) * partialTick)
            val angle = (1.0f - lidClosedAmount * lidClosedAmount * lidClosedAmount) * Math.PI.toFloat() / 2.0f * -0.9444444f
            if (coffin.blockState.getValue(BedBlock.PART) == BedPart.FOOT) {
                foot.lid.zRot = angle
                foot.renderToBuffer(poseStack, bufferSource.getBuffer(foot.renderType(TEXTURE_BOTTOM)), packedLight, packedOverlay)
                foot.renderToBuffer(poseStack, bufferSource.getBuffer(foot.renderType(TEXTURE_BOTTOM_INSIDE)), packedLight, packedOverlay, FastColor.ARGB32.color(255, color))
            } else {
                head.lid.zRot = angle
                head.renderToBuffer(poseStack, bufferSource.getBuffer(head.renderType(TEXTURE_HEAD)), packedLight, packedOverlay)
                head.renderToBuffer(poseStack, bufferSource.getBuffer(head.renderType(TEXTURE_HEAD_INSIDE)), packedLight, packedOverlay, FastColor.ARGB32.color(255, color))
            }
        } else {
            head.lid.zRot = 2.3562f
            head.renderToBuffer(poseStack, bufferSource.getBuffer(head.renderType(TEXTURE_HEAD)), packedLight, packedOverlay)
            head.renderToBuffer(poseStack, bufferSource.getBuffer(head.renderType(TEXTURE_HEAD_INSIDE)), packedLight, packedOverlay, FastColor.ARGB32.color(255, color))

            poseStack.translate(0.0, 0.0, -1.0)

            foot.lid.zRot = 2.3562f
            foot.renderToBuffer(poseStack, bufferSource.getBuffer(foot.renderType(TEXTURE_BOTTOM)), packedLight, packedOverlay)
            foot.renderToBuffer(poseStack, bufferSource.getBuffer(foot.renderType(TEXTURE_BOTTOM_INSIDE)), packedLight, packedOverlay, FastColor.ARGB32.color(255, color))
        }

        poseStack.popPose()
    }
}
