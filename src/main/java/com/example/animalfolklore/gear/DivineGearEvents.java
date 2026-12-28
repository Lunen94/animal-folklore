package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.BleedingEvents;
import com.example.animalfolklore.qilin.QilinEntity;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.UUID;

/**
 * 신수 장비의 능력.
 * <ul>
 *   <li>현무(기린) 투구: 숨이 줄지 않는다.</li>
 *   <li>주작(기린) 갑옷: 쓰러지면 체력 40%로 불꽃 속에서 다시 일어난다 (5분에 한 번). 날개 돋친 것은 겉날개처럼 난다.</li>
 *   <li>청룡(기린) 각반: 공중에서 스페이스로 한 번 더 뛴다(구름 밟기).</li>
 *   <li>백호(기린) 신발: 한 칸 반 오르기, 낙하 피해 없음, 근접 공격에 25% 출혈 3초.</li>
 *   <li>상태 면역·속성 피해 감소·조건부 속도는 {@link GuardianArmor}.</li>
 * </ul>
 * 피해 종류와 속성 상성은 {@link DamageRules}, {@link ElementCycle}.
 */
public final class DivineGearEvents {
    private DivineGearEvents() {}

    static final String REBIRTH_READY = "animalfolklore_rebirth_ready";
    public static final int REBIRTH_COOLDOWN = 6000;

    private static final java.util.Map<UUID, AirPress> JUMPS = new java.util.HashMap<>();

    /** 땅에서 떨어진 지 몇 틱인가 (점프 한 번에 공중 능력이 함께 나가지 않게). */
    public static int airTicks(Player player) {
        AirPress p = JUMPS.get(player.getUUID());
        return p == null ? 0 : p.airTicks();
    }

    /** 개발용 (CI 서버 시험). */
    public static void selfTest() {
        AirPress.selfTest();
    }

    // ------------------------------------------------------------------ 매 틱

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer sp)) return;
        // 현무: 숨
        if (GearRegistry.tortoiseHelmet(player) && player.getAirSupply() < player.getMaxAirSupply()) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        // 청룡: 구름 밟기 · 폭풍 질주
        boolean legs = GearRegistry.dragonLegs(player);
        boolean grounded = player.onGround() || player.isInWater() || player.onClimbable() || player.isPassenger() || player.getAbilities().flying || player.isFallFlying();
        boolean again = JUMPS.computeIfAbsent(player.getUUID(), k -> new AirPress()).tick(grounded, sp.getLastClientInput().jump());
        if (legs && again) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 1.15, 0.62, v.z * 1.15);
            player.hurtMarked = true;
            player.resetFallDistance();
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 14, 0.4, 0.05, 0.4, 0.02);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        GuardianArmor.tick(player, level);
        if (legs && player.tickCount % 10 == 0 && player.isSprinting() && level.isRainingAt(player.blockPosition().above())) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.3, player.getZ(), 3, 0.3, 0.1, 0.3, 0.05);
        }
        // 날개 돋친 갑옷: 불사조 날개처럼 (RelicEvents 가 날갯짓 가속까지 맡는다)
    }

    public static void forget(UUID id) {
        GuardianArmor.forget(id);
        JUMPS.remove(id);
    }

    // ------------------------------------------------------------------ 피해

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        Entity attacker = source.getEntity();
        ItemStack weapon = source.getWeaponItem();
        // 피해 종류(물리·마법·고정), 속성, 갑옷 꿰뚫기
        DamageRules.onIncoming(event, level);
        if (event.isCanceled()) return;
        // 검의 기운 (근접): 화염 비늘 검 불, 쇠바늘 검 출혈, 사신검 30% 하나, 기린검 40% 둘
        if (attacker instanceof LivingEntity living && source.getDirectEntity() == living && weapon != null && !victim.isDeadOrDying()) {
            SwordProcs.onHit(level, living, weapon, victim);
        }
        // 백호 신발: 근접 공격에 25% 출혈 3초
        if (attacker instanceof Player p && source.getDirectEntity() == p && GearRegistry.tigerBoots(p) && p.getRandom().nextFloat() < 0.25f) {
            BleedingEffect.apply(victim, 60, p);
        }
    }

    // ------------------------------------------------------------------ 상태 효과 면역

    public static void onApplicable(MobEffectEvent.Applicable event) {
        LivingEntity e = event.getEntity();
        MobEffectInstance in = event.getEffectInstance();
        if (in == null || e.level().isClientSide()) return;
        GuardianArmor.Line line = GuardianArmor.lineOf(in.getEffect());
        if (line == null) return;
        boolean bleeding = line == GuardianArmor.Line.METAL && !in.getEffect().is(ModEffects.BINDING.getKey());
        if (bleeding && !BleedingEvents.isDirect()) return;      // 출혈 이벤트가 다시 거는 길에서 판단한다
        boolean pierce = bleeding && e.getPersistentData().getLongOr(BleedingEffect.PIERCE_UNTIL, 0L) >= e.level().getGameTime();
        if (GuardianArmor.resists(e, line, pierce)) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // ------------------------------------------------------------------ 주작: 다시 일어나기

    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(GearRegistry.vermilionChest(player) || SetBonus.of(player) == SetBonus.VERMILION)) return;
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLongOr(REBIRTH_READY, 0L)) return;
        long wait = GearRegistry.vermilionChest(player) ? REBIRTH_COOLDOWN : REBIRTH_COOLDOWN * 2;   // 주작 갑주 네 벌은 10분에 한 번
        event.setCanceled(true);
        player.getPersistentData().putLong(REBIRTH_READY, now + wait);
        player.setHealth(player.getMaxHealth() * 0.4f);
        for (var eff : java.util.List.copyOf(player.getActiveEffects())) {
            if (eff.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) player.removeEffect(eff.getEffect());
        }
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
        player.invulnerableTime = 60;
        level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1, player.getZ(), 120, 0.8, 1.2, 0.8, 0.15);
        level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1, player.getZ(), 20, 0.6, 0.6, 0.6, 0.1);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 0.6f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.vermilion_rebirth", wait / 1200)
                .withStyle(ChatFormatting.GOLD), false);
    }
}
