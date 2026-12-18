package com.example.animalfolklore.entity;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.ai.WallLeaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 해태 (한국 설화) - 시비와 선악을 가려 마을을 지키고 불을 막는 수호수.
 * <ul>
 *   <li><b>석상 상태</b>: 한옥 마을 대문 앞 석단 위에 앉아 있다. 움직이지 않고 어떤 공격도 통하지 않는다.</li>
 *   <li><b>각성</b>: 마을(석단 반경 32블록) 안의 주민·철 골렘·가축·반려동물이 공격당하거나,
 *       누군가 석상을 때리면 깨어나 공격자를 쫓는다. 마을(석단 반경 28블록)에 보이는 몬스터도 먼저 공격한다.
 *       목표가 죽거나 석단에서 48블록 넘게 멀어지면 포기한다.
 *       깨어난 해태는 주변 해태도 함께 깨운다.</li>
 *   <li><b>복귀</b>: 위협이 사라지고 10초가 지나면 석단으로 돌아가 다시 석상이 된다.</li>
 *   <li><b>불막이</b>: 불에 타지 않고, 주변 12블록의 불을 주기적으로 꺼 준다.</li>
 *   <li><b>순간이동 기습</b>: 처음 마주치면 바로, 그 뒤로는 8초마다 0.75초 동안 기운을 모은 뒤
 *       상대의 등 뒤로 순간이동한다.</li>
 *   <li><b>뿔 꿰기 + 할퀴기</b>: 기습당한 상대는 외뿔에 꿰여 머리 앞에 붙잡히고,
 *       3초 동안 앞발로 연속 할퀴기를 당한다. 붙잡힌 동안 해태에게 25 이상 피해를 주면 풀려난다.</li>
 *   <li><b>도약</b>: 4칸 높이까지의 벽은 뛰어넘는다.</li>
 *   <li><b>동반자</b>: 해태의 목걸이로 불러낸 해태는 석상이 되지 않고 주인을 강아지처럼 따라다닌다.
 *       주인 주변의 적대 몹, 주인을 때린 자, 주인이 때린 상대를 공격하고, 주인이 맨손 우클릭하면 태워 준다.
 *       주인이 목걸이를 지니고 있지 않으면 목걸이로 돌아간다.</li>
 * </ul>
 */
public class HaetaeEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_STATUE =
            SynchedEntityData.defineId(HaetaeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CHARGING =
            SynchedEntityData.defineId(HaetaeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_PINNING =
            SynchedEntityData.defineId(HaetaeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_COMPANION =
            SynchedEntityData.defineId(HaetaeEntity.class, EntityDataSerializers.BOOLEAN);

    // ---- 동반자 (해태의 목걸이) ----
    /** 해태의 목걸이에 새기는 값: 불러낸 해태의 UUID, 돌아왔을 때의 체력, 돌아온 시각, 쓰러져 쉬는 끝 시각. */
    public static final String NECKLACE_ID = "Haetae";
    public static final String NECKLACE_HEALTH = "Health";
    public static final String NECKLACE_RECALLED = "RecalledAt";
    public static final String NECKLACE_RESTING = "RestingUntil";
    public static final int RESTING_TICKS = 6000;            // 쓰러지면 5분 쉰다
    private static final double COMPANION_GUARD_RADIUS = 12.0; // 주인 주변 이 범위의 적대 몹을 공격
    private static final double COMPANION_LEASH = 32.0;        // 주인에게서 이보다 먼 적은 쫓지 않는다

    private static final int CALM_TICKS_BEFORE_RETURN = 200;   // 10초
    private static final int GIVE_UP_RETURN_TICKS = 600;       // 30초 안에 못 돌아가면 그 자리로 순간 복귀
    /** 석단(집)을 중심으로 지키는 범위. 대문에서 마을 반대편 담장까지 닿는다. */
    private static final double GUARD_RADIUS = 32.0;
    /** 해태가 지키는 대상: 주민, 철 골렘, 마을 가축과 반려동물. data/animalfolklore/tags/entity_type/haetae_protects.json */
    public static final TagKey<EntityType<?>> PROTECTS =
            TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("haetae_protects"));
    /** 먼저 공격하지 않는 몬스터(크리퍼·엔더맨 등). data/animalfolklore/tags/entity_type/haetae_ignores.json */
    public static final TagKey<EntityType<?>> IGNORES =
            TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("haetae_ignores"));
    /** 이 범위 안에 보이는 몬스터는 먼저 공격한다 (석단 기준). */
    private static final double MONSTER_RADIUS = 28.0;
    /** 석단에서 이보다 멀리까지는 쫓지 않고 돌아온다. */
    private static final double LEASH_RADIUS = 48.0;
    private static final int FIRE_RADIUS = 12;

    // ---- 순간이동 기습 ----
    private static final int AMBUSH_COOLDOWN = 160;           // 8초
    private static final int AMBUSH_WINDUP = 15;              // 0.75초 동안 기운을 모은다 (예고)
    private static final double AMBUSH_MIN_DIST = 3.0;
    private static final double AMBUSH_MAX_DIST = 24.0;
    private static final float IMPALE_DAMAGE = 27.0f;   // 순간이동 기습 = 큰 패턴 (기본 18 ×1.5)
    final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(18, 5);
    /** 발악: 시비 가리기 — 심판의 뿔 (체력 30%, 5초, 반칸형). 흰 안전 원 다섯 곳 안은 무사, 마을 주민·골렘은 해치지 않음 */
    private final com.example.animalfolklore.combat.Desperation desperation = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.haetae.0", 0.3f, 5, com.example.animalfolklore.combat.Desperation.Kind.HALF, 24)
            .onStart((l, b, left, total) -> this.desperationSpots(l));
    {
        this.desperation.safe(com.example.animalfolklore.combat.Desperation.inSpots(this.desperation).or((l, b, e) -> e.getType().is(PROTECTS)));
    }

    private void desperationSpots(ServerLevel l) {
        this.desperation.pickSpots(l, this, 5, 4, 18, 2.0);
    }

    // ---- 뿔 꿰기 + 할퀴기 ----
    private static final int PIN_TICKS = 60;                  // 3초 동안 붙잡는다
    private static final int CLAW_INTERVAL = 10;              // 0.5초마다 할퀴기
    private static final float CLAW_DAMAGE = 9.0f;   // 약패턴 (기본 18의 절반)
    private static final float PIN_BREAK_DAMAGE = 40.0f;      // 붙잡힌 동안 이만큼 때리면 풀려난다

    private final WallLeaper wallLeaper = new WallLeaper(4, 2);

    private @Nullable BlockPos homePos;
    private float homeYaw;
    private int calmTicks;
    private int ambushCooldown;
    private int stunTicks;
    private @Nullable LivingEntity pinned;
    private int pinTicks;
    private float damageWhilePinned;
    private @Nullable UUID ownerUuid;

    public HaetaeEntity(EntityType<? extends HaetaeEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    /**
     * 철 골렘(체력 100, 방어 0, 공격 7.5~21.5, 추격 약 2.7블록/초)보다 강하게.
     * 몹의 실제 이동 속도(블록/초)는 약 43.17 x (속도 x 배율)^2 이다.
     * 추격 배율 1.3 기준 0.32 -> 약 7.5블록/초: 플레이어 걷기 4.3, 달리기 5.6, 달리며 점프 약 7.1보다 빠르다.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 600.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 18.0)       // 평소 앞발 공격
                .add(Attributes.ATTACK_KNOCKBACK, 0.8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.0);         // 파괴수처럼 1칸 턱은 그냥 넘어간다
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATUE, true);
        builder.define(DATA_CHARGING, false);
        builder.define(DATA_PINNING, false);
        builder.define(DATA_COMPANION, false);
    }

    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    public boolean isPinning() {
        return this.entityData.get(DATA_PINNING);
    }

    public boolean isStatue() {
        return this.entityData.get(DATA_STATUE);
    }

    public void setStatue(boolean statue) {
        this.entityData.set(DATA_STATUE, statue);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Statue", this.isStatue());
        if (this.ownerUuid != null) {
            output.putString("Owner", this.ownerUuid.toString());
        }
        if (this.homePos != null) {
            output.putInt("HomeX", this.homePos.getX());
            output.putInt("HomeY", this.homePos.getY());
            output.putInt("HomeZ", this.homePos.getZ());
            output.putFloat("HomeYaw", this.homeYaw);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setStatue(input.getBooleanOr("Statue", true));
        String owner = input.getStringOr("Owner", "");
        if (!owner.isEmpty()) {
            this.ownerUuid = UUID.fromString(owner);
            this.entityData.set(DATA_COMPANION, true);
        }
        if (input.getInt("HomeX").isPresent()) {
            this.homePos = new BlockPos(input.getIntOr("HomeX", 0), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
            this.homeYaw = input.getFloatOr("HomeYaw", 0.0f);
        }
    }

    // ------------------------------------------------------------------ AI

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PinAndClawGoal(this));
        this.goalSelector.addGoal(1, new PetRescue.Rescue(this, () -> this.getOwnerPlayer()));   // 물에 빠지면 주인 곁으로
        this.goalSelector.addGoal(2, new HornAmbushGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(4, new ReturnToPedestalGoal(this));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        // 맞으면 반격하고, 다른 해태도 함께 깨운다(setTarget에서 각성 처리)
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, HaetaeEntity.class).setAlertOthers());
    }

    /** 석상이거나 기절했을 때는 AI와 이동이 완전히 멈춘다. */
    @Override
    protected boolean isImmobile() {
        return this.isStatue() || this.stunTicks > 0 || super.isImmobile();
    }

    /** 길이 막혀도 목표 쪽으로 계속 밀고 가서, 벽에 닿으면 뛰어넘는다. */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (this.isCompanion()) {
            this.companionTick(serverLevel);
        } else if (this.homePos == null) {
            // 구조물이나 생성 알로 처음 놓인 자리가 석단이다
            this.homePos = this.blockPosition();
            this.homeYaw = this.getYRot();
        }
        // 죽었거나 사라졌거나 너무 멀리 간 목표는 놓아준다 (안 그러면 화가 영영 안 풀린다)
        LivingEntity current = this.getTarget();
        if (current != null && !this.isWorthChasing(current)) {
            this.setTarget(null);
        }
        if (this.tickCount % 10 == 0 && this.getTarget() == null && !this.isCompanion()) {
            this.checkVillageUnderAttack();
        }
        if (this.tickCount % 100 == 0) {
            this.extinguishNearbyFires(serverLevel);
        }
        if (!this.isStatue() && !this.isCompanion() && this.getTarget() != null && this.desperation.tick(serverLevel, this)) return;
        if (!this.isStatue()) {
            this.calmTicks = this.getTarget() == null ? this.calmTicks + 1 : 0;
            if (this.ambushCooldown > 0) {
                this.ambushCooldown--;
            }
            if (this.stunTicks > 0 && --this.stunTicks % 10 == 0) {
                serverLevel.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 1.8, this.getZ(), 4, 0.3, 0.1, 0.3, 0.0);
            }
            if (!this.isCharging() && !this.isPinning() && this.stunTicks == 0) {
                this.wallLeaper.tick(this);
            }
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && this.isCompanion() && (target.getUUID().equals(this.ownerUuid) || this.isFriendOfOwner(target))) {
            return; // 주인과 주인의 편은 공격하지 않는다
        }
        if (target != null && this.isStatue()) {
            this.awaken();
        }
        super.setTarget(target);
    }

    /** 근처 주민·철 골렘을 최근에 공격한 자가 있으면 깨어나서 노린다. */
    private void checkVillageUnderAttack() {
        BlockPos center = this.homePos != null ? this.homePos : this.blockPosition();
        List<LivingEntity> guarded = this.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center).inflate(GUARD_RADIUS, 10.0, GUARD_RADIUS),
                e -> e.getType().is(PROTECTS));
        for (LivingEntity victim : guarded) {
            LivingEntity attacker = victim.getLastHurtByMob();
            if (attacker == null || !attacker.isAlive() || victim.tickCount - victim.getLastHurtByMobTimestamp() > 60) {
                continue;
            }
            if (attacker instanceof HaetaeEntity || attacker.getType().is(PROTECTS)) {
                continue; // 지키는 대상끼리의 다툼(길들인 늑대 등)에는 끼어들지 않는다
            }
            if (attacker instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            this.setTarget(attacker);
            return;
        }
        // 마을에 들어온 몬스터도 먼저 공격한다 (철 골렘처럼). 크리퍼·엔더맨 등은 제외.
        Mob nearest = null;
        double best = Double.MAX_VALUE;
        for (Mob monster : this.level().getEntitiesOfClass(Mob.class,
                new AABB(center).inflate(MONSTER_RADIUS, 6.0, MONSTER_RADIUS),
                m -> m instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(m) && m.isAlive() && !m.getType().is(IGNORES))) {
            double d = this.distanceToSqr(monster);
            if (d < best && this.hasLineOfSight(monster)) {
                best = d;
                nearest = monster;
            }
        }
        if (nearest != null) {
            this.setTarget(nearest);
        }
    }

    private boolean isWorthChasing(LivingEntity target) {
        if (!target.isAlive() || target.isRemoved() || target.level() != this.level()) {
            return false;
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (this.isCompanion()) {
            Player owner = this.getOwnerPlayer();
            return owner == null || target.distanceToSqr(owner) < COMPANION_LEASH * COMPANION_LEASH;
        }
        return this.homePos == null
                || target.distanceToSqr(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5) < LEASH_RADIUS * LEASH_RADIUS;
    }

    private void awaken() {
        this.setStatue(false);
        this.calmTicks = 0;
        this.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 1.3f);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                    this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.6, 0.6, 0.6, 0.15);
        }
    }

    private void becomeStatue() {
        this.releasePinned(false);
        this.entityData.set(DATA_CHARGING, false);
        if (this.homePos != null) {
            this.setPos(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5);
        }
        this.setYRot(this.homeYaw);
        this.setYBodyRot(this.homeYaw);
        this.setYHeadRot(this.homeYaw);
        this.setXRot(0.0f);
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        this.setStatue(true);
        this.heal(this.getMaxHealth()); // 석상으로 돌아가며 상처가 아문다
        this.playSound(SoundEvents.STONE_PLACE, 1.0f, 0.6f);
    }

    /** 해태는 불을 막는다: 주변의 불 블록을 끈다. */
    private void extinguishNearbyFires(ServerLevel level) {
        BlockPos center = this.homePos != null ? this.homePos : this.blockPosition();
        boolean any = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-FIRE_RADIUS, -3, -FIRE_RADIUS), center.offset(FIRE_RADIUS, 8, FIRE_RADIUS))) {
            if (level.getBlockState(pos).is(BlockTags.FIRE)) {
                level.removeBlock(pos, false);
                any = true;
            }
        }
        if (any) {
            this.playSound(SoundEvents.FIRE_EXTINGUISH, 1.0f, 1.0f);
        }
    }

    // ------------------------------------------------------------------ 석상일 때의 무적·고정

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isCompanion() && source.getEntity() != null && source.getEntity().getUUID().equals(this.ownerUuid)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false; // 주인의 헛손질에는 다치지 않는다
        }
        if (this.isStatue()) {
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return super.hurtServer(level, source, amount); // /kill 등은 허용
            }
            Entity attacker = source.getEntity();
            if (attacker instanceof LivingEntity living && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                this.setTarget(living); // 석상을 건드리면 깨어난다
            } else {
                this.playSound(SoundEvents.STONE_HIT, 1.0f, 0.8f);
            }
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.pinned != null) {
            this.damageWhilePinned += amount;
            if (this.damageWhilePinned >= PIN_BREAK_DAMAGE) {
                this.releasePinned(true); // 붙잡힌 쪽이 버텨 내면 해태가 움찔하며 놓친다
                this.stunTicks = 20;
            }
        }
        return hurt;
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (!this.isStatue()) {
            super.knockback(strength, x, z);
        }
    }

    @Override
    public boolean isPushable() {
        return !this.isStatue() && super.isPushable();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    /** 평소 근접 공격: 앞발 후려치기. */
    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.bigGate.weakUsed();
            this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0f, 1.2f);
        }
        return hit;
    }

    // ------------------------------------------------------------------ 동반자 (해태의 목걸이)

    public boolean isCompanion() {
        return this.entityData.get(DATA_COMPANION);
    }

    public @Nullable UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    /** 목걸이로 불러낸 해태: 석상이 아니고 석단도 없이 주인을 따른다. */
    public void makeCompanion(Player owner) {
        this.ownerUuid = owner.getUUID();
        this.entityData.set(DATA_COMPANION, true);
        this.setStatue(false);
        this.homePos = null;
        this.setPersistenceRequired();
    }

    private @Nullable Player getOwnerPlayer() {
        return this.ownerUuid == null ? null : this.level().getPlayerByUUID(this.ownerUuid);
    }

    private boolean isFriendOfOwner(LivingEntity entity) {
        if (entity instanceof HaetaeEntity other && other.isCompanion() && this.ownerUuid.equals(other.ownerUuid)) {
            return true;
        }
        return entity instanceof OwnableEntity ownable && ownable.getOwner() != null
                && ownable.getOwner().getUUID().equals(this.ownerUuid);
    }

    private void companionTick(ServerLevel level) {
        Player owner = this.getOwnerPlayer();
        // 주인이 접속해 있는데 이 해태를 부른 목걸이를 지니고 있지 않으면 목걸이로 돌아간다
        if (owner != null && this.tickCount % 100 == 0 && !this.ownerHasMyNecklace(owner)) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.8, this.getZ(), 20, 0.5, 0.5, 0.5, 0.02);
            this.discard();
            return;
        }
        if (this.isVehicle()) {
            this.setTarget(null); // 탄 사람이 조종하는 동안은 싸우지 않는다
            return;
        }
        if (owner == null || this.getTarget() != null || this.tickCount % 10 != 0) {
            return;
        }
        // 1) 주인을 때린 자  2) 주인이 때린 상대  3) 주인 주변의 적대 몹
        LivingEntity attacker = owner.getLastHurtByMob();
        if (this.isValidCompanionTarget(attacker, owner) && owner.tickCount - owner.getLastHurtByMobTimestamp() < 100) {
            this.setTarget(attacker);
            return;
        }
        LivingEntity victim = owner.getLastHurtMob();
        if (this.isValidCompanionTarget(victim, owner) && owner.tickCount - owner.getLastHurtMobTimestamp() < 100) {
            this.setTarget(victim);
            return;
        }
        Mob nearest = null;
        double best = Double.MAX_VALUE;
        for (Mob monster : level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(COMPANION_GUARD_RADIUS, 6.0, COMPANION_GUARD_RADIUS),
                m -> m instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(m) && m.isAlive() && !m.getType().is(IGNORES))) {
            double d = this.distanceToSqr(monster);
            if (d < best && this.hasLineOfSight(monster)) {
                best = d;
                nearest = monster;
            }
        }
        if (nearest != null) {
            this.setTarget(nearest);
        }
    }

    private boolean isValidCompanionTarget(@Nullable LivingEntity target, Player owner) {
        return target != null && target.isAlive() && target != this && target != owner && !this.isFriendOfOwner(target)
                && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    private boolean ownerHasMyNecklace(Player owner) {
        String me = this.getUUID().toString();
        var inventory = owner.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ModItems.HAETAE_NECKLACE.get())
                    && me.equals(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(NECKLACE_ID, ""))) {
                return true;
            }
        }
        return false;
    }

    /** 쓰러진 동반자: 주인의 목걸이를 5분 동안 쉬게 한다. 드롭은 없다(AnimalFolklore의 LivingDropsEvent). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        Player owner = this.getOwnerPlayer();
        if (this.isCompanion() && owner != null && this.level() instanceof ServerLevel level) {
            String me = this.getUUID().toString();
            var inventory = owner.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                if (stack.is(ModItems.HAETAE_NECKLACE.get()) && me.equals(tag.getStringOr(NECKLACE_ID, ""))) {
                    tag.remove(NECKLACE_ID);
                    tag.remove(NECKLACE_HEALTH);
                    tag.putLong(NECKLACE_RESTING, level.getGameTime() + RESTING_TICKS);
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                    stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
                }
            }
            if (owner instanceof net.minecraft.server.level.ServerPlayer serverOwner) {
                serverOwner.sendSystemMessage(Component.translatable("message.animalfolklore.haetae_fallen"), true);
            }
        }
    }

    // ---- 타기 ----

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isCompanion() && player.getUUID().equals(this.ownerUuid) && player.getItemInHand(hand).isEmpty()
                && !player.isSecondaryUseActive() && !this.isVehicle()) {
            if (!this.level().isClientSide()) {
                this.setTarget(null);
                this.getNavigation().stop();
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        if (this.isCompanion() && this.getFirstPassenger() instanceof Player player) {
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setYRot(player.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(player.getXRot() * 0.5f);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        if (player.zza > 0.0f) {
            this.wallLeaper.tickRidden(this); // 벽에 부딪히면 4칸까지 뛰어넘는다
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float forward = player.zza < 0.0f ? player.zza * 0.3f : player.zza;
        return new Vec3(player.xxa * 0.5f, 0.0, forward);
    }

    /** 이동 속도 속성 그대로: 0.32 = 가장 빠른 말과 비슷한 초당 약 13블록. */
    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    static class FollowOwnerGoal extends Goal {
        private final HaetaeEntity haetae;
        private int recalc;

        FollowOwnerGoal(HaetaeEntity haetae) {
            this.haetae = haetae;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player owner = haetae.getOwnerPlayer();
            return haetae.isCompanion() && !haetae.isVehicle() && haetae.getTarget() == null && owner != null
                    && !owner.isSpectator() && haetae.distanceToSqr(owner) > 8.0 * 8.0;
        }

        @Override
        public boolean canContinueToUse() {
            Player owner = haetae.getOwnerPlayer();
            return owner != null && haetae.getTarget() == null && !haetae.isVehicle() && haetae.distanceToSqr(owner) > 3.5 * 3.5;
        }

        @Override
        public void start() {
            this.recalc = 0;
        }

        @Override
        public void stop() {
            haetae.getNavigation().stop();
        }

        @Override
        public void tick() {
            Player owner = haetae.getOwnerPlayer();
            if (owner == null) {
                return;
            }
            haetae.getLookControl().setLookAt(owner, 10.0f, haetae.getMaxHeadXRot());
            if (--this.recalc > 0) {
                return;
            }
            this.recalc = 10;
            if (haetae.distanceToSqr(owner) > 24.0 * 24.0 || owner.level() != haetae.level()) {
                this.teleportToOwner(owner);
            } else {
                haetae.getNavigation().moveTo(owner, 1.15);
            }
        }

        private void teleportToOwner(Player owner) {
            if (owner.level() != haetae.level()) {
                return;
            }
            for (int i = 0; i < 10; i++) {
                double x = owner.getX() + haetae.getRandom().nextInt(7) - 3;
                double z = owner.getZ() + haetae.getRandom().nextInt(7) - 3;
                if (Math.abs(x - owner.getX()) < 2 && Math.abs(z - owner.getZ()) < 2) {
                    continue;
                }
                Vec3 before = haetae.position();
                haetae.randomTeleport(x, owner.getY(), z, false);
                if (haetae.position().distanceToSqr(before) > 0.25) {
                    haetae.getNavigation().stop();
                    haetae.resetFallDistance();
                    return;
                }
            }
        }
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isStatue() ? null : SoundEvents.RAVAGER_AMBIENT;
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
        return super.getVoicePitch() * 1.25f;
    }

    // ------------------------------------------------------------------ 석단 복귀

    static class ReturnToPedestalGoal extends Goal {
        private final HaetaeEntity haetae;
        private int ticks;

        ReturnToPedestalGoal(HaetaeEntity haetae) {
            this.haetae = haetae;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !haetae.isStatue() && haetae.getTarget() == null && haetae.homePos != null
                    && haetae.calmTicks > CALM_TICKS_BEFORE_RETURN;
        }

        @Override
        public boolean canContinueToUse() {
            return !haetae.isStatue() && haetae.getTarget() == null;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.moveHome();
        }

        @Override
        public void tick() {
            this.ticks++;
            BlockPos home = haetae.homePos;
            if (home == null) {
                return;
            }
            double distSqr = haetae.distanceToSqr(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            if (distSqr < 1.2 || this.ticks > GIVE_UP_RETURN_TICKS) {
                haetae.becomeStatue();
            } else if (this.ticks % 40 == 0 || haetae.getNavigation().isDone()) {
                this.moveHome();
            }
        }

        private void moveHome() {
            BlockPos home = haetae.homePos;
            if (home != null) {
                haetae.getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 1.0);
            }
        }
    }

    // ------------------------------------------------------------------ 순간이동 기습 · 뿔 꿰기 · 할퀴기

    private Vec3 facing() {
        return Vec3.directionFromRotation(0.0f, this.getYRot());
    }

    private void faceDirection(Vec3 dir) {
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    private void startPin(LivingEntity target) {
        this.pinned = target;
        this.pinTicks = 0;
        this.damageWhilePinned = 0.0f;
        this.entityData.set(DATA_PINNING, true);
        this.playSound(SoundEvents.RAVAGER_ROAR, 1.2f, 1.6f);
    }

    /** 붙잡은 상대를 놓는다. {@code fling}이면 앞으로 내던진다. */
    private void releasePinned(boolean fling) {
        LivingEntity target = this.pinned;
        this.pinned = null;
        this.entityData.set(DATA_PINNING, false);
        if (target != null && fling && target.isAlive()) {
            Vec3 f = this.facing();
            target.setDeltaMovement(f.x * 0.8, 0.35, f.z * 0.8);
            target.hurtMarked = true;
        }
    }

    /**
     * 상대의 등 뒤(안 되면 대각선 뒤 → 옆)로 순간이동한다. 설 자리가 없으면 false.
     * 바닐라 순간이동(엔더맨·후렴과와 같은 방식)이 발밑 땅과 빈 공간을 찾아 준다.
     */
    private boolean teleportBehind(LivingEntity target) {
        float baseYaw = target.getYHeadRot();
        double gap = target.getBbWidth() * 0.5 + this.getBbWidth() * 0.5 + 0.6;
        for (float offset : new float[] {180.0f, 135.0f, -135.0f, 90.0f, -90.0f}) {
            Vec3 dir = Vec3.directionFromRotation(0.0f, baseYaw + offset);
            double x = target.getX() + dir.x * gap;
            double z = target.getZ() + dir.z * gap;
            Vec3 before = this.position();
            this.randomTeleport(x, target.getY() + 1.0, z, false);
            if (this.position().distanceToSqr(before) > 0.25) {
                this.getNavigation().stop();
                this.resetFallDistance();
                return true;
            }
        }
        return false;
    }

    /** 붙잡은 상대를 뿔 끝(머리 앞)에 고정한다. */
    private void holdPinned(LivingEntity target) {
        Vec3 f = this.facing();
        double reach = this.getBbWidth() * 0.5 + target.getBbWidth() * 0.5 + 0.2;
        Vec3 hold = new Vec3(this.getX() + f.x * reach, this.getY() + 0.6, this.getZ() + f.z * reach);
        target.setDeltaMovement(hold.subtract(target.position()).scale(0.9));
        target.resetFallDistance();
        target.hurtMarked = true; // 플레이어에게도 위치 보정이 전달되도록
    }

    /** 1순위 목표: 뿔에 꿴 상대를 붙잡고 앞발로 연속 할퀴기. */
    static class PinAndClawGoal extends Goal {
        private final HaetaeEntity haetae;

        PinAndClawGoal(HaetaeEntity haetae) {
            this.haetae = haetae;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return haetae.pinned != null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            haetae.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = haetae.pinned;
            if (target == null) {
                return;
            }
            if (!target.isAlive() || target.isRemoved() || haetae.distanceToSqr(target) > 6.0 * 6.0
                    || !(haetae.level() instanceof ServerLevel level)) {
                haetae.releasePinned(false);
                return;
            }
            haetae.setDeltaMovement(0.0, haetae.getDeltaMovement().y, 0.0);
            haetae.holdPinned(target);

            haetae.pinTicks++;
            if (haetae.pinTicks % CLAW_INTERVAL == 0) {
                haetae.swing(InteractionHand.MAIN_HAND);
                target.hurtServer(level, haetae.damageSources().mobAttack(haetae), CLAW_DAMAGE);
                haetae.playSound(SoundEvents.RAVAGER_ATTACK, 0.9f, 1.5f + haetae.getRandom().nextFloat() * 0.3f);
            }
            if (haetae.pinTicks >= PIN_TICKS) {
                haetae.releasePinned(true);
            }
        }

        @Override
        public void stop() {
            if (haetae.pinned != null) {
                haetae.releasePinned(false);
            }
        }
    }

    /**
     * 2순위 목표: 순간이동 기습. 처음 마주치면 바로, 그 뒤로는 8초마다 쓴다.
     * 0.75초 동안 고개를 숙이고 기운을 모은 뒤(예고), 상대의 등 뒤로 순간이동해 외뿔로 꿰어 붙잡는다.
     */
    static class HornAmbushGoal extends Goal {
        private final HaetaeEntity haetae;
        private int windup;

        HornAmbushGoal(HaetaeEntity haetae) {
            this.haetae = haetae;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = haetae.getTarget();
            if (target == null || !target.isAlive() || haetae.ambushCooldown > 0 || haetae.pinned != null || !haetae.bigGate.ready(haetae.tickCount)) {
                return false;
            }
            double dist = haetae.distanceTo(target);
            return dist >= AMBUSH_MIN_DIST && dist <= AMBUSH_MAX_DIST && haetae.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = haetae.getTarget();
            return this.windup > 0 && target != null && target.isAlive() && haetae.pinned == null && haetae.stunTicks == 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.windup = AMBUSH_WINDUP;
            haetae.getNavigation().stop();
            haetae.entityData.set(DATA_CHARGING, true);
            haetae.playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 1.4f);
        }

        @Override
        public void tick() {
            LivingEntity target = haetae.getTarget();
            if (target == null || !(haetae.level() instanceof ServerLevel level)) {
                return;
            }
            haetae.getLookControl().setLookAt(target, 30.0f, 30.0f);
            haetae.setDeltaMovement(0.0, haetae.getDeltaMovement().y, 0.0);
            if (this.windup % 4 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, haetae.getX(), haetae.getY() + 0.3, haetae.getZ(), 6, 0.6, 0.1, 0.6, 0.02);
            }
            if (--this.windup > 0) {
                return;
            }
            // 기운이 다 모였다: 등 뒤로 순간이동해서 뿔로 꿴다
            Vec3 from = haetae.position();
            if (haetae.teleportBehind(target)) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        from.x, from.y + 1.0, from.z, 30, 0.6, 0.6, 0.6, 0.1);
                level.sendParticles(ParticleTypes.CLOUD, haetae.getX(), haetae.getY() + 1.0, haetae.getZ(), 20, 0.6, 0.6, 0.6, 0.05);
                haetae.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.2f, 0.6f);
                Vec3 to = target.position().subtract(haetae.position());
                haetae.faceDirection(new Vec3(to.x, 0.0, to.z).normalize());
                target.hurtServer(level, haetae.damageSources().mobAttack(haetae), IMPALE_DAMAGE);
                haetae.playSound(SoundEvents.RAVAGER_ATTACK, 1.2f, 0.9f);
                if (target.isAlive()) {
                    haetae.startPin(target);
                }
                haetae.ambushCooldown = AMBUSH_COOLDOWN;
                haetae.bigGate.bigUsed(haetae.tickCount);
            } else {
                haetae.ambushCooldown = 40; // 뒤에 설 자리가 없었다: 2초 뒤 다시 노린다
            }
        }

        @Override
        public void stop() {
            haetae.entityData.set(DATA_CHARGING, false);
            if (haetae.ambushCooldown == 0) {
                haetae.ambushCooldown = 40; // 기운을 모으다 끊겼다
            }
        }
    }
}
