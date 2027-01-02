package net.msrandom.witchery.werewolves

import com.google.common.collect.Iterables
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.MenuProvider
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.player.StackedContents
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.*
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.CraftingRecipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms

object PlayerWerewolfInventory : ContentRegistrar<MenuType<*>>(Registries.MENU, WitcheryWerewolves.MOD_ID) {
    val wolfInventory by registering {
        MenuType(::WolfInventoryMenu, FeatureFlags.DEFAULT_FLAGS)
    }

    fun getArmorSlots(entity: LivingEntity, original: Iterable<ItemStack>): Iterable<ItemStack> {
        if (entity !is Player) {
            return original
        }

        val wolfArmor: ItemStack = WerewolvesDataExtensions.WOLF_BODY_ARMOR[entity]

        if (wolfArmor.isEmpty) {
            return original
        }

        return Iterables.concat(original, listOf(wolfArmor))
    }

    fun getEquipmentSlotForItem(entity: LivingEntity, slot: EquipmentSlot, stack: ItemStack): EquipmentSlot {
        if (entity !is Player) {
            return slot
        }

        val form = entity.currentForm
        if (form == null || !form.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)) {
            return slot
        }

        // Can't wear non-wolf armor body armor
        if (slot == EquipmentSlot.BODY && form.`is`(WerewolvesPlayerForms.WOLF) && stack.`is`(Items.WOLF_ARMOR)) {
            return slot
        }

        if (entity.offhandItem == stack) {
            return EquipmentSlot.OFFHAND
        }

        return EquipmentSlot.MAINHAND
    }

    fun canUseSlot(entity: Player, slot: EquipmentSlot, canUse: Boolean): Boolean {
        if (slot.type == EquipmentSlot.Type.HUMANOID_ARMOR || slot == EquipmentSlot.OFFHAND) {
            val form = entity.currentForm

            return (form == null || !form.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)) && canUse
        }

        return canUse || isWolfArmorSlot(slot, entity)
    }

    private fun isWolfArmorSlot(slot: EquipmentSlot, entity: Player) = slot == EquipmentSlot.BODY && isWolfForm(entity)

    fun getItemBySlot(entity: Player, slot: EquipmentSlot): ItemStack {
        if (slot == EquipmentSlot.BODY) {
            return entity.getExistingDataOrNull(WerewolvesDataExtensions.WOLF_BODY_ARMOR) ?: ItemStack.EMPTY
        }

        return ItemStack.EMPTY
    }

    fun setItemSlot(entity: Player, slot: EquipmentSlot, stack: ItemStack) {
        if ((isWolfArmorSlot(slot, entity) && stack.`is`(Items.WOLF_ARMOR)) || (slot == EquipmentSlot.BODY && stack.isEmpty)) {
            WerewolvesDataExtensions.WOLF_BODY_ARMOR[entity] = stack
        }
    }

    fun isWolfForm(player: Player): Boolean {
        val form = player.currentForm

        return form != null && form.`is`(WerewolvesPlayerForms.WOLF)
    }

    fun openWolfInventory(player: ServerPlayer) {
        player.openMenu(object : MenuProvider {
            override fun getDisplayName() = WolfInventoryMenu.TITLE

            override fun createMenu(
                containerId: Int,
                playerInventory: Inventory,
                player: Player
            ) = WolfInventoryMenu(containerId, playerInventory, player)
        })
    }

    fun drop(player: Player) {
        val item = WerewolvesDataExtensions.WOLF_BODY_ARMOR[player]

        if (item.isEmpty) {
            return
        }

        if (!EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
            player.drop(item, true, false)
        }

        WerewolvesDataExtensions.WOLF_BODY_ARMOR[player] = ItemStack.EMPTY
    }

    fun mayPlace(slot: Slot): Boolean {
        val container = slot.container
        if (container !is Inventory) {
            return true
        }

        if (slot.containerSlot == Inventory.SLOT_OFFHAND && (slot.index == 0 || slot.index == InventoryMenu.SHIELD_SLOT)) {
            val form = container.player.currentForm

            return (form == null || !form.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG))
        }

        return true
    }

    private class WolfArmorContainer(private val player: Player) : Container {
        private fun getItem() = WerewolvesDataExtensions.WOLF_BODY_ARMOR[player]

        override fun getContainerSize() = 1

        override fun isEmpty() = getItem().isEmpty

        override fun getItem(slot: Int): ItemStack = if (slot == 0) {
            getItem()
        } else {
            ItemStack.EMPTY
        }

        override fun removeItem(slot: Int, amount: Int): ItemStack {
            if (slot != 0) {
                return ItemStack.EMPTY
            }

            val stack = getItem()

            return if (!stack.isEmpty && amount > 0) {
                stack.split(amount)
            } else {
                ItemStack.EMPTY
            }
        }

        override fun removeItemNoUpdate(slot: Int): ItemStack = if (slot == 0) {
            val item = getItem()

            clearContent()

            item
        } else {
            ItemStack.EMPTY
        }

        override fun setItem(slot: Int, stack: ItemStack) {
            if (slot == 0) {
                WerewolvesDataExtensions.WOLF_BODY_ARMOR[player] = stack
            }
        }

        override fun setChanged() {
            player.syncData(WerewolvesDataExtensions.WOLF_BODY_ARMOR)
        }

        override fun stillValid(player: Player) = isWolfForm(player)

        override fun clearContent() {
            WerewolvesDataExtensions.WOLF_BODY_ARMOR[player] = ItemStack.EMPTY
        }
    }

    class WolfInventoryMenu(containerId: Int, playerInventory: Inventory, val owner: Player) : RecipeBookMenu<CraftingInput, CraftingRecipe>(wolfInventory, containerId) {
        val craftSlots: CraftingContainer = TransientCraftingContainer(this, 2, 2)
        private val resultSlots = ResultContainer()

        constructor(containerId: Int, playerInventory: Inventory) : this(containerId, playerInventory, playerInventory.player)

        init {
            this.addSlot(ResultSlot(owner, this.craftSlots, this.resultSlots, 0, 154, 28))

            for (x in 0..<gridWidth) {
                for (y in 0..<gridHeight) {
                    this.addSlot(Slot(this.craftSlots, y + x * gridHeight, 98 + y * 18, 18 + x * 18))
                }
            }

            this.addSlot(ArmorSlot(WolfArmorContainer(owner), owner, EquipmentSlot.BODY, 0, 77, 62, EMPTY_ARMOR_SLOT_BODY))

            for (y in 0..<3) {
                for (x in 0..<9) {
                    this.addSlot(Slot(playerInventory, x + (y + 1) * 9, 8 + x * 18, 84 + y * 18))
                }
            }

            for (slot in 0..<Inventory.getSelectionSize()) {
                this.addSlot(Slot(playerInventory, slot, slot * 18 + 8, 142))
            }
        }

        override fun fillCraftSlotsStackedContents(itemHelper: StackedContents) {
            this.craftSlots.fillStackedContents(itemHelper)
        }

        override fun clearCraftingContent() {
            this.resultSlots.clearContent()
            this.craftSlots.clearContent()
        }

        override fun recipeMatches(recipe: RecipeHolder<CraftingRecipe>): Boolean {
            return recipe.value().matches(this.craftSlots.asCraftInput(), this.owner.level())
        }

        override fun slotsChanged(inventory: Container) {
            CraftingMenu.slotChangedCraftingGrid(
                this,
                this.owner.level(),
                this.owner,
                this.craftSlots,
                this.resultSlots,
                null
            )
        }

        override fun removed(player: Player) {
            super.removed(player)
            this.resultSlots.clearContent()
            if (!player.level().isClientSide) {
                this.clearContainer(player, this.craftSlots)
            }
        }

        override fun stillValid(player: Player): Boolean {
            return true
        }

        override fun quickMoveStack(player: Player, index: Int): ItemStack {
            var resultStack = ItemStack.EMPTY
            val slot = this.slots[index]

            if (!slot.hasItem()) {
                return resultStack
            }

            val stack = slot.getItem()
            resultStack = stack.copy()

            val targetSlot = player.getEquipmentSlotForItem(resultStack)

            if (index == RESULT_SLOT) {
                if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY
                }

                slot.onQuickCraft(stack, resultStack)
            } else if (index in CRAFT_SLOT_START..<CRAFT_SLOT_END) {
                if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY
                }
            } else if (index in ARMOR_SLOT_START..<ARMOR_SLOT_END) {
                if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY
                }
            } else if (targetSlot.type == EquipmentSlot.Type.ANIMAL_ARMOR && !this.slots.get(ARMOR_SLOT_START).hasItem()) {
                if (!this.moveItemStackTo(stack, ARMOR_SLOT_START, ARMOR_SLOT_END, false)) {
                    return ItemStack.EMPTY
                }
            } else if (index in INV_SLOT_START..<INV_SLOT_END) {
                if (!this.moveItemStackTo(stack, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY
                }
            } else if (index in USE_ROW_SLOT_START..<USE_ROW_SLOT_END) {
                if (!this.moveItemStackTo(stack, 9, 36, false)) {
                    return ItemStack.EMPTY
                }
            }

            if (stack.isEmpty) {
                slot.setByPlayer(ItemStack.EMPTY, resultStack)
            } else {
                slot.setChanged()
            }

            if (stack.count == resultStack.getCount()) {
                return ItemStack.EMPTY
            }

            slot.onTake(player, stack)
            if (index == 0) {
                player.drop(stack, false)
            }

            return resultStack
        }

        override fun canTakeItemForPickAll(stack: ItemStack, slot: Slot): Boolean {
            return slot.container !== this.resultSlots && super.canTakeItemForPickAll(stack, slot)
        }

        override fun getResultSlotIndex(): Int {
            return 0
        }

        override fun getGridWidth(): Int {
            return this.craftSlots.width
        }

        override fun getGridHeight(): Int {
            return this.craftSlots.height
        }

        override fun getSize(): Int {
            return CRAFT_SLOT_COUNT + 1
        }

        override fun getRecipeBookType(): RecipeBookType {
            return RecipeBookType.CRAFTING
        }

        override fun shouldMoveToInventory(slotIndex: Int): Boolean {
            return slotIndex != this.resultSlotIndex
        }

        companion object {
            const val RESULT_SLOT: Int = 0
            const val CRAFT_SLOT_START: Int = 1
            const val CRAFT_SLOT_COUNT: Int = 4
            const val ARMOR_SLOT_COUNT: Int = 1

            const val CRAFT_SLOT_END: Int = CRAFT_SLOT_START + CRAFT_SLOT_COUNT
            const val ARMOR_SLOT_START: Int = CRAFT_SLOT_END
            const val ARMOR_SLOT_END: Int = ARMOR_SLOT_START + ARMOR_SLOT_COUNT
            const val INV_SLOT_START: Int = ARMOR_SLOT_END

            @JvmField
            val INV_SLOT_END: Int = INV_SLOT_START + (Inventory.INVENTORY_SIZE - Inventory.getSelectionSize())

            @JvmField
            val USE_ROW_SLOT_START: Int = INV_SLOT_END

            @JvmField
            val USE_ROW_SLOT_END: Int = USE_ROW_SLOT_START + Inventory.getSelectionSize()

            @JvmField
            val TITLE: Component = Component.translatable("container.crafting")

            private val EMPTY_ARMOR_SLOT_BODY: ResourceLocation = WitcheryWerewolves.identifier("item/empty_wolf_armor_slot")
        }
    }
}
