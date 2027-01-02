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

        // Get from lookup to validate existence
        val plainsHousesPool = pools.getOrThrow(plainsHousesKey)
        val desertHousesPool = pools.getOrThrow(desertHousesKey)
        val snowyHousesPool = pools.getOrThrow(snowyHousesKey)
        val taigaHousesPool = pools.getOrThrow(taigaHousesKey)
        val savannaHousesPool = pools.getOrThrow(savannaHousesKey)

        val empty = Holder.direct(StructureProcessorList(emptyList()))

        fun piece(name: String) = Pair.of<StructurePoolElement, Int>(
            SinglePoolElement.legacy(
                WitcheryVillages.identifier(name).toString(),
                empty,
            ).apply(StructureTemplatePool.Projection.RIGID),
            1,
        )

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

        val elements = listOf(
            piece("apothecary/plains"),
            piece("apothecary/plains_runes"),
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
                            Holder.direct(StructureProcessorList(listOf(VillageBrandingProcessor(structures.getOrThrow(BuiltinStructures.VILLAGE_PLAINS))))),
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
                        StructurePoolElement.legacy(WitcheryVillages.identifier("wall/desert/start").toString())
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
                            bookshop("snowy", 2),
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
                            bookshop("taiga", 2),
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
                            bookshop("savanna", 2),
                        )
                    )
                ),
                false,
            )
            /*.add(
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
            .add(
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
