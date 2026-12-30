package net.msrandom.witchery.client.model

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonObject
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.block.model.BakedQuad
import net.minecraft.client.renderer.block.model.ItemOverrides
import net.minecraft.client.renderer.block.model.ItemTransforms
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.client.resources.model.Material
import net.minecraft.client.resources.model.ModelBaker
import net.minecraft.client.resources.model.ModelState
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Vec3i
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.client.ChunkRenderTypeSet
import net.neoforged.neoforge.client.model.data.ModelData
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry
import net.neoforged.neoforge.common.util.TriState
import java.util.function.Function

class ModelOffsetLoader : IGeometryLoader<ModelOffsetLoader.OffsetModel> {
    private val codec: MapCodec<OffsetModel> = RecordCodecBuilder.mapCodec { instance ->
        instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(OffsetModel::modelId),
            RecordCodecBuilder.mapCodec { offsetInstance ->
                offsetInstance.group(
                    Codec.INT.optionalFieldOf("x", 0).forGetter(Vec3i::getX),
                    Codec.INT.optionalFieldOf("y", 0).forGetter(Vec3i::getY),
                    Codec.INT.optionalFieldOf("z", 0).forGetter(Vec3i::getZ),
                ).apply(offsetInstance, ::Vec3i)
            }.forGetter(OffsetModel::offset),
        ).apply(instance, ::OffsetModel)
    }

    override fun read(
        jsonObject: JsonObject,
        jsonDeserializationContext: JsonDeserializationContext,
    ): OffsetModel {
        val decodeResult = JsonOps.INSTANCE.getMap(jsonObject).flatMap {
            codec.decode(JsonOps.INSTANCE, it)
        }

        return decodeResult.orThrow
    }

    class OffsetModel(
        val modelId: ResourceLocation,
        val offset: Vec3i,
    ) : IUnbakedGeometry<OffsetModel> {
        override fun bake(
            bakingContext: IGeometryBakingContext,
            modelBaker: ModelBaker,
            function: Function<Material, TextureAtlasSprite>,
            modelState: ModelState,
            itemOverrides: ItemOverrides,
        ): BakedModel? = modelBaker.bake(modelId, modelState, function)?.let {
            BakedOffsetModel(it, offset)
        }
    }

    @Suppress("JavaDefaultMethodsNotOverriddenByDelegation")
    private class BakedOffsetModel(
        private val delegate: BakedModel,
        private val offset: Vec3i,
    ) : BakedModel by delegate {
        override fun getQuads(
            state: BlockState?,
            side: Direction?,
            rand: RandomSource,
            data: ModelData?,
            renderType: RenderType?,
        ): List<BakedQuad> = delegate.getQuads(state, side, rand, data, renderType)

        override fun useAmbientOcclusion(
            state: BlockState,
            data: ModelData,
            renderType: RenderType?,
        ): TriState = delegate.useAmbientOcclusion(state, data, renderType)

        override fun applyTransform(
            transformType: ItemDisplayContext,
            poseStack: PoseStack,
            applyLeftHandTransform: Boolean,
        ): BakedModel {
            poseStack.translate(
                offset.x / 16f,
                offset.y / 16f,
                offset.z / 16f,
            )

            return delegate.applyTransform(transformType, poseStack, applyLeftHandTransform)
        }

        override fun getModelData(
            level: BlockAndTintGetter?,
            pos: BlockPos?,
            state: BlockState,
            modelData: ModelData?,
        ): ModelData = delegate.getModelData(level, pos, state, modelData)

        override fun getParticleIcon(data: ModelData): TextureAtlasSprite? = delegate.getParticleIcon(data)

        override fun getRenderTypes(
            state: BlockState?,
            rand: RandomSource?,
            data: ModelData?
        ): ChunkRenderTypeSet = delegate.getRenderTypes(state, rand, data)

        override fun getRenderTypes(
            stack: ItemStack?,
            fabulous: Boolean
        ): List<RenderType> = delegate.getRenderTypes(stack, fabulous)

        override fun getRenderPasses(
            stack: ItemStack?,
            fabulous: Boolean
        ): List<BakedModel> = delegate.getRenderPasses(stack, fabulous)

        override fun getTransforms(): ItemTransforms? = delegate.transforms
    }
}
