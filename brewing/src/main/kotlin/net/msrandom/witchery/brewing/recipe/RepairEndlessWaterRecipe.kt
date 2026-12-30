package net.msrandom.witchery.brewing.recipe

import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemEndlessWaterBrew

class RepairEndlessWaterRecipe(category: CraftingBookCategory) : CustomRecipe(category) {
    override fun matches(inventory: CraftingInput, world: Level?): Boolean {
        var foundBoth = false
        var last = ItemStack.EMPTY
        for (i in 0 until inventory.size()) {
            val stack = inventory.getItem(i)
            if (stack.item == BrewingItems.endlessWaterBrew) {
                when {
                    last.isEmpty -> last = stack
                    foundBoth -> return false
                    else -> foundBoth = true
                }
            } else if (!stack.isEmpty) {
                return false
            }
        }
        return foundBoth
    }

    override fun assemble(inventory: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        var last = ItemStack.EMPTY
        for (i in 0 until inventory.size()) {
            val stack = inventory.getItem(i)
            if (stack.item == BrewingItems.endlessWaterBrew) {
                if (last.isEmpty) {
                    last = stack
                } else {
                    val j = (stack.item as ItemEndlessWaterBrew).getRemaining(stack)
                    val k = (last.item as ItemEndlessWaterBrew).getRemaining(last)
                    val l = j + k + ItemEndlessWaterBrew.CAPACITY / 20
                    var used = ItemEndlessWaterBrew.CAPACITY - l
                    if (used < 0) {
                        used = 0
                    }
                    val result = ItemStack(stack.item)
                    result.set(BrewingComponents.endlessWaterAmount, used)
                    return result
                }
            }
        }
        return ItemStack.EMPTY
    }

    override fun getRemainingItems(inventory: CraftingInput): NonNullList<ItemStack> {
        val list = NonNullList.withSize(inventory.size(), ItemStack.EMPTY)
        for (i in list.indices) {
            list[i] = inventory.getItem(i).craftingRemainingItem
        }
        return list
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= 2

    override fun getSerializer() = BrewingRecipeSerializers.repairEndlessWater

    class Serializer : SimpleCraftingRecipeSerializer<RepairEndlessWaterRecipe>(::RepairEndlessWaterRecipe)
}
