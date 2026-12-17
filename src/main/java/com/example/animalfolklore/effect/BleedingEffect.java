package com.example.animalfolklore.effect;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.UUID;

/**
 * 출혈: 1초마다 피해 (1 + 단계). 방어구를 무시한다 (data/minecraft/tags/damage_type/bypasses_armor.json).
 * 피해 종류는 data/animalfolklore/damage_type/bleeding.json.
 * 플레이어가 건 출혈은 그 플레이어의 피해로 친다 (처치 인정·PvP 규칙). {@link BleedingEvents}가 주인을 기록하고,
 * 간단한 총기모드가 함께 있으면 그 출혈(simplegunmod:bleeding, 옛 scrapfire:bleeding)도 이 출혈로 바꿔 건다.
 */
public class BleedingEffect extends MobEffect {
    public static final ResourceKey<DamageType> BLEEDING_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("bleeding"));

    /** 출혈을 건 플레이어 UUID (엔티티 영구 데이터). 효과가 끝나면 지운다. */
    public static final String OWNER = "animalfolklore_bleeding_owner";

    /** 이 게임 시각까지 걸린 출혈은 쇠바늘 흰털을 30% 무시한다 (기린의 칼날바람). */
    public static final String PIERCE_UNTIL = "animalfolklore_bleed_pierce_until";

    /** 최대 겹 수. 겹마다 1초에 피해 1 (3겹이면 3). */
    public static final int MAX_STACKS = 3;

    /**
     * 출혈을 건다. 이미 피를 흘리고 있으면 한 겹 더 쌓이고(최대 {@link #MAX_STACKS}) 시간은 다시 채워진다.
     * @param source 건 엔티티 (플레이어면 그 플레이어의 피해로 친다). 없으면 null.
     */
    public static boolean apply(LivingEntity victim, int ticks, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity source) {
        if (com.example.animalfolklore.craft.CraftEvents.resistsBleeding(victim)) return false;   // 검붉은 흰 털옷: 30% 버팀
        if (com.example.animalfolklore.craft.GuardianLineEvents.resistsBleeding(victim)) return false;   // 가벼운 흰 범 허리띠: 60% 버팀
        var current = victim.getEffect(com.example.animalfolklore.registry.ModEffects.BLEEDING);
        int amplifier = current == null ? 0 : Math.min(current.getAmplifier() + 1, MAX_STACKS - 1);
        int duration = current == null ? ticks : Math.max(ticks, current.getDuration());
        boolean[] added = {false};
        BleedingEvents.applyDirect(() -> added[0] = victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.example.animalfolklore.registry.ModEffects.BLEEDING, duration, amplifier), source));
        return added[0];
    }

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x9A0E14);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // 맞은 1초 뒤부터 1초마다 (Scrapfire와 같은 박자). 맞은 순간의 무적 시간에 첫 피가 묻히지 않는다.
        return duration > 0 && duration % 20 == 1;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        ServerPlayer owner = null;
        String id = entity.getPersistentData().getStringOr(OWNER, "");
        if (!id.isEmpty()) {
            try {
                owner = level.getServer().getPlayerList().getPlayer(UUID.fromString(id));
            } catch (IllegalArgumentException ignored) {
            }
            // PvP: 건 사람이 나갔거나 PvP가 꺼져 있으면 이름 없는 피해로 바꾸지 않고 멈춘다 (Scrapfire와 같은 규칙)
            if (entity instanceof Player victim && victim != owner && (owner == null || !owner.canHarmPlayer(victim))) {
                return true;
            }
        }
        var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BLEEDING_DAMAGE);
        DamageSource source = owner == null || owner == entity ? new DamageSource(type) : new DamageSource(type, owner, owner);
        // 쇠바늘 흰털 방어구: 부위마다 25% 덜 흐르고, 네 부위면 피가 흐르지 않는다
        float factor = com.example.animalfolklore.item.ElementWard.auraFactor(com.example.animalfolklore.item.ElementWard.metal(entity));
        if (entity.getPersistentData().getLongOr(PIERCE_UNTIL, 0L) >= level.getGameTime()) {
            factor = 1.0f - (1.0f - factor) * (1.0f - com.example.animalfolklore.qilin.QilinEntity.PIERCE);   // 기린의 출혈: 막이 30% 무시
        }
        float amount = (1.0f + amplifier) * factor;
        if (amount > 0.0f) {
            entity.hurtServer(level, source, amount);
        }
        return true;
    }
}
