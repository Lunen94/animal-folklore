package com.example.animalfolklore.fiend;

import com.example.animalfolklore.compat.Accessories;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 궁기의 약탈장갑 (손 칸): 근접으로 때린 적이 가진 이로운 효과 하나를 빼앗아 내게 옮긴다 (5초에 한 번).
 * 빼앗은 효과는 남은 시간 그대로, 단 30초까지. 궁기가 싸움 중 버프를 빼앗던 '코 물어뜯기'에서 왔다.
 */
public final class FiendEvents {
    public static final int GAUNTLET_COOLDOWN = 100, MAX_STOLEN = 600;
    private static final Map<UUID, Long> NEXT = new ConcurrentHashMap<>();

    private FiendEvents() {}

    public static boolean wearsGauntlet(Player p) {
        return Accessories.isWearing(p, "hands", FiendRegistry.QIONGQI_GAUNTLET.get());
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        DamageSource src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p || victim == p
                || !(p.level() instanceof ServerLevel level) || !wearsGauntlet(p)) return;
        long now = level.getGameTime();
        if (NEXT.getOrDefault(p.getUUID(), 0L) > now) return;
        List<MobEffectInstance> good = new ArrayList<>();
        for (MobEffectInstance m : victim.getActiveEffects()) {
            Holder<MobEffect> eff = m.getEffect();
            if (eff.value().getCategory() == MobEffectCategory.BENEFICIAL && !m.isInfiniteDuration()) good.add(m);
        }
        if (good.isEmpty()) return;
        MobEffectInstance take = good.get(p.getRandom().nextInt(good.size()));
        victim.removeEffect(take.getEffect());
        p.addEffect(new MobEffectInstance(take.getEffect(), Math.min(MAX_STOLEN, take.getDuration()), take.getAmplifier()));
        NEXT.put(p.getUUID(), now + GAUNTLET_COOLDOWN);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, victim.getX(), victim.getY(0.6), victim.getZ(), 14, 0.3, 0.4, 0.3, 0.02);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.PLAYERS, 0.6f, 1.3f);
        p.displayClientMessage(Component.translatable("message.animalfolklore.qiongqi_gauntlet.stole",
                take.getEffect().value().getDisplayName()), true);
    }
}
