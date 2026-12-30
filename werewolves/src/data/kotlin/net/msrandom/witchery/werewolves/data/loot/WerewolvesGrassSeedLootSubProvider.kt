package net.msrandom.witchery.werewolves.data.loot

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition
import net.minecraft.world.level.storage.loot.predicates.LocationCheck
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.msrandom.witchery.data.loot.LootTableInjectionProvider
import net.msrandom.witchery.data.loot.WitcheryLootTableInjectionGenerator
import net.msrandom.witchery.data.loot.not
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.loot.CanItemPerformAbility
import java.util.function.BiConsumer

internal val SHORT_GRASS_SEEDS_LOOT_TABLE = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryWerewolves.identifier("block_seeds/short_grass_wolfsbane"),
)

internal val BLOCK_LOOT_TABLE_INJECTS = mapOf<() -> Block, ResourceKey<LootTable>>(
    Blocks::SHORT_GRASS to SHORT_GRASS_SEEDS_LOOT_TABLE,
    Blocks::FERN to SHORT_GRASS_SEEDS_LOOT_TABLE,
    Blocks::TALL_GRASS to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryWerewolves.identifier("block_seeds/tall_grass_wolfsbane"),
    ),
    Blocks::LARGE_FERN to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryWerewolves.identifier("block_seeds/large_fern_wolfsbane"),
    ),
)

class WerewolvesGrassSeedLootSubProvider(registries: HolderLookup.Provider) :
    BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries),
    LootTableInjectionProvider<Block> {
    override val generator = WitcheryLootTableInjectionGenerator(this)
    override val requiredEntries get() = BLOCK_LOOT_TABLE_INJECTS

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) = generator.generate(output)
    override fun add(entry: Block, table: LootTable.Builder) = generator.add(entry, table)

    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val fortune = enchantments.getOrThrow(Enchantments.FORTUNE)

        val survivesExplosion = ExplosionCondition.survivesExplosion()

        val wolfsbaneBuilder = LootItem.lootTableItem(WerewolvesBlocks.wolfsbaneCrop)
            .`when`(!CanItemPerformAbility.canItemPerformAbility(ItemAbilities.SHEARS_DIG))
            .`when`(LootItemRandomChanceCondition.randomChance(0.004807692f))

        add(
            Blocks.SHORT_GRASS, LootTable
                .lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(wolfsbaneBuilder)
                        .apply(ApplyBonusCount.addUniformBonusCount(fortune, 2))
                        .apply(ApplyExplosionDecay.explosionDecay())
                )
        )

        fun createDoubleBlockSeedsLoot(doubleBlock: Block): LootTable.Builder {
            return LootTable
                .lootTable()
                .withPool(
                    LootPool.lootPool()
                        .`when`(
                            LootItemBlockStatePropertyCondition
                                .hasBlockStateProperties(doubleBlock)
                                .setProperties(
                                    StatePropertiesPredicate.Builder.properties().hasProperty(
                                        BlockStateProperties.DOUBLE_BLOCK_HALF,
                                        DoubleBlockHalf.LOWER,
                                    )
                                )
                        )
                        .`when`(
                            LocationCheck.checkLocation(
                                LocationPredicate.Builder.location().setBlock(
                                    BlockPredicate.Builder.block().of(doubleBlock).setProperties(
                                        StatePropertiesPredicate.Builder.properties().hasProperty(
                                            BlockStateProperties.DOUBLE_BLOCK_HALF,
                                            DoubleBlockHalf.UPPER,
                                        )
                                    )
                                ),
                                BlockPos(0, 1, 0),
                            )
                        )
                        .`when`(survivesExplosion)
                        .add(wolfsbaneBuilder)
                )
                .withPool(
                    LootPool.lootPool()
                        .`when`(
                            LootItemBlockStatePropertyCondition
                                .hasBlockStateProperties(doubleBlock)
                                .setProperties(
                                    StatePropertiesPredicate.Builder.properties().hasProperty(
                                        BlockStateProperties.DOUBLE_BLOCK_HALF,
                                        DoubleBlockHalf.UPPER,
                                    )
                                )
                        )
                        .`when`(
                            LocationCheck.checkLocation(
                                LocationPredicate.Builder.location().setBlock(
                                    BlockPredicate.Builder.block().of(doubleBlock).setProperties(
                                        StatePropertiesPredicate.Builder.properties().hasProperty(
                                            BlockStateProperties.DOUBLE_BLOCK_HALF,
                                            DoubleBlockHalf.LOWER,
                                        )
                                    )
                                ),
                                BlockPos(0, -1, 0),
                            )
                        )
                        .`when`(survivesExplosion)
                        .add(wolfsbaneBuilder)
                )
        }

        add(Blocks.TALL_GRASS, createDoubleBlockSeedsLoot(Blocks.TALL_GRASS))
        add(Blocks.LARGE_FERN, createDoubleBlockSeedsLoot(Blocks.LARGE_FERN))
    }
}
