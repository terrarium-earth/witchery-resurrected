package net.msrandom.witchery.infusions.client

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.RenderShape
import net.msrandom.witchery.infusions.entity.EntityThrownEarth
import net.neoforged.neoforge.client.RenderTypeHelper
import net.neoforged.neoforge.client.model.data.ModelData

class RenderThrownEarth(context: EntityRendererProvider.Context) : EntityRenderer<EntityThrownEarth>(context) {
    private val dispatcher = context.blockRenderDispatcher

    init {
        shadowRadius = 0.5f
    }

    override fun render(
        entity: EntityThrownEarth,
        entityYaw: Float,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int
    ) {
        val state = entity.state
        if (state == null || state.renderShape != RenderShape.MODEL) {
            return
        }

        val level = entity.level()
        if (state == level.getBlockState(entity.blockPosition())) {
            return
        }

        poseStack.pushPose()

        val pos = BlockPos.containing(entity.x, entity.boundingBox.maxY, entity.z)

        poseStack.translate(-0.5, 0.0, -0.5)

        val model = dispatcher.getBlockModel(state)

        for (renderType in model.getRenderTypes(
            state,
            RandomSource.create(state.getSeed(entity.origin)),
            ModelData.EMPTY
        )) {
            this.dispatcher.modelRenderer.tesselateBlock(
                level,
                this.dispatcher.getBlockModel(state),
                state,
                pos,
                poseStack,
                bufferSource.getBuffer(RenderTypeHelper.getMovingBlockRenderType(renderType)),
                false,
                RandomSource.create(),
                state.getSeed(entity.origin),
                OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY,
                renderType
            )
        }

        poseStack.popPose()

        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight)
    }

    override fun getTextureLocation(entity: EntityThrownEarth): ResourceLocation = TextureAtlas.LOCATION_BLOCKS
}
