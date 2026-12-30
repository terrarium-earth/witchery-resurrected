package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.datafixers.util.Pair
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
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

        val plainsHousesKey =
            ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/plains/houses"))

        // Get from lookup to validate existence
        val plainsHousesPool = pools.getOrThrow(plainsHousesKey)

        builder(TemplatePoolModificationRule.DATA_MAP)
            .add(
                plainsHousesPool,
                listOf(
                    AddNewStructureTemplates(
                        listOf(
                            Pair.of(
                                SinglePoolElement.legacy(
                                    WitcheryCovens.identifier("witch_hut").toString(),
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
