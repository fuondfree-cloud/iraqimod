package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** حِبّ الماي: املأه بسطل ماي، واشرب منه بإيد فارغة (4 مرات). */
public class WaterJarBlock extends FacingBlock {
    public static final IntProperty WATER = IntProperty.of("water", 0, 4);

    public WaterJarBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(WATER, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() { return createCodec(WaterJarBlock::new); }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(WATER);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return createCuboidShape(3, 0, 3, 13, 15, 13);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(Items.WATER_BUCKET)) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!world.isClient) {
            if (!player.getAbilities().creativeMode) player.setStackInHand(hand, new ItemStack(Items.BUCKET));
            world.setBlockState(pos, state.with(WATER, 4), 3);
            world.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1f, 1f);
        }
        return ItemActionResult.success(world.isClient);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (state.get(WATER) == 0) return ActionResult.PASS;
        if (!world.isClient) {
            world.setBlockState(pos, state.with(WATER, state.get(WATER) - 1), 3);
            player.heal(2f);
            player.extinguish();
            world.playSound(null, pos, SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.PLAYERS, 1f, 1f);
        }
        return ActionResult.success(world.isClient);
    }
}
