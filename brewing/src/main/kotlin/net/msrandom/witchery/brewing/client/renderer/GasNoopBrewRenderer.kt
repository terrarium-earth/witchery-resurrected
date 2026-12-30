package net.msrandom.witchery.brewing.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.brewing.block.entity.TileEntityGasBrew

class GasNoopBrewRenderer(context: BlockEntityRendererProvider.Context) : BlockEntityRenderer<TileEntityGasBrew> {
    override fun render(
        blockEntity: TileEntityGasBrew,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
    }

    override fun shouldRender(blockEntity: TileEntityGasBrew, cameraPos: Vec3): Boolean {
        return false
    }
}
