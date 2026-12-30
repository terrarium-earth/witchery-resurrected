package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.BiomeTagsProvider
import net.minecraft.tags.BiomeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.Biomes
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.data.world.WitcheryStructures
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

const val STRAW_MAN_STANDARD_NAME = "${WitcheryStructures.STRAW_MAN_NAME}_standard"
const val STRAW_MAN_HOT_NAME = "${WitcheryStructures.STRAW_MAN_NAME}_hot"
const val STRAW_MAN_COLD_NAME = "${WitcheryStructures.STRAW_MAN_NAME}_cold"

@JvmField
val DISALLOWS_STANDARD_STRUCTURES: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("disallows_standard_structures"))

@JvmField
val HAS_STANDARD_STRUCTURES: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_standard_structures"))

@JvmField
val HAS_SNOWY_STRUCTURES: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_snowy_structures"))

@JvmField
val HAS_DESERT_STRUCTURES: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_desert_structures"))

@JvmField
val DISALLOWS_STRAW_MAN_STANDARD: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("disallows_structure/${STRAW_MAN_STANDARD_NAME}"))

@JvmField
val HAS_STRAW_MAN_STANDARD: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_structure/${STRAW_MAN_STANDARD_NAME}"))

@JvmField
val HAS_STRAW_MAN_HOT: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_structure/$STRAW_MAN_HOT_NAME"))

@JvmField
val HAS_STRAW_MAN_COLD: TagKey<Biome> = TagKey.create(Registries.BIOME, WitcheryResurrected.identifier("has_structure/$STRAW_MAN_COLD_NAME"))

class WitcheryBiomeTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : BiomeTagsProvider(output, lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DISALLOWS_STANDARD_STRUCTURES).addTags(
            BiomeTags.IS_RIVER,
            BiomeTags.IS_OCEAN,
            BiomeTags.IS_MOUNTAIN,
            BiomeTags.IS_JUNGLE,
            BiomeTags.IS_BEACH,
            Tags.Biomes.IS_SWAMP,
        )

        tag(HAS_STANDARD_STRUCTURES).add(Biomes.WOODED_BADLANDS)
        tag(HAS_SNOWY_STRUCTURES).addTag(Tags.Biomes.IS_SNOWY_PLAINS)
        tag(HAS_DESERT_STRUCTURES).addTag(Tags.Biomes.IS_DESERT)

        tag(DISALLOWS_STRAW_MAN_STANDARD).addTags(
            DISALLOWS_STANDARD_STRUCTURES,
            HAS_STRAW_MAN_HOT,
            HAS_STRAW_MAN_COLD,
            BiomeTags.IS_JUNGLE,
        )

        tag(HAS_STRAW_MAN_STANDARD).addTag(HAS_STANDARD_STRUCTURES)
        tag(HAS_STRAW_MAN_HOT).addTags(HAS_DESERT_STRUCTURES, Tags.Biomes.IS_HOT)
        tag(HAS_STRAW_MAN_COLD).addTags(HAS_SNOWY_STRUCTURES, Tags.Biomes.IS_COLD)
    }
}
