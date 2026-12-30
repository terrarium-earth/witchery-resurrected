package net.msrandom.witchery.menu

import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.player.StackedContents
import net.minecraft.world.inventory.*
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.TileEntityDistillery
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.recipe.DistilleryRecipe
import net.msrandom.witchery.recipebook.WitcheryRecipeBookTypes
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.items.wrapper.RecipeWrapper

class DistilleryMenu(id: Int, inventory: Inventory, private val container: Container, private val data: ContainerData) : RecipeBookMenu<RecipeInput, DistilleryRecipe>(WitcheryMenuTypes.distillery, id) {
    private val level: Level
    val distillingTime get() = data.get(0)
    val powerLevel get() = data.get(1)
    val distillingProgress get() = distillingTime * 28 / TileEntityDistillery.COOK_TIME

    constructor(id: Int, inventory: Inventory) : this(id, inventory, SimpleContainer(7), SimpleContainerData(2))

    init {
        val player = inventory.player
        level = player.level()
        addSlot(Slot(container, 0, 56, 15))
        addSlot(Slot(container, 1, 56, 33))
        addSlot(SlotClayJar(container, 2, 56, 55))
        addSlot(FurnaceResultSlot(player, container, 3, 112, 26))
        addSlot(FurnaceResultSlot(player, container, 4, 130, 26))
        addSlot(FurnaceResultSlot(player, container, 5, 112, 44))
        addSlot(FurnaceResultSlot(player, container, 6, 130, 44))
        for (i in 0..2) {
            for (j in 0..8) {
                addSlot(Slot(player.inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18))
            }
        }
        for (i in 0..8) {
            addSlot(Slot(player.inventory, i, 8 + i * 18, 142))
        }

        addDataSlots(data)
    }

    override fun setData(id: Int, data: Int) {
        this.data.set(id, data)
    }

    override fun stillValid(player: Player): Boolean {
        return container.stillValid(player)
    }

    override fun quickMoveStack(player: Player, slotIndex: Int): ItemStack {
        var stack = ItemStack.EMPTY
        val slot = slots.getOrNull(slotIndex)
        if (slot != null && slot.hasItem()) {
            val slotStack: ItemStack = slot.item
            stack = slotStack.copy()
            if (slotIndex in 3..6) {
                if (!moveItemStackTo(slotStack, 7, 43, true)) {
                    return ItemStack.EMPTY
                }
                slot.onQuickCraft(slotStack, stack)
            } else if (slotIndex != 1 && slotIndex != 0 && slotIndex != 2) {
                val hasRecipe = level.recipeManager.getAllRecipesFor(WitcheryCustomRecipeTypes.distillery).any { it.value().ingredients.any { ingredient -> ingredient.test(slotStack) } }

                if (hasRecipe) {
                    if (!moveItemStackTo(slotStack, 0, 2, false)) {
                        return ItemStack.EMPTY
                    }
                } else if (slotStack.item === WitcheryGeneralItems.CLAY_JAR) {
                    if (!moveItemStackTo(slotStack, 2, 3, false)) {
                        return ItemStack.EMPTY
                    }
                } else if (slotIndex < 34) {
                    if (!moveItemStackTo(slotStack, 34, 43, false)) {
                        return ItemStack.EMPTY
                    }
                } else if (slotIndex < 43 && !moveItemStackTo(slotStack, 7, 34, false)) {
                    return ItemStack.EMPTY
                }
            } else if (!moveItemStackTo(slotStack, 7, 43, false)) {
                return ItemStack.EMPTY
            }
            slot.setChanged()
            if (slotStack.count == stack.count) {
                return ItemStack.EMPTY
            }
            slot.onTake(player, slotStack)
        }
        return stack
    }

    override fun fillCraftSlotsStackedContents(stackedContents: StackedContents) {
        stackedContents.accountStack(container.getItem(TileEntityDistillery.PRIMARY_INPUT_SLOT))
        stackedContents.accountStack(container.getItem(TileEntityDistillery.SECONDARY_INPUT_SLOT))
    }

    override fun clearCraftingContent() {
        container.clearContent()
    }

    override fun recipeMatches(recipe: RecipeHolder<DistilleryRecipe>) =
        recipe.value().matches(RecipeWrapper(InvWrapper(container)), level)

    // First output slot, not sure if that's correct?
    override fun getResultSlotIndex() = 3

    override fun getRecipeBookType(): RecipeBookType = WitcheryRecipeBookTypes.DISTILLERY.value

    override fun shouldMoveToInventory(slotIndex: Int) = slotIndex < resultSlotIndex

    override fun getGridWidth() = 1

    override fun getGridHeight() = 3

    override fun getSize(): Int = container.containerSize

    override fun canDragTo(slot: Slot): Boolean {
        return slot.index < 3
    }
}
