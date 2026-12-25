package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** طباخ (أكل بسرعة)، تنور وصوبة (مثل الفرن). كلها تحتاج وقود. */
public class CookerBlock extends AbstractFurnaceBlock {
    private final boolean fast;

    public CookerBlock(Settings settings, boolean fast) {
        super(settings);
        this.fast = fast;
    }

    public boolean fast() { return fast; }

    @Override
    protected MapCodec<? extends AbstractFurnaceBlock> getCodec() { return createCodec(s -> new CookerBlock(s, fast)); }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new CookerBlockEntity(pos, state); }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient ? null : validateTicker(type, IraqiMod.COOKER_BE, CookerBlockEntity::tick);
    }

    @Override
    protected void openScreen(World world, BlockPos pos, PlayerEntity player) {
        if (world.getBlockEntity(pos) instanceof CookerBlockEntity cooker) player.openHandledScreen(cooker);
    }
}
