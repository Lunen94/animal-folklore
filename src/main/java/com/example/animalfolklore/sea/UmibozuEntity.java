package com.example.animalfolklore.sea;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 우미보즈 (일본 설화): 고요한 밤바다에서 갑자기 솟아오르는 거대한 검은 중머리. 엘리트급.
 * <ul>
 *   <li>깊은 바다에서 배를 타거나 헤엄치는 사람 곁에 드물게 솟아오른다 (밤에 2마리쯤).</li>
 *   <li>기술: <b>배 부수기</b>(배를 탄 상대의 배를 내리쳐 부수고 피해 8), <b>물 퍼붓기</b>(10블록 안 피해 6·밀쳐냄·느려짐),
 *       <b>소용돌이</b>(14블록 안을 3초 동안 끌어당기고 물속으로 끌어내린다).</li>
 *   <li>전설대로 "국자(양동이)를 달라"고 한다: <b>바닥이 뚫린 양동이</b>를 건네면 하염없이 물을 퍼다가 지쳐 가라앉는다 (싸우지 않고 넘어간다).
 *       멀쩡한 양동이를 건네면 그 양동이로 물을 퍼부어 배를 가라앉힌다.</li>
 * </ul>
 */
public class UmibozuEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_RISE = SynchedEntityData.defineId(UmibozuEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SINK = SynchedEntityData.defineId(UmibozuEntity.class, EntityDataSerializers.INT);
    public static final int RISE_TICKS = 60;
    private int skillCooldown = 80;
    /** 먹물 쓰나미 (큰 패턴): 2초간 숨을 들이쉬었다가 반경 7 원형 15 + 어둠 7초 */
    private final com.example.animalfolklore.combat.Patterns.BigGate inkGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 7);
    private int inkWind;
    private int whirlTicks;
    private int meleeCooldown;

    public UmibozuEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 330.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RISE, 0);
        builder.define(DATA_SINK, 0);
    }

    /** 솟아오른 정도 0~1. */
    public float rise(float partial) {
        int sink = this.entityData.get(DATA_SINK);
        float up = Math.min(1.0f, (this.entityData.get(DATA_RISE) + partial) / RISE_TICKS);
        return sink > 0 ? Math.max(0.0f, up - (sink + partial) / 80.0f) : up;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return dist > 128 * 128;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || this.entityData.get(DATA_SINK) > 0) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean leaky = stack.is(SeaMobs.LEAKY_BUCKET.get());
        if ((!leaky && !stack.is(Items.BUCKET)) || this.entityData.get(DATA_SINK) > 0) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        stack.consume(1, player);
        if (leaky) {
            // 바닥 없는 국자: 끝없이 퍼다가 지쳐 가라앉는다
            this.entityData.set(DATA_SINK, 1);
            this.setTarget(null);
            player.displayClientMessage(Component.translatable("message.animalfolklore.umibozu.leaky"), true);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUCKET_FILL, SoundSource.HOSTILE, 2.0f, 0.5f);
        } else {
            // 멀쩡한 양동이: 그걸로 물을 퍼부어 배를 가라앉힌다
            player.displayClientMessage(Component.translatable("message.animalfolklore.umibozu.bucket"), true);
            this.douse(level, player, true);
            this.setTarget(player);
        }
        return InteractionResult.SUCCESS;
    }

    private void douse(ServerLevel level, LivingEntity on, boolean sinkBoat) {
        level.sendParticles(ParticleTypes.SPLASH, on.getX(), on.getY() + 2, on.getZ(), 120, 1.2, 1.5, 1.2, 0.4);
        level.sendParticles(ParticleTypes.FALLING_WATER, on.getX(), on.getY() + 4, on.getZ(), 80, 1.5, 0.5, 1.5, 0.0);
        level.playSound(null, on.getX(), on.getY(), on.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2.0f, 0.6f);
        on.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));   // 물 퍼붓기: 약패턴
        if (sinkBoat && on.getVehicle() instanceof AbstractBoat boat) {
            on.stopRiding();
            boat.hurtServer(level, this.damageSources().mobAttack(this), 1000.0f);   // 부서져 떠내려간다 (상자 배의 짐도 쏟아진다)
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.setNoGravity(true);
        int rise = this.entityData.get(DATA_RISE);
        if (rise < RISE_TICKS) {
            this.entityData.set(DATA_RISE, rise + 1);
            if (rise == 0) level.playSound(null, this.getX(), this.getY(), this.getZ(), SeaMobs.UMIBOZU_RUMBLE.get(), SoundSource.HOSTILE, 4.0f, 0.8f);
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), level.getSeaLevel(), this.getZ(), 20, 1.6, 0.2, 1.6, 0.2);
        }
        int sink = this.entityData.get(DATA_SINK);
        if (sink > 0) {
            this.entityData.set(DATA_SINK, sink + 1);
            this.setDeltaMovement(0, -0.05, 0);
            if (sink % 10 == 0) level.sendParticles(ParticleTypes.SPLASH, this.getX(), level.getSeaLevel(), this.getZ(), 20, 1.4, 0.2, 1.4, 0.2);
            if (sink > 80) this.discard();
            return;
        }
        // 몸의 아래쪽 절반은 늘 물에 잠겨 있다
        double wantY = level.getSeaLevel() - 3.2 - (1.0 - this.rise(0)) * 6.0;
        Vec3 cur = this.getDeltaMovement();
        LivingEntity target = this.getTarget();
        Vec3 drift = Vec3.ZERO;
        if (target != null) {
            Vec3 to = target.position().subtract(this.position()).multiply(1, 0, 1);
            if (to.length() > 5.0) drift = to.normalize().scale(0.06);
            this.getLookControl().setLookAt(target, 10.0f, 10.0f);
            float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0f;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 3.0f));
            this.setYBodyRot(this.getYRot());
        }
        this.setDeltaMovement(cur.x * 0.6 + drift.x, Mth.clamp((wantY - this.getY()) * 0.1, -0.1, 0.1), cur.z * 0.6 + drift.z);
        if (rise < RISE_TICKS || target == null) return;

        if (this.meleeCooldown > 0) this.meleeCooldown--;
        if (this.distanceToSqr(target) < 5.5 * 5.5 && this.meleeCooldown == 0) {
            this.swing(InteractionHand.MAIN_HAND);
            this.doHurtTarget(level, target);
            this.meleeCooldown = 30;
        }
        if (this.whirlTicks > 0) {
            this.whirlTicks--;
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0))) {
                if (p.isCreative() || p.isSpectator()) continue;
                Vec3 in = this.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.07);
                p.push(in.x, p.isInWater() ? -0.04 : 0, in.z);
                p.hurtMarked = true;
            }
            if (this.whirlTicks % 4 == 0) {
                for (int i = 0; i < 12; i++) {
                    double a = (this.tickCount * 0.3 + i * Math.PI / 6), r = 3 + (i % 4) * 2.5;
                    level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX() + Math.cos(a) * r, level.getSeaLevel() - 0.5, this.getZ() + Math.sin(a) * r, 2, 0.2, 0.1, 0.2, 0.05);
                }
            }
            return;
        }
        if (this.inkWind > 0) {   // 숨을 들이쉰다
            if (this.inkWind % 5 == 0) level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getEyeY(), this.getZ(), 10, 1.0, 0.5, 1.0, 0.02);
            if (--this.inkWind == 0) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLOW_SQUID_SQUIRT, SoundSource.HOSTILE, 4.0f, 0.4f);
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI / 24;
                    level.sendParticles(ParticleTypes.SQUID_INK, this.getX() + Math.cos(a) * 7, level.getSeaLevel() + 0.5, this.getZ() + Math.sin(a) * 7, 4, 0.3, 0.6, 0.3, 0.05);
                }
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0, 6.0, 7.0),
                        e -> e != this && e.isAlive() && Math.hypot(e.getX() - this.getX(), e.getZ() - this.getZ()) <= 7.0 && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), 15.0f)) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0), this);
                }
            }
            return;
        }
        if (this.inkGate.ready(this.tickCount) && this.distanceToSqr(target.getX(), this.getY(), target.getZ()) < 9 * 9) {
            this.inkGate.bigUsed(this.tickCount);
            this.inkWind = 40;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SeaMobs.UMIBOZU_RUMBLE.get(), SoundSource.HOSTILE, 3.0f, 1.2f);
            return;
        }
        if (--this.skillCooldown > 0) return;
        this.skillCooldown = 100;   // 약패턴 5초
        this.inkGate.weakUsed();
        double h = Math.sqrt(this.distanceToSqr(target.getX(), this.getY(), target.getZ()));
        if (target.getVehicle() instanceof AbstractBoat && h < 9.0) {
            // 배 부수기
            this.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0f, 0.6f);
            AbstractBoat boat = (AbstractBoat) target.getVehicle();
            target.stopRiding();
            boat.hurtServer(level, this.damageSources().mobAttack(this), 1000.0f);   // 부서져 떠내려간다 (상자 배의 짐도 쏟아진다)
            com.example.animalfolklore.combat.Patterns.hitWeak(level, this, target);
            level.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 1, target.getZ(), 80, 1.0, 0.8, 1.0, 0.4);
        } else if (this.random.nextBoolean() && h < 10.0) {
            // 물 퍼붓기
            this.swing(InteractionHand.MAIN_HAND);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(10.0))) {
                if (p.isCreative() || p.isSpectator()) continue;
                this.douse(level, p, false);
                p.knockback(1.2, this.getX() - p.getX(), this.getZ() - p.getZ());
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            }
        } else {
            // 소용돌이
            this.whirlTicks = 60;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SeaMobs.UMIBOZU_RUMBLE.get(), SoundSource.HOSTILE, 3.0f, 0.6f);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SeaMobs.UMIBOZU_RUMBLE.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }
}
