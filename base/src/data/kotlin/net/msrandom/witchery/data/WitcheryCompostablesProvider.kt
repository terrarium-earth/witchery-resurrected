package net.msrandom.witchery.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.neoforged.neoforge.common.data.DataMapProvider
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps
import java.util.concurrent.CompletableFuture

class WitcheryCompostablesProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        builder(NeoForgeDataMaps.COMPOSTABLES)
            .add(
                WitcheryBlocks.mandrakeCrop.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryBlocks.artichokeCrop.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryBlocks.belladonnaCrop.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryBlocks.snowbellCrop.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.ALDER.sapling.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.ALDER.leaves.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.HAWTHORN.sapling.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.HAWTHORN.leaves.asItem().builtInRegistryHolder(),
                Compostable(0.5f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.ROWAN.sapling.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryWoodTypes.ROWAN.leaves.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryIngredientItems.MANDRAKE_ROOT.builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.SPANISH_MOSS.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.GLINT_WEED.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.EMBER_MOSS.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.ENDER_BRAMBLE.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.WILD_BRAMBLE.asItem().builtInRegistryHolder(),
                Compostable(0.65f, false),
                false,
            )
            .add(
                WitcheryBlocks.VOID_BRAMBLE.asItem().builtInRegistryHolder(),
                Compostable(0.85f, false),
                false,
            )
            .add(
                WitcheryIngredientItems.BELLADONNA.builtInRegistryHolder(),
                Compostable(0.85f, false),
                false,
            )
            .add(
                WitcheryIngredientItems.ROWAN_BERRIES.builtInRegistryHolder(),
                Compostable(1f, false),
                false,
            )
            .add(
                WitcheryBlocks.WICKER_BUNDLE.asItem().builtInRegistryHolder(),
                Compostable(1f, false),
                false,
            )
    }

    override fun getName() = "Compostables"
}
