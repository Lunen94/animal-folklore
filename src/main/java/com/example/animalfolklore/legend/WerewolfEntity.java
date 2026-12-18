package com.example.animalfolklore.legend;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 늑대인간 (유럽 설화) — 밤이면 늑대의 모습으로 변해 사람과 가축을 해치는 저주받은 자. 상처가 금방 아물지만 은(銀)에 약하다. 엘리트급 적대.
 * <ul>
 *   <li>숲·타이가·어두운 숲의 밤에 나온다. 날이 밝으면 사람으로 돌아가 숲으로 사라진다.</li>
 *   <li><b>덮치기</b>: 4~10블록에서 크게 뛰어올라 덮친다 (3초마다). 할퀴기 9.</li>
 *   <li><b>되살아나는 살</b>: 1초마다 체력 2 회복. <b>은 무기</b>(태그 {@code animalfolklore:werewolf_bane}, 은이 없어 기본은 금 연장)에 맞으면
 *       피해 2배이고 10초 동안 회복하지 못한다.</li>
 *   <li><b>보름달</b>: 공격 +50%, 더 빠르고, 처음 상대를 찾으면 <b>울부짖어</b> 늑대 두 마리를 불러 함께 덮친다.</li>
 * </ul>
 */
public class WerewolfEntity extends Monster {
    private int leapCooldown = 40, leapTicks;
    private int baneTicks;
    private boolean howled;

    public WerewolfEntity(EntityType<? extends WerewolfEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        boolean moon = LegendRegistry.fullMoon(level);
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(moon ? 0.38 : 0.33);

        com.example.animalfolklore.entity.SunBurn.tick(this);   // 햇빛에 탄다 (바닐라 언데드 기준)
        if (this.baneTicks > 0) this.baneTicks--;
        else if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(2.0f);

        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (moon && !this.howled) {
            this.howled = true;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), LegendRegistry.WEREWOLF_HOWL.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
            for (int i = 0; i < 2; i++) {
                var wolf = EntityType.WOLF.create(level, EntitySpawnReason.MOB_SUMMONED);
                if (wolf == null) continue;
                double a = this.random.nextDouble() * Math.PI * 2;
                wolf.snapTo(this.getX() + Math.cos(a) * 2, this.getY(), this.getZ() + Math.sin(a) * 2, this.random.nextFloat() * 360, 0);
                wolf.setTarget(t);
                level.addFreshEntity(wolf);
            }
            if (t instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.werewolf.howl").withStyle(ChatFormatting.DARK_RED), true);
            }
        }
        // 덮치기 착지: 곁에 닿으면 약패턴 피해 + 구속 I 1.5초
        if (this.leapTicks > 0 && --this.leapTicks < 20 && this.onGround() && this.distanceToSqr(t) < 2.5 * 2.5) {
            this.leapTicks = 0;
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 30, 0), this);
        }
        // 덮치기
        double d = this.distanceToSqr(t);
        if (--this.leapCooldown <= 0 && this.onGround() && d > 4 * 4 && d < 10 * 10 && this.hasLineOfSight(t)) {
            this.leapCooldown = 120;   // 약패턴 6초
            this.leapTicks = 25;
            Vec3 to = t.position().subtract(this.position());
            Vec3 h = new Vec3(to.x, 0, to.z).normalize().scale(Math.min(1.6, Math.sqrt(d) * 0.18));
            this.setDeltaMovement(h.x, 0.55, h.z);
            this.hurtMarked = true;
            this.playSound(SoundEvents.POLAR_BEAR_WARNING, 1.5f, 0.6f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
                && attacker.getMainHandItem().is(LegendRegistry.WEREWOLF_BANE)) {
            amount *= 2.0f;
            this.baneTicks = 200;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.2, this.getZ(), 12, 0.3, 0.5, 0.3, 0.1);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && LegendRegistry.fullMoon(level) && target instanceof LivingEntity l) {
            l.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));   // 보름달: +50%
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.random.nextInt(4) == 0 ? LegendRegistry.WEREWOLF_HOWL.get() : SoundEvents.POLAR_BEAR_WARNING;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }
}
