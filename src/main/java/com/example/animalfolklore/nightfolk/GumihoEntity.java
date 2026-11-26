package com.example.animalfolklore.nightfolk;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 구미호 (Gumiho, 九尾狐) — 한국 설화. 밤길에 고운 여인의 모습으로 다가와 간을 빼먹는 아홉 꼬리 여우. 일반급 적대.
 * 몸 자체는 약하고(체력 24, 공격 3), 요술로 싸운다.
 * <ul>
 *   <li><b>미인</b>: 밤에 한복 차림의 여인으로 나와 사람에게 천천히 다가온다 (발치에 푸른 여우불이 한 점 떠 있다).
 *       곁에 닿으면 <b>간 빼먹기</b> (마법 피해 4 + 허기 + 나약함, 빼앗은 만큼 회복) 뒤 본모습을 드러낸다. 맞아도 본모습이 드러난다.</li>
 *   <li><b>본모습</b> (아홉 꼬리 여우): 빠르다. 요술 넷.
 *     <ol>
 *       <li><b>분신술</b> (12초): 체력 1·공격 1짜리 분신 셋 (최대 여섯, 15초). 맞히면 환각 (멀미).</li>
 *       <li><b>환각</b> (15초): 16블록 안 사람에게 멀미, 등 뒤에서 가짜 소리가 난다.</li>
 *       <li><b>여우불</b> (9초): 푸른 불 셋이 1.2초 뒤 터진다 (피해 3, 둘레 1.5블록).</li>
 *       <li><b>둔갑</b>: 맞으면 가끔 분신과 자리를 바꾼다.</li>
 *     </ol></li>
 *   <li>상대가 30초 동안 없으면 다시 미인으로 둔갑하고, 날이 밝으면 사라진다.</li>
 * </ul>
 */
public class GumihoEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_FOX = SynchedEntityData.defineId(GumihoEntity.class, EntityDataSerializers.BOOLEAN);
    static final double BEAUTY_SPEED = 0.22;
    static final double FOX_SPEED = 0.34;
    static final float LIVER_DAMAGE = 4.0f;
    static final float FIRE_DAMAGE = 3.0f;
    static final int MAX_CLONES = 6;
    static final int CLONES_PER_CAST = 3;
    static final int CALM_TICKS = 600;
    static final double ILLUSION_RANGE = 16.0;

    private static final List<SoundEvent> FAKE_SOUNDS = List.of(
            SoundEvents.CREEPER_PRIMED, SoundEvents.ZOMBIE_AMBIENT, SoundEvents.SKELETON_AMBIENT,
            SoundEvents.SPIDER_AMBIENT, SoundEvents.WOODEN_DOOR_OPEN);

    private int cloneCd, illusionCd, foxfireCd, swapCd, calmTicks, fireDelay;
    private final List<Vec3> fireSpots = new ArrayList<>();

    public GumihoEntity(EntityType<? extends GumihoEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, BEAUTY_SPEED)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FOX, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 본모습(아홉 꼬리 여우)인가. */
    public boolean isFox() {
        return this.entityData.get(DATA_FOX);
    }

    private void applyForm() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(this.isFox() ? FOX_SPEED : BEAUTY_SPEED);
    }

    // ------------------------------------------------------------------ 간 빼먹기

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.isFox()) return super.doHurtTarget(level, target);
        this.eatLiver(level, target);
        return true;
    }

    private void eatLiver(ServerLevel level, Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        if (target instanceof LivingEntity le) {
            le.hurtServer(level, level.damageSources().indirectMagic(this, this), LIVER_DAMAGE);
            le.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 1), this);
            le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 0), this);
            this.heal(LIVER_DAMAGE);
            if (le instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.gumiho.liver").withStyle(ChatFormatting.DARK_RED), true);
            }
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FOX_BITE, SoundSource.HOSTILE, 1.0f, 0.6f);
        this.reveal(level, target instanceof LivingEntity l ? l : null);
    }

    // ------------------------------------------------------------------ 둔갑

    /** 본모습을 드러낸다. */
    private void reveal(ServerLevel level, @Nullable LivingEntity toward) {
        if (this.isFox()) return;
        this.entityData.set(DATA_FOX, true);
        this.applyForm();
        this.calmTicks = 0;
        this.cloneCd = 10;
        this.illusionCd = 120;
        this.foxfireCd = 80;
        this.swapCd = 0;
        if (toward != null) this.setTarget(toward);
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.8, this.getZ(), 25, 0.4, 0.6, 0.4, 0.05);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 20, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.GUMIHO_CRY.get(), SoundSource.HOSTILE, 1.6f, 1.0f);
    }

    /** 다시 미인으로 둔갑한다 (분신은 사라진다). */
    private void hide(ServerLevel level) {
        for (GumihoCloneEntity c : this.myClones(level)) c.vanish(level);
        this.fireSpots.clear();
        this.entityData.set(DATA_FOX, false);
        this.applyForm();
        this.calmTicks = 0;
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.8, this.getZ(), 15, 0.3, 0.5, 0.3, 0.03);
    }

    private List<GumihoCloneEntity> myClones(ServerLevel level) {
        java.util.UUID id = this.getUUID();
        return level.getEntitiesOfClass(GumihoCloneEntity.class, this.getBoundingBox().inflate(64.0), c -> id.equals(c.ownerId()));
    }

    // ------------------------------------------------------------------ 요술

    /** 분신술. */
    private void summonClones(ServerLevel level, LivingEntity target) {
        int room = MAX_CLONES - this.myClones(level).size();
        for (int i = 0; i < Math.min(room, CLONES_PER_CAST); i++) {
            GumihoCloneEntity c = NightfolkRegistry.GUMIHO_CLONE.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (c == null) continue;
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 2.0 + this.random.nextDouble() * 1.5;
            c.snapTo(this.getX() + Math.cos(a) * r, this.getY(), this.getZ() + Math.sin(a) * r, this.getYRot(), 0.0f);
            if (!level.noCollision(c)) c.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
            c.setOwner(this.getUUID());
            c.setTarget(target);
            level.addFreshEntity(c);
            level.sendParticles(ParticleTypes.POOF, c.getX(), c.getY() + 0.6, c.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.2f, 1.1f);
    }

    /** 환각: 멀미, 등 뒤에서 가짜 소리. */
    private void illusion(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.HOSTILE, 1.2f, 1.0f);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(ILLUSION_RANGE),
                pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0), this);
            Vec3 look = p.getLookAngle();
            Vec3 behind = p.position().subtract(new Vec3(look.x, 0.0, look.z).normalize().scale(3.0));
            SoundEvent s = FAKE_SOUNDS.get(this.random.nextInt(FAKE_SOUNDS.size()));
            level.playSound(null, behind.x, behind.y, behind.z, s, SoundSource.HOSTILE, 1.0f, 0.9f + this.random.nextFloat() * 0.2f);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, behind.x, behind.y + 1.0, behind.z, 6, 0.2, 0.4, 0.2, 0.01);
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.gumiho.illusion").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        }
    }

    /** 여우불: 푸른 불 셋이 자리를 표시했다가 터진다. */
    private void startFoxfire(ServerLevel level, LivingEntity target) {
        this.fireSpots.clear();
        Vec3 t = target.position();
        this.fireSpots.add(t);
        for (int i = 0; i < 2; i++) {
            this.fireSpots.add(t.add((this.random.nextDouble() - 0.5) * 6.0, 0.0, (this.random.nextDouble() - 0.5) * 6.0));
        }
        this.fireDelay = 24;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.0f, 1.4f);
    }

    private void foxfireTick(ServerLevel level) {
        if (this.fireSpots.isEmpty()) return;
        this.fireDelay--;
        if (this.tickCount % 3 == 0) {
            for (Vec3 s : this.fireSpots) {
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4.0 + this.tickCount * 0.1;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, s.x + Math.cos(a) * 1.5, s.y + 0.1, s.z + Math.sin(a) * 1.5, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
        }
        if (this.fireDelay > 0) return;
        for (Vec3 s : this.fireSpots) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, s.x, s.y + 0.5, s.z, 25, 0.5, 0.6, 0.5, 0.06);
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(s, s).inflate(1.5, 1.5, 1.5),
                    pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
                p.hurtServer(level, level.damageSources().indirectMagic(this, this), FIRE_DAMAGE);
            }
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.0f, 0.6f);
        this.fireSpots.clear();
    }

    /** 둔갑: 맞으면 가끔 분신과 자리를 바꾼다. */
    private void trySwap(ServerLevel level) {
        if (this.swapCd > 0 || this.random.nextFloat() > 0.35f) return;
        List<GumihoCloneEntity> cs = this.myClones(level);
        if (cs.isEmpty()) return;
        GumihoCloneEntity c = cs.get(this.random.nextInt(cs.size()));
        Vec3 a = this.position(), b = c.position();
        this.snapTo(b.x, b.y, b.z, this.getYRot(), this.getXRot());
        this.getNavigation().stop();
        c.snapTo(a.x, a.y, a.z, c.getYRot(), c.getXRot());
        level.sendParticles(ParticleTypes.POOF, a.x, a.y + 0.6, a.z, 10, 0.3, 0.4, 0.3, 0.02);
        level.sendParticles(ParticleTypes.POOF, b.x, b.y + 0.6, b.z, 10, 0.3, 0.4, 0.3, 0.02);
        level.playSound(null, b.x, b.y, b.z, SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 1.0f, 1.3f);
        this.swapCd = 60;
    }

    // ------------------------------------------------------------------ 틱

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.cloneCd > 0) this.cloneCd--;
        if (this.illusionCd > 0) this.illusionCd--;
        if (this.foxfireCd > 0) this.foxfireCd--;
        if (this.swapCd > 0) this.swapCd--;

        if (!this.isFox()) {
            // 발치에 푸른 여우불 한 점 (알아보는 사람만 안다)
            if (this.tickCount % 8 == 0) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.15, this.getZ(), 1, 0.15, 0.0, 0.15, 0.0);
            }
            if (NightfolkRegistry.isDay(level) && !this.isPersistenceRequired() && this.getTarget() == null && level.canSeeSky(this.blockPosition())) {
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.8, this.getZ(), 15, 0.3, 0.5, 0.3, 0.03);
                this.discard();
            }
            return;
        }

        this.foxfireTick(level);
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            if (++this.calmTicks > CALM_TICKS) this.hide(level);
            return;
        }
        this.calmTicks = 0;
        double d2 = this.distanceToSqr(target);
        if (this.cloneCd <= 0 && d2 < 24.0 * 24.0) {
            this.summonClones(level, target);
            this.cloneCd = 240;
        } else if (this.illusionCd <= 0 && d2 < ILLUSION_RANGE * ILLUSION_RANGE) {
            this.illusion(level);
            this.illusionCd = 300;
        } else if (this.foxfireCd <= 0 && this.fireSpots.isEmpty() && d2 < 18.0 * 18.0) {
            this.startFoxfire(level, target);
            this.foxfireCd = 180;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive()) {
            if (!this.isFox()) this.reveal(level, source.getEntity() instanceof LivingEntity l ? l : null);
            else this.trySwap(level);
        }
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Fox", this.isFox());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_FOX, input.getBooleanOr("Fox", false));
        this.applyForm();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isFox() ? null : NightfolkRegistry.GUMIHO_LAUGH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isFox() ? SoundEvents.FOX_HURT : SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isFox() ? SoundEvents.FOX_DEATH : SoundEvents.WITCH_DEATH;
    }
}
