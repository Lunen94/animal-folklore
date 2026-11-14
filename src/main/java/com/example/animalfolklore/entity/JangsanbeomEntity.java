package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 장산범 - 산에 산다는 긴 흰 털의 괴물. 사람 소리를 흉내 내 사람을 꾀어낸다.
 * <ul>
 *   <li>적대. 체력 40, 방어 4. 산(초원·숲 고지·눈 비탈·봉우리·바람 부는 언덕)의 밤에 드물게 혼자 나온다.</li>
 *   <li>네 발로 아주 빠르게 달리고, 덮쳐 오며 할퀸다 (피해 6 + 출혈 3초).</li>
 *   <li><b>눈을 마주치면 멈칫한다</b>: 노리는 플레이어가 똑바로 보고 있으면 느려지고, 눈을 돌리면 다시 내달린다.</li>
 *   <li><b>소리 흉내</b>: 플레이어가 자기를 못 볼 때 가끔 멀리서 사람이 흐느끼거나 아파하는 소리, 다친 소리·문소리·발소리를 낸다.</li>
 *   <li>드롭: 장산범의 흰 털 1~2 → 흰 털 망토 (칼바람 막이).</li>
 * </ul>
 */
public class JangsanbeomEntity extends Monster {
    private static final net.minecraft.resources.Identifier STARE_SLOW = com.example.animalfolklore.AnimalFolklore.id("jangsanbeom_stare");
    private int mimicCooldown = 100;

    public JangsanbeomEntity(EntityType<? extends JangsanbeomEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45f));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 노리는 플레이어가 나를 똑바로 보고 있는가. */
    private boolean isWatchedBy(@Nullable LivingEntity target) {
        if (!(target instanceof Player player) || !player.hasLineOfSight(this)) {
            return false;
        }
        Vec3 look = player.getViewVector(1.0f).normalize();
        Vec3 to = this.getEyePosition().subtract(player.getEyePosition());
        double dist = to.length();
        return dist < 40.0 && look.dot(to.normalize()) > 1.0 - 0.025 / Math.max(0.3, dist / 16.0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity target = this.getTarget();
        boolean watched = this.isWatchedBy(target);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            if (watched && !speed.hasModifier(STARE_SLOW)) {
                speed.addTransientModifier(new AttributeModifier(STARE_SLOW, -0.7, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!watched && speed.hasModifier(STARE_SLOW)) {
                speed.removeModifier(STARE_SLOW);
            }
        }
        // 소리 흉내: 상대가 나를 못 볼 때만
        if (this.mimicCooldown > 0) {
            this.mimicCooldown--;
        } else if (target instanceof Player player && !watched && this.distanceTo(player) < 32.0) {
            // 대부분은 사람 울음·신음, 가까우면 등 뒤의 숨소리, 가끔 멀리서 비명·다친 소리·문소리·발소리
            float roll = this.random.nextFloat();
            boolean close = this.distanceTo(player) < 10.0;
            SoundEvent voice;
            float volume = 1.2f, pitch = 1.0f;
            if (close && roll < 0.35f) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_BREATH.get();
                volume = 0.9f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < 0.55f) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_CRY.get();
                volume = 1.6f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < 0.67f && !close) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_SCREAM.get();
                volume = 2.0f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < 0.76f) {
                voice = SoundEvents.PLAYER_HURT;
            } else if (roll < 0.86f) {
                voice = SoundEvents.WOODEN_DOOR_OPEN;
            } else {
                voice = this.random.nextBoolean() ? SoundEvents.STONE_STEP : SoundEvents.GRASS_STEP;
            }
            level.playSound(null, BlockPos.containing(this.position()), voice, SoundSource.HOSTILE, volume, pitch);
            this.mimicCooldown = 120 + this.random.nextInt(140);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            com.example.animalfolklore.effect.BleedingEffect.apply(living, 60, this);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null; // 평소엔 숨소리도 없이 조용하다
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_SCREECH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }
}
