package com.example.animalfolklore.item;

import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 몹 재료로 만든 장비의 효과.
 * <ul>
 *   <li><b>추파카브라 송곳니 목걸이</b> (장신구 목걸이 칸): 근접 공격으로 피해를 주면 체력 1 회복.
 *       총·화살 등 원거리는 안 된다. 휩쓸기로 여럿을 베어도 한 번만 (0.5초 간격).</li>
 *   <li><b>레드캡의 쇠장화</b> (장신구 발 칸): 신고 있는 동안 늘 신속 I.</li>
 *   <li><b>저주받은 손톱 칼</b>: 밤에만, 벤 상대를 0.3초 느려짐 + 실명. 대가로 휘두른 사람은 배가 고파진다.</li>
 * </ul>
 */
public final class RelicEvents {
    private static final float NECKLACE_HEAL = 1.0f;
    private static final long NECKLACE_COOLDOWN = 10;
    private static final int CURSE_TICKS = 6;             // 0.3초
    private static final float CURSE_EXHAUSTION = 1.5f;   // 허기 칸 약 0.4개
    private static final Map<UUID, Long> NECKLACE_READY = new HashMap<>();

    private RelicEvents() {}

    /** 맨손·근접 무기로 직접 때린 피해인가 (총알·화살은 직접 엔티티가 쏜 사람이어도 공격 유형이 다르다). */
    private static boolean isMelee(DamageSource source, LivingEntity attacker) {
        return source.getDirectEntity() == attacker
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
    }

    public static boolean isNight(Level level) {
        if (!level.dimensionType().hasSkyLight()) {
            return true; // 네더·엔드는 늘 어둡다
        }
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return time >= 13000L && time < 23000L;
    }

    public static void onDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == victim || victim instanceof ArmorStand
                || event.getNewDamage() <= 0 || !isMelee(source, attacker) || !(attacker.level() instanceof ServerLevel level)) {
            return;
        }

        // 송곳니 목걸이: 근접 흡혈
        if (attacker instanceof Player player && player.isAlive() && player.getHealth() < player.getMaxHealth()
                && Accessories.isWearing(player, "necklace", ModItems.CHUPACABRA_NECKLACE.get())) {
            long now = level.getGameTime();
            if (now >= NECKLACE_READY.getOrDefault(player.getUUID(), Long.MIN_VALUE)) {
                NECKLACE_READY.put(player.getUUID(), now + NECKLACE_COOLDOWN);
                player.heal(NECKLACE_HEAL);
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, victim.getX(), victim.getY(0.6), victim.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
            }
        }

        // 저주받은 손톱 칼: 밤에만 저주가 깨어난다
        if (attacker.getMainHandItem().is(ModItems.CURSED_CLAW_BLADE.get()) && isNight(level)) {
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, CURSE_TICKS, 3), attacker);
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, CURSE_TICKS, 0), attacker);
            level.sendParticles(ParticleTypes.SOUL, victim.getX(), victim.getY(0.7), victim.getZ(), 5, 0.25, 0.3, 0.25, 0.02);
            if (attacker instanceof Player player && !player.getAbilities().instabuild) {
                player.causeFoodExhaustion(CURSE_EXHAUSTION);
            }
        }
    }

    /** 레드캡의 쇠장화: 1초마다 신속 I을 2초씩 걸어 둔다 (벗으면 곧 풀린다). */
    public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }
        if (Accessories.isWearing(player, "feet", ModItems.REDCAP_BOOTS.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0, true, false, true));
        }
    }

    public static void forget(UUID player) {
        NECKLACE_READY.remove(player);
    }
}
