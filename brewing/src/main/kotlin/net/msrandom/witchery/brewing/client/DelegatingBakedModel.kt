package net.msrandom.witchery.brewing.client

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.block.model.BakedQuad
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.client.ChunkRenderTypeSet
import net.neoforged.neoforge.client.model.data.ModelData
import net.neoforged.neoforge.common.util.TriState

@Suppress("JavaDefaultMethodsNotOverriddenByDelegation")
abstract class DelegatingBakedModel(protected val delegate: BakedModel) : BakedModel by delegate {
    override fun getQuads(
        state: BlockState?,
        side: Direction?,
        rand: RandomSource,
        data: ModelData,
        renderType: RenderType?,
    ): List<BakedQuad> = delegate.getQuads(state, side, rand, data, renderType)

    override fun useAmbientOcclusion(
        state: BlockState,
        data: ModelData,
        renderType: RenderType
    ): TriState = delegate.useAmbientOcclusion(state, data, renderType)

    override fun applyTransform(
        transformType: ItemDisplayContext,
        poseStack: PoseStack,
        applyLeftHandTransform: Boolean
    ): BakedModel = delegate.applyTransform(transformType, poseStack, applyLeftHandTransform)

    override fun getModelData(
        level: BlockAndTintGetter,
        pos: BlockPos,
        state: BlockState,
        modelData: ModelData
    ): ModelData = delegate.getModelData(level, pos, state, modelData)

    override fun getParticleIcon(data: ModelData): TextureAtlasSprite = delegate.getParticleIcon(data)

    override fun getRenderTypes(
        state: BlockState,
        rand: RandomSource,
        data: ModelData
    ): ChunkRenderTypeSet = delegate.getRenderTypes(state, rand, data)

    override fun getRenderTypes(
        itemStack: ItemStack,
        fabulous: Boolean
    ): List<RenderType> = delegate.getRenderTypes(itemStack, fabulous)

    abstract override fun getRenderPasses(itemStack: ItemStack, fabulous: Boolean): List<BakedModel>

    override fun getTransforms() = delegate.transforms
}
