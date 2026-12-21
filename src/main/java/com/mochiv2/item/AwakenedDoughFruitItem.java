package com.mochiv2.item;

import com.mochiv2.skill.MochiAbility;
import com.mochiv2.skill.MochiState;
import com.mochiv2.util.MochiUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Trái Mochi V2: giữ chuột phải ăn 32 tick để thức tỉnh năng lực. */
public class AwakenedDoughFruitItem extends Item {
    public static final int AWAKEN_USE_TICKS = 32;

    public AwakenedDoughFruitItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return AWAKEN_USE_TICKS;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.EAT;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user instanceof ServerPlayerEntity player && MochiState.get(player).active) {
            MochiUtil.actionBar(player, Text.translatable("message.mochi.already_awakened"));
            return ActionResult.FAIL;
        }
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!(user instanceof ServerPlayerEntity player)) {
            return stack;
        }
        if (MochiState.get(player).active) {
            MochiUtil.actionBar(player, Text.translatable("message.mochi.already_awakened"));
            return stack;
        }
        MochiAbility.awaken(player);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8f, 1.2f);
        stack.decrementUnlessCreative(1, player);
        return stack;
    }
}
