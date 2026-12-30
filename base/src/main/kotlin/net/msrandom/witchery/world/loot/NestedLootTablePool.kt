package net.msrandom.witchery.world.loot

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.ValidationContext
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer
import net.minecraft.world.level.storage.loot.functions.LootItemFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.msrandom.witchery.world.loot.NestedLootTablePool
import net.neoforged.neoforge.data.loading.DatagenModLoader
import java.util.function.Consumer
import java.util.function.Function
import kotlin.jvm.optionals.getOrNull

class NestedLootTablePool private constructor(
    private val table: ResourceKey<LootTable>,
    private val poolIndex: Int,
    weight: Int,
    quality: Int,
    conditions: MutableList<LootItemCondition>,
    functions: MutableList<LootItemFunction>,
) : LootPoolSingletonContainer(weight, quality, conditions, functions) {
    override fun getType(): LootPoolEntryType = TYPE

    public override fun createItemStack(stackConsumer: Consumer<ItemStack>, lootContext: LootContext) {
        val holder = lootContext.resolver.get(Registries.LOOT_TABLE, table).getOrNull()

        holder?.value()?.pools?.get(poolIndex)?.addRandomItems(stackConsumer, lootContext)
    }

    override fun validate(validationContext: ValidationContext) {
        if (!validationContext.allowsReferences()) {
            validationContext.reportProblem("Uses reference to ${table.location()}, but references are not allowed")
            return
        }

        if (validationContext.hasVisitedElement(table)) {
            validationContext.reportProblem("Table ${table.location()} is recursively called")
            return
        }

        super.validate(validationContext)

        val holder = validationContext.resolver()
            .get(Registries.LOOT_TABLE, table).getOrNull()

        if (holder == null) {
            // TODO Is there a better way to handle validation here? Can we make datagen properly pass a context that includes what is needed?
            if (!DatagenModLoader.isRunningDataGen()) {
                validationContext.reportProblem("Unknown loot table called ${table.location()}")
            }
        } else {
            holder.value().validate(validationContext.enterElement("->{${table.location()}}", table))

            if (poolIndex >= holder.value().pools.size) {
                validationContext.reportProblem("Pool index $poolIndex does not exist in loot table ${table.location()}")
            }
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<NestedLootTablePool> = RecordCodecBuilder.mapCodec {
            it.group(
                ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(NestedLootTablePool::table),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("pool_index").forGetter(NestedLootTablePool::poolIndex)
            ).and(singletonFields(it)).apply(it, ::NestedLootTablePool)
        }

        @JvmField
        val TYPE = LootPoolEntryType(CODEC)

        @JvmStatic
        fun lootTableReference(lootTable: ResourceKey<LootTable>, poolIndex: Int): Builder<*> =
            simpleBuilder { weight, quality, conditions, functions ->
                NestedLootTablePool(
                    lootTable,
                    poolIndex,
                    weight,
                    quality,
                    conditions,
                    functions,
                )
            }
    }
}
