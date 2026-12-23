package com.example.animalfolklore.gear;

import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.registry.ModEffects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

/**
 * 기린 지팡이 특수능력 (사용자 설계 2026-12-11):
 * 1. 좌클릭: 휘두를 때마다 옥에서 금빛·옥빛 기린의 기운(QilinBoltEntity)이 정면으로 날아간다. 지팡이로 직접 때리지 않는다.
 * 2. 우클릭: 1초 기를 모아 바닥을 내려찍으면 등 뒤에서 기린의 영혼(QilinSpiritEntity)이 나타나 정면으로 달려나가며 닿는 적에게 피해.
 * 3. 대길: 지팡이 기운으로 피해를 줄 때 20% 로 나에게 이로운 효과 하나 (10초).
 * 4. 황룡의 분노: 지팡이 기운으로 피해를 줄 때 20% 로 마비·출혈·화상·빙결 중 하나를 건다.
 */
public final class QilinStaff {
    private QilinStaff() {}

    public static final float BOLT_DAMAGE = 22.0f;
    public static final float SPIRIT_DAMAGE = 42.0f;   // + 황금 18 (DamageRules)
    public static final int SPIRIT_COOLDOWN = 200;   // 10초
    public static final float FORTUNE_CHANCE = 0.2f, WRATH_CHANCE = 0.2f;
    public static final int DUST_GOLD = 0xFFD34A, DUST_JADE = 0x3FE0A0;

    public static boolean holds(Player p) {
        return p.getMainHandItem().is(BeastGear.QILIN_STAFF.get());
    }

    /** 휘두르기 한 번 (허공·적 모두). 공격 쿨다운이 덜 찼으면 약하게, 너무 덜 찼으면 쏘지 않는다. */
    public static void swing(ServerPlayer p) {
        if (!holds(p)) return;
        float power = p.getAttackStrengthScale(0.5f);
        if (power < 0.3f) return;
        p.resetAttackStrengthTicker();
        ServerLevel level = (ServerLevel) p.level();
        QilinBoltEntity bolt = new QilinBoltEntity(level, p, BOLT_DAMAGE * (0.2f + 0.8f * power * power));
        Vec3 look = p.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 from = p.getEyePosition().add(look.scale(0.9)).add(right.scale(0.35)).add(0, -0.15, 0);   // 지팡이 머리 옥 근처
        bolt.setPos(from.x, from.y, from.z);
        bolt.shootFromRotation(p, p.getXRot(), p.getYRot(), 0.0f, 1.8f, 0.0f);
        level.addFreshEntity(bolt);
        level.sendParticles(new DustParticleOptions(DUST_GOLD, 1.4f), from.x, from.y, from.z, 8, 0.12, 0.12, 0.12, 0.0);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2f, 0.7f + p.getRandom().nextFloat() * 0.3f);
        p.getMainHandItem().hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
    }

    /** 적을 직접 때리면: 근접 피해 대신 그 쪽으로 기운을 쏜다. */
    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!holds(p)) return;
        event.setCanceled(true);
        if (p instanceof ServerPlayer sp) {
            sp.swing(InteractionHand.MAIN_HAND, true);
            swing(sp);
        }
    }

    private static final List<Holder<MobEffect>> BLESSINGS = List.of(MobEffects.REGENERATION, MobEffects.STRENGTH, MobEffects.SPEED,
            MobEffects.RESISTANCE, MobEffects.ABSORPTION, MobEffects.HASTE, MobEffects.LUCK);

    /** 지팡이 기운이 적에게 피해를 줬을 때: 대길 + 황룡의 분노. */
    public static void onHit(ServerPlayer p, LivingEntity target) {
        ServerLevel level = (ServerLevel) p.level();
        var rnd = p.getRandom();
        if (rnd.nextFloat() < FORTUNE_CHANCE) {
            Holder<MobEffect> e = BLESSINGS.get(rnd.nextInt(BLESSINGS.size()));
            int amp = (e == MobEffects.REGENERATION || e == MobEffects.ABSORPTION || e == MobEffects.SPEED || e == MobEffects.HASTE) ? 1 : 0;
            p.addEffect(new MobEffectInstance(e, 200, amp));
            p.displayClientMessage(Component.translatable("message.animalfolklore.qilin_staff.fortune").withStyle(ChatFormatting.GOLD), true);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.0, p.getZ(), 10, 0.4, 0.5, 0.4, 0.0);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5f, 1.6f);
        }
        if (rnd.nextFloat() < WRATH_CHANCE) {
            switch (rnd.nextInt(4)) {
                case 0 -> target.addEffect(new MobEffectInstance(ModEffects.PARALYSIS, 60, 0), p);                       // 마비 3초
                case 1 -> BleedingEffect.apply(target, 100, p);                                                         // 출혈 5초
                case 2 -> target.igniteForSeconds(5.0f);                                                                // 화상 5초
                default -> {                                                                                            // 빙결
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 100));
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 3), p);
                }
            }
            level.sendParticles(new DustParticleOptions(DUST_GOLD, 0.8f), target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 24, 0.35, 0.45, 0.35, 0.0);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.4f, 1.8f);
        }
    }
}
