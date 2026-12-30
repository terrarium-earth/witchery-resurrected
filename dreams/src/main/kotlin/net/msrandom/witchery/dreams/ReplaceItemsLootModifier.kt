package net.msrandom.witchery.dreams

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.neoforged.neoforge.common.loot.LootModifier

class ReplaceItemsLootModifier(
    conditions: Array<LootItemCondition>,
    private val predicate: ItemPredicate,
    val replacement: LootPoolEntryContainer,
) : LootModifier(conditions) {
    override fun doApply(
        generatedLoot: ObjectArrayList<ItemStack>,
        context: LootContext,
    ): ObjectArrayList<ItemStack> {
        val updatedLoot = ObjectArrayList<ItemStack>()

        for (stack in generatedLoot) {
            if (predicate.test(stack)) {
                replacement.expand(context) {
                    it.createItemStack(updatedLoot::add, context)
                }
            } else {
                updatedLoot.add(stack)
            }
        }

        return updatedLoot
    }

    override fun codec() = CODEC

    companion object {
        @JvmField
        val CODEC: MapCodec<ReplaceItemsLootModifier> = RecordCodecBuilder.mapCodec {
            it.group(
                LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter(ReplaceItemsLootModifier::conditions),
                ItemPredicate.CODEC.fieldOf("predicate").forGetter(ReplaceItemsLootModifier::predicate),
                LootPoolEntries.CODEC.fieldOf("replacement").forGetter(ReplaceItemsLootModifier::replacement),
            ).apply(it, ::ReplaceItemsLootModifier)
        }
    }
}
