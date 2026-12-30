package net.msrandom.witchery.dreams;

import kotlin.collections.CollectionsKt;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.dreams.block.entity.TileEntitySpinningWheel;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

public class ContainerSpinningWheel extends RecipeBookMenu<RecipeInput, SpinningWheelRecipe> {
    private final Container container;
    private final ContainerData data;
    private final Level level;

    public ContainerSpinningWheel(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(2));
    }

    public ContainerSpinningWheel(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(WitcheryDreams.getSpinningWheelContainer(), containerId);

        this.container = container;
        this.data = data;
        this.level = playerInventory.player.level();

        this.addSlot(new Slot(container, TileEntitySpinningWheel.INPUT_SLOT, 56, 26));
        this.addSlot(new Slot(container, TileEntitySpinningWheel.MODIFIER_SLOT_1, 38, 48));
        this.addSlot(new Slot(container, TileEntitySpinningWheel.MODIFIER_SLOT_2, 56, 48));
        this.addSlot(new Slot(container, TileEntitySpinningWheel.MODIFIER_SLOT_3, 74, 48));
        this.addSlot(new FurnaceResultSlot(playerInventory.player, container, TileEntitySpinningWheel.OUTPUT_SLOT, 116, 27));

        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < Inventory.getSelectionSize(); ++x) {
                this.addSlot(new Slot(playerInventory, x + y * 9 + 9, 8 + x * 18, 84 + y * 18));
            }
        }

        for (int i = 0; i < Inventory.getSelectionSize(); ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }

        addDataSlots(data);
    }

    public float getProgress() {
        int progress = this.data.get(0);
        return Mth.clamp((float)progress / (float)TileEntitySpinningWheel.TOTAL_RECIPE_TIME, 0.0F, 1.0F);
    }

    public boolean isPowered() {
        return data.get(1) > 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (!slot.hasItem()) {
            return result;
        }

        ItemStack slotItem = slot.getItem();
        result = slotItem.copy();
        int externalSlotStart = TileEntitySpinningWheel.OUTPUT_SLOT + 1;
        int externalSlotEnd = externalSlotStart + Inventory.INVENTORY_SIZE;
        int hotbarStart = externalSlotEnd - Inventory.getSelectionSize();

        if (slotIndex == TileEntitySpinningWheel.OUTPUT_SLOT) {
            if (!this.moveItemStackTo(slotItem,
                externalSlotStart, externalSlotEnd, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(slotItem, result);
        } else if (slotIndex > TileEntitySpinningWheel.OUTPUT_SLOT) {
            var recipes = player.level().getRecipeManager().getAllRecipesFor(WitcheryDreams.getSpinningWheelType());
            if (
                CollectionsKt.any(recipes, it -> it.value().getFiber().test(slotItem)) &&
                (
                    this.container.getItem(TileEntitySpinningWheel.INPUT_SLOT).isEmpty() ||
                    ItemStack.isSameItemSameComponents(this.container.getItem(TileEntitySpinningWheel.INPUT_SLOT), slotItem)
                )
            ) {
                if (!this.moveItemStackTo(slotItem, TileEntitySpinningWheel.INPUT_SLOT,
                    TileEntitySpinningWheel.INPUT_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (CollectionsKt.any(recipes, it -> CollectionsKt.any(it.value().getModifiers(), modifier -> modifier.test(slotItem)))) {
                boolean unableToMove = true;

                for (int modifier = TileEntitySpinningWheel.MODIFIER_SLOT_1; modifier < TileEntitySpinningWheel.MODIFIER_SLOT_3; ++modifier) {
                    if (this.moveItemStackTo(slotItem, modifier, modifier + 1, false)) {
                        unableToMove = false;
                    }
                }

                if (unableToMove) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex < hotbarStart) {
                if (!this.moveItemStackTo(slotItem, hotbarStart, externalSlotEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex < externalSlotEnd && !this.moveItemStackTo(slotItem,
                externalSlotStart, hotbarStart, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(slotItem, externalSlotStart, externalSlotEnd, false)) {
            return ItemStack.EMPTY;
        }

        slot.setChanged();

        if (slotItem.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, slotItem);

        return result;
    }

    @Override
    public void fillCraftSlotsStackedContents(StackedContents itemHelper) {
        itemHelper.accountStack(container.getItem(TileEntitySpinningWheel.INPUT_SLOT));
        itemHelper.accountStack(container.getItem(TileEntitySpinningWheel.MODIFIER_SLOT_1));
        itemHelper.accountStack(container.getItem(TileEntitySpinningWheel.MODIFIER_SLOT_2));
        itemHelper.accountStack(container.getItem(TileEntitySpinningWheel.MODIFIER_SLOT_3));
    }

    @Override
    public void clearCraftingContent() {
        container.clearContent();
    }

    @Override
    public boolean recipeMatches(RecipeHolder<SpinningWheelRecipe> recipe) {
        return recipe.value().matches(new RecipeWrapper(new InvWrapper(container)), level);
    }

    @Override
    public int getResultSlotIndex() {
        return TileEntitySpinningWheel.OUTPUT_SLOT;
    }

    @Override
    public int getGridWidth() {
        return 4;
    }

    @Override
    public int getGridHeight() {
        return 1;
    }

    @Override
    public int getSize() {
        return container.getContainerSize();
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return SpinningWheelRecipe.RECIPE_BOOK_TYPE.getValue();
    }

    @Override
    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex != getResultSlotIndex();
    }
}
