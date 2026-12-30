package net.msrandom.witchery.werewolves.data.loot

import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.item.WerewolvesItems

class WerewolvesBlockLootSubProvider(
    registries: HolderLookup.Provider,
) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        dropSelf(WerewolvesBlocks.beartrap)
        dropSelf(WerewolvesBlocks.wolftrap)
        dropSelf(WerewolvesBlocks.wolfAltar)

        val wolfsbaneMaxAge =
            LootItemBlockStatePropertyCondition.hasBlockStateProperties(WerewolvesBlocks.wolfsbaneCrop)
                .setProperties(
                    StatePropertiesPredicate.Builder.properties()
                        .hasProperty(BlockStateProperties.AGE_5, BlockStateProperties.MAX_AGE_5)
                )

        add(
            WerewolvesBlocks.wolfsbaneCrop,
            createCropDrops(
                WerewolvesBlocks.wolfsbaneCrop,
                WerewolvesItems.wolfsbane,
                WerewolvesBlocks.wolfsbaneCrop.asItem(),
                wolfsbaneMaxAge,
            ),
        )

        val wolfHead = LootTable.lootTable().withPool(
            this.applyExplosionCondition(
                WerewolvesBlocks.wolfHead,
                LootPool.lootPool().add(
                    LootItem.lootTableItem(WerewolvesBlocks.wolfHead)
                        .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY))
                )
            )
        )

        add(WerewolvesBlocks.wolfHead, wolfHead)
        add(WerewolvesBlocks.wallWolfHead, wolfHead)

        dropSelf(WerewolvesBlocks.hellhoundHead)
        dropOther(WerewolvesBlocks.wallHellhoundHead, WerewolvesBlocks.hellhoundHead)

        dropSelf(WerewolvesBlocks.foxHead)
        dropOther(WerewolvesBlocks.wallFoxHead, WerewolvesBlocks.foxHead)

        dropSelf(WerewolvesBlocks.silverVat)
    }

    override fun getKnownBlocks() = WerewolvesBlocks.entries
}
