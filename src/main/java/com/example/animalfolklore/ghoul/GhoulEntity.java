package com.example.animalfolklore.ghoul;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 구울 (아랍 설화의 굴, ghūl) — 사막의 식시귀. 일반급 적대.
 * <ul>
 *   <li><b>둔갑</b>: 평소엔 점박이 하이에나 모습으로 어슬렁거리며 낄낄 웃는다. 노리는 사람을 6블록까지 슬금슬금 따라붙다가
 *       정체를 드러내고(비명) 덮친다. 맞아도 드러낸다. 하나가 드러내면 16블록 안 무리가 함께 드러낸다.
 *       30초 동안 노릴 상대가 없으면 다시 하이에나가 된다.</li>
 *   <li><b>허기의 손톱</b>: 할퀴면 허기 10초.</li>
 *   <li><b>시체 먹기</b>: 땅에 떨어진 고기(썩은 살점 포함, 태그 {@code minecraft:meat})를 보면 싸우다가도 달려가 2초 동안 먹고 체력 6을 회복한다.
 *       고기를 던져 따돌릴 수 있다 (5초에 한 번).</li>
 *   <li><b>한 번 치면 죽고, 두 번 치면 산다</b>: 처음 쓰러지면 3초 동안 엎어져 있다. 그대로 두면 죽지만,
 *       그동안 한 번 더 치면 체력 10으로 벌떡 일어난다 (한 번만). 두 번째로 쓰러지면 그대로 죽는다.</li>
 * </ul>
 */
public class GhoulEntity extends Monster {
    /** 정체를 드러낸 모습: 몸을 푹 숙이고 긴 팔로 땅을 짚은 덩치 큰 식시귀. (하이에나 모습은 등록 크기 0.8 x 1.1) */
    private static final EntityDimensions GHOUL_SIZE = EntityDimensions.scalable(0.95f, 1.65f).withEyeHeight(1.1f);
    private static final EntityDataAccessor<Boolean> DATA_REVEALED = SynchedEntityData.defineId(GhoulEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DOWN = SynchedEntityData.defineId(GhoulEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_EATING = SynchedEntityData.defineId(GhoulEntity.class, EntityDataSerializers.BOOLEAN);

    static final double REVEAL_DISTANCE = 6.0;
    static final int DOWN_TICKS = 60;
    static final float RISE_HEALTH = 10.0f;
    static final float EAT_HEAL = 6.0f;
    static final int CALM_TICKS = 600;

    private boolean fellOnce;
    private int downTicks;
    private @Nullable DamageSource fatalSource;
    private int calmTicks;
    private int eatCooldown;

    public GhoulEntity(EntityType<? extends GhoulEntity> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REVEALED, false);
        builder.define(DATA_DOWN, false);
        builder.define(DATA_EATING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EatMeatGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true) {
            @Override
            public boolean canUse() {
                return GhoulEntity.this.isRevealed() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return GhoulEntity.this.isRevealed() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new StalkGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, GhoulEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // 길 잃은 나그네(떠돌이 상인·주민)도 노린다
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
    }

    // ---- 상태 ----

    public boolean isRevealed() {
        return this.entityData.get(DATA_REVEALED);
    }

    public boolean isDown() {
        return this.entityData.get(DATA_DOWN);
    }

    public boolean isEating() {
        return this.entityData.get(DATA_EATING);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_REVEALED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isRevealed() ? GHOUL_SIZE : super.getDefaultDimensions(pose);
    }

    /** 엎어져 있는 동안은 아무것도 못 한다. */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isDown();
    }

    /** 하이에나 가죽을 벗고 정체를 드러낸다. 곁의 무리도 함께. */
    void reveal(ServerLevel level, boolean alertPack) {
        this.calmTicks = 0;
        if (this.isRevealed()) return;
        this.entityData.set(DATA_REVEALED, true);
        this.refreshDimensions();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), GhoulRegistry.SHRIEK.get(), SoundSource.HOSTILE, 1.6f,
                0.9f + this.random.nextFloat() * 0.2f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                this.getX(), this.getY() + 0.6, this.getZ(), 30, 0.4, 0.5, 0.4, 0.1);
        if (alertPack) {
            LivingEntity target = this.getTarget();
            for (GhoulEntity other : level.getEntitiesOfClass(GhoulEntity.class, this.getBoundingBox().inflate(16), g -> g != this && !g.isDown())) {
                if (target != null && other.getTarget() == null) other.setTarget(target);
                other.reveal(level, false);
            }
        }
    }

    private void disguise() {
        this.entityData.set(DATA_REVEALED, false);
        this.refreshDimensions();
        this.calmTicks = 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.eatCooldown > 0) this.eatCooldown--;

        if (this.isDown()) {
            if (this.tickCount % 10 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.3, 0.1, 0.3, 0.01);
            }
            if (--this.downTicks <= 0) {
                // 그대로 두었으니 정말로 죽는다
                this.entityData.set(DATA_DOWN, false);
                DamageSource src = this.fatalSource != null ? this.fatalSource : this.damageSources().generic();
                this.fatalSource = null;
                this.setHealth(0.0f);
                this.die(src);
            }
            return;
        }

        LivingEntity target = this.getTarget();
        if (this.isRevealed()) {
            if (target == null) {
                if (++this.calmTicks > CALM_TICKS) this.disguise();
            } else {
                this.calmTicks = 0;
            }
        } else if (target != null) {
            // 따라붙으며 낄낄 웃는다 (나그네를 홀리는 웃음)
            if (this.random.nextInt(50) == 0) {
                this.playSound(GhoulRegistry.LAUGH.get(), 1.2f, 0.9f + this.random.nextFloat() * 0.25f);
            }
            if (this.distanceToSqr(target) < REVEAL_DISTANCE * REVEAL_DISTANCE && this.hasLineOfSight(target)) {
                this.reveal(level, true);
            }
        }
    }

    // ---- 피해: 맞으면 드러냄 / 엎어져 있을 때 또 치면 일어남 ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isDown()) {
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                this.entityData.set(DATA_DOWN, false);
                return super.hurtServer(level, source, amount);
            }
            if (source.getEntity() instanceof LivingEntity attacker) {
                this.rise(level, attacker);
            }
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && !this.isDown()) {
            this.reveal(level, true);
        }
        return hurt;
    }

    /** "두 번 치면 살아난다": 엎어진 구울을 또 치면 벌떡 일어난다. */
    private void rise(ServerLevel level, LivingEntity attacker) {
        this.entityData.set(DATA_DOWN, false);
        this.downTicks = 0;
        this.fatalSource = null;
        this.setHealth(RISE_HEALTH);
        this.entityData.set(DATA_REVEALED, true);
        this.refreshDimensions();
        this.setTarget(attacker);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), GhoulRegistry.SHRIEK.get(), SoundSource.HOSTILE, 2.0f, 0.75f);
        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.8, this.getZ(), 14, 0.3, 0.6, 0.3, 0.03);
        if (attacker instanceof ServerPlayer p) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.ghoul.rise").withStyle(ChatFormatting.DARK_RED), true);
        }
    }

    /** "한 번 치면 죽는다": 처음 쓰러지면 3초 동안 엎어져 있다가 죽는다 (/kill 은 바로). */
    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide() && !this.fellOnce && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.fellOnce = true;
            this.fatalSource = source;
            this.downTicks = DOWN_TICKS;
            this.setHealth(1.0f);
            this.entityData.set(DATA_DOWN, true);
            this.entityData.set(DATA_EATING, false);
            this.getNavigation().stop();
            this.setTarget(null);
            if (source.getEntity() instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.ghoul.down").withStyle(ChatFormatting.GRAY), true);
            }
            return;
        }
        super.die(source);
    }

    // ---- 공격 ----

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0), this);
        }
        return hit;
    }

    // ---- 저장 ----

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Revealed", this.isRevealed());
        output.putBoolean("FellOnce", this.fellOnce);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_REVEALED, input.getBooleanOr("Revealed", false));
        this.fellOnce = input.getBooleanOr("FellOnce", false);
        this.refreshDimensions();
    }

    // ---- 소리 ----

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isDown() ? null : this.isRevealed() ? GhoulRegistry.GROWL.get() : GhoulRegistry.LAUGH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isRevealed() ? SoundEvents.HUSK_HURT : SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    // ---- 목표 ----

    /** 하이에나 모습일 때: 노리는 상대를 멀찍이서 슬금슬금 따라붙는다 (드러내는 건 aiStep). */
    class StalkGoal extends Goal {
        StalkGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !GhoulEntity.this.isRevealed() && GhoulEntity.this.getTarget() != null && GhoulEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = GhoulEntity.this.getTarget();
            if (t == null) return;
            GhoulEntity.this.getLookControl().setLookAt(t, 30.0f, 30.0f);
            double d = GhoulEntity.this.distanceToSqr(t);
            if (GhoulEntity.this.tickCount % 10 == 0) {
                GhoulEntity.this.getNavigation().moveTo(t, d > 14 * 14 ? 1.0 : 0.6);
            }
        }

        @Override
        public void stop() {
            GhoulEntity.this.getNavigation().stop();
        }
    }

    /** 땅에 떨어진 고기를 보면 달려가 먹는다 (싸우다가도). */
    class EatMeatGoal extends Goal {
        private @Nullable ItemEntity meat;
        private int chew;

        EatMeatGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        private @Nullable ItemEntity findMeat() {
            double r = GhoulEntity.this.getTarget() != null ? 6.0 : 10.0;
            List<ItemEntity> list = GhoulEntity.this.level().getEntitiesOfClass(ItemEntity.class, GhoulEntity.this.getBoundingBox().inflate(r, 3, r),
                    e -> e.isAlive() && e.getItem().is(ItemTags.MEAT));
            ItemEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (ItemEntity e : list) {
                double d = e.distanceToSqr(GhoulEntity.this);
                if (d < bestD) { bestD = d; best = e; }
            }
            return best;
        }

        @Override
        public boolean canUse() {
            if (GhoulEntity.this.eatCooldown > 0 || GhoulEntity.this.isDown()) return false;
            if (GhoulEntity.this.tickCount % 5 != 0) return false;
            this.meat = this.findMeat();
            return this.meat != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.meat != null && this.meat.isAlive() && !this.meat.getItem().isEmpty() && !GhoulEntity.this.isDown();
        }

        @Override
        public void start() {
            this.chew = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.meat == null) return;
            GhoulEntity.this.getLookControl().setLookAt(this.meat, 30.0f, 30.0f);
            if (GhoulEntity.this.distanceToSqr(this.meat) > 1.8 * 1.8) {
                GhoulEntity.this.entityData.set(DATA_EATING, false);
                this.chew = 0;
                if (GhoulEntity.this.tickCount % 5 == 0) GhoulEntity.this.getNavigation().moveTo(this.meat, 1.25);
                return;
            }
            GhoulEntity.this.getNavigation().stop();
            GhoulEntity.this.entityData.set(DATA_EATING, true);
            if (++this.chew % 8 == 0) GhoulEntity.this.playSound(SoundEvents.PARROT_EAT, 1.0f, 0.5f);
            if (this.chew >= 40) {
                this.meat.getItem().shrink(1);
                if (this.meat.getItem().isEmpty()) this.meat.discard();
                GhoulEntity.this.heal(EAT_HEAL);
                GhoulEntity.this.playSound(SoundEvents.PLAYER_BURP, 0.8f, 0.6f);
                GhoulEntity.this.eatCooldown = 100;
                this.meat = null;
            }
        }

        @Override
        public void stop() {
            GhoulEntity.this.entityData.set(DATA_EATING, false);
            this.meat = null;
        }
    }
}
