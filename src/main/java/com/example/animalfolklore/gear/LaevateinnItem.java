package com.example.animalfolklore.gear;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 레바테인: 때리면 불 2초 + 불(마법) 피해 2. 우클릭: 10초 동안 피해 +2, 불 피해 +5 (60초마다). */
public class LaevateinnItem extends TooltipItem {
    public static final int BLAZE_TICKS = 200, COOLDOWN = 1200;

    public LaevateinnItem(Properties properties) {
        super(properties, "laevateinn", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            player.addEffect(new MobEffectInstance(JormGear.LAEVATEINN_BLAZE, BLAZE_TICKS, 0));
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 0.6f);
            server.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY(1.0), player.getZ(), 40, 0.5, 0.7, 0.5, 0.06);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        return InteractionResult.SUCCESS;
    }
}
