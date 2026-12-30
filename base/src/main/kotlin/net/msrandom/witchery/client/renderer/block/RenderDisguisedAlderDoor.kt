package net.msrandom.witchery.client.renderer.block

import net.minecraft.world.level.block.DoorBlock
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.RandomSource
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.msrandom.witchery.block.entity.TileEntityAlderDoor
import net.neoforged.neoforge.client.model.data.ModelData

class RenderDisguisedAlderDoor(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityAlderDoor> {
    override fun render(entity: TileEntityAlderDoor, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, combinedLight: Int, combinedOverlay: Int) {
        val normal = entity.blockState
        val lower = if (normal.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) entity.blockPos.below() else entity.blockPos
        val upper = if (normal.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) entity.blockPos.above() else entity.blockPos
        val lowerState = if (lower == entity.blockPos) normal else entity.level!!.getBlockState(lower)
        val upperState = if (upper == entity.blockPos) normal else entity.level!!.getBlockState(upper)

        val disguiseState = (entity.disguiseItem as? BlockItem)?.block?.defaultBlockState()
        val defaultState = disguiseState ?: normal

        if (defaultState.block is DoorBlock && upperState.block is DoorBlock && normal.block == upperState.block && normal.block == lowerState.block) {
            val state = defaultState
                .setValue(DoorBlock.FACING, normal.getValue(DoorBlock.FACING))
                .setValue(DoorBlock.OPEN, lowerState.getValue(DoorBlock.OPEN))
                .setValue(DoorBlock.POWERED, normal.getValue(DoorBlock.POWERED))
                .setValue(DoorBlock.HINGE, upperState.getValue(DoorBlock.HINGE))
                .setValue(DoorBlock.HALF, normal.getValue(DoorBlock.HALF))

            poseStack.pushPose()
            val blockRenderer = Minecraft.getInstance().blockRenderer
            val model = blockRenderer.getBlockModel(state)
            val seed = state.getSeed(entity.blockPos)
            for (renderType in model.getRenderTypes(state, RandomSource.create(seed), ModelData.EMPTY)) {
                blockRenderer.modelRenderer.tesselateBlock(
                    entity.level!!,
                    model,
                    state,
                    entity.blockPos,
                    poseStack,
                    buffer.getBuffer(renderType),
                    true,
                    RandomSource.create(),
                    seed,
                    OverlayTexture.NO_OVERLAY,
                    ModelData.EMPTY,
                    renderType,
                )
            }
            poseStack.popPose()
        }
    }
}
