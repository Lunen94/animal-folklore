package com.example.animalfolklore.sea;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * 세이렌 (그리스 신화): 아름다운 노래로 뱃사람을 꾀어 파멸로 이끈다. 일반급.
 * <ul>
 *   <li>밤바다 물 위로 고개를 내밀고 <b>노래</b>한다 (멀리서도 들린다). 20블록 안의 사람은 노래에 이끌려 천천히 끌려간다 — <b>웅크리면 버틴다</b>.</li>
 *   <li>6블록까지 다가오거나 맞으면 <b>본모습</b>(인어처럼 보이던 얼굴이 괴물 얼굴로)을 드러내고 비명을 지른다.</li>
 *   <li>본모습일 때 <b>물줄기를 타고 급습</b>한다: 12블록 안의 상대에게 물보라를 끌며 빠르게 달려든다 (물가 몇 칸 뭍까지 덮친다).</li>
 * </ul>
 */
public class SirenEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_REVEALED = SynchedEntityData.defineId(SirenEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SINGING = SynchedEntityData.defineId(SirenEntity.class, EntityDataSerializers.BOOLEAN);
    public static final double LURE_RANGE = 20.0, REVEAL_RANGE = 6.0;
    private int songCooldown;
    private int dashCooldown = 40;
    private int dashTicks;
    private int meleeCooldown;
    private int calm;

    public SirenEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    /** 밤, 해수면 가까운 물속 (6칸 안). */
    public static boolean checkSpawnRules(EntityType<SirenEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && pos.getY() < level.getSeaLevel() && pos.getY() >= level.getSeaLevel() - 6
                && level.getFluidState(pos).is(FluidTags.WATER)
                && (EntitySpawnReason.isSpawner(reason) || Monster.isDarkEnoughToSpawn(level, pos, random));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_REVEALED, false);
        builder.define(DATA_SINGING, false);
    }

    public boolean isRevealed() {
        return this.entityData.get(DATA_REVEALED);
    }

    public boolean isSinging() {
        return this.entityData.get(DATA_SINGING);
    }

    public boolean isDashing() {
        return this.dashTicks > 0;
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
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    private void reveal() {
        if (!this.isRevealed()) {
            this.entityData.set(DATA_REVEALED, true);
            this.entityData.set(DATA_SINGING, false);
            this.playSound(SeaMobs.SIREN_SHRIEK.get(), 2.0f, 1.0f);
        }
        this.calm = 0;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) this.reveal();
        return hurt;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.setNoGravity(this.isInWater() || this.isDashing());
        if (this.dashCooldown > 0) this.dashCooldown--;
        if (this.meleeCooldown > 0) this.meleeCooldown--;
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = null;
            this.setTarget(null);
        }
        double surface = level.getSeaLevel() - 0.9;

        if (this.dashTicks > 0) {
            this.dashTicks++;
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3, this.getZ(), 6, 0.3, 0.2, 0.3, 0.1);
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY(), this.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
            if (target != null) {
                Vec3 to = target.position().add(0, target.getBbHeight() * 0.4, 0).subtract(this.position()).normalize().scale(0.95);
                this.setDeltaMovement(to);
                this.face(to);
                if (this.getBoundingBox().inflate(0.3).intersects(target.getBoundingBox())) {
                    this.doHurtTarget(level, target);
                    target.knockback(0.8, this.getX() - target.getX(), this.getZ() - target.getZ());
                    level.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.8, target.getZ(), 40, 0.5, 0.5, 0.5, 0.3);
                    this.dashTicks = 0;
                }
            }
            if (this.dashTicks > 14 || target == null) this.dashTicks = 0;
            return;
        }

        if (target == null) {
            if (++this.calm > 400 && this.isRevealed()) this.entityData.set(DATA_REVEALED, false);   // 다시 고운 얼굴로
            this.entityData.set(DATA_SINGING, false);
            if (this.isInWater()) this.bob(surface, Vec3.ZERO);
            return;
        }

        double dist = this.distanceTo(target);
        if (!this.isRevealed()) {
            // 물 위에서 노래하며 꾄다
            this.getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (this.isInWater()) this.bob(surface, Vec3.ZERO);
            this.entityData.set(DATA_SINGING, dist <= 40.0);
            if (dist <= 40.0 && --this.songCooldown <= 0) {
                this.songCooldown = 110;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SeaMobs.SIREN_SONG.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
            }
            if (dist <= LURE_RANGE && target instanceof Player p && !p.isShiftKeyDown()) {
                Vec3 pull = this.position().subtract(p.position()).multiply(1, 0, 1);
                if (pull.lengthSqr() > 1.0e-3) {
                    pull = pull.normalize().scale(p.isInWater() ? 0.03 : 0.045);
                    p.push(pull.x, 0, pull.z);
                    p.hurtMarked = true;
                }
            }
            if (dist <= REVEAL_RANGE) this.reveal();
            return;
        }

        // 본모습: 물줄기를 타고 급습
        this.entityData.set(DATA_SINGING, false);
        this.getLookControl().setLookAt(target, 30.0f, 30.0f);
        if (this.dashCooldown == 0 && dist <= 12.0 && this.hasLineOfSight(target) && (this.isInWater() || this.onGround())) {
            this.dashTicks = 1;
            this.dashCooldown = 60 + this.random.nextInt(30);
            this.playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5f, 1.2f);
            return;
        }
        if (dist < 1.8 && this.meleeCooldown == 0) {
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.doHurtTarget(level, target);
            this.meleeCooldown = 20;
        }
        if (this.isInWater()) {
            Vec3 to = target.position().subtract(this.position());
            Vec3 want = to.normalize().scale(0.15);
            Vec3 next = this.position().add(want.scale(3));
            if (!level.getFluidState(BlockPos.containing(next.x, next.y + 0.3, next.z)).is(FluidTags.WATER)) want = want.multiply(0.2, 0, 0.2);
            Vec3 cur = this.getDeltaMovement();
            this.setDeltaMovement(cur.add(want.subtract(cur).scale(0.3)));
            this.face(to);
        }
    }

    /** 물 위로 고개만 내밀고 둥실 떠 있는다. */
    private void bob(double surface, Vec3 drift) {
        double dy = (surface + Mth.sin(this.tickCount * 0.08f) * 0.1) - this.getY();
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.x * 0.8 + drift.x, Mth.clamp(dy * 0.2, -0.08, 0.08), cur.z * 0.8 + drift.z);
    }

    private void face(Vec3 dir) {
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.isSinging() && this.random.nextInt(8) == 0) {
            this.level().addParticle(ParticleTypes.NOTE, this.getX(), this.getY() + 1.6, this.getZ(), this.random.nextDouble(), 0, 0);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DROWNED_HURT_WATER;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SeaMobs.SIREN_SHRIEK.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.4f;
    }
}
