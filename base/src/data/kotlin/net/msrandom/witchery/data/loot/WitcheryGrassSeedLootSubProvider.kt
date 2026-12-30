package net.msrandom.witchery.data.loot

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
import net.minecraft.world.level.storage.loot.entries.EntryGroup
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition
import net.minecraft.world.level.storage.loot.predicates.LocationCheck
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.loot.CanItemPerformAbility
import java.util.function.BiConsumer

internal val SHORT_GRASS_SEEDS_LOOT_TABLE = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryResurrected.identifier("block_seeds/short_grass"),
)

internal val BLOCK_LOOT_TABLE_INJECTS = mapOf<() -> Block, ResourceKey<LootTable>>(
    Blocks::SHORT_GRASS to SHORT_GRASS_SEEDS_LOOT_TABLE,
    Blocks::FERN to SHORT_GRASS_SEEDS_LOOT_TABLE,
    Blocks::TALL_GRASS to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("block_seeds/tall_grass"),
    ),
    Blocks::LARGE_FERN to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("block_seeds/large_fern"),
    ),
)

operator fun LootItemCondition.Builder.not(): LootItemCondition.Builder = invert()

class WitcheryGrassSeedLootSubProvider(registries: HolderLookup.Provider) :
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

        val groupBuilder = EntryGroup.list(
            LootItem.lootTableItem(WitcheryBlocks.artichokeCrop).setWeight(3),
            LootItem.lootTableItem(WitcheryBlocks.belladonnaCrop).setWeight(4),
            LootItem.lootTableItem(WitcheryBlocks.mandrakeCrop).setWeight(5),
            LootItem.lootTableItem(WitcheryBlocks.snowbellCrop).setWeight(2),
        )
            .`when`(!CanItemPerformAbility.canItemPerformAbility(ItemAbilities.SHEARS_DIG))
            .`when`(LootItemRandomChanceCondition.randomChance(0.06730769f))

        add(
            Blocks.SHORT_GRASS, LootTable
                .lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(groupBuilder)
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
                        .add(groupBuilder)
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
                        .add(groupBuilder)
                )
        }

        add(Blocks.TALL_GRASS, createDoubleBlockSeedsLoot(Blocks.TALL_GRASS))
        add(Blocks.LARGE_FERN, createDoubleBlockSeedsLoot(Blocks.LARGE_FERN))
    }
}
