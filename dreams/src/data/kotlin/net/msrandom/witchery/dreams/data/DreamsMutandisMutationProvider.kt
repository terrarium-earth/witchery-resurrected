package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.datafixers.util.Either
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NetherWartBlock
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemMutandis
import net.msrandom.witchery.tags.LateBound
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.Optional
import java.util.concurrent.CompletableFuture

class DreamsMutandisMutationProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val builder = builder(ItemMutandis.MutandisPlantMutation.DATA_MAP)

        builder.add(
            Blocks.NETHER_WART.builtInRegistryHolder(),
            LateBound(
                ItemMutandis.MutandisPlantMutation(
                    Optional.of(Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3)),
                    Optional.of(WitcheryDreams.SPIRIT_WORLD),
                    HolderSet.direct(WitcheryIngredientItems.mutandis.builtInRegistryHolder()),
                    Optional.empty(),
                    Either.left(ConstantValue.exactly(0.05556f)),
                ),
            ),
            false,
        )
    }

    override fun getName() = "Mutandis Mutations"
}
