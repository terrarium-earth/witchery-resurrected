package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.BiomeTagsProvider
import net.minecraft.tags.BiomeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.tags.DISALLOWS_STANDARD_STRUCTURES
import net.msrandom.witchery.data.tags.HAS_DESERT_STRUCTURES
import net.msrandom.witchery.data.tags.HAS_SNOWY_STRUCTURES
import net.msrandom.witchery.data.tags.HAS_STANDARD_STRUCTURES
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

const val WITCH_SHACK_NAME = "witch_shack"
const val WITCH_SHACK_SAVANNA_NAME = "${WITCH_SHACK_NAME}_savanna"
const val WITCH_SHACK_DESERT_NAME = "${WITCH_SHACK_NAME}_desert"
const val WITCH_SHACK_TAIGA_NAME = "${WITCH_SHACK_NAME}_taiga"
const val WITCH_SHACK_SNOWY_NAME = "${WITCH_SHACK_NAME}_snowy"

const val COVEN_CIRCLE_NAME = "coven_circle"

val HAS_WITCH_SHACK_SNOWY_TAG = tag(WITCH_SHACK_SNOWY_NAME)
val HAS_WITCH_SHACK_DESERT_TAG = tag(WITCH_SHACK_DESERT_NAME)
val HAS_WITCH_SHACK_TAIGA_TAG = tag(WITCH_SHACK_TAIGA_NAME)
val HAS_WITCH_SHACK_SAVANNA_TAG = tag(WITCH_SHACK_SAVANNA_NAME)
val HAS_WITCH_SHACK_STANDARD_TAG = tag("${WITCH_SHACK_NAME}_standard")
val HAS_COVEN_CIRCLE_TAG = tag(COVEN_CIRCLE_NAME)

val DISALLOWS_WITCH_SHACK_STANDARD_TAG = tag("${WITCH_SHACK_NAME}_standard", "disallows_structure")
val DISALLOWS_COVEN_CIRCLE_TAG = tag(COVEN_CIRCLE_NAME, "disallows_structure")

private fun tag(name: String, kind: String = "has_structure"): TagKey<Biome> =
    TagKey.create(Registries.BIOME, WitcheryCovens.identifier("$kind/$name"))

class CovensBiomeTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BiomeTagsProvider(
    output,
    lookupProvider,
    WitcheryCovens.MOD_ID,
    existingFileHelper,
) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DISALLOWS_WITCH_SHACK_STANDARD_TAG).addTags(
            DISALLOWS_STANDARD_STRUCTURES,
                HAS_WITCH_SHACK_SNOWY_TAG,
                HAS_WITCH_SHACK_DESERT_TAG,
                HAS_WITCH_SHACK_TAIGA_TAG,
                HAS_WITCH_SHACK_SAVANNA_TAG,
                BiomeTags.IS_JUNGLE,
        )

        tag(HAS_WITCH_SHACK_STANDARD_TAG).addTag(HAS_STANDARD_STRUCTURES)
        tag(HAS_WITCH_SHACK_DESERT_TAG).addTag(HAS_DESERT_STRUCTURES)
        tag(HAS_WITCH_SHACK_SNOWY_TAG).addTag(HAS_SNOWY_STRUCTURES)
        tag(HAS_WITCH_SHACK_TAIGA_TAG).addTag(BiomeTags.IS_TAIGA)
        tag(HAS_WITCH_SHACK_SAVANNA_TAG).addTag(BiomeTags.IS_SAVANNA)

        tag(DISALLOWS_COVEN_CIRCLE_TAG).addTags(DISALLOWS_STANDARD_STRUCTURES, BiomeTags.IS_JUNGLE)

        tag(HAS_COVEN_CIRCLE_TAG).addTag(HAS_STANDARD_STRUCTURES)
    }
}
