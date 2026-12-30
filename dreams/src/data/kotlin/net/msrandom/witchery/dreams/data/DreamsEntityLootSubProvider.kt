package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.item.DreamItems
import kotlin.streams.asStream

class DreamsEntityLootSubProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        val lootingChance = LevelBasedValue.lookup(
            listOf(
                0.11111f,
                0.125f,
                0.14285715f,
                0.16666666f,
                0.2f,
            ),
            LevelBasedValue.constant(0.2f),
        )

        val extraChance = LootItemRandomChanceWithEnchantedBonusCondition(0f, lootingChance, looting)

        add(
            DreamEntities.nightmare,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(
                            LootItem.lootTableItem(DreamItems.mellifluousHunger)
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2f)).`when` { extraChance })
                        )
                        .`when`(
                            LootItemEntityPropertyCondition.hasProperties(
                                LootContext.EntityTarget.THIS,
                                EntityPredicate.Builder.entity()
                                    .located(LocationPredicate.Builder.inDimension(WitcheryDreams.SPIRIT_WORLD))
                            )
                        )
                )
        )

        add(
            DreamEntities.minedrake,
            LootTable
                .lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(DreamBlocks.minedrakeCrop))
                        .apply(
                            SetItemCountFunction
                                .setCount(ConstantValue.exactly(2f))
                                .`when`(LootItemRandomChanceCondition.randomChance(0.25f))
                        )
                ),
        )

        add(DreamEntities.sleepingBody, LootTable.lootTable())
    }

    override fun getKnownEntityTypes() = DreamEntities.entries.asSequence().asStream()
}
