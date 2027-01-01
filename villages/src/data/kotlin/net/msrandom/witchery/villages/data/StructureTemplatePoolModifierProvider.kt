package net.msrandom.witchery.villages.data

import com.google.common.collect.ImmutableList
import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.worldgen.DesertVillagePools
import net.minecraft.data.worldgen.PlainVillagePools
import net.minecraft.data.worldgen.Pools
import net.minecraft.data.worldgen.ProcessorLists
import net.minecraft.data.worldgen.SnowyVillagePools
import net.minecraft.data.worldgen.TaigaVillagePools
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.levelgen.structure.BuiltinStructures
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.world.SetBookshopBooksProcessor
import net.msrandom.witchery.villages.world.VillageBrandingProcessor
import net.msrandom.witchery.villages.world.WallStructurePoolElement
import net.msrandom.witchery.world.gen.structure.AddNewStructureTemplates
import net.msrandom.witchery.world.gen.structure.TemplatePoolModificationRule
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.function.Function

class StructureTemplatePoolModifierProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val lookup = provider.asGetterLookup()
        val pools = lookup.lookupOrThrow(Registries.TEMPLATE_POOL)
        val processors = lookup.lookupOrThrow(Registries.PROCESSOR_LIST)
        val structures = lookup.lookupOrThrow(Registries.STRUCTURE)

        val plainsHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/plains/houses"))
        val desertHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/desert/houses"))
        val snowyHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/snowy/houses"))
        val taigaHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/taiga/houses"))
        val savannaHousesKey = ResourceKey.create(
            Registries.TEMPLATE_POOL,
            ResourceLocation.withDefaultNamespace("village/savanna/houses")
        )

        val mossify = processors.getOrThrow(ProcessorLists.MOSSIFY_10_PERCENT)
        val meetingMossify = processors.getOrThrow(ProcessorLists.MOSSIFY_70_PERCENT)
        val farm = processors.getOrThrow(ProcessorLists.FARM_PLAINS)

        // Get from lookup to validate existence
        val plainsHousesPool = pools.getOrThrow(plainsHousesKey)
        val desertHousesPool = pools.getOrThrow(desertHousesKey)
        val snowyHousesPool = pools.getOrThrow(snowyHousesKey)
        val taigaHousesPool = pools.getOrThrow(taigaHousesKey)
        val savannaHousesPool = pools.getOrThrow(savannaHousesKey)

        fun bookshop(kind: String, weight: Int): Pair<StructurePoolElement, Int> {
            return Pair.of(
                SinglePoolElement.legacy(
                    WitcheryVillages.identifier("book_shop/$kind").toString(),
                    Holder.direct(
                        StructureProcessorList(
                            listOf(
                                SetBookshopBooksProcessor(
                                    ResourceKey.create(
                                        Registries.LOOT_TABLE,
                                        WitcheryVillages.identifier("chests/bookshop")
                                    )
                                )
                            )
                        )
                    ),
                ).apply(StructureTemplatePool.Projection.RIGID),
                weight,
            )
        }

        fun elementNoProcessors(name: String, weight: Int) = Pair.of<StructurePoolElement, Int>(
            SinglePoolElement.legacy("village/plains/houses/plains_$name")
                .apply(StructureTemplatePool.Projection.RIGID),
            weight,
        )

        fun element(name: String, weight: Int, processors: Holder<StructureProcessorList> = mossify) =
            Pair.of<StructurePoolElement, Int>(
                SinglePoolElement.legacy("village/plains/houses/plains_$name", processors)
                    .apply(StructureTemplatePool.Projection.RIGID),
                weight,
            )

        val empty = Holder.direct(StructureProcessorList(emptyList()))

        val elements = listOf(
            element("small_house_1", 6),
            element("small_house_2", 6),
            element("small_house_3", 6),
            element("small_house_4", 6),
            element("small_house_5", 8),
            element("small_house_6", 3),
            element("small_house_7", 8),
            element("small_house_8", 9),
            element("medium_house_1", 16),
            element("medium_house_2", 16),
            element("big_house_1", 24),
            element("butcher_shop_1", 24),
            element("butcher_shop_2", 24),
            element("tool_smith_1", 2),
            element("fletcher_house_1", 4),
            element("shepherds_house_1", 4),
            element("armorer_house_1", 2),
            element("fisher_cottage_1", 4),
            element("tannery_1", 4),
            element("cartographer_1", 4),
            element("library_1", 60),
            element("library_2", 12),
            element("masons_house_1", 2),
            element("weaponsmith_1", 2),
            element("stable_1", 4),
            elementNoProcessors("stable_2", 4),
            element("large_farm_1", 19, farm),
            element("small_farm_1", 16, farm),
            elementNoProcessors("animal_pen_1", 2),
            elementNoProcessors("animal_pen_2", 2),
            elementNoProcessors("animal_pen_3", 10),
            elementNoProcessors("accessory_1", 12),
            element("meeting_point_4", 24, meetingMossify),
            elementNoProcessors("meeting_point_5", 8),
            Pair.of<StructurePoolElement, Int>(
                SinglePoolElement.legacy(
                    WitcheryVillages.identifier("apothecary/plains").toString(),
                    mossify,
                ).apply(StructureTemplatePool.Projection.RIGID),
                1,
            ),
            Pair.of<StructurePoolElement, Int>(
                SinglePoolElement.legacy(
                    WitcheryVillages.identifier("apothecary/plains_runes").toString(),
                    mossify,
                ).apply(StructureTemplatePool.Projection.RIGID),
                1,
            ),
            bookshop("plains", 2),
        )

        val emptyPool = pools.getOrThrow(Pools.EMPTY)
        val plainsWallStart: Holder<StructureTemplatePool> = Holder.direct(
            StructureTemplatePool(
                emptyPool,
                ImmutableList.of(
                    Pair.of(
                        StructurePoolElement.legacy(
                            WitcheryVillages.identifier("wall/plains/start").toString(),
                            Holder.direct(StructureProcessorList(listOf(VillageBrandingProcessor(structures.getOrThrow(BuiltinStructures.VILLAGE_PLAINS), 256)))),
                        )
                            .apply(StructureTemplatePool.Projection.RIGID),
                        1,
                    )
                )
            ),
        )

        val desertWallStart: Holder<StructureTemplatePool> = Holder.direct(
            StructureTemplatePool(
                emptyPool,
                ImmutableList.of(
                    Pair.of(
                        StructurePoolElement.legacy(
                            WitcheryVillages.identifier("wall/desert/start").toString(),
                            Holder.direct(StructureProcessorList(listOf(VillageBrandingProcessor(structures.getOrThrow(BuiltinStructures.VILLAGE_DESERT), 256)))),
                        )
                            .apply(StructureTemplatePool.Projection.RIGID),
                        1,
                    )
                )
            ),
        )

        val taigaWallStart: Holder<StructureTemplatePool> = Holder.direct(
            StructureTemplatePool(
                emptyPool,
                ImmutableList.of(
                    Pair.of(
                        StructurePoolElement.legacy(WitcheryVillages.identifier("wall/taiga/gatehouse").toString())
                            .apply(StructureTemplatePool.Projection.RIGID),
                        1,
                    )
                )
            ),
        )

        val snowyWallStart: Holder<StructureTemplatePool> = Holder.direct(
            StructureTemplatePool(
                emptyPool,
                ImmutableList.of(
                    Pair.of(
                        StructurePoolElement.legacy(WitcheryVillages.identifier("wall/snowy/gatehouse").toString())
                            .apply(StructureTemplatePool.Projection.RIGID),
                        1,
                    )
                )
            ),
        )

        fun wallStart(path: String, pool: Holder<StructureTemplatePool>, weight: Int): Pair<StructurePoolElement, Int> =
            Pair.of(
                WallStructurePoolElement(
                    pool,
                    WitcheryVillages.identifier("wall_start"),
                    Either.left(ResourceLocation.withDefaultNamespace(path)),
                    empty,
                    StructureTemplatePool.Projection.RIGID,
                    Optional.empty(),
                ),
                weight,
            )

        fun piece(name: String) = Pair.of<StructurePoolElement, Int>(
            SinglePoolElement.legacy(
                WitcheryVillages.identifier(name).toString(),
                empty,
            ).apply(StructureTemplatePool.Projection.RIGID),
            1,
        )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                plainsHousesPool,
                listOf(AddNewStructureTemplates(elements)),
                false,
            )
            .add(
                desertHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            piece("apothecary/desert"),
                            piece("apothecary/desert_runes"),
                            bookshop("desert", 2),
                        )
                    )
                ),
                false,
            )
            .add(
                snowyHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            piece("apothecary/snowy"),
                            piece("apothecary/snowy_runes"),
                            bookshop("snowy", 1),
                        )
                    )
                ),
                false,
            )
            .add(
                taigaHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            piece("apothecary/taiga"),
                            piece("apothecary/taiga_runes"),
                            bookshop("taiga", 1),
                        )
                    )
                ),
                false,
            )
            .add(
                savannaHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            piece("apothecary/savanna"),
                            piece("apothecary/savanna_runes"),
                            bookshop("savanna", 1),
                        )
                    )
                ),
                false,
            )
            .add(
                PlainVillagePools.START,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            wallStart("village/plains/town_centers/plains_fountain_01", plainsWallStart, 50),
                            wallStart("village/plains/town_centers/plains_meeting_point_1", plainsWallStart, 50),
                            wallStart("village/plains/town_centers/plains_meeting_point_2", plainsWallStart, 50),
                            wallStart("village/plains/town_centers/plains_meeting_point_3", plainsWallStart, 50),
                        )
                    )
                ),
                false,
            )
            .add(
                DesertVillagePools.START,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            wallStart("village/desert/town_centers/desert_meeting_point_1", desertWallStart, 98),
                            wallStart("village/desert/town_centers/desert_meeting_point_2", desertWallStart, 98),
                            wallStart("village/desert/town_centers/desert_meeting_point_3", desertWallStart, 49),
                        )
                    )
                ),
                false,
            )
/*            .add(
                TaigaVillagePools.START,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            wallStart("village/taiga/town_centers/taiga_meeting_point_1", taigaWallStart, 49),
                            wallStart("village/taiga/town_centers/taiga_meeting_point_2", taigaWallStart, 49),
                        )
                    )
                ),
                false,
            )
            .add(
                SnowyVillagePools.START,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            wallStart("village/snowy/town_centers/snowy_meeting_point_1", snowyWallStart, 100),
                            wallStart("village/snowy/town_centers/snowy_meeting_point_2", snowyWallStart, 50),
                            wallStart("village/snowy/town_centers/snowy_meeting_point_3", snowyWallStart, 150),
                        )
                    )
                ),
                false,
            )*/
    }

    override fun getName() = "Structure Template Pool Modifiers"
}
