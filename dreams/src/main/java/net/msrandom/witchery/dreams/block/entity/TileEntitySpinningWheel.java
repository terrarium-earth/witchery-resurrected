package net.msrandom.witchery.dreams.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.msrandom.witchery.block.entity.PowerSource;
import net.msrandom.witchery.block.entity.PowerSources;
import net.msrandom.witchery.dreams.ContainerSpinningWheel;
import net.msrandom.witchery.dreams.SpinningWheelRecipe;
import net.msrandom.witchery.dreams.WitcheryDreams;
import net.msrandom.witchery.util.WitcheryUtils;
import org.jetbrains.annotations.Nullable;

import static net.msrandom.witchery.util.WitcheryWorldUtils.sendBlockUpdated;

public class TileEntitySpinningWheel extends BaseContainerBlockEntity implements WorldlyContainer, RecipeInput {
    static final float POWER_PER_TICK = 0.6f;
    public static final int TOTAL_RECIPE_TIME = 300;
    public static final int INPUT_SLOT = 0;
    public static final int MODIFIER_SLOT_1 = 1;
    public static final int MODIFIER_SLOT_2 = 2;
    public static final int MODIFIER_SLOT_3 = 3;
    public static final int OUTPUT_SLOT = 4;
    private static final int[] SLOTS_TOP = new int[]{INPUT_SLOT};
    private static final int[] SLOTS_BOTTOM = new int[]{MODIFIER_SLOT_3, MODIFIER_SLOT_1, MODIFIER_SLOT_2};
    private static final int[] SLOTS_SIDES = new int[]{MODIFIER_SLOT_2, OUTPUT_SLOT, MODIFIER_SLOT_3, MODIFIER_SLOT_1};
    public int progress;
    public boolean powered;
    private BlockPos powerSourcePos;
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    public int ticks;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int id) {
            switch (id) {
                case 0:
                    return progress;
                case 1:
                    return powered ? 1 : 0;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int id, int value) {
            switch (id) {
                case 0:
                    progress = value;
                    break;
                case 1:
                    powered = value > 0;
                    break;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    protected TileEntitySpinningWheel(BlockPos pos, BlockState state) {
        super(DreamBlockEntities.getSpinningWheel(), pos, state);
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public int size() {
        return getItems().size();
    }

    @Override
    public ItemStack removeItem(int slot, int quantity) {
        return ContainerHelper.removeItem(this.items, slot, quantity);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        ContainerHelper.loadAllItems(tag, getItems(), registries);
        this.progress = tag.getShort("Progress");
        this.powered = tag.getBoolean("Powered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        ContainerHelper.saveAllItems(tag, getItems(), registries);

        tag.putShort("Progress", (short) this.progress);
        tag.putBoolean("Powered", this.powered);
    }

    @Override
    protected Component getDefaultName() {
        return WitcheryUtils.getAsTranslated(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public int getRecipeProgress() {
        return this.progress;
    }

    private PowerSource getPowerSource() {
        if (this.powerSourcePos == null || this.ticks % 100 == 0L) {
            return this.findNewPowerSource();
        }

        PowerSource source = getLevel().getCapability(PowerSource.CAPABILITY, powerSourcePos);

        if (source == null) {
            return this.findNewPowerSource();
        }

        return source;
    }

    private PowerSource findNewPowerSource() {
        var source = PowerSources.INSTANCE.findClosestPowerSource(this);

        if (source != null) {
            this.powerSourcePos = source.getPos();
        } else {
            this.powerSourcePos = null;
        }

        return source;
    }

    public void update() {
        boolean update = false;
        if (this.level.isClientSide) {
            ++ticks;
            return;
        }

        boolean powered = this.powered;
        if (this.getRecipe() == null) {
            if (this.ticks % 40 == 0L) {
                var powerSource = this.getPowerSource();
                this.powered = powerSource != null;
            }

            update = (this.progress > 0 || powered != this.powered);

            if (update) {
                setChanged();
            }

            this.progress = 0;
            ++ticks;
            return;
        }

        var powerSource = this.getPowerSource();
        this.powered = powerSource != null;

        if (powerSource != null && powerSource.tryUse(POWER_PER_TICK)) {
            update = this.progress == 0;

            ++this.progress;

            if (this.progress == TOTAL_RECIPE_TIME) {
                this.progress = 0;
                this.processItem();
                update = true;
            }

            if (powered != this.powered) {
                update = true;
            }
        } else {
            this.powered = false;
            if (powered) {
                update = true;
            }
        }

        if (update) {
            this.setChanged();
        }

        ++this.ticks;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!this.getLevel().isClientSide) {
            sendBlockUpdated(getLevel(), getBlockPos());
        }
    }

    private SpinningWheelRecipe getRecipe() {
        if (this.items.get(INPUT_SLOT).isEmpty()) {
            return null;
        }
        var recipe = getLevel().getRecipeManager().getRecipeFor(WitcheryDreams.getSpinningWheelType(), this, getLevel());
        if (!recipe.isPresent()) {
            return null;
        }
        if (this.items.get(OUTPUT_SLOT).isEmpty()) {
            return recipe.get().value();
        }
        ItemStack recipeResult = recipe.get().value().getResultItem(getLevel().registryAccess());
        if (!ItemStack.isSameItemSameComponents(items.get(OUTPUT_SLOT), recipeResult)) {
            return null;
        }
        int result = this.items.get(OUTPUT_SLOT).getCount() + recipeResult.getCount();
        return result <= this.getMaxStackSize() && result <= recipeResult.getMaxStackSize() ? recipe.get().value() : null;
    }

    public void processItem() {
        SpinningWheelRecipe recipe = getRecipe();
        if (recipe == null) {
            return;
        }

        ItemStack recipeResult = recipe.getResult();

        if (this.items.get(OUTPUT_SLOT).isEmpty()) {
            this.items.set(OUTPUT_SLOT, recipeResult.copy());
        } else if (ItemStack.isSameItemSameComponents(items.get(OUTPUT_SLOT), recipeResult)) {
            ItemStack outputStack = this.items.get(OUTPUT_SLOT);
            outputStack.grow(recipeResult.getCount());
        }

        ItemStack inputStack = this.items.get(INPUT_SLOT);
        inputStack.shrink(recipe.getFiberCount());

        for (int i = MODIFIER_SLOT_1; i <= MODIFIER_SLOT_3; i++) {
            ItemStack stack = items.get(i);
            Item item = stack.getItem();
            stack.shrink(1);

            if (recipeResult.isEmpty()) {
                setItem(i, item.getCraftingRemainingItem(recipeResult));
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.getLevel().getBlockEntity(getBlockPos()) == this && getBlockPos().distToCenterSqr(player.position()) <= 64.0;
    }

    @Override
    public void startOpen(Player player) {
    }

    @Override
    public void stopOpen(Player player) {
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot != OUTPUT_SLOT;
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ContainerSpinningWheel(containerId, inventory, this, dataAccess);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return TileEntitySpinningWheel.SLOTS_BOTTOM;
        }

        if (side == Direction.UP) {
            return TileEntitySpinningWheel.SLOTS_TOP;
        }

        return TileEntitySpinningWheel.SLOTS_SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side != Direction.UP && side != Direction.DOWN && slot == OUTPUT_SLOT;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
