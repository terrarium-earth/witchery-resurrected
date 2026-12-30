package net.msrandom.witchery.dreams.data

import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.ItemTags
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.BuiltInLootTables
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition
import net.msrandom.witchery.dreams.ReplaceItemsLootModifier
import net.msrandom.witchery.dreams.WitcheryDreams
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider
import net.neoforged.neoforge.common.loot.LootTableIdCondition
import java.util.concurrent.CompletableFuture

class DreamsLootTableModifierProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
) : GlobalLootModifierProvider(output, registries, WitcheryDreams.MOD_ID) {
    override fun start() {
        add(
            "filter_bartering_soul_sand",
            ReplaceItemsLootModifier(
                arrayOf(
                    LootTableIdCondition.builder(BuiltInLootTables.PIGLIN_BARTERING.location()).build(),
                    LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().located(
                            LocationPredicate.Builder
                                .location()
                                .setDimension(WitcheryDreams.SPIRIT_WORLD)
                        )
                    )
                        .build()
                ),
                ItemPredicate.Builder.item().of(ItemTags.SOUL_FIRE_BASE_BLOCKS).build(),
                LootItem.lootTableItem(Blocks.GRAVEL).build(),
            ),
        )
    }
}
