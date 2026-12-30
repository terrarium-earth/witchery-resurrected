package net.msrandom.witchery.werewolves.data.loot

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.loot.LootTableInjectionProvider
import net.msrandom.witchery.data.loot.WitcheryLootTableInjectionGenerator
import net.msrandom.witchery.werewolves.block.ApplyWolfHeadProperties
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import java.util.function.BiConsumer

internal val ENTITY_LOOT_TABLE_INJECTS = mapOf<() -> EntityType<*>, ResourceKey<LootTable>>(
    EntityType<*>::WOLF to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryWerewolves.identifier("entity_injects/wolf"),
    ),
    EntityType<*>::FOX to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryWerewolves.identifier("entity_injects/fox"),
    ),
)

internal fun dogHeadLootTable(looting: Holder<Enchantment>, head: ItemLike) = LootTable.lootTable()
    .withPool(
        LootPool.lootPool().add(dogHeadItem(head, looting))
    )

private fun dogHeadItem(
    head: ItemLike,
    looting: Holder<Enchantment>
): LootPoolSingletonContainer.Builder<*> = LootItem.lootTableItem(head).`when` {
    LootItemRandomChanceWithEnchantedBonusCondition(
        (1 / 12f),
        LevelBasedValue.lookup(
            List(9) {
                (it + 2) / 12f
            },
            LevelBasedValue.constant(11f / 12f),
        ),
        looting,
    )
}

class WerewolvesEntityInjectLootSubProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries), LootTableInjectionProvider<EntityType<*>> {
    override val generator = WitcheryLootTableInjectionGenerator(this)
    override val requiredEntries get() = ENTITY_LOOT_TABLE_INJECTS

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) = generator.generate(output)
    override fun add(entry: EntityType<*>, table: LootTable.Builder) = generator.add(entry, table)

    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        add(
            EntityType.WOLF,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool().add(
                        dogHeadItem(WerewolvesBlocks.wolfHead, looting)
                            .apply {
                                ApplyWolfHeadProperties(emptyList(), LootContext.EntityTarget.THIS)
                            }
                    )
                )
        )

        add(EntityType.FOX, dogHeadLootTable(looting, WerewolvesBlocks.foxHead))
    }
}
