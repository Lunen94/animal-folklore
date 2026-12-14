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
import java.util.List;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biomes;

/**
 * 키키모라 (슬라브) — 닭부리 얼굴에 가는 몸, 실을 잣는 여자 정령. 일반급, 체력 16. 사는 곳에 따라 성격이 다르다.
 * <ul>
 *   <li><b>늪</b>(늪·맹그로브 늪): 적대. 엉킨 실을 감아 붙잡는다 — 맞으면 속박 2초.</li>
 *   <li><b>마을</b>: 우호. 주민 곁을 서성이다가 아기 주민을 보면 빵을 던져 주고(1분에 한 번),
 *       가까운 닭 두 마리를 짝지어 준다(2분에 한 번).</li>
 * </ul>
 * 드롭: 엉킨 삼실.
 */
public class KikimoraEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_SWAMP = SynchedEntityData.defineId(KikimoraEntity.class, EntityDataSerializers.BOOLEAN);
    private int breadCooldown = 200, henCooldown = 400;

    public KikimoraEntity(EntityType<? extends KikimoraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    public static boolean isSwamp(LevelReader level, BlockPos pos) {
        var b = level.getBiome(pos);
        return b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SWAMP, true);
    }

    public boolean isSwampKind() {
        return this.entityData.get(DATA_SWAMP);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.entityData.set(DATA_SWAMP, isSwamp(level, this.blockPosition()));
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> this.isSwampKind()));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.isSwampKind()) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) this.discard();
            return;
        }
        if (--this.breadCooldown <= 0) {
            this.breadCooldown = 1200;
            List<Villager> kids = level.getEntitiesOfClass(Villager.class, this.getBoundingBox().inflate(8.0), Villager::isBaby);
            if (!kids.isEmpty()) {
                Villager kid = kids.getFirst();
                ItemEntity bread = new ItemEntity(level, this.getX(), this.getEyeY() - 0.3, this.getZ(), new ItemStack(Items.BREAD));
                Vec3 to = kid.position().subtract(this.position()).normalize().scale(0.3);
                bread.setDeltaMovement(to.x, 0.25, to.z);
                bread.setDefaultPickUpDelay();
                level.addFreshEntity(bread);
                this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            } else {
                this.breadCooldown = 200;
            }
        }
        if (--this.henCooldown <= 0) {
            this.henCooldown = 2400;
            List<Chicken> hens = level.getEntitiesOfClass(Chicken.class, this.getBoundingBox().inflate(8.0), c -> c.getAge() == 0 && c.canFallInLove());
            if (hens.size() >= 2) {
                hens.get(0).setInLove(null);
                hens.get(1).setInLove(null);
            } else {
                this.henCooldown = 400;
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) {
            l.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), this);
            level.sendParticles(ParticleTypes.ITEM_COBWEB, l.getX(), l.getY() + 0.8, l.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
        }
        return hit;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        // 늪 키키모라는 바닐라 규칙, 집 키키모라도 128블록 넘게 멀어지면 사라진다 (안 사라지면 계속 쌓였다)
        return this.isSwampKind() || distance > 128 * 128;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Swamp", this.isSwampKind());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_SWAMP, in.getBooleanOr("Swamp", true));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }
}
