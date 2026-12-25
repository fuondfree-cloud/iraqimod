package com.iraqimod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** كيان مخفي حتى يگعد عليه اللاعب. */
public class SeatEntity extends Entity {
    public SeatEntity(EntityType<? extends SeatEntity> type, World world) {
        super(type, world);
        noClip = true;
    }

    public static void sit(World world, BlockPos pos, PlayerEntity player, double height) {
        if (world.isClient || player.hasVehicle()) return;
        if (!world.getNonSpectatingEntities(SeatEntity.class, new net.minecraft.util.math.Box(pos)).isEmpty()) return;
        SeatEntity seat = new SeatEntity(IraqiMod.SEAT, world);
        seat.setPosition(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5);
        world.spawnEntity(seat);
        player.startRiding(seat);
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && (!hasPassengers() || getWorld().getBlockState(getBlockPos()).isAir())) discard();
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {}

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}
}
