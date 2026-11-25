package com.example.animalfolklore.peril;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 혼돈 (渾沌, 사흉) — 『산해경』의 제강(帝江): 불처럼 붉은 누런 자루 같은 몸에 다리 여섯·날개 넷, <b>얼굴이 없다</b>. 노래와 춤을 안다.
 * 『장자』에서 친구들이 혼돈에게 하루에 한 구멍씩 일곱 구멍을 뚫어 주자 이레 만에 죽었다. 독립 중간보스.
 * <ul>
 *   <li>늪·맹그로브 늪에 마인크래프트 하루 한 번쯤 나타난다. 체력 520, 방어 14(강도 8), 넉백 면역.</li>
 *   <li><b>얼굴이 없다</b>: 실명·어둠·눈가림이 듣지 않는다.</li>
 *   <li><b>뒤죽박죽 춤</b> (12초마다): 노래하며 춤추면, 12블록 안 사람들이 <b>둘레 6블록 아무 데로나 뒤섞이고</b> 멀미 6초.</li>
 *   <li><b>덮치기</b> (6초마다, 4~14블록): 크게 뛰어올라 내려앉으며 둘레 3블록 피해 14. 들이받기 12.</li>
 *   <li><b>일곱 구멍</b>: 투사체(화살·총탄·삼지창…)에 맞을 때마다 구멍이 하나씩 뚫린다(1초에 하나, 최대 7). 구멍마다 받는 피해 +15%,
 *       <b>일곱 구멍이 다 뚫리면</b> 받는 피해가 두 배가 되고 1초마다 체력이 1%씩 새어 나간다.</li>
 * </ul>
 */
public class HundunEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_HOLES = SynchedEntityData.defineId(HundunEntity.class, EntityDataSerializers.INT);
    private int danceCooldown = 120;
    private int pounceCooldown = 80;
    private long lastHole;

    public HundunEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 520.0)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HOLES, 0);
    }

    public int holes() {
        return this.entityData.get(DATA_HOLES);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 얼굴이 없어 보지 못하는 효과는 듣지 않는다. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.is(MobEffects.BLINDNESS) || effect.is(MobEffects.DARKNESS) || effect.is(ModEffects.BLINDFOLD)) return false;
        return super.canBeAffected(effect);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        int holes = this.holes();
        if (holes >= 7 && this.tickCount % 20 == 0) {
            this.hurtServer(level, this.damageSources().magic(), this.getMaxHealth() * 0.01f);
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.4, this.getZ(), 10, 0.8, 0.6, 0.8, 0.02);
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) return;
        double d = this.distanceToSqr(t);
        if (--this.danceCooldown <= 0 && d < 12 * 12) {
            this.danceCooldown = 240;
            this.dance(level);
        }
        if (--this.pounceCooldown <= 0 && this.onGround() && d > 4 * 4 && d < 14 * 14) {
            this.pounceCooldown = 120;
            Vec3 to = t.position().subtract(this.position());
            Vec3 h = new Vec3(to.x, 0, to.z).normalize().scale(Math.min(1.5, Math.sqrt(d) * 0.11));
            this.setDeltaMovement(h.x, 0.9, h.z);
            this.hurtMarked = true;
            this.slamPending = true;
        }
        if (this.slamPending && this.onGround() && this.getDeltaMovement().y <= 0.0 && this.tickCount % 2 == 0) {
            this.slamPending = false;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 0.6f);
            level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 4, 1.5, 0.2, 1.5, 0.0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0, 1.0, 3.0), e -> e != this)) {
                e.hurtServer(level, this.damageSources().mobAttack(this), 14.0f);
            }
        }
    }

    private boolean slamPending;

    /** 노래하며 춤추면 둘레 사람들이 아무 데로나 뒤섞인다. */
    private void dance(ServerLevel level) {
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.HUNDUN_SONG.get(), SoundSource.HOSTILE, 3.0f, 1.0f);
        level.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 2.6, this.getZ(), 12, 1.2, 0.5, 1.2, 1.0);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(12), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            for (int tries = 0; tries < 10; tries++) {
                double a = this.random.nextDouble() * Math.PI * 2, r = 2 + this.random.nextDouble() * 4;
                BlockPos at = BlockPos.containing(this.getX() + Math.cos(a) * r, this.getY() + 2, this.getZ() + Math.sin(a) * r);
                for (int dy = 0; dy > -5; dy--) {
                    BlockPos q = at.above(dy);
                    if (level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)
                            && level.noCollision(p, p.getDimensions(p.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(q)))) {
                        level.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.6, 0.3, 0.2);
                        p.teleportTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5);
                        tries = 99;
                        break;
                    }
                }
            }
            p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0), this);
            if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.hundun.dance").withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int holes = this.holes();
        boolean projectile = source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity();
        amount *= 1.0f + 0.15f * holes;
        if (holes >= 7) amount *= 2.0f;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && projectile && holes < 7 && level.getGameTime() - this.lastHole >= 20) {
            this.lastHole = level.getGameTime();
            this.entityData.set(DATA_HOLES, holes + 1);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.5f, 0.6f);
            if (source.getEntity() instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable(holes + 1 >= 7 ? "message.animalfolklore.hundun.seven" : "message.animalfolklore.hundun.hole", holes + 1)
                        .withStyle(holes + 1 >= 7 ? ChatFormatting.GOLD : ChatFormatting.YELLOW), true);
            }
        }
        return hurt;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Holes", this.holes());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_HOLES, input.getIntOr("Holes", 0));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return PerilRegistry.HUNDUN_SONG.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }
}
