package net.msrandom.witchery.mutations.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.FamiliarInfoProvider
import net.msrandom.witchery.entity.familiar.FamiliarInfo
import net.msrandom.witchery.mutations.entity.MutationEntities
import java.util.concurrent.CompletableFuture

class MutationFamiliarInfoProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : FamiliarInfoProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        add(MutationEntities.owl, FamiliarInfo(unbindAbsorption = 5f))
    }
}
