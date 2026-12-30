package net.msrandom.witchery.data.loot

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider
import net.neoforged.neoforge.common.loot.AddTableLootModifier
import net.neoforged.neoforge.common.loot.LootTableIdCondition
import java.util.concurrent.CompletableFuture
import java.util.function.BiConsumer

class WitcheryLootTableInjectionGenerator<T : Any>(
    private val provider: LootTableInjectionProvider<T>,
) : LootTableSubProvider {
    private val map = hashMapOf<ResourceKey<LootTable>, LootTable.Builder>()

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
        provider.generate()

        for ((entry, injectionTable) in provider.requiredEntries.entries.distinctBy { it.value }) {
            val table = map.remove(injectionTable)
                ?: throw IllegalStateException("Missing injection loot table for ${entry()}")

            output.accept(injectionTable, table)
        }
    }

    fun add(entry: T, table: LootTable.Builder) {
        val injectionEntry = provider.requiredEntries.entries.firstOrNull {
            it.key() == entry
        }

        if (injectionEntry == null) {
            throw IllegalStateException("Tried to register injection loot table for $entry but it does not require an injection")
        }

        map[injectionEntry.value] = table
    }
}

interface LootTableInjectionProvider<T : Any> : LootTableSubProvider {
    val generator: WitcheryLootTableInjectionGenerator<T>
    val requiredEntries: Map<() -> T, ResourceKey<LootTable>>

    fun generate()
}

open class WitcheryLootModifierProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    modId: String = WitcheryResurrected.MOD_ID,
) : GlobalLootModifierProvider(output, registries, modId) {
    // Keep injections as simple as possible, we have an "injected" loot table that basically acts as extra pools for any given loot table. Nothing more complicated than that.
    fun <T : Any> add(injections: Map<() -> T, ResourceKey<LootTable>>, originalTable: (T) -> ResourceKey<LootTable>) {
        val grouped = injections.entries
            .groupBy(Map.Entry<*, ResourceKey<LootTable>>::value)
            .mapValues {
                it.value.map(Map.Entry<() -> T, *>::key)
            }

        for ((injectionTable, targets) in grouped) {
            val conditions = targets.map {
                LootTableIdCondition.builder(originalTable(it()).location())
            }

            val condition = if (conditions.size == 1) {
                conditions.first().build()
            } else {
                AnyOfCondition.anyOf(*conditions.toTypedArray()).build()
            }

            add(
                injectionTable.location().path, AddTableLootModifier(
                    arrayOf(condition),
                    injectionTable,
                )
            )
        }
    }

    override fun start() {
        add(BLOCK_LOOT_TABLE_INJECTS, Block::getLootTable)
        add(ENTITY_LOOT_TABLE_INJECTS, EntityType<*>::getDefaultLootTable)
    }
}
