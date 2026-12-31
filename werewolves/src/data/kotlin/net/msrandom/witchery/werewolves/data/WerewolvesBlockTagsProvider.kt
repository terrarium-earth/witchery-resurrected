package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.werewolves.block.BlockSilverVat
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WerewolvesBlockTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(packOutput, lookupProvider, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BlockSilverVat.SILVER_VAT_ATTACHMENT_BASE)
            .addTag(Tags.Blocks.PLAYER_WORKSTATIONS_FURNACES)
            .add(Blocks.BLAST_FURNACE)

        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED).add(WerewolvesBlocks.wolfAltar)

        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
            WerewolvesBlocks.beartrap,
            WerewolvesBlocks.wolftrap,
            WerewolvesBlocks.wolfAltar,
            WerewolvesBlocks.silverVat
        )
    }
}
