package com.example.animalfolklore.ancient;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 땅에서 기르는 멸종 동물 (글립토돈·매머드·오록스·엔텔로돈·큰뿔사슴 …): 소·돼지처럼 먹이로 꾀고 번식시키고, 잡으면 고기·재료를 준다.
 * 매머드·오록스·엔텔로돈은 때리면 맞서 싸우고, 나머지는 달아난다. 도도는 5~10분마다 알을 낳는다.
 * 종류별 값은 {@link AncientKind}.
 */
public class AncientAnimal extends Animal {
    /** 도도가 다음 알을 낳기까지 (틱). */
    private int eggTime = 6000 + (int) (Math.random() * 6000);

    public AncientAnimal(EntityType<? extends AncientAnimal> type, Level level) {
        super(type, level);
    }

    private int tuskCd = 80, tuskWind;

    public AncientKind kind() {
        return AncientKind.of(this.getType());
    }

    public static AttributeSupplier.Builder attributes(AncientKind k) {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, k.health).add(Attributes.MOVEMENT_SPEED, k.speed)
                .add(Attributes.ARMOR, k.armor).add(Attributes.ATTACK_DAMAGE, Math.max(1.0, k.attack)).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        AncientKind k = this.kind();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (k.fightsBack) {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        } else {
            this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        }
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, k.food, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // 매머드: 상아 쓸기 (약패턴 6초) — 머리를 숙였다가 앞을 쓸어 크게 밀침
        if (this.kind() == AncientKind.MAMMOTH && this.level() instanceof net.minecraft.server.level.ServerLevel sl && this.getTarget() != null && this.getTarget().isAlive()) {
            var t = this.getTarget();
            if (this.tuskWind > 0) {
                if (--this.tuskWind == 0 && this.distanceToSqr(t) < 5 * 5 && com.example.animalfolklore.combat.Patterns.hitWeak(sl, this, t)) {
                    t.knockback(1.8, this.getX() - t.getX(), this.getZ() - t.getZ());
                    t.hurtMarked = true;
                }
            } else if (--this.tuskCd <= 0 && this.distanceToSqr(t) < 4.5 * 4.5) {
                this.tuskCd = 120;
                this.tuskWind = 14;
                this.playSound(SoundEvents.RAVAGER_ROAR, 1.0f, 0.8f);
            }
        }
        if (this.kind() == AncientKind.DODO && this.level() instanceof net.minecraft.server.level.ServerLevel level && this.isAlive() && !this.isBaby() && --this.eggTime <= 0) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0f, (this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 0.8f);
            this.spawnAtLocation(level, new ItemStack(AncientRegistry.DODO_EGG.get()));
            this.eggTime = 6000 + this.random.nextInt(6000);
        }
    }

    /** 매머드: 코와 상아로 휘둘러 창만큼 멀리 닿는다 (보통 근접보다 1.5블록 더). */
    @Override
    public boolean isWithinMeleeAttackRange(net.minecraft.world.entity.LivingEntity target) {
        if (this.kind() != AncientKind.MAMMOTH) return super.isWithinMeleeAttackRange(target);
        return this.getBoundingBox().inflate(2.33, 0.0, 2.33).intersects(target.getBoundingBox());
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return this.kind().food.test(stack);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Entity baby = this.getType().create(level, EntitySpawnReason.BREEDING);
        return baby instanceof AgeableMob a ? a : null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return switch (this.kind()) {
            case GLYPTODON -> SoundEvents.TURTLE_AMBIENT_LAND;
            case MAMMOTH -> SoundEvents.RAVAGER_AMBIENT;
            case AUROCHS -> SoundEvents.COW_AMBIENT;
            case ENTELODON -> SoundEvents.HOGLIN_AMBIENT;
            case IRISH_ELK -> this.random.nextInt(3) == 0 ? SoundEvents.HORSE_AMBIENT : null;
            case MOA -> SoundEvents.PARROT_AMBIENT;
            case DODO -> SoundEvents.CHICKEN_AMBIENT;
            default -> null;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (this.kind()) {
            case GLYPTODON -> SoundEvents.TURTLE_HURT;
            case MAMMOTH -> SoundEvents.RAVAGER_HURT;
            case AUROCHS -> SoundEvents.COW_HURT;
            case ENTELODON -> SoundEvents.HOGLIN_HURT;
            case MOA -> SoundEvents.PARROT_HURT;
            case DODO -> SoundEvents.CHICKEN_HURT;
            default -> SoundEvents.HORSE_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (this.kind()) {
            case GLYPTODON -> SoundEvents.TURTLE_DEATH;
            case MAMMOTH -> SoundEvents.RAVAGER_DEATH;
            case AUROCHS -> SoundEvents.COW_DEATH;
            case ENTELODON -> SoundEvents.HOGLIN_DEATH;
            case MOA -> SoundEvents.PARROT_DEATH;
            case DODO -> SoundEvents.CHICKEN_DEATH;
            default -> SoundEvents.HORSE_DEATH;
        };
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * switch (this.kind()) {
            case GLYPTODON -> 0.6f;
            case MAMMOTH -> 0.7f;
            case AUROCHS, IRISH_ELK -> 0.8f;
            case ENTELODON -> 1.15f;
            case MOA -> 0.45f;
            case DODO -> 0.6f;
            default -> 1.0f;
        };
    }
}
