package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WerewolvesItemTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(packOutput, lookupProvider, blockTags, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(WerewolvesItems.moonCharm)

        tag(TagKey.create(Registries.ITEM, WitcheryWerewolves.identifier("silver_deposit")))
            .add(WerewolvesItems.silverDeposits)
            .addOptionalTag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/silver")))

        tag(TagKey.create(Registries.ITEM, WitcheryWerewolves.identifier("wolf_heads")))
            .add(
                WerewolvesBlocks.wolfHead.asItem(),
                WerewolvesBlocks.foxHead.asItem(),
                WerewolvesBlocks.hellhoundHead.asItem(),
            )

        tag(ItemTags.SWORDS).add(WerewolvesItems.silverSword)
        tag(Tags.Items.MELEE_WEAPON_TOOLS).add(WerewolvesItems.silverSword)
    }
}
