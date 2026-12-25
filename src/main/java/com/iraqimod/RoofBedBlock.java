package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** جرباية السطح: بالليل تنومك للصبح وتثبت مكان رجوعك. */
public class RoofBedBlock extends FacingBlock {
    public RoofBedBlock(Settings settings) { super(settings); }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() { return createCodec(RoofBedBlock::new); }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return createCuboidShape(0, 0, 0, 16, 8, 16);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.setSpawnPoint(world.getRegistryKey(), pos.up(), 0f, true, true);
            if (world.isNight()) {
                server.setTimeOfDay((server.getTimeOfDay() / 24000 + 1) * 24000);
            } else {
                player.sendMessage(Text.translatable("message.iraqimod.not_night"), true);
            }
        }
        return ActionResult.success(world.isClient);
    }
}
