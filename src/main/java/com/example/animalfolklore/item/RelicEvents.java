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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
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
    private static final Map<UUID, Long> WING_BEAT_READY = new HashMap<>();
    private static final java.util.Set<UUID> JUMP_HELD = new java.util.HashSet<>();
    private static final long WING_BEAT_COOLDOWN = 60;    // 3초
    private static final double WING_BEAT_POWER = 0.9;

    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> FROST_BLADE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                    com.example.animalfolklore.AnimalFolklore.id("frost_blade"));
    private static final float FROST_BLADE_AMOUNT = 4.0f;
    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> STORM_BLADE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                    com.example.animalfolklore.AnimalFolklore.id("storm_blade"));
    private static final float STORM_BLADE_AMOUNT = 4.0f;

    private RelicEvents() {}

    /** 맨손·근접 무기로 직접 때린 피해인가 (총알·화살은 직접 엔티티가 쏜 사람이어도 공격 유형이 다르다). */
    private static boolean isMelee(DamageSource source, LivingEntity attacker) {
        return source.getDirectEntity() == attacker
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
    }

    private static DamageSource wear(ServerLevel level, Player wearer) {
        return level.damageSources().thorns(wearer);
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

        // 바늘 철퇴: 3초 출혈
        if (attacker.getMainHandItem().is(ModItems.BRISTLE_MACE.get())) {
            com.example.animalfolklore.effect.BleedingEffect.apply(victim, 60, attacker);
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x9A0E14, 1.0f),
                    victim.getX(), victim.getY(0.6), victim.getZ(), 6, 0.25, 0.3, 0.25, 0.0);
        }

        // 냉기 다이아몬드 검: 벨 때마다 냉기 피해 4 (무적 시간 무시) + 느려짐 + 서리
        if (attacker.getMainHandItem().is(ModItems.FROST_DIAMOND_SWORD.get())) {
            DamageSource chill = new DamageSource(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                    .getOrThrow(FROST_BLADE), attacker);
            victim.hurtServer(level, chill, FROST_BLADE_AMOUNT);
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), attacker);
            if (victim.canFreeze()) {
                victim.setTicksFrozen(Math.min(victim.getTicksFrozen() + 40, 150));
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY(0.6), victim.getZ(), 8, 0.25, 0.3, 0.25, 0.02);
        }

        // 번개를 두른 바람의 검: 벨 때마다 번개 피해 4 (무적 시간 무시) + 바람에 밀침 + 마비 25%
        if (attacker.getMainHandItem().is(ModItems.STORM_WIND_SWORD.get())) {
            DamageSource zap = new DamageSource(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                    .getOrThrow(STORM_BLADE), attacker);
            victim.hurtServer(level, zap, STORM_BLADE_AMOUNT);
            victim.knockback(0.7, attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ());
            if (attacker.getRandom().nextFloat() < 0.25f) {
                com.example.animalfolklore.effect.ParalysisEffect.addStack(level, victim);
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.3, 0.4, 0.3, 0.1);
            level.sendParticles(ParticleTypes.CLOUD, victim.getX(), victim.getY(0.5), victim.getZ(), 4, 0.3, 0.2, 0.3, 0.05);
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

    /**
     * 매 틱 (서버):
     * <ul>
     *   <li>레드캡의 쇠장화: 1초마다 신속 I을 2초씩 걸어 둔다 (벗으면 곧 풀린다).</li>
     *   <li>불사조 날개: 활공 중 불꽃 자취와 화염 저항. 스페이스를 누르면 날갯짓 가속(3초마다, 내구도 2).</li>
     * </ul>
     */
    public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.tickCount % 20 == 0) {
            if (Accessories.isWearing(player, "feet", ModItems.REDCAP_BOOTS.get())) {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0, true, false, true));
            }
            // 갓파의 접시: 물속에서 숨 쉬고 빠르게 헤엄친다
            if (player.isInWater() && Accessories.isWearing(player, "charm", ModItems.KAPPA_DISH.get())) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, true, false, true));
            }
            // 번개를 두른 깃털 신발: 떨어질 때 깃털처럼 내려앉는다 (웅크리면 그냥 떨어진다)
            if (!player.onGround() && !player.isShiftKeyDown() && !player.isFallFlying() && player.getDeltaMovement().y < -0.35
                    && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.STORM_FEATHER_BOOTS.get())) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, true, false, true));
            }
            // 흐르는 물의 냉기 투구: 물속에서 숨 쉰다
            if (player.isInWater() && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.FLOWING_FROST_HELMET.get())) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, true));
            }
            // 행운의 뿔 부적: 늘 행운 I
            if (Accessories.isWearing(player, "charm", ModItems.LUCKY_ANTLER_CHARM.get())) {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 40, 0, true, false, true));
            }
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean jumping = player instanceof ServerPlayer sp && sp.getLastClientInput().jump();
        boolean wasJumping = JUMP_HELD.contains(player.getUUID());
        if (jumping) {
            JUMP_HELD.add(player.getUUID());
        } else {
            JUMP_HELD.remove(player.getUUID());
        }
        if (!(chest.is(ModItems.PHOENIX_WINGS.get()) || com.example.animalfolklore.gear.GearRegistry.wingedChest(chest)) || !player.isFallFlying()) {
            return;
        }
        if (player.tickCount % 2 == 0) {
            Vec3 back = player.position().subtract(player.getLookAngle().scale(0.6));
            level.sendParticles(ParticleTypes.FLAME, back.x, back.y + 0.8, back.z, 2, 0.25, 0.1, 0.25, 0.005);
        }
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false, true));
        }
        long now = level.getGameTime();
        if (jumping && !wasJumping && now >= WING_BEAT_READY.getOrDefault(player.getUUID(), Long.MIN_VALUE)) {
            WING_BEAT_READY.put(player.getUUID(), now + WING_BEAT_COOLDOWN);
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(player.getDeltaMovement().add(look.scale(WING_BEAT_POWER)));
            player.hurtMarked = true; // 속도를 클라이언트에 바로 알린다
            chest.hurtAndBreak(2, player, EquipmentSlot.CHEST);
            level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.8, player.getZ(), 40, 0.6, 0.3, 0.6, 0.08);
            level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 1.4f);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
    }

    /** 그림자 망토: 밤이나 어두운 곳(밝기 7 이하)에서는 몬스터가 알아채는 거리가 절반. */
    public static void onVisibility(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && Accessories.isWearing(player, "back", ModItems.SHADOW_CLOAK.get())
                && (isNight(player.level()) || player.level().getMaxLocalRawBrightness(player.blockPosition()) <= 7)) {
            event.modifyVisibility(0.5);
        }
    }

    public static void forget(UUID player) {
        NECKLACE_READY.remove(player);
        WING_BEAT_READY.remove(player);
        JUMP_HELD.remove(player);
    }
}
