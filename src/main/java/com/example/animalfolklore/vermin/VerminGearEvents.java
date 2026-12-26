package com.example.animalfolklore.vermin;

import com.example.animalfolklore.compat.Accessories;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 독충 재료 장비의 효과.
 * <ul>
 *   <li><b>칼루팔릭 손톱검</b>: 근접으로 벨 때 10% 확률로 냉기 피해 10 (무적 시간 무시) + 얼어붙음.</li>
 *   <li><b>네잎클로버 반지</b> (장신구 반지 칸, Curios 없으면 왼손): 늘 행운 I, 이 반지를 끼고 잡은 몹은 약탈 +1 로 떨군다.</li>
 *   <li><b>거대 허물 날개</b> (상의): 독 내성 +1 (독 Ⅰ은 걸리지 않고, Ⅱ 이상은 한 단계 약하게).
 *       떨어지는 중 점프를 한 번 더 누르면 5초 동안 느린 낙하 (내구도 1).</li>
 * </ul>
 */
public final class VerminGearEvents {
    private static final ResourceKey<DamageType> FROST_BLADE = ResourceKey.create(Registries.DAMAGE_TYPE, com.example.animalfolklore.AnimalFolklore.id("frost_blade"));
    private static final float NAIL_FROST = 10.0f, NAIL_CHANCE = 0.10f;
    private static final int GLIDE_TICKS = 100;
    private static final Set<UUID> JUMP_HELD = new HashSet<>();
    /** 지금 죽은 몹을 반지 낀 플레이어가 잡았으면 그 플레이어 (드롭 계산 동안만). */
    private static final ThreadLocal<Player> RING_KILLER = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SOFTENING = ThreadLocal.withInitial(() -> false);

    private VerminGearEvents() {}

    public static void onDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim || event.getNewDamage() <= 0
                || source.getDirectEntity() != attacker || !(source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK))
                || !(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        if (attacker.getMainHandItem().is(VerminRegistry.NAIL_SWORD.get()) && attacker.getRandom().nextFloat() < NAIL_CHANCE) {
            DamageSource chill = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(FROST_BLADE), attacker);
            victim.invulnerableTime = 0;
            victim.hurtServer(level, chill, NAIL_FROST);
            if (victim.canFreeze()) victim.setTicksFrozen(Math.min(victim.getTicksFrozen() + 80, 200));
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), attacker);
            level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.6), victim.getZ(), 24, 0.35, 0.4, 0.35, 0.05);
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.6f);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) return;
        if (player.tickCount % 20 == 0 && Accessories.isWearing(player, "ring", VerminRegistry.CLOVER_RING.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 40, 0, true, false, true));
        }
        boolean jumping = player instanceof ServerPlayer sp && sp.getLastClientInput().jump();
        boolean pressed = jumping && !JUMP_HELD.contains(player.getUUID());
        if (jumping) JUMP_HELD.add(player.getUUID());
        else JUMP_HELD.remove(player.getUUID());
        if (!pressed) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(VerminRegistry.SLOUGH_WINGS.get()) || player.onGround() || player.isInWater() || player.isFallFlying()
                || player.getAbilities().flying || player.isPassenger() || player.getDeltaMovement().y >= 0 || com.example.animalfolklore.gear.DivineGearEvents.airTicks(player) < 5 || player.hasEffect(MobEffects.SLOW_FALLING)) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, GLIDE_TICKS, 0, false, true, true));
        chest.hurtAndBreak(1, player, EquipmentSlot.CHEST);
        level.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.6, 0.3, 0.6, 0.02);
        level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.8f, 1.3f);
    }

    /** 거대 허물 날개: 독을 한 단계 줄인다. */
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (SOFTENING.get()) return;
        MobEffectInstance inst = event.getEffectInstance();
        LivingEntity e = event.getEntity();
        if (!inst.is(MobEffects.POISON) || !e.getItemBySlot(EquipmentSlot.CHEST).is(VerminRegistry.SLOUGH_WINGS.get())) return;
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        if (inst.getAmplifier() > 0) {
            SOFTENING.set(true);
            try {
                e.addEffect(new MobEffectInstance(MobEffects.POISON, inst.getDuration(), inst.getAmplifier() - 1, inst.isAmbient(), inst.isVisible(), inst.showIcon()));
            } finally {
                SOFTENING.set(false);
            }
        }
    }

    public static void onDeath(LivingDeathEvent event) {
        RING_KILLER.remove();
        if (event.getSource().getEntity() instanceof Player p && Accessories.isWearing(p, "ring", VerminRegistry.CLOVER_RING.get())) {
            RING_KILLER.set(p);
        }
    }

    public static void onDrops(LivingDropsEvent event) {
        RING_KILLER.remove();
    }

    /** 반지 낀 사람이 몹을 잡을 때 그 손에 든 무기의 약탈을 +1 로 친다. */
    public static void onEnchantmentLevel(GetEnchantmentLevelEvent event) {
        Player p = RING_KILLER.get();
        if (p == null || event.getStack() != p.getMainHandItem() || !event.isTargetting(Enchantments.LOOTING)) return;
        event.getHolder(Enchantments.LOOTING).ifPresent(h -> {
            var m = event.getEnchantments();
            m.set(h, m.getLevel(h) + 1);
        });
    }

    public static void forget(UUID player) {
        JUMP_HELD.remove(player);
    }
}
