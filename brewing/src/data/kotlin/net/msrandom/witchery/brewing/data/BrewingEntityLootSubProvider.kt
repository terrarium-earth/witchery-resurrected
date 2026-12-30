package net.msrandom.witchery.brewing.data

import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.world.loot.functions.LevelledRandomEnchantment
import java.util.stream.Stream

class BrewingEntityLootSubProvider(registries: HolderLookup.Provider) : EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        add(
            BrewingEntities.leonard,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(WitcheryBlocks.DEMON_HEART))
                        .add(LootItem.lootTableItem(BrewingItems.leonardsUrns.first()))
                        .add(
                            LootItem.lootTableItem(BrewingItems.leonardsUrns.first())
                                .apply {
                                    LevelledRandomEnchantment(emptyList(), 2, HolderSet.empty())
                                }
                        )
                ),
        )
    }

    override fun getKnownEntityTypes(): Stream<EntityType<*>> = Stream.of(BrewingEntities.leonard)
}
