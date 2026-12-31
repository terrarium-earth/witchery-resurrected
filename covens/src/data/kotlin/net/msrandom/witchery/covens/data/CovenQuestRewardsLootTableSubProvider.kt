package net.msrandom.witchery.covens.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.world.loot.functions.SetEntityBindingFunction
import java.util.function.BiConsumer

class CovenQuestRewardsLootTableSubProvider(registries: HolderLookup.Provider) : LootTableSubProvider {
    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
        output.accept(
            BOUND_DEATH_PROTECTION_POPPET_REWARD,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(
                            LootItem.lootTableItem(WitcheryPoppetItems.DEATH_PROTECTION)
                                .apply {
                                    SetEntityBindingFunction(emptyList(), LootContext.EntityTarget.THIS)
                                }
                        )
                )
        )
    }
}
