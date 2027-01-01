@file:EventBusSubscriber(modid = WitcheryVillages.MOD_ID)

package net.msrandom.witchery.villages.data

import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.worldgen.Pools
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.levelgen.structure.BuiltinStructures
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.data.client.VillagesLanguageProvider
import net.msrandom.witchery.villages.data.client.VillagesModelProvider
import net.msrandom.witchery.villages.world.VillageBrandingProcessor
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
                val structures = it.lookup(Registries.STRUCTURE)
                val emptyPool = pools.getOrThrow(Pools.EMPTY)

                fun wallPiece(name: String, weight: Int, projection: StructureTemplatePool.Projection = StructureTemplatePool.Projection.RIGID): Pair<StructurePoolElement, Int> = Pair.of(
                    StructurePoolElement.legacy(WitcheryVillages.identifier(name).toString()).apply(projection),
                    weight,
                )

                val plainsGatehouse: Pair<StructurePoolElement, Int> = Pair.of(
                    StructurePoolElement.legacy(
                        WitcheryVillages.identifier("wall/plains/gatehouse").toString(),
                        Holder.direct(StructureProcessorList(listOf(VillageBrandingProcessor(structures.getOrThrow(BuiltinStructures.VILLAGE_PLAINS), 256)))),
                    ).apply(StructureTemplatePool.Projection.RIGID),
                    1,
                )

                val plainsStraightWallPieces = listOf(
                    wallPiece("wall/plains/straight/normal", 20),
                    wallPiece("wall/plains/straight/barrel", 5),
                    wallPiece("wall/plains/straight/ladder", 5),
                    plainsGatehouse,
                )

                val desertStraightWallPieces = listOf(
                    wallPiece("wall/desert/straight", 30, StructureTemplatePool.Projection.TERRAIN_MATCHING),
                    wallPiece("wall/desert/gatehouse", 1),
                )

                val taigaStraightWallPieces = listOf(wallPiece("wall/taiga/straight", 1, StructureTemplatePool.Projection.TERRAIN_MATCHING))

                val snowyStraightWallPieces = listOf(wallPiece("wall/snowy/straight", 1, StructureTemplatePool.Projection.TERRAIN_MATCHING))

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("plains_wall")),
                    StructureTemplatePool(
                        emptyPool,
                        plainsStraightWallPieces + listOf(
                            wallPiece("wall/plains/corner/in", 1),
                            wallPiece("wall/plains/corner/out", 1),
                        )
                    ),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("desert_wall")),
                    StructureTemplatePool(
                        emptyPool,
                        desertStraightWallPieces + listOf(
                            wallPiece("wall/desert/corner/in", 1),
                            wallPiece("wall/desert/corner/out", 1),
                        )
                    ),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("taiga_wall")),
                    StructureTemplatePool(
                        emptyPool,
                        taigaStraightWallPieces + listOf(
                            wallPiece("wall/taiga/corner/in", 1),
                            wallPiece("wall/taiga/corner/out", 1),
                        )
                    ),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("snowy_wall")),
                    StructureTemplatePool(
                        emptyPool,
                        snowyStraightWallPieces + listOf(
                            wallPiece("wall/snowy/corner/in", 1),
                            wallPiece("wall/snowy/corner/out", 1),
                        )
                    ),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("plains_wall/straight")),
                    StructureTemplatePool(emptyPool, plainsStraightWallPieces),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("desert_wall/straight")),
                    StructureTemplatePool(emptyPool, desertStraightWallPieces),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("taiga_wall/straight")),
                    StructureTemplatePool(emptyPool, taigaStraightWallPieces),
                )

                it.register(
                    ResourceKey.create(Registries.TEMPLATE_POOL, WitcheryVillages.identifier("snowy_wall/straight")),
                    StructureTemplatePool(emptyPool, snowyStraightWallPieces),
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
