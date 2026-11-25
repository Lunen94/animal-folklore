package com.example.animalfolklore.nightfolk;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 그슨새 (제주 설화) — 비 오는 날 밤, 짚으로 엮은 주젱이(비옷)를 뒤집어쓴 모습으로 나타나
 * 사람에게 주젱이를 씌워 홀린다는 요괴. 일반급 적대.
 * <ul>
 *   <li><b>비 올 때만</b> 나온다. 비가 그치면 5초 뒤 젖은 짚만 남기고 사라진다 (이름표 등으로 붙잡아 두면 남음).</li>
 *   <li><b>어느새 뒤에</b>: 노리는 사람이 자기를 보고 있지 않으면 6~20블록 거리에서 그 사람 등 뒤 2블록으로 스르륵 옮겨 온다 (5초에 한 번).</li>
 *   <li><b>주젱이 씌우기</b>: 등 뒤에서 덮치면 눈가림 2초 + 속박 2초 (앞에서 맞으면 그냥 할퀴기).</li>
 * </ul>
 */
public class GusnsaeEntity extends Monster {
    private int blinkCooldown = 60;
    private int dryTicks;

    public GusnsaeEntity(EntityType<? extends GusnsaeEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** target 이 이쪽을 보고 있지 않은가 (시선과 이쪽 방향의 사잇각이 60도 넘게 벌어짐). */
    private boolean unseenBy(LivingEntity target) {
        Vec3 look = target.getViewVector(1.0f).multiply(1, 0, 1).normalize();
        Vec3 to = this.position().subtract(target.position()).multiply(1, 0, 1).normalize();
        return look.dot(to) < 0.5;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;

        if (this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.DRIPPING_WATER, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0.35, 0.3, 0.35, 0);
        }
        // 비가 그치면 사라진다
        if (!level.isRaining() && !this.isPersistenceRequired()) {
            if (++this.dryTicks > 100) {
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.8, this.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                this.spawnAtLocation(level, NightfolkRegistry.WET_STRAW.get().getDefaultInstance());
                this.discard();
                return;
            }
        } else {
            this.dryTicks = 0;
        }

        LivingEntity target = this.getTarget();
        if (--this.blinkCooldown > 0 || target == null || !target.isAlive()) return;
        double d = this.distanceToSqr(target);
        if (d < 6 * 6 || d > 20 * 20 || !this.unseenBy(target)) return;
        // 등 뒤 2블록, 땅 위 빈 곳으로
        Vec3 back = target.getViewVector(1.0f).multiply(1, 0, 1).normalize().scale(-2.0);
        BlockPos spot = BlockPos.containing(target.getX() + back.x, target.getY(), target.getZ() + back.z);
        for (int dy = 1; dy >= -2; dy--) {
            BlockPos p = spot.above(dy);
            if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
                    && level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p)))) {
                level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 20, 0.3, 0.5, 0.3, 0.1);
                this.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                this.getNavigation().stop();
                level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.GUSNSAE_WHISPER.get(), SoundSource.HOSTILE, 1.0f, 0.9f + this.random.nextFloat() * 0.2f);
                break;
            }
        }
        this.blinkCooldown = 100;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean behind = target instanceof LivingEntity t && this.unseenBy(t);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && behind && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModEffects.BLINDFOLD, 40, 0), this);
            living.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0), this);
            if (living instanceof ServerPlayer p) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.gusnsae.cover").withStyle(ChatFormatting.DARK_AQUA), true);
            }
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return NightfolkRegistry.GUSNSAE_WHISPER.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GRASS_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HAY_BLOCK_BREAK;
    }
}
