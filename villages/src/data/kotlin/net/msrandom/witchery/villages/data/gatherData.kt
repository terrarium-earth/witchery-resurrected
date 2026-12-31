@file:EventBusSubscriber(modid = WitcheryVillages.MOD_ID)

package net.msrandom.witchery.villages.data

import com.google.common.collect.ImmutableList
import com.mojang.datafixers.util.Pair
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.worldgen.Pools
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.data.client.VillagesLanguageProvider
import net.msrandom.witchery.villages.data.client.VillagesModelProvider
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import kotlin.collections.plus

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(Registries.TEMPLATE_POOL) {
                val pools = it.lookup(Registries.TEMPLATE_POOL)
                val emptyPool = pools.getOrThrow(Pools.EMPTY)

                fun wallPiece(name: String, weight: Int): Pair<StructurePoolElement, Int> = Pair.of(
                    StructurePoolElement.legacy(WitcheryVillages.identifier(name).toString()).apply(StructureTemplatePool.Projection.RIGID),
                    weight,
                )

                val straightWallPieces = listOf(
                    wallPiece("wall/plains/straight/normal", 20),
                    wallPiece("wall/plains/straight/barrel", 5),
                    wallPiece("wall/plains/straight/ladder", 5),
                    wallPiece("wall/plains/gatehouse", 1),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("plains_wall")),
                    StructureTemplatePool(
                        emptyPool,
                        straightWallPieces + listOf(
                            wallPiece("wall/plains/corner/in", 1),
                            wallPiece("wall/plains/corner/out", 1),
                        )
                    ),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("plains_wall/straight")),
                    StructureTemplatePool(emptyPool, straightWallPieces),
                )
            }
    )

    val output = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.addProvider(StructureTemplatePoolModifierProvider(output, lookupProvider))
    event.addProvider(VillageJigsawModifiers(output, lookupProvider))
    event.addProvider(VillagesPoiTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(VillagesRecipeProvider(output, lookupProvider))
    event.addProvider(VillagesBlockTagsProvider(output, lookupProvider, existingFileHelper))

    event.addProvider(
        LootTableProvider(
            output,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(::VillagesBlockLootSubProvider, LootContextParamSets.BLOCK)
            ),
            lookupProvider,
        )
    )

    event.generator.addProvider(event.includeClient(), VillagesModelProvider(output))
    event.generator.addProvider(event.includeClient(), VillagesLanguageProvider(output))
}
