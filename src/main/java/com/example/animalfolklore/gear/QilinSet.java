package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.SkyEvents;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.BleedingEvents;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.registry.ModEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 기린 갑주: 금신, 서리 갈기, 사방의 기운 (사용자 결정 2026-12-28). 나머지 수치는 {@link PieceBonus}·{@link SetBonus} 에 있다. */
public final class QilinSet {
    static final ResourceKey<DamageType> GOLD_BURST = type("golden_body"), METAL = type("boss_metal"), FROST = type("frost_blade");
    private static final String READY = "animalfolklore_golden_body_ready";
    /** 불 II: 이 시각까지 불에 두 배로 다친다. */
    private static final String BLAZE = "animalfolklore_blaze_until";
    private static final int LAST = 160, REST = 1200;
    private static final double BURST_RADIUS = 8.0, MANE_RADIUS = 5.0, STORM_RADIUS = 8.0;

    private static final class Body {
        long until;
        float taken;
    }

    private static final Map<Player, Body> BODIES = new WeakHashMap<>();
    private static boolean shortening;

    private QilinSet() {}

    private static ResourceKey<DamageType> type(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id(name));
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(QilinSet::onTick);
        NeoForge.EVENT_BUS.addListener(QilinSet::onDamage);
        NeoForge.EVENT_BUS.addListener(QilinSet::onDamaged);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, QilinSet::onApplicable);
    }

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        SetBonus.set(p, "qilin_luck", Attributes.LUCK, PieceBonus.qilinHelmet(p) ? 2.0 : 0.0, Operation.ADD_VALUE);
        if (p.tickCount % 20 == 0 && !p.isSpectator() && PieceBonus.qilinBoots(p)) {
            PieceBonus.slow(level, p, MANE_RADIUS, 0);
            PieceBonus.crackle(level, p, MANE_RADIUS, FROST, 3.0f, ParticleTypes.SNOWFLAKE);
        }
        Body b = BODIES.get(p);
        if (b == null) return;
        if (level.getGameTime() < b.until) {
            level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.4, 0.8, 0.4, 0.5);
            return;
        }
        BODIES.remove(p);
        burst(level, p, b.taken);
    }

    /** 금신이 풀리며 그동안 받은 피해를 둘레 8블록의 적에게 황금 피해로 돌려준다. */
    private static void burst(ServerLevel level, Player p, float damage) {
        level.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1.0, p.getZ(), 6, 3.0, 0.6, 3.0, 0.0);
        level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1.0, p.getZ(), 120, 4.0, 1.0, 4.0, 2.0);
        level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 1.0f, 1.3f);
        if (damage <= 0.0f || !p.isAlive()) return;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(BURST_RADIUS), e -> e instanceof Enemy && SkyEvents.foe(e, p)))
            PieceBonus.strike(level, e, DamageRules.source(level, GOLD_BURST, p, p), damage);
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        var src = event.getSource();
        if (src.is(DamageTypes.ON_FIRE) && victim.getPersistentData().getLongOr(BLAZE, 0L) > victim.level().getGameTime()) event.setNewDamage(event.getNewDamage() * 2.0f);
        if (!(victim instanceof Player p) || src.is(DamageRules.TRUE_DAMAGE) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (PieceBonus.qilinHelmet(p)) event.setNewDamage(event.getNewDamage() * 0.85f * (src.is(DamageRules.MAGIC) ? 0.85f : 1.0f));
        if (BODIES.containsKey(p)) event.setNewDamage(event.getNewDamage() * 0.5f);
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player p) || event.getNewDamage() <= 0.0f || !(p.level() instanceof ServerLevel level)) return;
        Body b = BODIES.get(p);
        if (b != null) {
            b.taken += event.getNewDamage();
            return;
        }
        long now = level.getGameTime();
        if (p.isDeadOrDying() || p.getHealth() > p.getMaxHealth() * 0.3f || !PieceBonus.qilinChest(p) || p.getPersistentData().getLongOr(READY, 0L) > now) return;
        p.getPersistentData().putLong(READY, now + REST);
        b = new Body();
        b.until = now + LAST;
        BODIES.put(p, b);
        p.heal(p.getMaxHealth() * 0.5f);
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8f, 1.4f);
        level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1.0, p.getZ(), 60, 0.6, 1.0, 0.6, 1.5);
    }

    /** 투구: 해로운 효과의 시간 -80%. 출혈·마비는 우리 규칙대로 다시 걸릴 때 줄인다. */
    static void onApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance in = event.getEffectInstance();
        if (shortening || in == null || event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY || !(event.getEntity() instanceof Player p) || p.level().isClientSide()
                || in.isInfiniteDuration() || in.getDuration() <= 1 || in.getEffect().value().getCategory() != MobEffectCategory.HARMFUL || !PieceBonus.qilinHelmet(p)) return;
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        shortening = true;
        try {
            var cut = new MobEffectInstance(in.getEffect(), Math.max(1, Math.round(in.getDuration() * 0.2f)), in.getAmplifier(), in.isAmbient(), in.isVisible(), in.showIcon());
            BleedingEvents.applyDirect(() -> p.addEffect(cut, event.getEffectSource()));
        } finally {
            shortening = false;
        }
    }

    // ------------------------------------------------------------------ 사방의 기운

    /** 0 청룡, 1 주작, 2 백호, 3 현무. */
    static void blessing(ServerLevel level, Player p, LivingEntity victim, int which) {
        switch (which) {
            case 0 -> EvoBonus.storm(level, p, victim, STORM_RADIUS, 8, 20.0f);
            case 1 -> {
                if (victim.isOnFire()) {
                    level.sendParticles(ParticleTypes.LAVA, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(), 14, 0.4, 0.4, 0.4, 0.0);
                    level.sendParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(), 1, 0, 0, 0, 0);
                    level.playSound(null, victim.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.5f, 1.4f);
                    PieceBonus.strike(level, victim, DamageRules.source(level, DamageTypes.IN_FIRE, p, p), 15.0f);
                }
                victim.igniteForSeconds(10.0f);
                victim.getPersistentData().putLong(BLAZE, level.getGameTime() + 200);
            }
            case 2 -> {
                if (victim.hasEffect(ModEffects.BLEEDING)) {
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(), 3, 0.4, 0.4, 0.4, 0.0);
                    level.playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 0.7f);
                    PieceBonus.strike(level, victim, DamageRules.source(level, METAL, p, p), 15.0f);
                }
                BleedingEffect.apply(victim, 200, p);
                var now = victim.getEffect(ModEffects.BLEEDING);
                if (now != null && now.getAmplifier() < 1) BleedingEffect.apply(victim, 200, p);
            }
            default -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(), 24, 0.5, 0.6, 0.5, 0.05);
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1), p);
                PieceBonus.strike(level, victim, DamageRules.source(level, FROST, p, p), 20.0f);
            }
        }
    }

    // ------------------------------------------------------------------ 자동 시험

    /** 기린 갑주 네 벌을 입은 채 부른다. */
    static void selfTest(ServerLevel level, Player p, StringBuilder out) {
        p.getPersistentData().remove(READY);
        BODIES.remove(p);
        p.tickCount = 10;
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" luck %.0f", p.getAttributeValue(Attributes.LUCK)));
        for (Element e : new Element[]{Element.FIRE, Element.GOLD}) out.append(String.format(" vs%s %.3f", e, DamageRules.elementDefense(p, e)));
        p.removeAllEffects();
        p.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        BleedingEffect.apply(p, 100, null);
        var poison = p.getEffect(MobEffects.POISON);
        var bleed = p.getEffect(ModEffects.BLEEDING);
        out.append(" poison200->").append(poison == null ? 0 : poison.getDuration()).append(" bleed100->").append(bleed == null ? 0 : bleed.getDuration());
        p.removeAllEffects();
        for (var src : new net.minecraft.world.damagesource.DamageSource[]{level.damageSources().generic(), level.damageSources().magic()}) {
            var e = new LivingDamageEvent.Pre(p, new DamageContainer(src, 10.0f));
            onDamage(e);
            out.append(String.format(" taken %.2f", e.getNewDamage()));
        }
        // 금신
        var m = PieceBonus.husk(level, 46.0, 40.5);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        m.setHealth(200);
        p.setHealth(5.0f);
        var hit = level.damageSources().generic();
        onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(hit, 10.0f)));
        out.append(" body heal ").append(p.getHealth() - 5.0f);
        var e = new LivingDamageEvent.Pre(p, new DamageContainer(hit, 10.0f));
        onDamage(e);
        out.append(String.format(" taken %.2f", e.getNewDamage()));
        onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(hit, 10.0f)));
        BODIES.get(p).until = level.getGameTime();
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" burst %.1f", 200 - m.getHealth()));
        p.setHealth(5.0f);
        onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(hit, 10.0f)));
        out.append(" again ").append(BODIES.containsKey(p));
        BODIES.remove(p);
        p.getPersistentData().remove(READY);
        // 사방의 기운: 하나씩 두 번
        for (int k = 0; k < 4; k++) for (int n = 0; n < 2; n++) {
            if (n == 0) {
                m.setHealth(200);
                m.clearFire();
                m.removeAllEffects();
            }
            float was = m.getHealth();
            blessing(level, p, m, k);
            var bl = m.getEffect(ModEffects.BLEEDING);
            out.append(String.format(" %d:%.1f%s%s%s", k, was - m.getHealth(), m.isOnFire() ? " fire" + m.getRemainingFireTicks() : "", bl == null ? "" : " bleed" + (bl.getAmplifier() + 1) + "/" + bl.getDuration(), m.hasEffect(MobEffects.SLOWNESS) ? " slow" : ""));
        }
        m.getPersistentData().putLong(BLAZE, level.getGameTime() + 200);
        var f = new LivingDamageEvent.Pre(m, new DamageContainer(level.damageSources().onFire(), 1.0f));
        onDamage(f);
        out.append(String.format(" blaze %.0f", f.getNewDamage()));
        m.discard();
    }
}
