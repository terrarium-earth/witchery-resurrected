package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Items
import net.minecraft.world.level.storage.loot.BuiltInLootTables
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.world.loot.NestedLootTablePool
import java.util.function.BiConsumer

class CovensChestLootSubProvider(private val registries: HolderLookup.Provider) : LootTableSubProvider {
    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
        output.accept(
            ResourceKey.create(Registries.LOOT_TABLE, WitcheryCovens.identifier("chests/coven_circle")),
            LootTable.lootTable().withPool(
                LootPool.lootPool()
                    .add(NestedLootTablePool.lootTableReference(BuiltInLootTables.ABANDONED_MINESHAFT, 1))
            )
        )

        output.accept(
            ResourceKey.create(Registries.LOOT_TABLE, WitcheryCovens.identifier("chests/witch_shack")),
            LootTable.lootTable().withPool(
                LootPool.lootPool()
                    .setRolls(UniformGenerator.between(1f, 3f))
                    .add(LootItem.lootTableItem(Items.GLASS_BOTTLE).setWeight(10))
                    .add(
                        LootItem.lootTableItem(Items.BREAD)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1f, 3f)))
                            .setWeight(15)
                    )
                    .add(
                        LootItem.lootTableItem(Items.COOKED_COD)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1f, 3f)))
                            .setWeight(10)
                    )
                    .add(LootItem.lootTableItem(Items.OAK_SAPLING).setWeight(15))
                    .add(
                        LootItem.lootTableItem(WitcheryIngredientItems.ROWAN_BERRIES)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1f, 2f)))
                            .setWeight(10)
                    )
                    .add(LootItem.lootTableItem(Items.IRON_SHOVEL).setWeight(5))
                    .add(LootItem.lootTableItem(Items.IRON_PICKAXE).setWeight(5))
            )
        )
    }
}
