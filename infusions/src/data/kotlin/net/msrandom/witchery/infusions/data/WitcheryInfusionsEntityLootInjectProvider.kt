package net.msrandom.witchery.infusions.data

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.msrandom.witchery.data.loot.LootTableInjectionProvider
import net.msrandom.witchery.data.loot.WitcheryLootTableInjectionGenerator
import net.msrandom.witchery.data.loot.arthanaCondition
import net.msrandom.witchery.data.loot.conditionalChanceCondition
import net.msrandom.witchery.infusions.item.InfusionItems
import java.util.*
import java.util.function.BiConsumer

internal val ENTITY_LOOT_TABLE_INJECTS = mapOf<() -> EntityType<*>, ResourceKey<LootTable>>(
    EntityType<*>::WITCH to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryInfusions.identifier("entity_injects/witch_hand"),
    ),
)

class WitcheryInfusionsEntityLootInjectProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries), LootTableInjectionProvider<EntityType<*>> {
    override val generator = WitcheryLootTableInjectionGenerator(this)
    override val requiredEntries get() = ENTITY_LOOT_TABLE_INJECTS

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) = generator.generate(output)
    override fun add(entry: EntityType<*>, table: LootTable.Builder) = generator.add(entry, table)

    override fun generate() {
        add(
            EntityType.WITCH,
            LootTable.lootTable().withPool(
                LootPool.lootPool().add(
                    LootItem.lootTableItem(InfusionItems.witchesHand)
                        .`when`(
                            conditionalChanceCondition(
                                arthanaCondition,
                                Optional.empty(),
                                0.33f,
                                0.5f,
                            )
                        )
                )
            )
        )
    }
}
