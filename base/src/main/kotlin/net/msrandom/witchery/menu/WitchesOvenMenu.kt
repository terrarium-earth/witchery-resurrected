package net.msrandom.witchery.menu

import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.*
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.AbstractCookingRecipe
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.menu.WitcheryMenuTypes.witchesOven
import net.msrandom.witchery.recipebook.WitcheryRecipeBookTypes
import kotlin.jvm.optionals.getOrNull

class WitchesOvenMenu(id: Int, inventory: Inventory, private val container: Container, data: ContainerData) :
    AbstractFurnaceMenu(
        witchesOven,
        WitcheryCustomRecipeTypes.ovenCooking,
        RecipeBookType.FURNACE,
        id,
        inventory,
        container,
        data,
    ) {
    constructor(id: Int, inventory: Inventory) : this(id, inventory, SimpleContainer(5), SimpleContainerData(4))

    init {
        val player = inventory.player

        slots[RESULT_SLOT] = FurnaceResultSlot(player, container, RESULT_SLOT, 116, 21)

        slots.add(TileEntityWitchesOven.SLOT_JARS, SlotClayJar(container, TileEntityWitchesOven.SLOT_JARS, 31, 53))
        slots.add(
            TileEntityWitchesOven.SLOT_BY_PRODUCT,
            FurnaceResultSlot(player, container, TileEntityWitchesOven.SLOT_BY_PRODUCT, 116, 53)
        )

        lastSlots.add(ItemStack.EMPTY)
        lastSlots.add(ItemStack.EMPTY)
        remoteSlots.add(ItemStack.EMPTY)
        remoteSlots.add(ItemStack.EMPTY)

        for ((index, slot) in slots.withIndex()) {
            slot.index = index
        }
    }

    override fun getResultSlotIndex(): Int {
        return TileEntityWitchesOven.SLOT_BY_PRODUCT
    }

    override fun getRecipeBookType(): RecipeBookType {
        return WitcheryRecipeBookTypes.WITCHES_OVEN.value
    }

    override fun getGridHeight(): Int {
        return 2
    }

    override fun getSize(): Int {
        return container.containerSize
    }

    override fun canDragTo(slot: Slot): Boolean {
        return slot.index != AbstractFurnaceBlockEntity.SLOT_RESULT && slot.index != TileEntityWitchesOven.SLOT_BY_PRODUCT
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        var newStack = ItemStack.EMPTY
        val slot = this.slots[index]

        if (slot.hasItem()) {
            val oldStack = slot.item
            newStack = oldStack.copy()

            val firstInventorySlot = TileEntityWitchesOven.SLOT_COUNT
            val lastHotbarSlot = firstInventorySlot + Inventory.INVENTORY_SIZE
            val lastInventorySlot = lastHotbarSlot - Inventory.getSelectionSize()

            if (index == RESULT_SLOT) {
                if (!this.moveItemStackTo(oldStack, firstInventorySlot, lastHotbarSlot, true)) {
                    return ItemStack.EMPTY
                }

                slot.onQuickCraft(oldStack, newStack)
            } else if (index != FUEL_SLOT && index != INGREDIENT_SLOT && index != TileEntityWitchesOven.SLOT_BY_PRODUCT && index != TileEntityWitchesOven.SLOT_JARS) {
                if (this.canSmelt(oldStack)) {
                    if (!this.moveItemStackTo(oldStack, INGREDIENT_SLOT, INGREDIENT_SLOT + 1, false)) {
                        return ItemStack.EMPTY
                    }
                } else if (this.isFuel(oldStack)) {
                    if (!this.moveItemStackTo(oldStack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
                        return ItemStack.EMPTY
                    }
                } else if (oldStack.item == WitcheryGeneralItems.CLAY_JAR) {
                    if (!this.moveItemStackTo(
                            oldStack,
                            TileEntityWitchesOven.SLOT_JARS,
                            TileEntityWitchesOven.SLOT_JARS + 1,
                            false
                        )
                    ) {
                        return ItemStack.EMPTY
                    }
                } else {
                    if (index < lastInventorySlot) {
                        if (!this.moveItemStackTo(oldStack, lastInventorySlot, lastHotbarSlot, false)) {
                            return ItemStack.EMPTY
                        }
                    } else if (index < lastHotbarSlot) {
                        if (!this.moveItemStackTo(oldStack, firstInventorySlot, lastInventorySlot, false)) {
                            return ItemStack.EMPTY
                        }
                    }
                }
            } else if (!this.moveItemStackTo(oldStack, firstInventorySlot, lastHotbarSlot, false)) {
                return ItemStack.EMPTY
            }

            if (oldStack.isEmpty) {
                slot.setByPlayer(ItemStack.EMPTY)
            } else {
                slot.setChanged()
            }

            if (oldStack.count == newStack.count) {
                return ItemStack.EMPTY
            }

            slot.onTake(player, oldStack)
        }

        return newStack
    }

    override fun canSmelt(stack: ItemStack): Boolean {
        fun exists(type: RecipeType<out AbstractCookingRecipe>) = level
            .recipeManager
            .getRecipeFor(type, SingleRecipeInput(stack), this.level)
            .getOrNull()
            ?.value != null

        return exists(WitcheryCustomRecipeTypes.ovenCooking) || exists(RecipeType.SMOKING)
    }
}
