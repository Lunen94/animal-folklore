package com.example.animalfolklore.craft;

import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.friend.FriendRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 시무르그의 깃 목걸이 (목걸이 칸). 5초마다 체력 1, 다른 데서 받는 회복 +20%,
 * 맞아서 체력이 30% 이하로 떨어지면 최대 체력의 50%를 바로 채우고 재생 I 1분 (10분마다, 사용자 결정 2026-12-28).
 * 목걸이가 바로 채우는 회복에는 +20%가 붙지 않고, 재생 효과에는 붙는다.
 */
public final class SimurghNecklace {
    private static final int EVERY = 100, WAIT = 12000, REGEN = 1200;
    private static final float DRIP = 1.0f, BOOST = 1.2f, LOW = 0.30f, BURST = 0.50f;
    private static final String READY = "animalfolklore_simurgh_ready";
    /** 목걸이 자신이 회복시키는 동안 (서버 스레드에서만 쓴다). */
    private static boolean own;

    private SimurghNecklace() {}

    static boolean wears(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "necklace", CraftRegistry.SIMURGH_NECKLACE.get());
    }

    private static void heal(Player p, float amount) {
        own = true;
        try {
            p.heal(amount);
        } finally {
            own = false;
        }
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % EVERY != 0 || !p.isAlive() || p.getHealth() >= p.getMaxHealth() || !wears(p)) return;
        heal(p, DRIP);
    }

    public static void onHeal(LivingHealEvent event) {
        if (own || event.getEntity().level().isClientSide() || !wears(event.getEntity())) return;
        event.setAmount(event.getAmount() * BOOST);
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0.0f && event.getEntity() instanceof Player p && p.level() instanceof ServerLevel level) burn(level, p);
    }

    /** 깃이 타오른다: 살아 있고 체력이 30% 이하이고 기다림이 끝났을 때만. */
    private static boolean burn(ServerLevel level, Player p) {
        if (!p.isAlive() || p.getHealth() > p.getMaxHealth() * LOW || !wears(p)) return false;
        long now = level.getServer().overworld().getGameTime();
        if (now < p.getPersistentData().getLongOr(READY, 0L)) return false;
        p.getPersistentData().putLong(READY, now + WAIT);
        p.getCooldowns().addCooldown(new ItemStack(CraftRegistry.SIMURGH_NECKLACE.get()), WAIT);
        heal(p, p.getMaxHealth() * BURST);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, REGEN, 0));
        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.1, p.getZ(), 24, 0.4, 0.6, 0.4, 0.06);
        level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + p.getBbHeight() + 0.2, p.getZ(), 5, 0.4, 0.2, 0.4, 0);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), FriendRegistry.TOTEM_CHIME.get(), SoundSource.PLAYERS, 1.0f, 1.2f);
        return true;
    }

    /** 자동 시험: 5초 회복, 받는 회복 +20%, 위급할 때 50%·재생과 기다림. */
    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        StringBuilder out = new StringBuilder("SMOKE simurgh max=" + p.getMaxHealth());
        int age = p.tickCount;
        p.getPersistentData().remove(READY);
        for (boolean on : new boolean[]{false, true}) {
            Accessories.wearForTest(p, "necklace", on ? new ItemStack(CraftRegistry.SIMURGH_NECKLACE.get()) : ItemStack.EMPTY);
            p.setHealth(10.0f);
            for (int t = 1; t <= 600; t++) {
                p.tickCount = t;
                onTick(new PlayerTickEvent.Post(p));
            }
            out.append(on ? " | worn" : " | bare").append(" 30s+").append(p.getHealth() - 10.0f);
            p.setHealth(10.0f);
            p.heal(5.0f);
            out.append(" heal5+").append(p.getHealth() - 10.0f);
            p.setHealth(7.0f);
            out.append(" at7=").append(burn(level, p));
            p.setHealth(6.0f);
            out.append(" at6=").append(burn(level, p)).append("->").append(p.getHealth());
            p.setHealth(6.0f);
            out.append(" again=").append(burn(level, p));
        }
        var regen = p.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
        out.append(" regen=").append(regen == null ? "none" : regen.getAmplifier() + 1 + "x" + regen.getDuration());
        p.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
        out.append(" wait=").append(p.getPersistentData().getLongOr(READY, 0L) - level.getServer().overworld().getGameTime());
        Accessories.wearForTest(p, "necklace", ItemStack.EMPTY);
        p.getPersistentData().remove(READY);
        p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(new ItemStack(CraftRegistry.SIMURGH_NECKLACE.get())));
        p.setHealth(p.getMaxHealth());
        p.tickCount = age;
        System.out.println(out);
    }
}
