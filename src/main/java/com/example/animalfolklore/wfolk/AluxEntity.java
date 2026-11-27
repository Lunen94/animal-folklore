package com.example.animalfolklore.wfolk;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import java.util.UUID;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 알룩스 (마야) — 밭과 숲을 지키는, 흙으로 빚은 아이만 한 정령. 일반급 중립, 체력 10.
 * 평소에는 거의 보이지 않는다(5블록 안에 사람이 없으면 투명, 가끔 흙먼지만 인다). 해코지하지 않으면 건드리지 않는다.
 * 12블록 안에서 누가 작물을 부수면 그 사람을 2분 동안 따라다니며 장난친다(4초마다 구속 1초 + 웃음소리, 피해는 없음).
 * 맞으면 그때는 진짜로 덤빈다. 드롭: 알룩스의 흙 인형 조각.
 */
public class AluxEntity extends PathfinderMob {
    private @Nullable UUID prankee;
    private int prankTicks;

    public AluxEntity(EntityType<? extends AluxEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public static void onCropBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getState().is(BlockTags.CROPS)) return;
        Player p = event.getPlayer();
        if (p == null || p.isCreative()) return;
        for (AluxEntity a : level.getEntitiesOfClass(AluxEntity.class, new net.minecraft.world.phys.AABB(event.getPos()).inflate(12.0))) {
            a.prankee = p.getUUID();
            a.prankTicks = 2400;
            Kfolk.tell(p, "alux.prank", ChatFormatting.DARK_GREEN);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 10 == 0) {
            boolean seen = this.getTarget() != null || level.getNearestPlayer(this, 5.0) != null;
            if (this.isInvisible() == seen) this.setInvisible(!seen);
            if (!seen && this.random.nextInt(4) == 0) level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.4, this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
        }
        if (this.prankTicks <= 0 || this.prankee == null || this.getTarget() != null) return;
        this.prankTicks--;
        Player p = level.getPlayerByUUID(this.prankee);
        if (p == null || p.distanceToSqr(this) > 32 * 32) { this.prankTicks = 0; return; }
        if (this.distanceToSqr(p) > 3 * 3) this.getNavigation().moveTo(p, 1.2);
        if (this.prankTicks % 80 == 0) {
            p.addEffect(new MobEffectInstance(ModEffects.BINDING, 20, 0), this);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 1.0f, 1.8f);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ROOTED_DIRT_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DECORATED_POT_SHATTER;
    }
}
