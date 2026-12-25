package com.iraqimod;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** التلفزيون والمبردة: كليك للتشغيل والطفي. */
public class SwitchBlock extends FacingBlock {
    public enum Kind { TV, COOLER }
    public static final BooleanProperty ON = BooleanProperty.of("on");
    private final Kind kind;

    public SwitchBlock(Settings settings, Kind kind) {
        super(settings);
        this.kind = kind;
        setDefaultState(getDefaultState().with(ON, false));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() { return createCodec(s -> new SwitchBlock(s, kind)); }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(ON);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            boolean on = !state.get(ON);
            world.setBlockState(pos, state.with(ON, on), 3);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.6f, on ? 1.2f : 0.8f);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (!state.get(ON) || kind != Kind.COOLER) return;
        Direction d = state.get(FACING);
        world.addParticle(ParticleTypes.CLOUD,
                pos.getX() + 0.5 + d.getOffsetX() * 0.6, pos.getY() + 0.6, pos.getZ() + 0.5 + d.getOffsetZ() * 0.6,
                d.getOffsetX() * 0.08, 0, d.getOffsetZ() * 0.08);
        world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.BLOCKS, 0.08f, 1.4f, false);
    }
}
