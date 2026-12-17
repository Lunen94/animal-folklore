package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * 드라우그 (북유럽 설화): 바다에 빠져 죽은 바이킹이 얼어붙은 채 되살아난 시체. 현무 쪽 상급 엘리트.
 * <ul>
 *   <li>양손 도끼로 번갈아 내리찍는다. 피해가 <b>냉기</b>(animalfolklore:frost)이고, 맞으면 느려짐 II 2초와 서리가 낀다.</li>
 *   <li>냉기 피해·얼어붙음에 면역.</li>
 *   <li>체력이 60% 아래로 떨어지면 <b>분노</b>: 덩치 1.2배, 공격 1.2배, 방어 0.8배 (한 번만, 저장된다).</li>
 * </ul>
 */
public class DraugrEntity extends Monster {
    public static final ResourceKey<DamageType> FROST_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("frost"));
    private static final Identifier RAGE = AnimalFolklore.id("draugr_rage");
    private static final float RAGE_AT = 0.6f;
    private static final EntityDataAccessor<Boolean> DATA_RAGE = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LEFT_SWING = SynchedEntityData.defineId(DraugrEntity.class, EntityDataSerializers.BOOLEAN);

    public DraugrEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 24.0)
                .add(Attributes.ARMOR_TOUGHNESS, 11.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 52.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RAGE, false);
        builder.define(DATA_LEFT_SWING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public boolean isEnraged() {
        return this.entityData.get(DATA_RAGE);
    }

    /** 이번 내려찍기가 왼손 도끼인가 (번갈아 휘두른다). */
    public boolean isLeftSwing() {
        return this.entityData.get(DATA_LEFT_SWING);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.entityData.set(DATA_LEFT_SWING, !this.isLeftSwing());
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        DamageSource frost = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(FROST_DAMAGE), this);
        boolean hit = target.hurtServer(level, frost, damage);
        if (hit) {
            this.setLastHurtMob(target);
            this.playSound(SoundEvents.GLASS_BREAK, 0.8f, 0.6f + this.random.nextFloat() * 0.2f);
            if (target instanceof LivingEntity living) {
                living.knockback(0.4, this.getX() - living.getX(), this.getZ() - living.getZ());
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), this);
                if (living.canFreeze()) {
                    living.setTicksFrozen(Math.min(living.getTicksFrozen() + 50, 160));
                }
            }
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.6), target.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            return false; // 얼어붙은 시체라 냉기가 듣지 않는다
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && !this.isEnraged() && this.isAlive() && this.getHealth() < this.getMaxHealth() * RAGE_AT) {
            this.enrage(level);
        }
        return hurt;
    }

    private void enrage(ServerLevel level) {
        this.entityData.set(DATA_RAGE, true);
        addRage(this.getAttribute(Attributes.SCALE), 0.2);
        addRage(this.getAttribute(Attributes.ATTACK_DAMAGE), 0.2);
        addRage(this.getAttribute(Attributes.ARMOR), -0.2);
        this.playSound(SoundEvents.RAVAGER_ROAR, 1.6f, 0.75f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                this.getX(), this.getY(1.0), this.getZ(), 40, 0.6, 0.6, 0.6, 0.15);
        level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(0.5), this.getZ(), 30, 0.8, 1.0, 0.8, 0.08);
    }

    private static void addRage(@Nullable AttributeInstance attribute, double amount) {
        if (attribute != null && !attribute.hasModifier(RAGE)) {
            attribute.addPermanentModifier(new AttributeModifier(RAGE, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.random.nextInt(this.isEnraged() ? 3 : 8) == 0) {
            this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, -0.02, 0.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Enraged", this.isEnraged());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_RAGE, input.getBooleanOr("Enraged", false)); // 능력치 변경은 속성 저장에 함께 남는다
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (this.isEnraged() ? 0.55f : 0.65f);
    }
}
