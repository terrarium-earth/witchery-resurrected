package net.msrandom.witchery.client.gui.inventory

import net.minecraft.client.gui.screens.recipebook.AbstractFurnaceRecipeBookComponent
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.AbstractFurnaceMenu
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.item.crafting.SmeltingRecipe
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.recipe.OvenCookingByproduct
import net.msrandom.witchery.recipe.OvenCookingRecipe
import net.msrandom.witchery.util.asTranslated
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps
import kotlin.jvm.optionals.getOrNull

class WitchesOvenRecipeBookComponent : AbstractFurnaceRecipeBookComponent() {
    private var fuels: Ingredient? = null

    override fun getRecipeFilterName() = FILTER_NAME

    override fun setupGhostRecipe(recipe: RecipeHolder<*>, slots: List<Slot>) {
        super.setupGhostRecipe(recipe, slots)

        val recipeValue = recipe.value()
        val level = minecraft.level!!
        val registryAccess = level.registryAccess()
        val result = recipeValue.getResultItem(registryAccess)

        ghostRecipe.recipe = recipe

        val inputSlot = slots[AbstractFurnaceMenu.INGREDIENT_SLOT]
        val fuelSlot = slots[AbstractFurnaceMenu.FUEL_SLOT]
        val resultSlot = slots[AbstractFurnaceMenu.RESULT_SLOT]
        val jarSlot = slots[TileEntityWitchesOven.SLOT_JARS]
        val byproductSlot = slots[TileEntityWitchesOven.SLOT_BY_PRODUCT]

        val ingredient = recipeValue.ingredients[0]
        val byproduct = (recipeValue as? OvenCookingRecipe)?.byproduct ?: OvenCookingByproduct.default

        ghostRecipe.addIngredient(Ingredient.of(result), resultSlot.x, resultSlot.y)
        ghostRecipe.addIngredient(Ingredient.of(byproduct.result), byproductSlot.x, byproductSlot.y)
        ghostRecipe.addIngredient(ingredient, inputSlot.x, inputSlot.y)
        ghostRecipe.addIngredient(byproduct.jars, jarSlot.x, jarSlot.y)

        if (fuelSlot.item.isEmpty) {
            if (fuels == null) {
                fuels = Ingredient.of(
                    getFuelItems().stream()
                        .filter { it.isEnabled(this.minecraft.level!!.enabledFeatures()) }
                        .map { it.defaultInstance }
                )
            }

            ghostRecipe.addIngredient(fuels, fuelSlot.x, fuelSlot.y)
        }
    }

    // TODO This is instead of AbstractFurnaceBlockEntity.getFuel(), which is deprecated
    //  At the same time, vanilla doesn't do this so, which should we do?
    override fun getFuelItems() = BuiltInRegistries.ITEM
        .getDataMap(NeoForgeDataMaps.FURNACE_FUELS)
        .keys
        .asSequence()
        .mapNotNull(BuiltInRegistries.ITEM::get)
        .toSet()

    private companion object {
        private val FILTER_NAME: Component = "gui.recipebook.toggleRecipes.smeltable".asTranslated
    }
}
