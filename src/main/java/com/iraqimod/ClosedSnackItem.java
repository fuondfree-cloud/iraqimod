package com.iraqimod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/** علبة مسدودة: ابقَ ضاغط كليك أيمن حتى تنفتح. */
public class ClosedSnackItem extends Item {
    private final Item opened;
    private final SoundEvent sound;

    public ClosedSnackItem(Settings settings, Item opened, SoundEvent sound) {
        super(settings);
        this.opened = opened;
        this.sound = sound;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) { return UseAction.NONE; }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) { return 30; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remaining) {
        if (!world.isClient && remaining == 12) {
            world.playSound(null, user.getBlockPos(), sound, SoundCategory.PLAYERS, 1f, 1.5f);
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (world.isClient || !(user instanceof PlayerEntity player)) return stack;
        ItemStack result = new ItemStack(opened);
        if (!player.getAbilities().creativeMode) stack.decrement(1);
        if (stack.isEmpty()) return result;
        player.getInventory().offerOrDrop(result);
        return stack;
    }
}
