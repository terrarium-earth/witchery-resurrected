package net.msrandom.witchery.data.loot

import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.common.LevelBasedNumberProvider
import net.msrandom.witchery.entity.EntityEnt
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.world.loot.functions.LevelledRandomEnchantment
import net.msrandom.witchery.world.loot.functions.SpecificEnchantmentLevelProvider
import kotlin.streams.asStream

class WitcheryEntityLootSubProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        fun addEnt(woodType: WitcheryWoodType) {
            val table = EntityEnt.lootTable(woodType.key)

            add(
                WitcheryEntities.ent,
                table,
                LootTable.lootTable()
                    .withPool(LootPool.lootPool().add(LootItem.lootTableItem(WitcheryIngredientItems.ENT_TWIG)))
                    .withPool(LootPool.lootPool().add(LootItem.lootTableItem(woodType.sapling)))
            )
        }

        addEnt(WitcheryWoodTypes.ALDER)
        addEnt(WitcheryWoodTypes.ROWAN)
        addEnt(WitcheryWoodTypes.HAWTHORN)

        add(
            WitcheryEntities.ent,
            LootTable.lootTable().withPool(
                LootPool.lootPool().add(LootItem.lootTableItem(WitcheryIngredientItems.ENT_TWIG))
            )
        )

        add(
            WitcheryEntities.demon,
            LootTable
                .lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(
                            LootItem.lootTableItem(Items.MAGMA_CREAM)
                                .apply(
                                    SetItemCountFunction.setCount(
                                        UniformGenerator(
                                            ConstantValue.exactly(0f),
                                            LevelBasedNumberProvider(
                                                SpecificEnchantmentLevelProvider(looting),
                                                ConstantValue.exactly(2f),
                                                LevelBasedValue.perLevel(3f, 1f),
                                            ),
                                        )
                                    )
                                )
                        )
                        .`when`(LootItemKilledByPlayerCondition.killedByPlayer())
                )
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(WitcheryBlocks.DEMON_HEART))
                        .`when`(arthanaCondition)
                        .`when`(
                            LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                registries,
                                0.33f,
                                0.165f,
                            )
                        )
                )
        )

        add(
            WitcheryEntities.treefyd,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool().add(
                        LootItem.lootTableItem(Items.POPPY)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0f, 2.0f)))
                            .apply(
                                EnchantedCountIncreaseFunction.lootingMultiplier(
                                    registries,
                                    UniformGenerator.between(0.0f, 1.0f),
                                ),
                            )
                    )
                )
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(WitcheryGeneralItems.treefydSeeds))
                        .`when`(LootItemKilledByPlayerCondition.killedByPlayer())
                        .`when`(
                            LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                registries,
                                0.025f,
                                0.01f,
                            ),
                        )
                )
        )

        add(
            WitcheryEntities.mandrake,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(WitcheryIngredientItems.MANDRAKE_ROOT))
                )
                .withPool(
                    LootPool
                        .lootPool()
                        .add(
                            LootItem.lootTableItem(WitcheryBlocks.mandrakeCrop)
                                .apply(
                                    SetItemCountFunction.setCount(ConstantValue.exactly(2f))
                                        .`when`(LootItemRandomChanceCondition.randomChance(0.25f))
                                )
                        )
                )
        )

        add(
            WitcheryEntities.hornedHuntsman,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(
                            LootItem
                                .lootTableItem(Items.BOOK)
                                .apply(LootItemConditionalFunction.simpleBuilder {
                                    LevelledRandomEnchantment(it, 2, HolderSet.direct())
                                })
                        )
                )
                .withPool(
                    LootPool
                        .lootPool()
                        .add(
                            LootItem.lootTableItem(WitcheryGeneralItems.spearOfTheHuntsman)
                                .`when`(LootItemRandomChanceCondition.randomChance(0.25f))
                        )
                )
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(WitcheryFumeItems.DEMONIC_BLOOD))
                )
                .withPool(
                    LootPool
                        .lootPool()
                        .add(
                            LootItem.lootTableItem(Items.WITHER_SKELETON_SKULL)
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2f)))
                                .apply(
                                    SetItemCountFunction.setCount(ConstantValue.exactly(3f))
                                        .`when`(LootItemRandomChanceCondition.randomChance(0.3333333f))
                                )
                        )
                )
        )

        add(WitcheryEntities.illusionCreeper, LootTable.lootTable())
        add(WitcheryEntities.illusionSpider, LootTable.lootTable())
        add(WitcheryEntities.illusionZombie, LootTable.lootTable())

        add(
            WitcheryEntities.wanderingSpirit,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(WitcheryGeneralItems.subduedSpirit))
                ),
        )

        add(
            WitcheryEntities.spectralFamiliar,
            LootTable
                .lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(WitcheryGeneralItems.spectralDust))
                )
        )
    }

    override fun getKnownEntityTypes() = WitcheryEntities.entries
        .asSequence()
        .asStream()
}
