package com.example.animalfolklore.gear;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** 기린 지팡이: 우클릭을 누르고 있으면 1초 동안 기를 모아 바닥을 내려찍고 기린의 영혼을 내보낸다 (QilinStaff). */
public class QilinStaffItem extends TooltipItem {
    private static final int CHARGE = 20;
    private static final int USE = 72000;

    public QilinStaffItem(Properties p) {
        super(p, "qilin_staff", 5);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        int used = USE - remaining;
        if (!(level instanceof ServerLevel sl) || !(entity instanceof ServerPlayer p)) return;
        // 모으는 동안: 지팡이 둘레로 영롱한 금빛 기운이 나선으로 감겨 오른다 (작고 촘촘한 빛 알갱이)
        for (int k = 0; k < 2; k++) {
            double a = used * 0.55 + k * Math.PI;
            double r = 1.3 - used * 0.025, y = p.getY() + 0.2 + used * 0.07;
            sl.sendParticles(new DustParticleOptions(k == 0 ? QilinStaff.DUST_GOLD : 0xFFF6D8, 0.7f), p.getX() + Math.cos(a) * r, y, p.getZ() + Math.sin(a) * r, 2, 0.03, 0.03, 0.03, 0.0);
        }
        if (used % 3 == 0) sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), 1, 0.4, 0.5, 0.4, 0.01);
        if (used == 1) sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1.4f);
        if (used < CHARGE) return;
        // 내려찍기
        p.stopUsingItem();
        p.getCooldowns().addCooldown(stack, QilinStaff.SPIRIT_COOLDOWN);
        p.swing(InteractionHand.MAIN_HAND, true);
        // 풀어 놓을 때: 발밑에서 빛의 고리가 퍼져 나가고 가운데가 환하게 번쩍인다
        for (int i = 0; i < 40; i++) {
            double th = i / 40.0 * Math.PI * 2;
            sl.sendParticles(ParticleTypes.END_ROD, p.getX() + Math.cos(th) * 0.6, p.getY() + 0.15, p.getZ() + Math.sin(th) * 0.6, 0, Math.cos(th), 0.02, Math.sin(th), 0.35);
            sl.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 0.8f), p.getX() + Math.cos(th) * 1.6, p.getY() + 0.1, p.getZ() + Math.sin(th) * 1.6, 1, 0, 0, 0, 0);
        }
        sl.sendParticles(new DustParticleOptions(0xFFF6D8, 1.0f), p.getX(), p.getY() + 1.0, p.getZ(), 30, 0.3, 0.5, 0.3, 0.0);
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), com.example.animalfolklore.registry.ModSounds.QILIN_SPIRIT_RELEASE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        QilinSpiritEntity spirit = BeastGear.QILIN_SPIRIT.get().create(sl, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (spirit != null) {
            spirit.launch(p);
            sl.addFreshEntity(spirit);
        }
        stack.hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }
}
