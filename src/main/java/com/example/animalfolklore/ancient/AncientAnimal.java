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
 * 땅에서 기르는 멸종 동물 (글립토돈 …): 소·돼지처럼 먹이로 꾀고 번식시키고, 잡으면 고기·재료를 준다.
 * 종류별 값은 {@link AncientKind}.
 */
public class AncientAnimal extends Animal {
    public AncientAnimal(EntityType<? extends AncientAnimal> type, Level level) {
        super(type, level);
    }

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
            default -> null;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (this.kind()) {
            case GLYPTODON -> SoundEvents.TURTLE_HURT;
            default -> SoundEvents.HORSE_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (this.kind()) {
            case GLYPTODON -> SoundEvents.TURTLE_DEATH;
            default -> SoundEvents.HORSE_DEATH;
        };
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (this.kind() == AncientKind.GLYPTODON ? 0.6f : 1.0f);
    }
}
