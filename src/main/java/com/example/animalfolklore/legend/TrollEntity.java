package com.example.animalfolklore.legend;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 트롤 (북유럽 설화) — 산과 동굴에 사는 우둔하고 거대한 괴물. 상처가 금방 아물지만 불은 싫어하고, <b>햇빛을 받으면 돌이 된다</b>.
 * 엘리트급 적대.
 * <ul>
 *   <li>산(바람 부는 언덕·봉우리·숲 비탈)의 밤에 나온다. 키 약 3.2블록, 체력 150, 방어 8.</li>
 *   <li><b>몽둥이</b>(14) · <b>땅 내려치기</b>(8초마다, 4블록 안 피해 7 + 높이 튕김) · <b>바위 던지기</b>(6~22블록, 피해 9 + 밀쳐냄).</li>
 *   <li><b>되살아나는 살</b>: 1초마다 체력 1.5 회복. 불에 데면(불붙음·불 피해) 10초 동안 회복하지 못한다.</li>
 *   <li><b>햇빛</b>: 낮에 하늘이 보이는 곳에 서 있으면(비가 오면 괜찮다) 5초에 걸쳐 굳어 가다 <b>돌이 되어</b> 쓰러지고,
 *       그 자리에 이끼 낀 바위가 남는다. 굳는 동안은 점점 느려지고 마지막 2초는 꼼짝 못 한다.</li>
 * </ul>
 */
public class TrollEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_STONE = SynchedEntityData.defineId(TrollEntity.class, EntityDataSerializers.INT);
    public static final int STONE_TICKS = 100;
    private int slamCooldown = 100;
    private int throwCooldown = 60;
    private int burnedTicks;

    public TrollEntity(EntityType<? extends TrollEntity> type, Level level) {
        super(type, level);
        this.xpReward = 35;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STONE, 0);
    }

    /** 굳은 정도 0~1. */
    public float stone() {
        return Math.min(1.0f, this.entityData.get(DATA_STONE) / (float) STONE_TICKS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.stone() > 0.6f;
    }

    private boolean inSunlight(ServerLevel level) {
        return LegendRegistry.isDay(level) && !level.isRaining() && level.canSeeSky(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;

        // 햇빛에 굳어 간다
        int stone = this.entityData.get(DATA_STONE);
        if (this.inSunlight(level)) {
            this.entityData.set(DATA_STONE, ++stone);
            if (stone % 10 == 0) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        this.getX(), this.getY() + 1.5, this.getZ(), 10, 0.5, 1.0, 0.5, 0.05);
                this.playSound(SoundEvents.STONE_PLACE, 1.0f, 0.5f);
            }
            if (stone >= STONE_TICKS) {
                this.petrify(level);
                return;
            }
        } else if (stone > 0) {
            this.entityData.set(DATA_STONE, Math.max(0, stone - 2));
        }
        double slow = 1.0 - this.stone() * 0.7;
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(0.24 * slow);

        // 되살아나는 살 (불에 데면 멈춘다)
        if (this.isOnFire()) this.burnedTicks = 200;
        if (this.burnedTicks > 0) this.burnedTicks--;
        else if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(1.5f);

        LivingEntity t = this.getTarget();
        if (t == null || this.stone() > 0.6f) return;
        double d = this.distanceToSqr(t);
        if (--this.slamCooldown <= 0 && d < 4 * 4) {
            this.slamCooldown = 120;   // 약패턴 6초
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0f, 0.5f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.blockPosition().below())),
                    this.getX(), this.getY() + 0.1, this.getZ(), 60, 2.0, 0.1, 2.0, 0.2);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0, 1.0, 4.0), e -> e != this && e.isAlive())) {
                if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e)) {
                    e.push(0, 0.75, 0);   // 약 3블록 튕김
                    e.hurtMarked = true;
                }
            }
        }
        if (--this.throwCooldown <= 0 && d > 6 * 6 && d < 22 * 22 && this.hasLineOfSight(t)) {
            this.throwCooldown = 160;   // 약패턴 8초
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            TrollBoulder rock = new TrollBoulder(level, this);
            rock.setPos(this.getX(), this.getY() + 2.8, this.getZ());
            Vec3 to = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(rock.position());
            double h = Math.sqrt(to.x * to.x + to.z * to.z);
            rock.shoot(to.x, to.y + h * 0.15, to.z, 1.2f, 3.0f);
            level.addFreshEntity(rock);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), LegendRegistry.TROLL_ROAR.get(), SoundSource.HOSTILE, 1.5f, 1.0f);
        }
    }

    /** 돌이 되어 쓰러진다. 그 자리에 이끼 낀 바위가 남는다. */
    private boolean petrified;

    private void petrify(ServerLevel level) {
        if (this.isDeadOrDying() || this.petrified) return;   // 한 번만 (쓰러지는 동안 다시 돌이 되며 바위를 쌓아 올리던 문제)
        this.petrified = true;
        BlockPos at = this.blockPosition();
        for (BlockPos p : new BlockPos[] {at, at.above(), at.east(), at.north().above(0)}) {
            if (level.getBlockState(p).canBeReplaced()) {
                level.setBlockAndUpdate(p, (p.getY() == at.getY() && p != at ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState());
            }
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), this.getX(), this.getY() + 1.5, this.getZ(), 80, 0.8, 1.5, 0.8, 0.1);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0f, 0.4f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(24))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.troll.stone").withStyle(ChatFormatting.GRAY), true);
        }
        this.hurtServer(level, this.damageSources().genericKill(), Float.MAX_VALUE);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) this.burnedTicks = 200;
        if (source.is(DamageTypeTags.IS_FALL)) amount *= 0.5f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) this.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.0f, 0.5f);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return LegendRegistry.TROLL_ROAR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
    }
}
