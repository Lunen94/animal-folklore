package com.example.animalfolklore.peril;

import com.example.animalfolklore.entity.BossEffects;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.jspecify.annotations.Nullable;

/**
 * 순임금 (중국 『서경』 「순전」·『사기』) — 요임금에게 천하를 물려받은 성군. 혼돈·궁기·도올·도철 사흉을 사방 끝으로 유배하여
 * 천하를 바로잡았다. 이 모드에서는 사흉을 부리는 <b>사방신급 보스</b>로, 사흉의 봉인을 깨면 내려온다.
 * <ul>
 *   <li>홀 내려치기 18. 신수의 저항 규칙(BossEffects)을 따른다.</li>
 *   <li><b>사방 유배</b>(14초마다, 1초 예고): 24블록 안 플레이어를 동서남북 중 한쪽으로 18블록 날려 보낸다 + 느림 II 3초.</li>
 *   <li><b>사흉을 부름</b>: 체력 80·60·40·20%에서 혼돈 → 궁기 → 도올 → 도철을 하나씩 불러낸다 (체력 220, 드롭 없음).
 *       불러낸 사흉이 48블록 안에 살아 있는 동안 순임금은 받는 피해가 절반이다.</li>
 *   <li>체력 50% 아래 — <b>남풍가</b>(12초마다, 2초 동안 오현금을 탐): 10블록 안 플레이어에게 8 + 크게 밀쳐 냄, 불러낸 사흉은 체력 40 회복.
 *       <b>겹눈동자</b>(9초마다): 노리는 상대를 꿰뚫어 봐 발광·나약함 6초.</li>
 * </ul>
 */
public class ShunEntity extends PerilBoss {
    /** 0 평소 · 1 남풍가 · 2 유배 예고. */
    private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(ShunEntity.class, EntityDataSerializers.INT);
    public static final String VASSAL_KEY = "animalfolklore_shun_vassal";
    private static final float[] CALL_AT = {0.8f, 0.6f, 0.4f, 0.2f};
    private static final List<Supplier<? extends EntityType<? extends PerilBoss>>> PERILS =
            List.of(PerilRegistry.HUNDUN, PerilRegistry.QIONGQI, PerilRegistry.TAOWU, PerilRegistry.TAOTIE);

    private int called;
    private int exileCooldown = 200, songCooldown = 120, gazeCooldown = 160;
    private int modeTicks;
    private boolean secondPhase;

    public ShunEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 500;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1500.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MODE, 0);
    }

    public int mode() {
        return this.entityData.get(DATA_MODE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canUse() {
                return ShunEntity.this.mode() == 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return ShunEntity.this.mode() == 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        if (!this.secondPhase && this.getHealth() <= this.getMaxHealth() * 0.5f) {
            this.secondPhase = true;
            this.announce(level, "message.animalfolklore.shun.song", ChatFormatting.GOLD);
        }
        if (this.mode() != 0) {
            this.getNavigation().stop();
            if (target != null) this.getLookControl().setLookAt(target, 30.0f, 30.0f);
            if (--this.modeTicks <= 0) {
                if (this.mode() == 1) this.playSong(level);
                else this.exile(level);
                this.entityData.set(DATA_MODE, 0);
            } else if (this.mode() == 1 && this.modeTicks % 5 == 0) {
                level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 3.0, this.getZ(), 3, 1.0, 0.6, 1.0, 1.0);
            } else if (this.mode() == 2 && this.modeTicks % 4 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 10, 2.5, 0.2, 2.5, 0.02);
            }
            return;
        }
        // 체력이 문턱을 넘으면 노리는 상대가 없어도(멀리서 쏘였어도) 사흉을 부른다
        if (this.called < CALL_AT.length && this.getHealth() <= this.getMaxHealth() * CALL_AT[this.called]) {
            this.callPeril(level, target != null ? target : this.getLastHurtByMob());
            return;
        }
        if (target == null || !target.isAlive()) return;
        if (this.exileCooldown > 0) this.exileCooldown--;
        if (this.songCooldown > 0) this.songCooldown--;
        if (this.gazeCooldown > 0) this.gazeCooldown--;
        if (this.exileCooldown == 0 && this.distanceToSqr(target) < 24 * 24) {
            this.exileCooldown = 280;
            this.startMode(2, 20);
            this.playSound(PerilRegistry.SHUN_GONG.get(), 3.0f, 0.8f);
        } else if (this.secondPhase && this.songCooldown == 0 && this.distanceToSqr(target) < 12 * 12) {
            this.songCooldown = 240;
            this.startMode(1, 40);
            this.playSound(PerilRegistry.SHUN_SONG.get(), 3.0f, 1.0f);
        } else if (this.secondPhase && this.gazeCooldown == 0 && this.hasLineOfSight(target)) {
            this.gazeCooldown = 180;
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0), this);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
            level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getEyeY(), target.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
            if (target instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.shun.gaze").withStyle(ChatFormatting.YELLOW), true);
            }
        }
        if (this.tickCount % 20 == 0 && this.guarded(level)) {
            level.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 2.0, this.getZ(), 6, 0.8, 1.2, 0.8, 0.0);
        }
    }

    private void startMode(int mode, int ticks) {
        this.entityData.set(DATA_MODE, mode);
        this.modeTicks = ticks;
    }

    private void announce(ServerLevel level, String key, ChatFormatting color, Object... args) {
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48))) {
            p.displayClientMessage(Component.translatable(key, args).withStyle(color), false);
        }
    }

    /** 사방 유배: 24블록 안 플레이어를 동서남북 중 한쪽 18블록 밖 땅 위로. */
    private void exile(ServerLevel level) {
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24), q -> !q.isCreative() && !q.isSpectator())) {
            int dir = this.random.nextInt(4);
            int dx = dir == 0 ? 18 : dir == 1 ? -18 : 0, dz = dir == 2 ? 18 : dir == 3 ? -18 : 0;
            int x = Mth.floor(p.getX()) + dx, z = Mth.floor(p.getZ()) + dz;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= level.getMinY() + 1) continue;
            level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
            p.teleportTo(x + 0.5, y, z + 0.5);
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            p.displayClientMessage(Component.translatable("message.animalfolklore.shun.exile." + dir).withStyle(ChatFormatting.YELLOW), true);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.SHUN_GONG.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
    }

    /** 남풍가: 둘레 10블록 플레이어를 밀쳐 내고, 불러낸 사흉을 돌본다. */
    private void playSong(ServerLevel level) {
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI * 2 / 48;
            level.sendParticles(ParticleTypes.NOTE, this.getX() + Math.cos(a) * 6, this.getY() + 0.5, this.getZ() + Math.sin(a) * 6, 1, 0, 0, 0, 1.0);
        }
        for (LivingEntity l : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10))) {
            if (l instanceof Player p && !p.isCreative() && !p.isSpectator()) {
                if (l.hurtServer(level, this.damageSources().mobAttack(this), 8.0f)) {
                    Vec3 push = l.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                    l.push(push.x * 1.8, 0.6, push.z * 1.8);
                    l.hurtMarked = true;
                }
            } else if (isVassal(l)) {
                l.heal(40.0f);
                level.sendParticles(ParticleTypes.HEART, l.getX(), l.getY() + l.getBbHeight(), l.getZ(), 4, 0.6, 0.3, 0.6, 0);
            }
        }
    }

    private void callPeril(ServerLevel level, @Nullable LivingEntity target) {
        EntityType<? extends PerilBoss> type = PERILS.get(this.called).get();
        this.called++;
        PerilBoss peril = type.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (peril == null) return;
        double a = this.random.nextDouble() * Math.PI * 2;
        int x = Mth.floor(this.getX() + Math.cos(a) * 6), z = Mth.floor(this.getZ() + Math.sin(a) * 6);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        peril.snapTo(x + 0.5, y, z + 0.5, this.getYRot(), 0.0f);
        var hp = peril.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(220.0);
        peril.setHealth(220.0f);
        peril.getPersistentData().putBoolean(VASSAL_KEY, true);
        if (target != null) peril.setTarget(target);
        peril.setPersistenceRequired();   // 싸우는 동안 사라지지 않게
        level.addFreshEntity(peril);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, peril.getX(), peril.getY() + 1.0, peril.getZ(), 40, 1.0, 1.0, 1.0, 0.05);
        this.playSound(PerilRegistry.PERIL_ROAR.get(), 3.0f, 0.8f);
        this.announce(level, "message.animalfolklore.shun.call", ChatFormatting.RED, type.getDescription());
    }

    public static boolean isVassal(Entity e) {
        return e instanceof PerilBoss && e.getPersistentData().getBooleanOr(VASSAL_KEY, false);
    }

    private boolean guarded(ServerLevel level) {
        return !level.getEntitiesOfClass(PerilBoss.class, this.getBoundingBox().inflate(48), e -> e.isAlive() && isVassal(e)).isEmpty();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.guarded(level)) amount *= 0.5f;
        return super.hurtServer(level, source, amount);
    }

    /** 순임금이 불러낸 사흉은 아무것도 떨어뜨리지 않는다. */
    public static void onDrops(LivingDropsEvent event) {
        if (isVassal(event.getEntity())) event.setCanceled(true);
    }

    @Override
    protected boolean showBar() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return BossEffects.canAffect(this, effect, java.util.Set.of());
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        MobEffectInstance halved = BossEffects.halved(effect);
        boolean added = super.addEffect(halved, source);
        if (added) BossEffects.onAdded(this, halved);
        return added;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return net.minecraft.sounds.SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return PerilRegistry.SHUN_GONG.get();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Called", this.called);
        output.putBoolean("SecondPhase", this.secondPhase);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.called = input.getIntOr("Called", 0);
        this.secondPhase = input.getBooleanOr("SecondPhase", false);
    }
}
