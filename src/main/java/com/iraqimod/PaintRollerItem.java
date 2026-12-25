package com.iraqimod;

import net.minecraft.block.BlockState;
import net.minecraft.block.ConnectingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** رولة الصبغ. color = null يعني رولة نظيفة. */
public class PaintRollerItem extends Item {
    private final DyeColor color;

    public PaintRollerItem(Settings settings, DyeColor color) {
        super(settings);
        this.color = color;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (color == null || player == null || !player.canModifyBlocks()) return ActionResult.PASS;

        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState hit = world.getBlockState(pos);
        PaintBlock paint = IraqiMod.PAINTS.get(color);
        BlockPos target = pos;
        BlockState next;

        if (hit.getBlock() instanceof PaintBlock) {
            next = paint.copyFaces(hit);
        } else {
            Direction side = context.getSide();
            target = pos.offset(side);
            BlockState there = world.getBlockState(target);
            if (!hit.isSideSolidFullSquare(world, pos, side)) return ActionResult.PASS;
            if (!there.isAir() && !(there.getBlock() instanceof PaintBlock)) return ActionResult.PASS;
            next = paint.copyFaces(there).with(ConnectingBlock.FACING_PROPERTIES.get(side.getOpposite()), true);
        }
        if (!world.canPlayerModifyAt(player, target)) return ActionResult.PASS;

        if (!world.isClient) {
            world.setBlockState(target, next, 3);
            world.playSound(null, target, SoundEvents.BLOCK_SLIME_BLOCK_PLACE, SoundCategory.BLOCKS, 0.7f, 1.2f);
        }
        return ActionResult.success(world.isClient);
    }
}
