package com.iraqimod;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.recipe.RecipeType;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class CookerBlockEntity extends AbstractFurnaceBlockEntity {
    public CookerBlockEntity(BlockPos pos, BlockState state) {
        super(IraqiMod.COOKER_BE, pos, state,
                state.getBlock() instanceof CookerBlock b && b.fast() ? RecipeType.SMOKING : RecipeType.SMELTING);
    }

    @Override
    protected Text getContainerName() { return getCachedState().getBlock().getName(); }

    @Override
    protected ScreenHandler createScreenHandler(int syncId, PlayerInventory inventory) {
        if (getCachedState().getBlock() instanceof CookerBlock b && b.fast()) {
            return new SmokerScreenHandler(syncId, inventory, this, propertyDelegate);
        }
        return new FurnaceScreenHandler(syncId, inventory, this, propertyDelegate);
    }
}
