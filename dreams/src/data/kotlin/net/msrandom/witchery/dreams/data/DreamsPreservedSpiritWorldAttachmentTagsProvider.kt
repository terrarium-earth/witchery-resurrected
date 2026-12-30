package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.world.SpiritWorldDataHandler
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.concurrent.CompletableFuture

class DreamsPreservedSpiritWorldAttachmentTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<AttachmentType<*>>(output, NeoForgeRegistries.Keys.ATTACHMENT_TYPES, registries, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(SpiritWorldDataHandler.SPIRIT_WORLD_PRESERVED_ATTACHMENTS)
            .add(
                DreamsDataExtensions.NIGHTMARE_TYPES.key!!,
                DreamsDataExtensions.AWAKE_POSITION.key!!,
                DreamsDataExtensions.MANIFESTED_GHOST.key!!,
                DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING.key!!,
            )
    }
}
