package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * 불사조 (서양 설화) - 죽어도 자신의 재에서 다시 태어나는 불새.
 * <ul>
 *   <li>사바나 고원·악지에 드물게 나타난다. 불사의 환단(달콤한 열매·발광 열매·꿀)를 먹이면 1/3 확률로 길들여진다. 길들인 뒤에 먹이면 체력 10 회복.</li>
 *   <li>길들이면 주인을 따라 날아다니고, 맨손 우클릭으로 앉히거나 일으킨다.</li>
 *   <li>주인을 공격한 자, 주인이 공격한 상대를 할퀴어 불을 붙인다.</li>
 *   <li><b>환생</b>: 쓰러지면 불꽃과 함께 그 자리에서 다시 태어난다 (5분에 한 번).</li>
 *   <li><b>주인 부활</b>: 근처에서 주인이 죽으면 자기 환생을 대신 써서 주인을 살린다 ({@link PhoenixEvents}).</li>
 *   <li>환생 대기 중에 또 쓰러지면 <b>불사조의 재</b>를 남긴다. 재를 쓰면 다시 태어난다.</li>
 *   <li>길들인 불사조는 가끔 <b>불사조 깃털</b>을 떨어뜨린다.</li>
 *   <li><b>진 각성</b>: 길들인 불사조에게 <b>불의 정수</b>를 먹이면 3초 동안 불꽃 속으로 날아올라 각성한다.
 *       사람을 태울 만큼 커지고(앵무새 크기 → 2배), 체력 80·공격력 10·방어 6, 환생 대기 2분, 멀리 있는 적에게 <b>불꽃 숨결</b>,
 *       곁에 있는 주인에게 <b>화염 저항</b>을 준다. 각성한 불사조에게 다시 먹이면 체력과 환생이 모두 회복된다.</li>
 *   <li><b>타고 날기</b>: 각성한 불사조는 주인을 태운다 (맨손 우클릭). 바라보는 방향으로 날고(W),
 *       위를 보면 오르고 아래를 보면 내려간다. 달리기로 가속, 웅크리기로 내린다.
 *       탄 동안과 내린 직후엔 느린 낙하가 걸려 떨어져도 다치지 않는다.</li>
 * </ul>
 */
public class PhoenixEntity extends TamableAnimal {
    public static final int REBIRTH_COOLDOWN = 6000;          // 5분
    public static final int AWAKENED_REBIRTH_COOLDOWN = 2400; // 각성 후 2분
    private static final int AWAKENING_TIME = 60;             // 각성 연출 3초
    public static final double BASE_SCALE = 0.7;
    public static final double AWAKENED_SCALE = 2.0;          // 사람을 태울 수 있는 크기
    private static final int BREATH_COOLDOWN = 120;   // 약패턴 6초
    private static final double BREATH_RANGE = 12.0;
    private static final EntityDataAccessor<Boolean> DATA_AWAKENED =
            SynchedEntityData.defineId(PhoenixEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int FEATHER_MIN = 6000;              // 5~10분마다 깃털
    private static final int FEATHER_RANGE = 6000;
    public static final String ASHES_OWNER_KEY = "PhoenixOwner";

    private int rebirthCooldown;
    private int featherTime;
    private int awakeningTicks;
    private int breathCooldown;

    public PhoenixEntity(EntityType<? extends PhoenixEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        this.featherTime = FEATHER_MIN + this.random.nextInt(FEATHER_RANGE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.SCALE, BASE_SCALE); // 처음엔 앵무새만 하다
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

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AWAKENED, false);
    }

    public boolean isAwakened() {
        return this.entityData.get(DATA_AWAKENED);
    }

    public boolean isAwakening() {
        return this.awakeningTicks > 0;
    }

    @Override
    protected boolean isImmobile() {
        return this.isAwakening() || super.isImmobile();
    }

    /** 각성 연출 중이거나 주인을 태우고 있으면 공중에 떠 있는다 (비행 이동 제어가 중력을 다시 켜는 것을 막는다). */
    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || this.isAwakening() || this.getRider() != null;
    }

    // ------------------------------------------------------------------ 타고 날기

    private @Nullable Player getRider() {
        if (this.isAwakened() && this.isTame() && this.getFirstPassenger() instanceof Player player && this.isOwnedBy(player)) {
            return player;
        }
        return null;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        Player rider = this.getRider();
        return rider != null ? rider : super.getControllingPassenger();
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(player.getXRot() * 0.5f);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    /** 앞(W): 바라보는 방향(위아래 포함)으로, 뒤(S): 천천히 후진, A/D: 옆으로. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float strafe = player.xxa * 0.6f;
        float up = 0.0f;
        float forward = 0.0f;
        if (player.zza != 0.0f) {
            float pitch = player.getXRot() * Mth.DEG_TO_RAD;
            forward = Mth.cos(pitch);
            up = -Mth.sin(pitch);
            if (player.zza < 0.0f) {
                forward *= -0.4f;
                up *= -0.4f;
            }
        }
        return new Vec3(strafe, up, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 0.08f; // 0.8 -> 초당 약 14블록
        return player.isSprinting() ? speed * 1.6f : speed;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.getRider() != null) {
            this.travelFlying(input, this.getSpeed());
            return;
        }
        super.travel(input);
    }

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
        output.putBoolean("Awakened", this.isAwakened());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.rebirthCooldown = input.getIntOr("RebirthCooldown", 0);
        this.featherTime = input.getIntOr("FeatherTime", FEATHER_MIN);
        this.entityData.set(DATA_AWAKENED, input.getBooleanOr("Awakened", false)); // 능력치·크기는 속성에 저장돼 있다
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
            if (this.isAwakened() && this.random.nextInt(2) == 0) {
                // 각성: 날개 끝까지 불꽃이 피어오른다
                this.level().addParticle(this.random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME,
                        this.getRandomX(2.0), this.getY() + this.random.nextDouble() * this.getBbHeight(), this.getRandomZ(2.0),
                        0.0, 0.03, 0.0);
            }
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
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.isAwakening()) {
                this.tickAwakening(serverLevel);
            } else if (this.isAwakened()) {
                this.tickAwakenedPowers(serverLevel);
            }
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
        if (this.isTame() && this.isOwnedBy(player) && stack.is(ModItems.FIRE_ESSENCE.get()) && !this.isAwakening()) {
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.usePlayerItem(player, hand, stack);
                if (this.isAwakened()) {
                    // 불을 먹고 기운을 되찾는다: 체력 회복 + 환생 준비 완료
                    this.setHealth(this.getMaxHealth());
                    this.rebirthCooldown = 0;
                    serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 60, 0.8, 0.8, 0.8, 0.08);
                    this.playSound(SoundEvents.BLAZE_SHOOT, 1.0f, 0.7f);
                } else {
                    this.startAwakening();
                }
            }
            return InteractionResult.SUCCESS;
        }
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
        if (this.isAwakened() && this.isTame() && this.isOwnedBy(player) && stack.isEmpty()
                && !player.isSecondaryUseActive() && !this.isVehicle() && !this.isAwakening()) {
            if (!this.level().isClientSide()) {
                this.setOrderedToSit(false);
                this.setInSittingPose(false);
                this.navigation.stop();
                this.setTarget(null);
                player.startRiding(this);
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
        if (this.isAwakening() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (amount >= this.getHealth() && this.canRevive() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.rebirth(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    /** 불꽃 속에서 다시 태어난다. 주변의 적에게 불을 붙이고 밀어낸다. */
    public void rebirth(ServerLevel level) {
        this.setHealth(this.getMaxHealth());
        this.rebirthCooldown = this.rebirthCooldownLength();
        this.invulnerableTime = 40;
        this.clearFire();
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 80, 0.6, 0.8, 0.6, 0.15);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5, this.getZ(), 12, 0.5, 0.5, 0.5, 0.0);
        this.playSound(SoundEvents.TOTEM_USE, 1.0f, 1.4f);
        boolean awakened = this.isAwakened();
        for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(awakened ? 5.0 : 3.0),
                e -> e != this && e.isAlive() && !(e instanceof Player p && this.isOwnedBy(p)) && !(e instanceof PhoenixEntity)
                        && !(e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwner() == this.getOwner() && this.getOwner() != null))) {
            nearby.igniteForSeconds(5.0f);
            if (awakened) {
                nearby.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));
            }
            Vec3 push = nearby.position().subtract(this.position()).normalize().scale(0.8);
            nearby.push(push.x, 0.3, push.z);
        }
    }

    /** 주인을 대신 살리고 환생 대기에 들어간다. */
    public void sacrificeFor(ServerLevel level, LivingEntity owner) {
        this.rebirthCooldown = this.rebirthCooldownLength();
        this.setPos(owner.getX(), owner.getY() + 1.5, owner.getZ());
        level.sendParticles(ParticleTypes.FLAME, owner.getX(), owner.getY() + 1.0, owner.getZ(), 100, 0.5, 1.0, 0.5, 0.2);
        this.playSound(SoundEvents.TOTEM_USE, 1.0f, 1.2f);
    }

    /**
     * 환생 대기 중에 쓰러지면 불사조의 재를 남긴다 (data/animalfolklore/loot_table/entities/phoenix.json,
     * JER 같은 드롭 보기 모드에도 그대로 나온다). 재에 주인을 새기는 일은 {@link PhoenixEvents#onLivingDrops}.
     */
    public java.util.@Nullable UUID getOwnerUuid() {
        return this.getOwnerReference() != null ? this.getOwnerReference().getUUID() : null;
    }

    private int rebirthCooldownLength() {
        return this.isAwakened() ? AWAKENED_REBIRTH_COOLDOWN : REBIRTH_COOLDOWN;
    }

    // ------------------------------------------------------------------ 진 각성

    private void startAwakening() {
        this.awakeningTicks = AWAKENING_TIME;
        this.setOrderedToSit(false);
        this.navigation.stop();
        this.setTarget(null);
        this.playSound(SoundEvents.BLAZE_AMBIENT, 2.0f, 0.5f);
    }

    /** 불꽃 기둥 속에서 천천히 떠오르며 불길이 점점 거세진다. 마지막에 폭발하듯 각성. */
    private void tickAwakening(ServerLevel level) {
        this.awakeningTicks--;
        this.setDeltaMovement(0.0, 0.06, 0.0);
        float progress = 1.0f - this.awakeningTicks / (float) AWAKENING_TIME;
        double radius = 0.6 + progress * 1.8;
        for (int i = 0; i < 3; i++) {
            double angle = (this.tickCount * 0.5 + i * Math.PI * 2 / 3);
            level.sendParticles(ParticleTypes.FLAME,
                    this.getX() + Math.cos(angle) * radius, this.getY() + 0.5 + progress, this.getZ() + Math.sin(angle) * radius,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() - 0.5, this.getZ(), 4, 0.15, 0.6, 0.15, 0.02);
        if (this.awakeningTicks % 15 == 0) {
            this.playSound(SoundEvents.FIRECHARGE_USE, 1.5f, 0.6f + progress * 0.6f);
        }
        if (this.awakeningTicks <= 0) {
            this.finishAwakening(level);
        }
    }

    private void finishAwakening(ServerLevel level) {
        this.entityData.set(DATA_AWAKENED, true);
        setBase(Attributes.MAX_HEALTH, 120.0);
        setBase(Attributes.ATTACK_DAMAGE, 10.0);
        setBase(Attributes.ARMOR, 6.0);
        setBase(Attributes.ARMOR_TOUGHNESS, 1.0);
        setBase(Attributes.FLYING_SPEED, 0.8);
        setBase(Attributes.SCALE, AWAKENED_SCALE);
        this.setHealth(this.getMaxHealth());
        this.rebirthCooldown = 0;

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 250, 1.5, 1.5, 1.5, 0.35);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 1.0, this.getZ(), 40, 1.5, 1.0, 1.5, 0.0);
        this.playSound(SoundEvents.TOTEM_USE, 2.0f, 0.8f);
        this.playSound(SoundEvents.BLAZE_SHOOT, 2.0f, 0.5f);
        level.playSound(null, this.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.NEUTRAL, 1.5f, 1.4f);
        if (this.getOwner() instanceof ServerPlayer owner) {
            owner.sendSystemMessage(Component.translatable("message.animalfolklore.phoenix_awakened").withStyle(ChatFormatting.GOLD), true);
        }
    }

    private void setBase(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    /** 각성한 불사조: 멀리 있는 적에게 불꽃 숨결, 곁의 주인에게 화염 저항. */
    private void tickAwakenedPowers(ServerLevel level) {
        if (this.breathCooldown > 0) {
            this.breathCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.breathCooldown <= 0) {
            double distance = this.distanceTo(target);
            if (distance > 3.0 && distance < BREATH_RANGE && this.hasLineOfSight(target)) {
                this.breathFire(level, target);
                this.breathCooldown = BREATH_COOLDOWN;
            }
        }
        Player rider = this.getRider();
        if (rider != null && this.tickCount % 20 == 0) {
            // 내려도 한동안 천천히 떨어진다
            rider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false, true));
        }
        if (this.tickCount % 40 == 0 && this.isTame() && this.getOwner() instanceof Player owner
                && owner.isAlive() && this.distanceToSqr(owner) < 16.0 * 16.0) {
            owner.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false, true));
        }
    }

    /** 블록에 불을 붙이지 않는 직선 불길: 마을의 초가 지붕을 태우지 않는다. */
    private void breathFire(ServerLevel level, LivingEntity target) {
        Vec3 from = this.getEyePosition();
        Vec3 to = target.getEyePosition();
        Vec3 step = to.subtract(from);
        int points = (int) (step.length() * 3);
        for (int i = 0; i <= points; i++) {
            Vec3 p = from.add(step.scale(i / (double) points));
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.01);
        }
        this.lookAt(target, 360.0f, 360.0f);
        this.playSound(SoundEvents.BLAZE_SHOOT, 1.0f, 0.9f);
        target.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));   // 약패턴: 기본 공격의 절반
        target.igniteForSeconds(3.0f);
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return com.example.animalfolklore.registry.ModSounds.PHOENIX_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.example.animalfolklore.registry.ModSounds.PHOENIX_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        // 앵무새만 할 땐 높게, 진 각성해 커지면 낮고 굵게
        return super.getVoicePitch() * (this.isAwakened() ? 0.8f : 1.1f);
    }
}
