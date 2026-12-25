package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class SeatBlock extends FacingBlock {
    private final int height;

    public SeatBlock(Settings settings, int height) {
        super(settings);
        this.height = height;
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() { return createCodec(s -> new SeatBlock(s, height)); }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return createCuboidShape(0, 0, 0, 16, height, 16);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        SeatEntity.sit(world, pos, player, height / 16.0);
        return ActionResult.success(world.isClient);
    }
}
