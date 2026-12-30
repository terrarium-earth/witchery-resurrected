package net.msrandom.witchery.mutations.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.msrandom.witchery.block.BloodTrapHandler;
import net.msrandom.witchery.mutations.block.BlockLeechChest;
import net.msrandom.witchery.mutations.item.MutationComponents;
import net.msrandom.witchery.util.WitcheryUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TileEntityLeechChest extends RandomizableContainerBlockEntity implements LidBlockEntity, RandomizableContainer {
    private static final int EVENT_SET_OPEN_COUNT = 1;

    private NonNullList<ItemStack> items;
    private final ContainerOpenersCounter openersCounter;
    private final ChestLidController chestLidController;

    private final BloodTrapHandler bloodTrapHandler = new BloodTrapHandler();

    public TileEntityLeechChest(@NotNull BlockPos pos, @NotNull BlockState state) {
        super(MutationTileEntities.getLeechChest(), pos, state);

        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);

        openersCounter = new ContainerOpenersCounter() {
            protected void onOpen(Level level, BlockPos pos, BlockState state) {
                playSound(level, pos, SoundEvents.CHEST_OPEN);
            }

            protected void onClose(Level level, BlockPos pos, BlockState state) {
                playSound(level, pos, SoundEvents.CHEST_CLOSE);
            }

            protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) {
                signalOpenCount(level, pos, state, newCount);
            }

            protected boolean isOwnContainer(Player player) {
                if (!(player.containerMenu instanceof ChestMenu)) {
                    return false;
                } else {
                    Container container = ((ChestMenu) player.containerMenu).getContainer();
                    return container == TileEntityLeechChest.this ||
                        container instanceof CompoundContainer &&
                            ((CompoundContainer) container).contains(TileEntityLeechChest.this);
                }
            }
        };

        chestLidController = new ChestLidController();
    }

    public int getContainerSize() {
        return 27;
    }

    protected Component getDefaultName() {
        return WitcheryUtils.getAsTranslated(getBlockState().getBlock().getDescriptionId());
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);

        if (!tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, items, registries);
        }

        getBloodTrapHandler().readPlayers(tag);
    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (!trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, items, registries);
        }

        getBloodTrapHandler().writePlayers(tag);
    }

    public static void lidAnimateTick(Level level, BlockPos pos, BlockState state, TileEntityLeechChest blockEntity) {
        blockEntity.chestLidController.tickLid();
    }

    private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
        double centerX = (double) pos.getX() + (double) 0.5F;
        double centerY = (double) pos.getY() + (double) 0.5F;
        double centerZ = (double) pos.getZ() + (double) 0.5F;

        level.playSound(
            null,
            centerX,
            centerY,
            centerZ,
            sound,
            SoundSource.BLOCKS,
            0.5F,
            level.random.nextFloat() * 0.1F + 0.9F
        );
    }

    public boolean triggerEvent(int id, int type) {
        if (id == EVENT_SET_OPEN_COUNT) {
            this.chestLidController.shouldBeOpen(type > 0);
            return true;
        } else {
            return super.triggerEvent(id, type);
        }
    }

    public void startOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openersCounter.incrementOpeners(player, getLevel(), this.getBlockPos(), this.getBlockState());
        }

    }

    public void stopOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openersCounter.decrementOpeners(player, getLevel(), this.getBlockPos(), this.getBlockState());
        }

    }

    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    public float getOpenNess(float partialTicks) {
        return this.chestLidController.getOpenness(partialTicks);
    }

    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return ChestMenu.threeRows(id, player, this);
    }

    public void setBlockState(BlockState state) {
        BlockState oldState = getBlockState();

        super.setBlockState(state);

        if (oldState.getValue(BlockLeechChest.FACING) != state.getValue(BlockLeechChest.FACING)) {
            invalidateCapabilities();
        }
    }

    public void recheckOpen() {
        if (!remove) {
            openersCounter.recheckOpeners(getLevel(), getBlockPos(), getBlockState());
        }
    }

    protected void signalOpenCount(Level level, BlockPos pos, BlockState state, int count) {
        Block block = state.getBlock();
        level.blockEvent(pos, block, EVENT_SET_OPEN_COUNT, count);
    }

    public ContainerOpenersCounter getOpenersCounter() {
        return openersCounter;
    }

    public BloodTrapHandler getBloodTrapHandler() {
        return bloodTrapHandler;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(MutationComponents.getBloodTrapData(), bloodTrapHandler.getPlayers());
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        bloodTrapHandler.loadPlayers(componentInput.getOrDefault(MutationComponents.getBloodTrapData(), List.of()));
    }
}
