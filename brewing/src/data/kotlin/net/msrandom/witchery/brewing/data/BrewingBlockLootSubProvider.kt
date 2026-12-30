package net.msrandom.witchery.brewing.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.msrandom.witchery.brewing.block.BrewingBlocks

class BrewingBlockLootSubProvider(
    registries: HolderLookup.Provider
) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        add(
            BrewingBlocks.spreadingLily,
            LootTable.lootTable().withPool(
                LootPool.lootPool()
                    .add(LootItem.lootTableItem(Blocks.LILY_PAD))
                    .`when`(LootItemRandomChanceCondition.randomChance(0.25f))
            )
        )

        dropSelf(BrewingBlocks.perpetualIcePressurePlate)
        dropSelf(BrewingBlocks.perpetualIceFence)
        dropSelf(BrewingBlocks.perpetualIceFenceGate)
        dropSelf(BrewingBlocks.perpetualIceStairs)

        add(BrewingBlocks.perpetualIceSlab, createSlabItemTable(BrewingBlocks.perpetualIceSlab))
        add(BrewingBlocks.perpetualIceDoor, createDoorTable(BrewingBlocks.perpetualIceDoor))
    }

    override fun getKnownBlocks() = BrewingBlocks.entries
}
