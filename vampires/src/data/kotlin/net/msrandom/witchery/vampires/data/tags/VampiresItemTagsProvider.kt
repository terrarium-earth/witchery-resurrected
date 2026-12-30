package net.msrandom.witchery.vampires.data.tags

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.item.VampireItems
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VampiresItemTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(packOutput, lookupProvider, blockTags, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        val footArmors = arrayOf(
            VampireItems.vampireShoes,
            VampireItems.vampireHeels,
            VampireItems.vampireBoots,
        )

        val legArmors = arrayOf(
            VampireItems.vampirePants,
            VampireItems.vampireSkirt,
            VampireItems.vampireLeggings,
        )

        val bodyArmors = arrayOf(
            VampireItems.vampireWaistCoat,
            VampireItems.vampireCorset,
            VampireItems.vampireChestplate,
        )

        val headArmors = arrayOf(
            VampireItems.vampireTopHat,
            VampireItems.vampireVeilHat,
            VampireItems.vampireHelmet,
        )

        tag(ItemTags.SWORDS)
            .add(VampireItems.drawnCaneSword)
            .add(VampireItems.sheathedCaneSword)

        tag(Tags.Items.MELEE_WEAPON_TOOLS)
            .add(VampireItems.drawnCaneSword)
            .add(VampireItems.sheathedCaneSword)

        tag(Tags.Items.ARMORS)
            .add(*headArmors)
            .add(*bodyArmors)
            .add(*footArmors)
            .add(*legArmors)

        tag(ItemTags.HEAD_ARMOR).add(*headArmors)
        tag(ItemTags.CHEST_ARMOR).add(*bodyArmors)
        tag(ItemTags.LEG_ARMOR).add(*legArmors)
        tag(ItemTags.FOOT_ARMOR).add(*footArmors)

        tag(ItemTags.DYEABLE)
            .add(*headArmors)
            .add(*bodyArmors)
            .add(*footArmors)
            .add(*legArmors)

        tag(
            TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", "crops/garlic"),
            )
        ).add(VampireBlocks.garlic.asItem())
    }
}
