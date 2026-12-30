package net.msrandom.witchery.villages.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.StructureTags
import net.msrandom.witchery.villages.JigsawStructureModifier
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class VillageJigsawModifiers(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val modifier = JigsawStructureModifier(
            5,
            16,
        )

        builder(JigsawStructureModifier.DATA_MAP).add(StructureTags.VILLAGE, modifier, false)
    }

    override fun getName() = "Jigsaw Modifiers"
}
