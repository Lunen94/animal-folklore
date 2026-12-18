package com.example.animalfolklore.norse;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 니드호그와 함께 이그드라실의 뿌리를 갉는 일곱 뱀 (『그림니르의 노래』). 니드호그가 체력 2/3 아래에서 불러낸다 (따로 나오지 않음).
 * <ul>
 *   <li>엘리트급: 고인(물면 독 4초) · 모인(시듦 3초) · 그라프비트니르(빠름, 느림 3초) · 그라바크(방어 12, 나약함 4초)</li>
 *   <li>상급 엘리트급: 그라프볼루드(독 Ⅱ 5초) · 오프니르(감아서 속박 3초) · 스바프니르(잠재움: 느림 Ⅲ 3초 + 어둠 4초)</li>
 * </ul>
 * 모두 불에 타지 않는다.
 */
public class NidSerpentEntity extends Monster {
    public enum Kind {
        GOINN("goinn", 70, 4, 6, 0.28, false), MOINN("moinn", 70, 4, 6, 0.28, false), GRAFVITNIR("grafvitnir", 80, 4, 7, 0.34, false),
        GRABAKR("grabakr", 100, 8, 7, 0.24, false), GRAFVOLLUDR("grafvolludr", 160, 6, 9, 0.28, true), OFNIR("ofnir", 170, 6, 9, 0.28, true),
        SVAFNIR("svafnir", 180, 7, 10, 0.28, true);

        public final String id;
        public final double health, armor, attack, speed;
        public final boolean upper;

        Kind(String id, double health, double armor, double attack, double speed, boolean upper) {
            this.id = id;
            this.health = health;
            this.armor = armor;
            this.attack = attack;
            this.speed = speed;
            this.upper = upper;
        }

        public static Kind of(EntityType<?> type) {
            String p = EntityType.getKey(type).getPath();
            for (Kind k : values()) if (k.id.equals(p)) return k;
            return GOINN;
        }
    }

    public NidSerpentEntity(EntityType<? extends NidSerpentEntity> type, Level level) {
        super(type, level);
        this.xpReward = Kind.of(type).upper ? 30 : 20;
    }

    public Kind kind() {
        return Kind.of(this.getType());
    }

    /** 방어 강도 (뱀마다 다름) */
    static double toughnessOf(Kind k) {
        return switch (k) {
            case GOINN -> 0.0;
            case MOINN -> 0.0;
            case GRAFVITNIR -> 0.0;
            case GRABAKR -> 2.0;
            case GRAFVOLLUDR -> 0.0;
            case OFNIR -> 0.0;
            case SVAFNIR -> 1.0;
        };
    }

    public static AttributeSupplier.Builder createAttributes(Kind k) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, k.health).add(Attributes.ARMOR, k.armor).add(Attributes.ARMOR_TOUGHNESS, toughnessOf(k))
                .add(Attributes.ATTACK_DAMAGE, k.attack).add(Attributes.MOVEMENT_SPEED, k.speed).add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, k.upper ? 0.6 : 0.3);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, NidSerpentEntity.class, NidhoggEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            switch (this.kind()) {
                case GOINN -> l.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);
                case MOINN -> l.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
                case GRAFVITNIR -> l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), this);
                case GRABAKR -> l.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), this);
                case GRAFVOLLUDR -> l.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
                case OFNIR -> l.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
                case SVAFNIR -> {
                    l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this);
                    l.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0), this);
                }
            }
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.LLAMA_SPIT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (this.kind().upper ? 0.4f : 0.55f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
