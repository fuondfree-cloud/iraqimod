package com.iraqimod;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.ViewerCountManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StorageBlockEntity extends LootableContainerBlockEntity {
    private DefaultedList<ItemStack> items;

    private final ViewerCountManager viewers = new ViewerCountManager() {
        @Override
        protected void onContainerOpen(World world, BlockPos pos, BlockState state) {
            door(world, pos, state, true, SoundEvents.BLOCK_WOODEN_DOOR_OPEN);
        }

        @Override
        protected void onContainerClose(World world, BlockPos pos, BlockState state) {
            door(world, pos, state, false, SoundEvents.BLOCK_WOODEN_DOOR_CLOSE);
        }

        @Override
        protected void onViewerCountUpdate(World world, BlockPos pos, BlockState state, int oldCount, int newCount) {}

        @Override
        protected boolean isPlayerViewing(PlayerEntity player) {
            return player.currentScreenHandler instanceof GenericContainerScreenHandler handler
                    && handler.getInventory() == StorageBlockEntity.this;
        }
    };

    public StorageBlockEntity(BlockPos pos, BlockState state) {
        super(IraqiMod.STORAGE_BE, pos, state);
        items = DefaultedList.ofSize(rows() * 9, ItemStack.EMPTY);
    }

    private int rows() {
        return getCachedState().getBlock() instanceof StorageBlock b ? b.rows() : 1;
    }

    private void door(World world, BlockPos pos, BlockState state, boolean open, SoundEvent sound) {
        world.playSound(null, pos, sound, SoundCategory.BLOCKS, 0.6f, 1.2f);
        world.setBlockState(pos, state.with(StorageBlock.OPEN, open), 3);
    }

    @Override
    public int size() { return rows() * 9; }

    @Override
    protected DefaultedList<ItemStack> getHeldStacks() { return items; }

    @Override
    protected void setHeldStacks(DefaultedList<ItemStack> stacks) { items = stacks; }

    @Override
    protected Text getContainerName() { return getCachedState().getBlock().getName(); }

    @Override
    protected ScreenHandler createScreenHandler(int syncId, PlayerInventory inventory) {
        ScreenHandlerType<GenericContainerScreenHandler> type = switch (rows()) {
            case 1 -> ScreenHandlerType.GENERIC_9X1;
            case 6 -> ScreenHandlerType.GENERIC_9X6;
            default -> ScreenHandlerType.GENERIC_9X3;
        };
        return new GenericContainerScreenHandler(type, syncId, inventory, this, rows());
    }

    @Override
    public void onOpen(PlayerEntity player) {
        if (!removed && !player.isSpectator()) viewers.openContainer(player, getWorld(), getPos(), getCachedState());
    }

    @Override
    public void onClose(PlayerEntity player) {
        if (!removed && !player.isSpectator()) viewers.closeContainer(player, getWorld(), getPos(), getCachedState());
    }

    public void tickViewers() {
        if (!removed) viewers.updateViewerCount(getWorld(), getPos(), getCachedState());
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.readNbt(nbt, lookup);
        items = DefaultedList.ofSize(size(), ItemStack.EMPTY);
        if (!readLootTable(nbt)) Inventories.readNbt(nbt, items, lookup);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.writeNbt(nbt, lookup);
        if (!writeLootTable(nbt)) Inventories.writeNbt(nbt, items, lookup);
    }
}
