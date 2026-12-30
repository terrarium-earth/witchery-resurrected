package net.msrandom.witchery.villages.data.client

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.data.PackOutput
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.blockstates.MultiVariantGenerator
import net.minecraft.data.models.blockstates.PropertyDispatch
import net.minecraft.data.models.blockstates.Variant
import net.minecraft.data.models.blockstates.VariantProperties
import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.model.TextureSlot
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.client.CustomModelProvider
import net.msrandom.witchery.data.client.blockId
import net.msrandom.witchery.data.client.blockModel
import net.msrandom.witchery.init.PERPETUAL_ICE_SET
import net.msrandom.witchery.villages.block.BlockStockade
import net.msrandom.witchery.villages.block.VillageBlocks
import java.util.*
import kotlin.streams.asStream

class VillagesModelProvider(output: PackOutput) : CustomModelProvider(output) {
    private val stockadeTemplate = stockadeTemplate()
    private val doubleStockadeTemplate = stockadeTemplate("_double")
    private val fullStockadeTemplate = stockadeTemplate("_full")
    private val blockStockadeTemplate = stockadeTemplate("_block")
    private val blockDoubleStockadeTemplate = stockadeTemplate("_block_double")
    private val blockFullStockadeTemplate = stockadeTemplate("_block_full")

    private fun stockadeTemplate(suffix: String? = null) = ModelTemplate(
        Optional.of(WitcheryVillages.identifier("block/stockade${suffix.orEmpty()}")),
        Optional.ofNullable(suffix),
        TextureSlot.SIDE,
        TextureSlot.TOP
    )

    override fun provideBlockModels(generators: BlockModelGenerators) {
        fun stockade(block: Block, texture: ResourceLocation, top: ResourceLocation = texture) {
            val textureMapping = TextureMapping()
                .put(TextureSlot.SIDE, texture)
                .put(TextureSlot.TOP, top)

            val stockade = stockadeTemplate.create(block, textureMapping, generators.modelOutput)
            val doubleStockade = doubleStockadeTemplate.create(block, textureMapping, generators.modelOutput)
            val fullStockade = fullStockadeTemplate.create(block, textureMapping, generators.modelOutput)
            val blockStockade = blockStockadeTemplate.create(block, textureMapping, generators.modelOutput)
            val blockDoubleStockade = blockDoubleStockadeTemplate.create(block, textureMapping, generators.modelOutput)
            val blockFullStockade = blockFullStockadeTemplate.create(block, textureMapping, generators.modelOutput)

            val variants = MultiVariantGenerator
                .multiVariant(block)
                .with(
                    PropertyDispatch.property(BlockStockade.CONNECTIONS)
                        .select(0, Variant.variant().with(VariantProperties.MODEL, stockade))
                        .select(1, Variant.variant().with(VariantProperties.MODEL, doubleStockade))
                        .select(2, Variant.variant().with(VariantProperties.MODEL, doubleStockade).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
                        .select(3, Variant.variant().with(VariantProperties.MODEL, fullStockade))
                        .select(4, Variant.variant().with(VariantProperties.MODEL, blockStockade))
                        .select(5, Variant.variant().with(VariantProperties.MODEL, blockDoubleStockade))
                        .select(6, Variant.variant().with(VariantProperties.MODEL, blockDoubleStockade).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
                        .select(7, Variant.variant().with(VariantProperties.MODEL, blockFullStockade))
                )

            generators.blockStateOutput.accept(variants)
        }

        fun woodStockade(block: Block, texture: ResourceLocation) = stockade(block, texture, texture.withSuffix("_top"))

        fun woodStockade(block: BlockStockade) {
            val blockModel = blockModel(blockId(block.base))

            woodStockade(block, blockModel)
        }

        for ((_, value) in VillageBlocks.stockades) {
            if (value.type == PERPETUAL_ICE_SET || value.type == BlockSetType.BAMBOO) {
                stockade(value, blockModel(blockId(value.base)))
            } else {
                woodStockade(value)
            }
        }
    }

    override fun provideItemModels(generators: ItemModelGenerators) {
    }

    override fun requiredBlocks() = VillageBlocks.stockades.asSequence().map {
        val block: Block = it.value
        block
    }.asStream()
}
