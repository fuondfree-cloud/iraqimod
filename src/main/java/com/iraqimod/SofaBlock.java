package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/** قنفة: كليك للگعدة، شفت+كليك (إيد فارغة) للخزن. تتلاصق وتصير طويلة. */
public class SofaBlock extends StorageBlock {
    public static final BooleanProperty LEFT = BooleanProperty.of("left");
    public static final BooleanProperty RIGHT = BooleanProperty.of("right");

    public SofaBlock(Settings settings) {
        super(settings, 1);
        setDefaultState(getDefaultState().with(LEFT, false).with(RIGHT, false));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() { return createCodec(SofaBlock::new); }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(LEFT, RIGHT);
    }

    private BlockState join(BlockState state, BlockView world, BlockPos pos) {
        Direction facing = state.get(FACING);
        // LEFT = جهة x الصغيرة بالموديل (لما الوجه شمال)
        return state.with(LEFT, matches(world.getBlockState(pos.offset(facing.rotateYCounterclockwise())), facing))
                .with(RIGHT, matches(world.getBlockState(pos.offset(facing.rotateYClockwise())), facing));
    }

    private boolean matches(BlockState other, Direction facing) {
        return other.isOf(this) && other.get(FACING) == facing;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return join(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        return join(state, world, pos);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return createCuboidShape(0, 0, 0, 16, 8, 16);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (player.isSneaking()) return super.onUse(state, world, pos, player, hit);
        SeatEntity.sit(world, pos, player, 0.5);
        return ActionResult.success(world.isClient);
    }
}
