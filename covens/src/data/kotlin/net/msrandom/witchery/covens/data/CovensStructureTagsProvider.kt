package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.StructureTagsProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagKey
import net.minecraft.world.level.levelgen.structure.StructureSet
import net.msrandom.witchery.dreams.data.ALLOWED_SPIRIT_WORLD_STRUCTURES
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

private val WITCH_SHACK_TAG = TagKey.create(Registries.STRUCTURE, WitcheryCovens.identifier(WITCH_SHACK_NAME))

class CovensStructureTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : StructureTagsProvider(output, registries, WitcheryCovens.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WITCH_SHACK_TAG).add(
            STANDARD_WITCH_SHACK,
            SNOWY_WITCH_SHACK,
            TAIGA_WITCH_SHACK,
            DESERT_WITCH_SHACK,
            SAVANNA_WITCH_SHACK,
        )

        tag(ALLOWED_SPIRIT_WORLD_STRUCTURES)
            .addTag(WITCH_SHACK_TAG)
            .add(COVEN_CIRCLE)
    }
}
