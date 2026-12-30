package net.msrandom.witchery.villages.data

import com.google.common.collect.ImmutableList
import com.mojang.datafixers.util.Either
import com.mojang.datafixers.util.Pair
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.worldgen.PlainVillagePools
import net.minecraft.data.worldgen.Pools
import net.minecraft.data.worldgen.ProcessorLists
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.world.WallStructurePoolElement
import net.msrandom.witchery.world.gen.structure.AddNewStructureTemplates
import net.msrandom.witchery.world.gen.structure.TemplatePoolModificationRule
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.*
import java.util.concurrent.CompletableFuture

class StructureTemplatePoolModifierProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val lookup = provider.asGetterLookup()
        val pools = lookup.lookupOrThrow(Registries.TEMPLATE_POOL)
        val processors = lookup.lookupOrThrow(Registries.PROCESSOR_LIST)

        val plainsHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/plains/houses"))

        val mossify = processors.getOrThrow(ProcessorLists.MOSSIFY_10_PERCENT)
        val meetingMossify = processors.getOrThrow(ProcessorLists.MOSSIFY_70_PERCENT)
        val farm = processors.getOrThrow(ProcessorLists.FARM_PLAINS)

        // Get from lookup to validate existence
        val plainsHousesPool = pools.getOrThrow(plainsHousesKey)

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
                    WitcheryVillages.identifier("village/apothecary").toString(),
                    mossify,
                ).apply(StructureTemplatePool.Projection.RIGID),
                2,
            ),
            Pair.of<StructurePoolElement, Int>(
                SinglePoolElement.legacy(
                    WitcheryVillages.identifier("village/book_shop").toString(),
                    empty,
                ).apply(StructureTemplatePool.Projection.RIGID),
                2,
            ),
        )

        val emptyPool = pools.getOrThrow(Pools.EMPTY)

        val wallStartPieces = Holder.direct(
            StructureTemplatePool(
                emptyPool,
                ImmutableList.of(
                    Pair.of(
                        StructurePoolElement.legacy(WitcheryVillages.identifier("wall/plains/straight/normal").toString()).apply(StructureTemplatePool.Projection.RIGID),
                        1,
                    )
                )
            ),
        )

        fun wallStart(path: String): Pair<StructurePoolElement, Int> = Pair.of(
            WallStructurePoolElement(
                wallStartPieces,
                WitcheryVillages.identifier("wall_start"),
                Either.left(ResourceLocation.withDefaultNamespace(path)),
                empty,
                StructureTemplatePool.Projection.RIGID,
                Optional.empty(),
            ),
            50,
        )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                plainsHousesPool,
                listOf(AddNewStructureTemplates(elements)),
                false,
            )
            .add(
                PlainVillagePools.START,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            wallStart("village/plains/town_centers/plains_fountain_01"),
                            wallStart("village/plains/town_centers/plains_meeting_point_1"),
                            wallStart("village/plains/town_centers/plains_meeting_point_2"),
                            wallStart("village/plains/town_centers/plains_meeting_point_3"),
                        )
                    )
                ),
                false,
            )
    }

    override fun getName() = "Structure Template Pool Modifiers"
}
