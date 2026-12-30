package net.msrandom.witchery.symbology.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.witchery.data.AltarArtifactProvider
import net.msrandom.witchery.resources.AltarArtifact
import net.msrandom.witchery.resources.AltarFactor
import net.msrandom.witchery.symbology.item.SymbologyItems
import java.util.concurrent.CompletableFuture

class SymbologyAltarArtifactProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : AltarArtifactProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        addItem(SymbologyItems.mysticBranch, AltarArtifact(enhancement = AltarFactor(ConstantValue.exactly(1f))))
    }
}
