package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.model.WolfModel
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityAreaRiteProtection
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelMandrake
import net.msrandom.witchery.init.WitcheryBlocks
import org.joml.Quaternionf

class AreaRiteProtectionRenderer(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityAreaRiteProtection> {
    companion object {
        private val OCCLUDED_SUMMONS_TEXTURE = WitcheryResurrected.identifier("textures/block/statue_of_occluded_summons.png")
        private val BROKEN_CURSES_TEXTURE = WitcheryResurrected.identifier("textures/block/statue_of_broken_curses.png")
    }

    private val mandrakeModel = ModelMandrake(context.bakeLayer(WitcheryModelLayers.MANDRAKE))
    private val wolfModel = WolfModel<Wolf>(context.bakeLayer(ModelLayers.WOLF))

    override fun render(entity: TileEntityAreaRiteProtection, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        if (entity.blockState.block == WitcheryBlocks.BROKEN_CURSES_STATUE) {
            poseStack.pushPose()
            poseStack.translate(0.5, 0.5, 0.5)
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f))
            poseStack.translate(0.0, -0.26, 0.0)
            poseStack.scale(0.5f, 0.5f, 0.5f)
            if (entity.hasLevel()) {
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.blockState.getValue(HorizontalDirectionalBlock.FACING).toYRot()))
            } else {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0f))
            }

            wolfModel.renderToBuffer(poseStack, buffer.getBuffer(wolfModel.renderType(BROKEN_CURSES_TEXTURE)), combinedLight, combinedOverlay)
            poseStack.popPose()
        } else {
            poseStack.pushPose()
            poseStack.translate(0.5, 0.745, 0.5)
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f))
            poseStack.scale(0.5f, 0.5f, 0.5f)
            RenderSystem.disableCull()

            if (entity.hasLevel()) {
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.blockState.getValue(HorizontalDirectionalBlock.FACING).toYRot()))
            }

            mandrakeModel.renderToBuffer(poseStack, buffer.getBuffer(mandrakeModel.renderType(OCCLUDED_SUMMONS_TEXTURE)), combinedLight, combinedOverlay)
            RenderSystem.enableCull()
            poseStack.popPose()
        }
    }
}
