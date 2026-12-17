package com.example.animalfolklore.craft;

import com.example.animalfolklore.effect.BleedingEffect;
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

/** 육오의 발톱 전투도끼: 우클릭하면 15초 동안 산군의 노기, 대신 자신도 피를 흘린다 (60초에 한 번). */
public class LuwuAxeItem extends TooltipItem {
    public static final int FURY_TICKS = 300, COOLDOWN = 1200, SELF_BLEED = 100;

    public LuwuAxeItem(Properties properties) {
        super(properties, "luwu_claw_battleaxe", 3);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            player.addEffect(new MobEffectInstance(GuardianLineRegistry.LUWU_FURY, FURY_TICKS, 0));
            BleedingEffect.apply(player, SELF_BLEED, null);
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.7f, 1.4f);
            server.sendParticles(ParticleTypes.ANGRY_VILLAGER, player.getX(), player.getY(1.0), player.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        return InteractionResult.SUCCESS;
    }
}
