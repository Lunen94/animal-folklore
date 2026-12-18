package com.example.animalfolklore.mushroom;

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
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 「버섯들의 전쟁」(러시아 민담)의 버섯 백성과 완두콩 군대.
 * <ul>
 *   <li><b>버섯 편</b>: 보로비크(버섯 왕), 젖버섯(어린 병사), 광대버섯(독이 있다며 빠짐), 꾀꼬리버섯(체면 때문에 빠짐).
 *       버섯 들판에서는 중립으로 산다 (때리면 젖버섯·보로비크가 함께 덤빔, 광대버섯은 독 포자를 뿜고 꾀꼬리버섯은 달아남).</li>
 *   <li><b>완두콩 편</b>: 완두콩 차르(고로흐), 완두콩 병사(완두콩을 쏨). 전쟁 때만 나온다.</li>
 *   <li><b>전쟁 중</b>({@link #isAtWar()}): 숲에 열린 전쟁터의 군대. 상대 편을 찾아 싸우고, 10블록 안에 들어온 <b>모든 생물</b>(플레이어 포함)을 공격한다.
 *       5분이 지나 싸울 상대가 없으면 물러간다(사라짐).</li>
 * </ul>
 */
public class WarFolkEntity extends PathfinderMob implements RangedAttackMob {
    public enum Kind { MILK_CAP, FLY_AGARIC, CHANTERELLE, BOROVIK, PEA_SOLDIER, TSAR_GOROKH }

    private static final EntityDataAccessor<Boolean> DATA_WAR = SynchedEntityData.defineId(WarFolkEntity.class, EntityDataSerializers.BOOLEAN);
    public static final int WAR_TICKS = 6000;
    private int warTicks;
    private int rallyCooldown = 100;
    private int sporeCooldown = 80, sporeWind, shoveCooldown = 80;
    private int volleyCooldown = 160;

    public WarFolkEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        if (this.kind() == Kind.BOROVIK || this.kind() == Kind.TSAR_GOROKH) this.xpReward = 30;
        else this.xpReward = 3;
    }

    public Kind kind() {
        EntityType<?> t = this.getType();
        if (t == MushroomRegistry.BOROVIK.get()) return Kind.BOROVIK;
        if (t == MushroomRegistry.FLY_AGARIC.get()) return Kind.FLY_AGARIC;
        if (t == MushroomRegistry.CHANTERELLE.get()) return Kind.CHANTERELLE;
        if (t == MushroomRegistry.PEA_SOLDIER.get()) return Kind.PEA_SOLDIER;
        if (t == MushroomRegistry.TSAR_GOROKH.get()) return Kind.TSAR_GOROKH;
        return Kind.MILK_CAP;
    }

    public boolean isPea() {
        return this.kind() == Kind.PEA_SOLDIER || this.kind() == Kind.TSAR_GOROKH;
    }

    public boolean fights() {
        return this.kind() != Kind.FLY_AGARIC && this.kind() != Kind.CHANTERELLE;
    }

    public static AttributeSupplier.Builder attributes(double health, double speed, double attack, double armor) {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, attack)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WAR, false);
    }

    public boolean isAtWar() {
        return this.entityData.get(DATA_WAR);
    }

    public void setAtWar(boolean war) {
        this.entityData.set(DATA_WAR, war);
        this.warTicks = war ? WAR_TICKS : 0;
    }

    /** 같은 편인가 (버섯끼리, 완두콩끼리). */
    /** 합성 버섯 모자를 쓴 사람은 버섯 백성(젖버섯·광대버섯·꾀꼬리버섯·보로비크)이 공격하지 않는다. */
    @Override
    public void setTarget(@org.jetbrains.annotations.Nullable LivingEntity target) {
        if (!this.isPea() && target instanceof Player p && com.example.animalfolklore.mushroom.FungalHat.wearing(p)) target = null;
        super.setTarget(target);
    }

    public boolean sameSide(Entity other) {
        return other instanceof WarFolkEntity w && w.isPea() == this.isPea();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        switch (this.kind()) {
            case PEA_SOLDIER -> this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 30, 14.0f));
            case FLY_AGARIC, CHANTERELLE -> {
                this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
                this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, WarFolkEntity.class, 10.0f, 1.0, 1.4, e -> ((WarFolkEntity) e).isAtWar()));
            }
            default -> this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        }
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        if (!this.fights()) return;
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        // 전쟁: 상대 편을 먼저 찾고, 가까이 온 생물은 무엇이든 공격한다
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WarFolkEntity.class, 10, false, false,
                (t, l) -> this.isAtWar() && !this.sameSide(t)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (t, l) -> this.isAtWar() && !this.sameSide(t) && !(t instanceof ArmorStand) && t.distanceToSqr(this) < 10.0 * 10.0
                        && !(t instanceof Player p && (p.isCreative() || p.isSpectator()))));
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return this.isAtWar() || super.removeWhenFarAway(dist);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof WarFolkEntity w && this.sameSide(w)) return false;   // 같은 편끼리는 다치지 않는다
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.kind() == Kind.FLY_AGARIC) this.puffSpores(level);
        if (hurt && this.kind() == Kind.MILK_CAP) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.8, this.getZ(), 12, 0.3, 0.3, 0.3, 0.02);
        }
        return hurt;
    }

    /** 광대버섯: 맞으면 독 포자 구름. */
    private void puffSpores(ServerLevel level) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, this.getX(), this.getY() + 0.3, this.getZ());
        cloud.setOwner(this);
        cloud.setRadius(2.5f);
        cloud.setRadiusOnUse(-0.3f);
        cloud.setWaitTime(0);
        cloud.setDuration(80);
        cloud.setRadiusPerTick(-0.01f);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
        level.addFreshEntity(cloud);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.NEUTRAL, 1.0f, 0.7f);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        if (!(this.level() instanceof ServerLevel level)) return;
        this.shootPea(level, target, 0.0);
    }

    private void shootPea(ServerLevel level, LivingEntity target, double spread) {
        this.shootPea(level, target, spread, false);
    }

    private void shootPea(ServerLevel level, LivingEntity target, double spread, boolean volley) {
        PeaProjectile pea = new PeaProjectile(level, this);
        if (volley) {   // 약패턴: 기본 공격의 절반 + 느림 I 2초
            pea.damage = com.example.animalfolklore.combat.Patterns.weak(this);
            pea.slows = true;
        }
        double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
        double dy = target.getY(0.4) - pea.getY();
        double d = Math.sqrt(dx * dx + dz * dz);
        pea.shoot(dx, dy + d * 0.12, dz, 1.4f, (float) (4.0 + spread));
        level.addFreshEntity(pea);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 0.8f, 1.6f);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.isAtWar()) {
            if (--this.warTicks <= 0 && this.getTarget() == null) {
                // 전쟁이 끝나 물러간다
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
                this.discard();
                return;
            }
        }
        LivingEntity target = this.getTarget();
        // 보로비크: 포자 내려치기 (약패턴 6초) — 주먹을 0.6초 들어 올렸다 내려쳐 독 3초·느림 I 2초
        if (this.kind() == Kind.BOROVIK && target != null) {
            if (this.sporeWind > 0) {
                if (--this.sporeWind == 0) {
                    level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.5, 0.2, 1.5, 0.02);
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MOSS_BREAK, SoundSource.HOSTILE, 1.5f, 0.6f);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5, 1.0, 2.5), e -> e != this && e.isAlive() && !(e instanceof WarFolkEntity))) {
                        if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e)) {
                            e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
                            e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), this);
                        }
                    }
                }
            } else if (--this.sporeCooldown <= 0 && this.distanceToSqr(target) < 9.0) {
                this.sporeCooldown = 120;
                this.sporeWind = 12;
                this.swing(InteractionHand.MAIN_HAND);
            }
        }
        // 완두콩 차르: 홀 휘둘러 밀치기 (약패턴 6초)
        if (this.kind() == Kind.TSAR_GOROKH && target != null && --this.shoveCooldown <= 0 && this.distanceToSqr(target) < 9.0) {
            this.shoveCooldown = 120;
            this.swing(InteractionHand.MAIN_HAND);
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, target)) {
                net.minecraft.world.phys.Vec3 v = target.position().subtract(this.position()).normalize().scale(1.2);
                target.push(v.x, 0.35, v.z);
                target.hurtMarked = true;
            }
        }
        // 보로비크: 왕의 호령 — 곁의 젖버섯에게 힘·신속
        if (this.kind() == Kind.BOROVIK && target != null && --this.rallyCooldown <= 0) {
            this.rallyCooldown = 300;
            this.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1.5f, 1.6f);
            for (WarFolkEntity w : level.getEntitiesOfClass(WarFolkEntity.class, this.getBoundingBox().inflate(14.0), w -> w.kind() == Kind.MILK_CAP)) {
                w.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 0));
                w.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0));
                if (w.getTarget() == null) w.setTarget(target);
            }
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24.0))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.borovik.rally").withStyle(ChatFormatting.GOLD), true);
            }
        }
        // 완두콩 차르: 일제 사격 — 곁의 완두콩 병사가 함께 쏘고, 차르도 완두콩 다섯 알을 흩뿌린다
        if (this.kind() == Kind.TSAR_GOROKH && target != null && --this.volleyCooldown <= 0) {
            this.volleyCooldown = 160 + this.random.nextInt(60);
            this.swing(InteractionHand.MAIN_HAND);
            for (int i = 0; i < 5; i++) this.shootPea(level, target, 14.0, true);
            for (WarFolkEntity w : level.getEntitiesOfClass(WarFolkEntity.class, this.getBoundingBox().inflate(16.0), w -> w.kind() == Kind.PEA_SOLDIER)) {
                if (w.getTarget() == null) w.setTarget(target);
                LivingEntity t = w.getTarget();
                if (t != null && w.hasLineOfSight(t)) w.shootPea(level, t, 2.0);
            }
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24.0))) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.tsar_gorokh.volley").withStyle(ChatFormatting.GREEN), true);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("AtWar", this.isAtWar());
        out.putInt("WarTicks", this.warTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_WAR, in.getBooleanOr("AtWar", false));
        this.warTicks = in.getIntOr("WarTicks", 0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isPea() ? SoundEvents.BIG_DRIPLEAF_TILT_DOWN : SoundEvents.FUNGUS_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isPea() ? SoundEvents.CROP_BREAK : SoundEvents.SHROOMLIGHT_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return switch (this.kind()) {
            case BOROVIK, TSAR_GOROKH -> 0.7f;
            case MILK_CAP, PEA_SOLDIER -> 1.4f;
            default -> 1.1f;
        };
    }

    /** 생성 알·이름표에 쓰는 편 이름. */
    public Component sideName() {
        return Component.translatable(this.isPea() ? "jade.animalfolklore.side.pea" : "jade.animalfolklore.side.mushroom");
    }

    static float clamp(float v) {
        return Mth.clamp(v, 0, 1);
    }
}
