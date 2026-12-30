package net.msrandom.witchery.vampires.recipe

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.minecraft.world.level.Level
import net.msrandom.witchery.util.forEach
import net.msrandom.witchery.vampires.item.VampireComponents
import net.msrandom.witchery.vampires.item.VampireItems

class UpdateVampireBookRecipe(category: CraftingBookCategory) : CustomRecipe(category) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        var foundBook = false
        var foundPage = false

        inventory.forEach {
            when (it.item) {
                VampireItems.immortalObservationsBook -> {
                    if (foundBook || it.getOrDefault(VampireComponents.level, 0) >= 9) {
                        return false
                    }

                    foundBook = true
                }
                VampireItems.tornPage -> {
                    if (foundPage) {
                        return false
                    }
                    foundPage = true
                }
                else -> if (!it.isEmpty) {
                    return false
                }
            }
        }

        return foundBook && foundPage
    }

    override fun assemble(input: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        input.forEach {
            if (it.item === VampireItems.immortalObservationsBook) {
                val stack = it.copy()
                stack.set(VampireComponents.level, stack.getOrDefault(VampireComponents.level, 0) + 1)
                return stack
            }
        }

        return ItemStack.EMPTY
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height <= 2
    override fun getSerializer() = TransformationRecipeSerializers.updateVampireBook

    class Serializer : SimpleCraftingRecipeSerializer<UpdateVampireBookRecipe>(::UpdateVampireBookRecipe)
}
