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
        // 모으는 동안: 지팡이 둘레로 금빛 기운이 모여든다
        double a = used * 0.7;
        sl.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 1.2f), p.getX() + Math.cos(a) * 1.2, p.getY() + 0.3 + used * 0.06, p.getZ() + Math.sin(a) * 1.2, 2, 0.05, 0.05, 0.05, 0.0);
        sl.sendParticles(new DustParticleOptions(QilinStaff.DUST_JADE, 1.0f), p.getX() - Math.cos(a) * 1.2, p.getY() + 0.3 + used * 0.06, p.getZ() - Math.sin(a) * 1.2, 2, 0.05, 0.05, 0.05, 0.0);
        if (used == 1) sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8f, 1.4f);
        if (used < CHARGE) return;
        // 내려찍기
        p.stopUsingItem();
        p.getCooldowns().addCooldown(stack, QilinStaff.SPIRIT_COOLDOWN);
        p.swing(InteractionHand.MAIN_HAND, true);
        sl.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 0.1, p.getZ(), 2, 0.4, 0.0, 0.4, 0.0);
        for (int i = 0; i < 24; i++) {
            double t = i / 24.0 * Math.PI * 2;
            sl.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 2.2f), p.getX() + Math.cos(t) * 2.0, p.getY() + 0.1, p.getZ() + Math.sin(t) * 2.0, 1, 0, 0, 0, 0);
        }
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.0f, 0.9f);
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.HORSE_GALLOP, SoundSource.PLAYERS, 1.0f, 0.6f);
        QilinSpiritEntity spirit = BeastGear.QILIN_SPIRIT.get().create(sl, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (spirit != null) {
            spirit.launch(p);
            sl.addFreshEntity(spirit);
        }
        stack.hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }
}
