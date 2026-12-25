package com.iraqimod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

/** أكلة أو مشروب: كل مرة ياخذ لگمة أو شربة ويزيد الصحة. */
public class SnackItem extends Item {
    private final boolean drink;
    private final int food;
    private final float heal;

    public SnackItem(Settings settings, boolean drink, int food, float heal) {
        super(settings);
        this.drink = drink;
        this.food = food;
        this.heal = heal;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) { return drink ? UseAction.DRINK : UseAction.EAT; }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) { return 32; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (world.isClient || !(user instanceof PlayerEntity player)) return stack;
        player.heal(heal);
        player.getHungerManager().add(food, 0.5f);
        if (player.getAbilities().creativeMode) return stack;
        if (!stack.isDamageable()) {
            stack.decrement(1);
        } else if (stack.getDamage() + 1 >= stack.getMaxDamage()) {
            stack.decrement(1);
        } else {
            stack.setDamage(stack.getDamage() + 1);
        }
        return stack;
    }
}
