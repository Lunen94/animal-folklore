package com.example.animalfolklore.peril;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 도철 (饕餮, 사흉) — 청동기에 새겨진 커다란 얼굴의 탐욕스러운 괴수. 무엇이든 삼켜 끝내 제 몸까지 먹어 머리만 남았다고 한다. 독립 중간보스.
 * <ul>
 *   <li>사바나·들판에 마인크래프트 하루 한 번쯤. 체력 600, 방어 14(강도 8), 넉백 면역.</li>
 *   <li><b>삼키기</b> (12초마다, 3초 동안): 10블록 안의 사람과 떨어진 아이템을 입으로 빨아들인다. 닿은 아이템은 삼켜 하나에 체력 2를 회복하고,
 *       곁(3블록)의 작은 몹(너비 1 이하, 길들인 짐승·주민·이름 붙인 몹은 빼고)은 통째로 삼켜 체력 10을 회복한다. 입 앞에 끌려온 사람은 피해 10 + 허기 II 10초.</li>
 *   <li><b>탐욕</b>: 삼킨 것이 열 개를 넘으면 <b>배가 터질 듯</b> 10초 동안 느려지고 받는 피해 1.5배, 그동안 삼키지 못한다.
 *       아무 아이템이나 던져 주면 일부러 배를 채울 수 있다.</li>
 *   <li>깨물기 16.</li>
 * </ul>
 */
public class TaotieEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(TaotieEntity.class, EntityDataSerializers.INT);
    public static final int IDLE = 0, DEVOUR = 1, STUFFED = 2;
    private int devourCooldown = 120;
    private int stateTicks;
    private int eaten;
    /** 도철이 쓰러지며 떨어뜨린 전리품 표시: 어느 도철도 삼키지 않는다. */
    private static final String LOOT_TAG = "animalfolklore_taotie_loot";

    public TaotieEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, IDLE);
    }

    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int s, int ticks) {
        this.entityData.set(DATA_STATE, s);
        this.stateTicks = ticks;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return TaotieEntity.this.state() != DEVOUR && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.state() == DEVOUR;
    }

    /** 삼켜도 되는 몹: 길들인 짐승·주민·이름 붙인 몹·붙잡아 둔 몹·영물·보스는 삼키지 않는다. */
    private static boolean edible(Mob m) {
        if (m instanceof PerilBoss || m.hasCustomName() || m.isPersistenceRequired()) return false;
        if (m instanceof net.minecraft.world.entity.TamableAnimal ta && ta.isTame()) return false;
        if (m instanceof net.minecraft.world.entity.npc.villager.AbstractVillager) return false;
        return !(m instanceof com.example.animalfolklore.pet.SpiritPetEntity);
    }

    private void swallow(ServerLevel level, int count, float heal) {
        this.eaten += count;
        this.heal(heal);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.TAOTIE_GULP.get(), SoundSource.HOSTILE, 1.5f, 0.9f + this.random.nextFloat() * 0.2f);
        if (this.eaten >= 10) {
            this.eaten = 0;
            this.setState(STUFFED, 200);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP, SoundSource.HOSTILE, 3.0f, 0.4f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.taotie.stuffed").withStyle(ChatFormatting.GOLD), true);
            }
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            for (ItemEntity it : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(3.0), it -> it.getAge() <= 1)) {
                it.getPersistentData().putBoolean(LOOT_TAG, true);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.isDeadOrDying()) return;   // 쓰러지는 동안엔 삼키지 않는다 (제 전리품을 삼키던 문제)
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(this.state() == STUFFED ? 0.12 : 0.24);
        if (this.stateTicks > 0 && --this.stateTicks == 0) this.setState(IDLE, 0);

        Vec3 mouth = this.position().add(this.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(1.8)).add(0, 1.2, 0);
        if (this.state() == DEVOUR) {
            if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 6, 2.0, 1.0, 2.0, -0.2);
            for (Entity e : level.getEntities(this, this.getBoundingBox().inflate(10.0), e -> (e instanceof ItemEntity it && !it.getPersistentData().getBooleanOr(LOOT_TAG, false)) || (e instanceof Player p && !p.isCreative() && !p.isSpectator()))) {
                Vec3 pull = mouth.subtract(e.position());
                if (pull.lengthSqr() < 0.01) continue;
                e.setDeltaMovement(e.getDeltaMovement().add(pull.normalize().scale(e instanceof Player ? 0.12 : 0.25)));
                e.hurtMarked = true;
                if (e.position().distanceToSqr(mouth) < 2.0 * 2.0) {
                    if (e instanceof ItemEntity item) {
                        int n = item.getItem().getCount();
                        item.discard();
                        this.swallow(level, n, n * 2.0f);
                        if (this.state() == STUFFED) return;
                    } else if (e instanceof Player p && this.tickCount % 10 == 0) {
                        p.hurtServer(level, this.damageSources().mobAttack(this), 10.0f);
                        p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1), this);
                    }
                }
            }
            for (Mob m : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(3.0), m -> m != this && m.isAlive() && m.getBbWidth() <= 1.0f && edible(m))) {
                level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.5, m.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                m.discard();
                this.swallow(level, 1, 10.0f);
                if (this.state() == STUFFED) return;
            }
            return;
        }
        if (this.state() == STUFFED) return;
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        if (--this.devourCooldown <= 0 && this.distanceToSqr(t) < 10 * 10) {
            this.devourCooldown = 240;
            this.setState(DEVOUR, 60);
            this.getNavigation().stop();
            this.lookAt(t, 360.0f, 30.0f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.PERIL_ROAR.get(), SoundSource.HOSTILE, 3.0f, 0.6f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.state() == STUFFED) amount *= 1.5f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Eaten", this.eaten);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.eaten = input.getIntOr("Eaten", 0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.TAOTIE_GULP.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
