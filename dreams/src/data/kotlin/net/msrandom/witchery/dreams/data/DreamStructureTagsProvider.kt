package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.StructureTagsProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.data.worldgen.Structures
import net.minecraft.tags.StructureTags
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets
import net.minecraft.world.level.levelgen.structure.BuiltinStructures
import net.minecraft.world.level.levelgen.structure.StructureSet
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class DreamStructureTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : StructureTagsProvider(output, registries, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(ALLOWED_SPIRIT_WORLD_STRUCTURES)
            .addTag(StructureTags.VILLAGE)
            .add(
                BuiltinStructures.ANCIENT_CITY,
                BuiltinStructures.PILLAGER_OUTPOST,
                BuiltinStructures.SWAMP_HUT,
                BuiltinStructures.IGLOO,
                BuiltinStructures.WOODLAND_MANSION,
                BuiltinStructures.BASTION_REMNANT,
                // GOBLIN_HUT,
            )
    }
}
