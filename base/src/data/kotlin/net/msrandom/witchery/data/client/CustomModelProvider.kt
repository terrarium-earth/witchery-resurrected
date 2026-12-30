package net.msrandom.witchery.data.client

import com.google.gson.JsonElement
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.blockstates.BlockStateGenerator
import net.minecraft.data.models.model.DelegatedModel
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import java.nio.file.Path
import java.util.concurrent.CompletableFuture
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.Supplier
import java.util.stream.Stream
import kotlin.streams.asSequence

abstract class CustomModelProvider(output: PackOutput) : DataProvider {
    private val blockStatePathProvider =
        output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates")

    private val modelPathProvider =
        output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models")

    override fun run(output: CachedOutput): CompletableFuture<*> {
        val blockStateGenerators = hashMapOf<Block, BlockStateGenerator>()

        val blockStateOutput = Consumer { blockStateGenerator: BlockStateGenerator ->
            val block = blockStateGenerator.block
            val existingGenerator = blockStateGenerators.put(block, blockStateGenerator)

            check(existingGenerator == null) {
                "Duplicate blockstate definition for $block"
            }
        }

        val modelGenerators = hashMapOf<ResourceLocation, Supplier<JsonElement>>()
        val skippedAutoModels = hashSetOf<Item>()

        val modelOutput = BiConsumer { id: ResourceLocation, modelGenerator: Supplier<JsonElement> ->
            val existingGenerator = modelGenerators.put(id, modelGenerator)

            check(existingGenerator == null) {
                "Duplicate model definition for $id"
            }
        }

        val skippedAutoModelsOutput = Consumer { item: Item ->
            skippedAutoModels.add(item)
        }

        provideBlockModels(BlockModelGenerators(blockStateOutput, modelOutput, skippedAutoModelsOutput))
        provideItemModels(ItemModelGenerators(modelOutput))

        val relevantBlocks = requiredBlocks().asSequence()

        val missingBlocks = relevantBlocks.filterNot(blockStateGenerators::contains).toList()

    /* TODO
        check(missingBlocks.isEmpty()) {
            "Missing blockstate definitions for: $missingBlocks"
        }*/

        for (block in requiredBlocks()) {
            val blockItem = Item.BY_BLOCK[block]

            if (blockItem != null) {
                if (skippedAutoModels.contains(blockItem)) {
                    continue
                }

                val modelLocation = ModelLocationUtils.getModelLocation(blockItem)

                if (!modelGenerators.containsKey(modelLocation)) {
                    modelGenerators[modelLocation] = DelegatedModel(ModelLocationUtils.getModelLocation(block))
                }
            }
        }

        return CompletableFuture.allOf(
            this.saveCollection(output, blockStateGenerators) {
                blockStatePathProvider.json(it.builtInRegistryHolder().key().location())
            },
            this.saveCollection(output, modelGenerators) {
                modelPathProvider.json(it)
            }
        )
    }

    abstract fun provideBlockModels(generators: BlockModelGenerators)
    abstract fun provideItemModels(generators: ItemModelGenerators)

    abstract fun requiredBlocks(): Stream<Block>

    override fun getName() = "Models"

    private fun <T> saveCollection(
        output: CachedOutput,
        modelGenerators: MutableMap<T, out Supplier<JsonElement>>,
        pathResolver: (T) -> Path,
    ): CompletableFuture<*> {
        val saveFutures = modelGenerators.entries
            .asSequence()
            .map { (key, modelGenerator) ->
                DataProvider.saveStable(output, modelGenerator.get(), pathResolver(key))
            }
            .toList()

        return CompletableFuture.allOf(*saveFutures.toTypedArray())
    }
}
