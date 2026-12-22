package com.example.animalfolklore.pet;

import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.ParalysisEffect;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * 영혼 노리개에서 불려 나온 영물. 주인·단계는 노리개가 기억하고, 이 몸은 소환할 때마다 새로 만든다 (저장되지 않는다).
 * <ul>
 *   <li>새끼: 주인 어깨 위에 앉아 버프만. 조금 자람: 따라오며 버프.</li>
 *   <li>청년기: 따라다니며 싸운다 (주인을 친 것, 주인이 친 것, 주인을 노리는 적). 대형은 이때부터 탈 수 있다.</li>
 *   <li>성년기: 특수 기술 (30초마다).</li>
 * </ul>
 */
public class SpiritPetEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_STAGE = SynchedEntityData.defineId(SpiritPetEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CASTING = SynchedEntityData.defineId(SpiritPetEntity.class, EntityDataSerializers.BOOLEAN);
    /** 단계마다 크기 (성년기 = 1). */
    private static final float[] SCALE = {0.28f, 0.45f, 0.72f, 1.0f};
    private static final float[] HEALTH = {10, 30, 60, 100};
    private static final float[] DAMAGE = {0, 0, 6, 10};

    public final SpiritKind kind;
    private @Nullable UUID owner;
    private int attackCooldown, skillCooldown = 200, castTicks;

    public SpiritPetEntity(EntityType<? extends PathfinderMob> type, Level level, SpiritKind kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = 0;
        this.setPersistenceRequired();
        if (kind.mount == SpiritKind.Mount.FLY) this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FLYING_SPEED, 0.8)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STAGE, 0);
        builder.define(DATA_CASTING, false);
    }

    public int stage() {
        return this.entityData.get(DATA_STAGE);
    }

    public boolean isCasting() {
        return this.entityData.get(DATA_CASTING);
    }

    public @Nullable UUID owner() {
        return this.owner;
    }

    public @Nullable Player ownerPlayer() {
        return this.owner == null ? null : this.level().getPlayerByUUID(this.owner);
    }

    /** 소환할 때·자랄 때: 단계에 맞춰 크기·체력·힘을 맞춘다. */
    public void setup(UUID owner, int stage) {
        this.owner = owner;
        this.entityData.set(DATA_STAGE, stage);
        float k = this.kind.sturdiness;
        set(Attributes.SCALE, SCALE[stage]);
        set(Attributes.MAX_HEALTH, HEALTH[stage] * k);
        set(Attributes.ATTACK_DAMAGE, DAMAGE[stage] * (this.kind == SpiritKind.QILIN ? 1.2f : 1.0f));
        set(Attributes.MOVEMENT_SPEED, this.kind == SpiritKind.WHITE_TIGER ? 0.36 : 0.3);
        this.setHealth(this.getMaxHealth());
        this.refreshDimensions();
    }

    private void set(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var inst = this.getAttribute(a);
        if (inst != null) inst.setBaseValue(v);
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean shouldBeSaved() {
        return false;   // 몸은 저장하지 않는다 (노리개가 기억한다)
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isPassenger() && super.isPickable();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isPassenger() || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL)) return false;
        Entity src = source.getEntity();
        if (src != null && (src.getUUID().equals(this.owner) || src instanceof SpiritPetEntity || src instanceof Player)) return false;
        if ((this.kind == SpiritKind.VERMILION || this.kind == SpiritKind.HAETAE) && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) PetManager.onPetDied(level, this);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
    }

    // ------------------------------------------------------------------ 어깨 · 타기

    /** 새끼는 주인 어깨 위 (몸의 방향을 따라 오른쪽 어깨). */
    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getVehicle() instanceof Player p) {
            float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
            double side = 0.42, back = 0.0;
            double x = p.getX() - Math.cos(yaw) * side - Math.sin(yaw) * back;
            double z = p.getZ() - Math.sin(yaw) * side + Math.cos(yaw) * back;
            double y = p.getY() + p.getBbHeight() * (p.isCrouching() ? 0.72 : 0.8);
            this.setPos(x, y, z);
            this.setYRot(p.yBodyRot);
            this.yBodyRot = p.yBodyRot;
            this.setYHeadRot(p.getYHeadRot());
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.getUUID().equals(this.owner) && this.kind.large() && this.stage() >= 2 && !player.isSecondaryUseActive()
                && player.getItemInHand(hand).isEmpty() && !this.isVehicle()) {
            if (!this.level().isClientSide()) player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player p ? p : super.getControllingPassenger();
    }

    private boolean flyingRide() {
        return this.kind.mount == SpiritKind.Mount.FLY || this.kind.mount == SpiritKind.Mount.AIR
                || (this.kind.mount == SpiritKind.Mount.SWIM && this.isInWater());
    }

    @Override
    protected void tickRidden(Player player, Vec3 travel) {
        super.tickRidden(player, travel);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(player.getXRot() * 0.5f);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        if (this.kind.mount != SpiritKind.Mount.FLY) this.setNoGravity(this.flyingRide());
        this.resetFallDistance();
        if (this.kind.mount == SpiritKind.Mount.AIR && this.level() instanceof ServerLevel level && this.tickCount % 3 == 0 && !this.onGround()) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 2, 0.4, 0.05, 0.4, 0.01);
        }
    }

    /** 불사조와 같은 조작: 앞(W)은 바라보는 방향(위아래 포함)으로, 뒤(S)는 천천히 후진, A/D 옆으로. 땅 영물(백호)은 그냥 땅 위로. */
    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travel) {
        float strafe = player.xxa * 0.6f, up = 0.0f, forward = 0.0f;
        if (player.zza != 0.0f) {
            if (this.flyingRide()) {
                float pitch = player.getXRot() * Mth.DEG_TO_RAD;
                forward = Mth.cos(pitch);
                up = -Mth.sin(pitch);
            } else {
                forward = 1.0f;
            }
            if (player.zza < 0.0f) {
                forward *= -0.4f;
                up *= -0.4f;
            }
        }
        return new Vec3(strafe, up, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed;
        if (this.flyingRide()) {
            speed = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 0.08f * (this.kind == SpiritKind.AZURE_DRAGON ? 1.2f : 1.0f);
            if (this.kind.mount == SpiritKind.Mount.SWIM) speed *= 0.8f;
        } else {
            speed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.kind.mount == SpiritKind.Mount.SWIM ? 0.6f : 1.2f);
        }
        return player.isSprinting() ? speed * 1.6f : speed;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.getControllingPassenger() instanceof Player && this.flyingRide()) {
            this.travelFlying(input, this.getSpeed());
            return;
        }
        super.travel(input);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (this.kind.mount != SpiritKind.Mount.FLY) this.setNoGravity(false);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.tickCount % 6 == 0) {
                this.level().addParticle(new DustParticleOptions(this.kind.color, 0.8f), this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0, 0.02, 0);
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        Player owner = this.ownerPlayer();
        if (owner == null || !owner.isAlive() || owner.level() != level || owner.distanceToSqr(this) > 96 * 96) {
            this.discard();   // 주인이 없으면 노리개로 돌아간다
            return;
        }
        if (this.castTicks > 0 && --this.castTicks == 0) this.entityData.set(DATA_CASTING, false);
        if (this.isVehicle() || this.isPassenger()) return;
        int stage = this.stage();
        LivingEntity target = stage >= 2 ? this.findTarget(level, owner) : null;
        this.setTarget(target);
        if (target != null) {
            this.fight(level, owner, target);
        } else {
            this.follow(owner);
        }
    }

    private @Nullable LivingEntity findTarget(ServerLevel level, Player owner) {
        LivingEntity t = this.getTarget();
        if (valid(t, owner)) return t;
        LivingEntity a = owner.getLastHurtByMob();
        if (valid(a, owner)) return a;
        LivingEntity b = owner.getLastHurtMob();
        if (valid(b, owner) && owner.tickCount - owner.getLastHurtMobTimestamp() < 200) return b;
        for (Mob m : level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(12), m -> m instanceof Enemy && m.getTarget() == owner)) {
            if (valid(m, owner)) return m;
        }
        return null;
    }

    private boolean valid(@Nullable LivingEntity t, Player owner) {
        return t != null && t.isAlive() && t != this && t != owner && !(t instanceof Player) && !(t instanceof SpiritPetEntity)
                && t.distanceToSqr(owner) < 24 * 24;
    }

    private void follow(Player owner) {
        double d = this.distanceToSqr(owner);
        if (d > 20 * 20) {
            Vec3 p = owner.position().add(owner.getLookAngle().multiply(-1.5, 0, -1.5));
            this.teleportTo(p.x, owner.getY() + (this.kind.mount == SpiritKind.Mount.FLY ? 1.5 : 0), p.z);
            this.getNavigation().stop();
            return;
        }
        if (this.kind.mount == SpiritKind.Mount.FLY) {
            Vec3 goal = owner.position().add(owner.getLookAngle().multiply(-2.0, 0, -2.0)).add(0, 1.8 + Math.sin(this.tickCount * 0.08) * 0.3, 0);
            this.flyTowards(goal, d > 36 ? 0.45 : 0.18);
        } else if (d > 9) {
            this.getNavigation().moveTo(owner, d > 64 ? 1.4 : 1.0);
        } else {
            this.getNavigation().stop();
        }
        this.getLookControl().setLookAt(owner, 20, 20);
    }

    private void flyTowards(Vec3 goal, double speed) {
        Vec3 dir = goal.subtract(this.position());
        double len = dir.length();
        if (len < 0.3) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
            return;
        }
        Vec3 v = dir.scale(Math.min(speed, len) / len);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(v.scale(0.3)));
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
        float yaw = (float) (Mth.atan2(-dir.x, dir.z) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
    }

    // ------------------------------------------------------------------ 싸움

    private void fight(ServerLevel level, Player owner, LivingEntity target) {
        double d = this.distanceTo(target);
        this.getLookControl().setLookAt(target, 30, 30);
        boolean ranged = this.kind == SpiritKind.VERMILION || this.kind == SpiritKind.AZURE_DRAGON || this.kind == SpiritKind.BLACK_TORTOISE;
        if (this.kind.mount == SpiritKind.Mount.FLY) {
            Vec3 goal = target.position().add(0, 3.0, 0).add(this.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(5));
            this.flyTowards(goal, 0.4);
        } else if (!ranged || d > 9) {
            this.getNavigation().moveTo(target, 1.2);
        } else {
            this.getNavigation().stop();
        }
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.attackCooldown == 0) {
            if (ranged && d < 11) {
                this.breath(level, target);
                this.attackCooldown = 40;
            } else if (!ranged && d < 2.2 + this.getBbWidth()) {
                this.melee(level, target);
                this.attackCooldown = 20;
            } else if (this.kind == SpiritKind.WHITE_TIGER && d > 3 && d < 8 && this.onGround()) {
                Vec3 leap = target.position().subtract(this.position()).normalize();
                this.setDeltaMovement(leap.x * 0.9, 0.45, leap.z * 0.9);   // 덮치기
                this.attackCooldown = 10;
            }
        }
        if (this.stage() >= 3 && --this.skillCooldown <= 0) {
            this.skillCooldown = 600;
            this.special(level, owner, target);
        }
    }

    private float damage() {
        return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private void cast(int ticks) {
        this.castTicks = ticks;
        this.entityData.set(DATA_CASTING, true);
    }

    private void melee(ServerLevel level, LivingEntity target) {
        this.swing(InteractionHand.MAIN_HAND);
        this.cast(8);
        if (target.hurtServer(level, this.damageSources().mobAttack(this), this.damage())) {
            if (this.kind == SpiritKind.WHITE_TIGER) BleedingEffect.apply(target, 60, this.ownerPlayer());
            if (this.kind == SpiritKind.QILIN) target.knockback(1.0, this.getX() - target.getX(), this.getZ() - target.getZ());
            if (this.kind == SpiritKind.HAETAE) target.knockback(0.6, this.getX() - target.getX(), this.getZ() - target.getZ());
            if (this.kind == SpiritKind.BIFANG) target.igniteForSeconds(3.0f);
            if (this.kind == SpiritKind.RAIJU && this.random.nextFloat() < 0.25f) ParalysisEffect.addStack(level, target);
        }
    }

    private void breath(ServerLevel level, LivingEntity target) {
        this.cast(15);
        Vec3 from = this.getEyePosition();
        Vec3 to = target.getEyePosition();
        for (int i = 0; i <= 10; i++) {
            Vec3 p = from.lerp(to, i / 10.0);
            switch (this.kind) {
                case VERMILION -> level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.02);
                case AZURE_DRAGON -> level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.05);
                default -> level.sendParticles(ParticleTypes.SNOWFLAKE, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0.02);
            }
        }
        if (!target.hurtServer(level, this.damageSources().mobAttack(this), this.damage())) return;
        switch (this.kind) {
            case VERMILION -> target.igniteForSeconds(4.0f);
            case AZURE_DRAGON -> ParalysisEffect.addStack(level, target);
            default -> {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, target.getX(), target.getY() + 0.5, target.getZ(), 12, 0.4, 0.3, 0.4, 0.1);
            }
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), switch (this.kind) {
            case VERMILION -> SoundEvents.BLAZE_SHOOT;
            case AZURE_DRAGON -> SoundEvents.TRIDENT_THUNDER.value();
            default -> SoundEvents.GLASS_BREAK;
        }, SoundSource.NEUTRAL, 0.8f, 1.4f);
    }

    /** 성년기 특수 기술. */
    private void special(ServerLevel level, Player owner, LivingEntity target) {
        this.cast(30);
        switch (this.kind) {
            case VERMILION -> {   // 깃털 폭격
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4, r = 2.5;
                    Vec3 p = target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    level.sendParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.3, p.z, 1, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.3, p.z, 10, 0.5, 0.3, 0.5, 0.05);
                }
                for (LivingEntity e : this.enemiesNear(level, target.position(), 4.5, owner)) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), 8.0f)) e.igniteForSeconds(4.0f);
                }
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.2f, 1.4f);
            }
            case BLACK_TORTOISE -> {   // 등딱지 방패: 10초 동안 주인이 받는 피해 절반
                PetManager.guard(owner, 200);
                level.sendParticles(ParticleTypes.BUBBLE_POP, owner.getX(), owner.getY() + 1, owner.getZ(), 40, 0.6, 0.8, 0.6, 0.05);
                level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.NEUTRAL, 1.0f, 0.7f);
            }
            case WHITE_TIGER -> {   // 포효: 둘레 적 3초 굳힘
                for (LivingEntity e : this.enemiesNear(level, this.position(), 8, owner)) {
                    e.addEffect(new MobEffectInstance(ModEffects.STUN, 60, 0), this);
                }
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 1.5f, 1.3f);
                level.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1, this.getZ(), 1, 0, 0, 0, 0);
            }
            case AZURE_DRAGON -> {   // 낙뢰
                int n = 0;
                for (LivingEntity e : this.enemiesNear(level, target.position(), 8, owner)) {
                    if (n++ >= 3) break;
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                    if (bolt != null) {
                        bolt.snapTo(e.getX(), e.getY(), e.getZ());
                        bolt.setVisualOnly(true);
                        level.addFreshEntity(bolt);
                    }
                    if (e.hurtServer(level, this.damageSources().lightningBolt(), 10.0f)) {
                        ParalysisEffect.addStack(level, e);
                        ParalysisEffect.addStack(level, e);
                    }
                }
            }
            case BIFANG -> {   // 괴이한 불: 둘레 4블록 불
                for (LivingEntity e : this.enemiesNear(level, this.position(), 4, owner)) {
                    if (e.hurtServer(level, this.damageSources().mobAttack(this), 6.0f)) e.igniteForSeconds(5.0f);
                }
                level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 60, 2.0, 0.2, 2.0, 0.03);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.0f, 1.2f);
            }
            case LUWU -> {   // 곤륜의 위엄: 회복 + 저항 II + 흡수
                this.heal(this.getMaxHealth() * 0.5f);
                this.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 1));
                this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.8, this.getZ(), 30, 0.5, 0.5, 0.5, 0.2);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.8f, 1.4f);
            }
            case RAIJU -> {   // 마비 폭발
                for (LivingEntity e : this.enemiesNear(level, this.position(), 4, owner)) {
                    if (e.hurtServer(level, this.damageSources().lightningBolt(), 6.0f)) {
                        ParalysisEffect.addStack(level, e);
                        ParalysisEffect.addStack(level, e);
                    }
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.4, this.getZ(), 60, 2.0, 0.5, 2.0, 0.3);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.NEUTRAL, 0.8f, 1.6f);
            }
            case EARTH_TURTLE -> {   // 물결 끌어당기기: 둘레 8블록 적을 끌어당겨 느리게
                for (LivingEntity e : this.enemiesNear(level, this.position(), 8, owner)) {
                    Vec3 pull = this.position().subtract(e.position()).normalize();
                    e.push(pull.x * 0.8, 0.2, pull.z * 0.8);
                    e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2), this);
                }
                level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3, this.getZ(), 80, 3.0, 0.3, 3.0, 0.1);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
            case HAETAE -> {   // 외뿔 심판: 상대의 등 뒤로 순간이동해 뿔로 꿰고 2초 굳힌다
                Vec3 back = Vec3.directionFromRotation(0.0f, target.getYHeadRot() + 180.0f).scale(target.getBbWidth() * 0.5 + this.getBbWidth() * 0.5 + 0.4);
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.8, this.getZ(), 20, 0.5, 0.5, 0.5, 0.03);
                this.randomTeleport(target.getX() + back.x, target.getY() + 0.5, target.getZ() + back.z, false);
                this.getNavigation().stop();
                this.lookAt(target, 360, 360);
                if (target.hurtServer(level, this.damageSources().mobAttack(this), 14.0f)) target.addEffect(new MobEffectInstance(ModEffects.STUN, 40, 0), this);
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 25, 0.4, 0.5, 0.4, 0.3);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 1.0f, 1.5f);
            }
            case QILIN -> {   // 금신: 8초 동안 주인이 받는 피해 절반
                PetManager.guard(owner, 160);
                level.sendParticles(new DustParticleOptions(0xFFD34A, 2.0f), owner.getX(), owner.getY() + 1, owner.getZ(), 50, 0.6, 0.9, 0.6, 0);
                level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 1.0f, 1.2f);
            }
        }
    }

    private java.util.List<LivingEntity> enemiesNear(ServerLevel level, Vec3 at, double r, Player owner) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r),
                e -> e.isAlive() && e != owner && !(e instanceof Player) && !(e instanceof SpiritPetEntity)
                        && ((e instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(e)) || e == this.getTarget()) && e.position().distanceTo(at) <= r);
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return switch (this.kind) {
            case VERMILION -> SoundEvents.PARROT_AMBIENT;
            case WHITE_TIGER -> SoundEvents.CAT_PURR;
            case AZURE_DRAGON -> null;
            case BLACK_TORTOISE -> SoundEvents.TURTLE_AMBIENT_LAND;
            case QILIN -> SoundEvents.HORSE_AMBIENT;
            case BIFANG -> SoundEvents.PARROT_AMBIENT;
            case LUWU -> SoundEvents.CAT_PURR;
            case RAIJU -> SoundEvents.FOX_AMBIENT;
            case EARTH_TURTLE -> SoundEvents.TURTLE_AMBIENT_LAND;
            case HAETAE -> SoundEvents.RAVAGER_AMBIENT;
        };
    }

    @Override
    public float getVoicePitch() {
        return 1.6f - this.stage() * 0.2f;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5f;
    }
}
