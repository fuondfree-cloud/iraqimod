package com.iraqimod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ConnectingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

/** طبقة صبغ رقيقة على وجوه البلوكات المجاورة. */
public class PaintBlock extends Block {
    public PaintBlock(Settings settings) {
        super(settings);
        BlockState state = getStateManager().getDefaultState();
        for (Direction d : Direction.values()) state = state.with(ConnectingBlock.FACING_PROPERTIES.get(d), false);
        setDefaultState(state);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        for (Direction d : Direction.values()) builder.add(ConnectingBlock.FACING_PROPERTIES.get(d));
    }

    /** نفس الوجوه المصبوغة لكن بلون هذا البلوك. */
    public BlockState copyFaces(BlockState from) {
        BlockState state = getDefaultState();
        if (from.getBlock() instanceof PaintBlock) {
            for (Direction d : Direction.values()) {
                state = state.with(ConnectingBlock.FACING_PROPERTIES.get(d), from.get(ConnectingBlock.FACING_PROPERTIES.get(d)));
            }
        }
        return state;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        VoxelShape shape = VoxelShapes.empty();
        for (Direction d : Direction.values()) {
            if (!state.get(ConnectingBlock.FACING_PROPERTIES.get(d))) continue;
            shape = VoxelShapes.union(shape, switch (d) {
                case DOWN -> createCuboidShape(0, 0, 0, 16, 1, 16);
                case UP -> createCuboidShape(0, 15, 0, 16, 16, 16);
                case NORTH -> createCuboidShape(0, 0, 0, 16, 16, 1);
                case SOUTH -> createCuboidShape(0, 0, 15, 16, 16, 16);
                case WEST -> createCuboidShape(0, 0, 0, 1, 16, 16);
                case EAST -> createCuboidShape(15, 0, 0, 16, 16, 16);
            });
        }
        return shape;
    }

    @Override
    protected boolean canReplace(BlockState state, ItemPlacementContext context) { return true; }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(ConnectingBlock.FACING_PROPERTIES.get(direction))
                && !neighborState.isSideSolidFullSquare(world, neighborPos, direction.getOpposite())) {
            state = state.with(ConnectingBlock.FACING_PROPERTIES.get(direction), false);
        }
        for (Direction d : Direction.values()) {
            if (state.get(ConnectingBlock.FACING_PROPERTIES.get(d))) return state;
        }
        return net.minecraft.block.Blocks.AIR.getDefaultState();
    }
}
