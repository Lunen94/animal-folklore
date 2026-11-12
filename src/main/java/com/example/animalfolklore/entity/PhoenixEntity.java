package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 불사조 (서양 설화) - 죽어도 자신의 재에서 다시 태어나는 불새.
 * <ul>
 *   <li>사바나 고원·악지에 드물게 나타난다. 불사조 먹이(달콤한 열매·발광 열매·꿀)를 먹이면 1/3 확률로 길들여진다. 길들인 뒤에 먹이면 체력 10 회복.</li>
 *   <li>길들이면 주인을 따라 날아다니고, 맨손 우클릭으로 앉히거나 일으킨다.</li>
 *   <li>주인을 공격한 자, 주인이 공격한 상대를 할퀴어 불을 붙인다.</li>
 *   <li><b>환생</b>: 쓰러지면 불꽃과 함께 그 자리에서 다시 태어난다 (5분에 한 번).</li>
 *   <li><b>주인 부활</b>: 근처에서 주인이 죽으면 자기 환생을 대신 써서 주인을 살린다 ({@link PhoenixEvents}).</li>
 *   <li>환생 대기 중에 또 쓰러지면 <b>불사조의 재</b>를 남긴다. 재를 쓰면 다시 태어난다.</li>
 *   <li>길들인 불사조는 가끔 <b>불사조 깃털</b>을 떨어뜨린다.</li>
 * </ul>
 */
public class PhoenixEntity extends TamableAnimal {
    public static final int REBIRTH_COOLDOWN = 6000;          // 5분
    private static final int FEATHER_MIN = 6000;              // 5~10분마다 깃털
    private static final int FEATHER_RANGE = 6000;
    public static final String ASHES_OWNER_KEY = "PhoenixOwner";

    private int rebirthCooldown;
    private int featherTime;

    public PhoenixEntity(EntityType<? extends PhoenixEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.featherTime = FEATHER_MIN + this.random.nextInt(FEATHER_RANGE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2, 6.0f, 2.0f));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    // ------------------------------------------------------------------ 상태

    public boolean isFlying() {
        return !this.onGround();
    }

    public boolean canRevive() {
        return this.rebirthCooldown <= 0;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("RebirthCooldown", this.rebirthCooldown);
        output.putInt("FeatherTime", this.featherTime);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.rebirthCooldown = input.getIntOr("RebirthCooldown", 0);
        this.featherTime = input.getIntOr("FeatherTime", FEATHER_MIN);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.resetFallDistance(); // 새는 떨어져도 다치지 않는다
        Vec3 motion = this.getDeltaMovement();
        if (!this.onGround() && motion.y < 0.0) {
            this.setDeltaMovement(motion.multiply(1.0, 0.6, 1.0)); // 천천히 활강
        }
        if (this.level().isClientSide()) {
            // 꼬리에서 불티가 흩날린다
            if (this.random.nextInt(this.isFlying() ? 2 : 6) == 0) {
                this.level().addParticle(ParticleTypes.FLAME,
                        this.getRandomX(0.6), this.getY() + 0.3 + this.random.nextDouble() * 0.5, this.getRandomZ(0.6),
                        0.0, 0.01, 0.0);
            }
            return;
        }
        if (this.rebirthCooldown > 0) {
            this.rebirthCooldown--;
        }
        if (this.isTame() && --this.featherTime <= 0 && this.level() instanceof ServerLevel serverLevel) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.PHOENIX_FEATHER.get()));
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0f, 1.4f);
            this.featherTime = FEATHER_MIN + this.random.nextInt(FEATHER_RANGE);
        }
    }

    // ------------------------------------------------------------------ 길들이기 · 앉기

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isTame() && stack.is(ModItems.PHOENIX_TREAT.get()) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide()) {
                this.usePlayerItem(player, hand, stack);
                this.heal(10.0f);
                this.playSound(SoundEvents.PARROT_EAT, 1.0f, 0.8f);
            }
            return InteractionResult.SUCCESS;
        }
        if (!this.isTame() && stack.is(ModItems.PHOENIX_TREAT.get())) {
            if (!this.level().isClientSide()) {
                this.usePlayerItem(player, hand, stack);
                if (this.random.nextInt(3) == 0) {
                    this.tame(player);
                    this.navigation.stop();
                    this.setTarget(null);
                    this.setOrderedToSit(true);
                    this.level().broadcastEntityEvent(this, (byte) 7); // 하트
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6); // 연기
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (this.isTame() && this.isOwnedBy(player) && stack.isEmpty()) {
            if (!this.level().isClientSide()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.navigation.stop();
                this.setTarget(null);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false; // 번식하지 않는다 (불사조는 단 하나뿐)
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    // ------------------------------------------------------------------ 전투 · 환생

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            target.igniteForSeconds(4.0f);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (amount >= this.getHealth() && this.canRevive() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.rebirth(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 불꽃 속에서 다시 태어난다. 주변의 적에게 불을 붙이고 밀어낸다. */
    public void rebirth(ServerLevel level) {
        this.setHealth(this.getMaxHealth());
        this.rebirthCooldown = REBIRTH_COOLDOWN;
        this.invulnerableTime = 40;
        this.clearFire();
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 80, 0.6, 0.8, 0.6, 0.15);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.5, 0.5, 0.5, 0.0);
        this.playSound(SoundEvents.TOTEM_USE, 1.0f, 1.4f);
        for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0),
                e -> e != this && e.isAlive() && !(e instanceof Player p && this.isOwnedBy(p)) && !(e instanceof PhoenixEntity))) {
            nearby.igniteForSeconds(5.0f);
            Vec3 push = nearby.position().subtract(this.position()).normalize().scale(0.8);
            nearby.push(push.x, 0.3, push.z);
        }
    }

    /** 주인을 대신 살리고 환생 대기에 들어간다. */
    public void sacrificeFor(ServerLevel level, LivingEntity owner) {
        this.rebirthCooldown = REBIRTH_COOLDOWN;
        this.setPos(owner.getX(), owner.getY() + 1.5, owner.getZ());
        level.sendParticles(ParticleTypes.FLAME, owner.getX(), owner.getY() + 1.0, owner.getZ(), 100, 0.5, 1.0, 0.5, 0.2);
        this.playSound(SoundEvents.TOTEM_USE, 1.0f, 1.2f);
    }

    /** 환생 대기 중에 쓰러졌다: 불사조의 재를 남긴다. 주인이 있으면 재에 주인을 기억해 둔다. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel serverLevel) {
            ItemStack ashes = new ItemStack(ModItems.PHOENIX_ASHES.get());
            if (this.getOwnerReference() != null) {
                CompoundTag tag = new CompoundTag();
                tag.putString(ASHES_OWNER_KEY, this.getOwnerReference().getUUID().toString());
                ashes.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
            this.spawnAtLocation(serverLevel, ashes);
        }
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
    }
}
