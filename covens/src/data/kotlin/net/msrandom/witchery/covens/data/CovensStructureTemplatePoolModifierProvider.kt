package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.datafixers.util.Pair
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.worldgen.ProcessorLists
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool
import net.msrandom.witchery.world.gen.structure.AddNewStructureTemplates
import net.msrandom.witchery.world.gen.structure.TemplatePoolModificationRule
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class CovensStructureTemplatePoolModifierProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val pools = provider.asGetterLookup().lookupOrThrow(Registries.TEMPLATE_POOL)

        val plainsHousesKey = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/plains/houses"))
        val desertHousesKey = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/desert/houses"))
        val snowyHousesKey = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/snowy/houses"))
        val taigaHousesKey = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/taiga/houses"))
        val savannaHousesKey = ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/savanna/houses"))

        // Get from lookup to validate existence
        val plainsHousesPool = pools.getOrThrow(plainsHousesKey)
        val desertHousesPool = pools.getOrThrow(desertHousesKey)
        val snowyHousesPool = pools.getOrThrow(snowyHousesKey)
        val taigaHousesPool = pools.getOrThrow(taigaHousesKey)
        val savannaHousesPool = pools.getOrThrow(savannaHousesKey)

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                plainsHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("village_witch_hut/plain").toString(),
                                ).apply(StructureTemplatePool.Projection.RIGID),
                                1,
                            ),
                        ),
                    ),
                ),
                false,
            )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                desertHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("village_witch_hut/desert").toString(),
                                ).apply(StructureTemplatePool.Projection.RIGID),
                                1,
                            ),
                        ),
                    ),
                ),
                false,
            )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                snowyHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("village_witch_hut/snowy").toString(),
                                ).apply(StructureTemplatePool.Projection.RIGID),
                                1,
                            ),
                        ),
                    ),
                ),
                false,
            )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                taigaHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("village_witch_hut/taiga").toString(),
                                ).apply(StructureTemplatePool.Projection.RIGID),
                                1,
                            ),
                        ),
                    ),
                ),
                false,
            )

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                savannaHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("village_witch_hut/savanna").toString(),
                                ).apply(StructureTemplatePool.Projection.RIGID),
                                1,
                            ),
                        ),
                    ),
                ),
                false,
            )
    }

    override fun getName() = "Structure Template Pool Modifiers"
}
