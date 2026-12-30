package net.msrandom.witchery.recipe.crafting

import net.minecraft.core.HolderLookup
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CustomRecipe
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.Taglockable
import net.msrandom.witchery.util.forEach
import kotlin.math.min

class BindTaglockRecipe(bookCategory: CraftingBookCategory) : CustomRecipe(bookCategory) {
    override fun matches(inventory: CraftingInput, world: Level): Boolean {
        var taglocksFound = 0
        var items = 0
        var firstItem: ItemStack = ItemStack.EMPTY

        inventory.forEach {
            when (it.item) {
                WitcheryGeneralItems.BOUND_TAGLOCK_KIT -> {
                    if (!firstItem.isEmpty) {
                        if (taglocksFound >= 2) {
                            return false
                        }

                        val item = firstItem.item

                        if (taglocksFound >= 1 && (item !is Taglockable || !item.hasTargetTaglock)) {
                            return false
                        }
                    }

                    ++taglocksFound
                }
                is Taglockable -> {
                    if (!firstItem.isEmpty) {
                        if (firstItem.item != it.item) return false
                    }
                    firstItem = it

                    val maxCount = if (it.isDamageableItem) 2 else 1
                    if (items >= maxCount) return false
                    ++items
                }
                else -> if (!it.isEmpty) return false
            }
        }

        val requiredTaglockCount = firstItem.item.let {
            if (it is Taglockable && it.hasTargetTaglock) {
                2
            } else {
                1
            }
        }

        return items in 1..2 && taglocksFound == requiredTaglockCount
    }

    override fun assemble(inventory: CraftingInput, registries: HolderLookup.Provider): ItemStack {
        val taglocksFound = mutableListOf<ItemStack>()
        var firstItem: ItemStack = ItemStack.EMPTY
        var damage = 0

        inventory.forEach {
            when (it.item) {
                WitcheryGeneralItems.BOUND_TAGLOCK_KIT -> taglocksFound += it
                is Taglockable -> {
                    if (firstItem.isEmpty) {
                        firstItem = it
                        damage = it.damageValue
                    } else {
                        damage = min(it.damageValue, firstItem.damageValue)
                    }
                }
            }
        }

        val stack = firstItem.copy()
        if (!stack.isEmpty) {
            stack.damageValue = damage
            val mainTaglock = taglocksFound.getOrNull(0)

            if (mainTaglock != null) {
                stack.set(WitcheryComponents.entityBinding, mainTaglock.get(WitcheryComponents.entityBinding))

                val victimTaglock = taglocksFound.getOrNull(1)

                if (victimTaglock != null) {
                    stack.set(WitcheryComponents.targetEntityBinding, victimTaglock.get(WitcheryComponents.entityBinding))
                }
            }
        }

        return stack
    }

    override fun canCraftInDimensions(width: Int, height: Int) = width * height >= 2
    override fun getSerializer() = WitcheryCraftingRecipeSerializers.bindTaglock

    class Serializer : SimpleCraftingRecipeSerializer<BindTaglockRecipe>(::BindTaglockRecipe)
}
