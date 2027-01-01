package net.msrandom.witchery.villages.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.StructureTags
import net.minecraft.world.level.levelgen.structure.BuiltinStructures
import net.msrandom.witchery.villages.JigsawStructureModifier
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class VillageJigsawModifiers(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        builder(JigsawStructureModifier.DATA_MAP)
            .add(
                BuiltinStructures.VILLAGE_PLAINS,
                JigsawStructureModifier(
                    6,
                    16,
                ),
                false,
            )
            .add(
                BuiltinStructures.VILLAGE_DESERT,
                JigsawStructureModifier(
                    4,
                    12,
                ),
                false,
            )
            .add(
                BuiltinStructures.VILLAGE_TAIGA,
                JigsawStructureModifier(
                    2,
                    6,
                ),
                false,
            )
    }

    override fun getName() = "Jigsaw Modifiers"
}
