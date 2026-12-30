package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.BiomeTagsProvider
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.data.tags.DISALLOWS_STANDARD_STRUCTURES
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val DISALLOWS_WISPY_COTTON: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryDreams.identifier("disallows_wispy_cotton"))

class DreamsBiomeTagsProvider(
    packOutput: PackOutput,
    provider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BiomeTagsProvider(packOutput, provider, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DISALLOWS_WISPY_COTTON).addTag(DISALLOWS_STANDARD_STRUCTURES)
    }
}
