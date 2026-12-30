package net.msrandom.witchery.data.recipes

import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.advancements.AdvancementRequirements
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.advancements.Criterion
import net.minecraft.advancements.critereon.InventoryChangeTrigger
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.TileEntityDistillery
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.recipe.DistilleryRecipe
import java.util.Optional

private const val CLAY_JAR_REQUIREMENT_KEY = "has_clay_jar"
private val INDEX_NAMES = arrayOf("first", "second", "third", "fourth")

private data class DistilleryRecipePart(
    val slot: Int,
    val outputId: ResourceLocation,
    val result: ItemStack,
)

data class DistilleryRecipeBuilder(
    val group: String,
    val primary: ItemLike,
    val secondary: ItemLike?,
    val results: List<ItemStack>,
    val jars: Int,
) {
    private val criteria = mutableMapOf<String, Criterion<*>>()

    fun unlocks(key: String, criterion: Criterion<*>): DistilleryRecipeBuilder {
        criteria[key] = criterion
        return this
    }

    private fun buildAdvancement(
        builder: Advancement.Builder,
        recipeId: ResourceLocation,
        recipes: List<DistilleryRecipePart>,
    ): AdvancementHolder {
        val rewardsBuilder = AdvancementRewards.Builder()
        val recipeRequirements = mutableListOf<String>()
        val itemRequirements = mutableListOf<String>()

        for ((_, recipeOutputId, _) in recipes) {
            rewardsBuilder.addRecipe(recipeOutputId)
        }

        builder.rewards(rewardsBuilder)

        for ((slot, recipeId) in recipes) {
            val requirementKey = "has_${INDEX_NAMES[slot]}_recipe"

            recipeRequirements.add(requirementKey)
            builder.addCriterion(requirementKey, RecipeUnlockedTrigger.unlocked(recipeId))
        }

        builder.addCriterion(
            CLAY_JAR_REQUIREMENT_KEY,
            InventoryChangeTrigger.TriggerInstance.hasItems(WitcheryGeneralItems.CLAY_JAR),
        )

        for ((requirementKey, requirementCriterion) in criteria.entries) {
            itemRequirements.add(requirementKey)
            builder.addCriterion(requirementKey, requirementCriterion)
        }

        return builder
            .rewards(rewardsBuilder)
            .requirements(
                AdvancementRequirements(
                    listOf(
                        recipeRequirements + itemRequirements,
                        recipeRequirements + CLAY_JAR_REQUIREMENT_KEY
                    )
                )
            )
            .build(recipeId.withPrefix("recipes/"))
    }

    fun save(recipeOutput: RecipeOutput, recipeId: ResourceLocation) {
        require(results.size <= TileEntityDistillery.OUTPUT_SLOTS.size) {
            "Tried to create distillery recipe with more than ${TileEntityDistillery.OUTPUT_SLOTS.size} outputs"
        }

        val recipes = results.withIndex().map { (slot, result) ->
            DistilleryRecipePart(slot, recipeId.withSuffix("_${slot + 1}"), result)
        }

        if (jars > Short.MAX_VALUE) {
            throw UnsupportedOperationException("Tried to register distillery recipe that needs more than ${Short.MAX_VALUE} jars")
        }

        for ((slot, recipeOutputId, result) in recipes) {
            val advancement = if (slot == results.lastIndex) {
                buildAdvancement(recipeOutput.advancement(), recipeId, recipes)
            } else {
                null
            }

            val recipe = DistilleryRecipe(
                group,
                Ingredient.of(primary),
                secondary?.let { Ingredient.of(it) } ?: Ingredient.EMPTY,
                Optional.of(
                    DistilleryRecipe.Jars(
                        Ingredient.of(WitcheryGeneralItems.CLAY_JAR),
                        jars.toShort(),
                    )
                ),
                result,
                slot.toByte(),
            )

            recipeOutput.accept(recipeOutputId, recipe, advancement)
        }
    }

    companion object {
        fun addDistilleryRecipes(
            recipeOutput: RecipeOutput,
            primary: ItemLike,
            secondary: ItemLike?,
            vararg results: ItemStack,
            jars: Int = -1,
        ) {
            val primaryName = BuiltInRegistries.ITEM.getNonDefaultedKey(primary.asItem()).path

            val name = if (secondary == null) {
                primaryName
            } else {
                val secondaryName = BuiltInRegistries.ITEM.getNonDefaultedKey(secondary.asItem()).path

                "${primaryName}_with_$secondaryName"
            }

            val id = WitcheryResurrected.identifier(name)
            val recipeId = id.withPrefix("distillery/")

            val jars = if (jars < 0) {
                results.sumOf {
                    if (it.item in WitcheryFumeItems.entries) {
                        it.count
                    } else {
                        0
                    }
                }
            } else {
                jars
            }

            val builder = DistilleryRecipeBuilder(name, primary, secondary, results.toList(), jars)

            fun addItem(item: ItemLike) {
                val requirementKey = "has_${BuiltInRegistries.ITEM.getNonDefaultedKey(item.asItem()).path}"

                builder.unlocks(requirementKey, InventoryChangeTrigger.TriggerInstance.hasItems(item))
            }

            addItem(primary)
            secondary?.let(::addItem)

            builder.save(recipeOutput, recipeId)
        }
    }
}