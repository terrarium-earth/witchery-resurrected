package net.msrandom.witchery.data.recipes

import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.ShapelessRecipeBuilder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.init.items.WitcheryIngredientItems

class MutandisConversionRecipeBuilder {
    private val meatTypes = hashMapOf<Item, Item>()
    private val conversions = hashMapOf<Item, Item>()

    fun addMeatType(raw: Item, cooked: Item): MeatTypeBuilder {
        meatTypes[raw] = cooked

        return MeatTypeBuilder(raw)
    }

    private fun mutandisConversionRecipe(recipeOutput: RecipeOutput, from: Item, cookedFrom: Item, to: Item, cookedTo: Item) {
        val mutandisId = BuiltInRegistries.ITEM.getNonDefaultedKey(WitcheryIngredientItems.mutandis)
        val fromName = BuiltInRegistries.ITEM.getNonDefaultedKey(from).path
        val toName = BuiltInRegistries.ITEM.getNonDefaultedKey(to).path

        val hasMutandis = InventoryChangeTrigger.TriggerInstance.hasItems(WitcheryIngredientItems.mutandis)
        val hasMutandisName = "has_${mutandisId.path}"

        val prefix = ResourceLocation.fromNamespaceAndPath(mutandisId.namespace, "${mutandisId.path}_conversion/${fromName}_to_${toName}")

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, to)
            .requires(from)
            .requires(WitcheryIngredientItems.mutandis)
            .unlockedBy(hasMutandisName, hasMutandis)
            .save(recipeOutput, prefix.withSuffix("/raw"))

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, cookedTo)
            .requires(cookedFrom)
            .requires(WitcheryIngredientItems.mutandis)
            .unlockedBy(hasMutandisName, hasMutandis)
            .save(recipeOutput, prefix.withSuffix("/cooked"))
    }

    private fun mutandisExtremisConversionRecipe(recipeOutput: RecipeOutput, raw: Item, cooked: Item) {
        val mutandisExtremisId = BuiltInRegistries.ITEM.getNonDefaultedKey(WitcheryIngredientItems.mutandisExtremis)
        val name = BuiltInRegistries.ITEM.getNonDefaultedKey(raw).path

        val hasMutandisExtremis = InventoryChangeTrigger.TriggerInstance.hasItems(WitcheryIngredientItems.mutandisExtremis)
        val hasMutandisExtremisName = "has_${mutandisExtremisId.path}"

        val prefix = ResourceLocation.fromNamespaceAndPath(mutandisExtremisId.namespace, "${mutandisExtremisId.path}_conversion/$name")

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, cooked)
            .requires(raw)
            .requires(WitcheryIngredientItems.mutandisExtremis)
            .unlockedBy(hasMutandisExtremisName, hasMutandisExtremis)
            .save(recipeOutput, prefix.withSuffix("/uncook"))

        ShapelessRecipeBuilder
            .shapeless(RecipeCategory.FOOD, raw)
            .requires(cooked)
            .requires(WitcheryIngredientItems.mutandisExtremis)
            .unlockedBy(hasMutandisExtremisName, hasMutandisExtremis)
            .save(recipeOutput, prefix.withSuffix("/cook"))
    }

    fun save(recipeOutput: RecipeOutput) {
        for ((from, to) in conversions) {
            val cookedFrom = meatTypes.getValue(from)
            val cookedTo = meatTypes[to]

            require(cookedTo != null) {
                "Unknown meat type $to used as mutandis conversion target"
            }

            mutandisConversionRecipe(recipeOutput, from, cookedFrom, to, cookedTo)
        }

        for ((raw, cooked) in meatTypes) {
            mutandisExtremisConversionRecipe(recipeOutput, raw, cooked)
        }
    }

    inner class MeatTypeBuilder internal constructor(private val from: Item) {
        fun convertsTo(type: Item): MutandisConversionRecipeBuilder {
            conversions[from] = type

            return this@MutandisConversionRecipeBuilder
        }
    }
}
