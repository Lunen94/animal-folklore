package com.example.animalfolklore.entity;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

/**
 * 불가사리 (한국 설화, 고려 말) - 쇠를 먹고 자라는 괴물. 곰의 몸, 코끼리 코, 소 꼬리, 범의 다리, 온몸에 쇠바늘 털.
 * 쇠붙이로는 죽일 수 없었고, 불로 물리쳤다고 한다. 백호의 산신각을 지키는 <b>중간보스</b>.
 * <ul>
 *   <li><b>중립</b>: 먼저 건드리지 않으면 공격하지 않는다. 백호의 산신각 돌 마당과 동굴 깊은 곳(높이 40 아래, 하루 한 번쯤)에 나타난다.</li>
 *   <li><b>불사의 쇠 몸</b>: 불이 붙어 있지 않으면 체력 1 아래로 쓰러지지 않는다. 불로 태워야 끝낼 수 있다.</li>
 *   <li><b>쇠바늘 곤두세우기</b>(반경 6, 10 + 출혈)와 <b>들이받기</b>(20 + 크게 밀침).</li>
 *   <li><b>쇠를 먹는다</b>: 맨눈에 보이는 가까운 <b>철광석</b>(5초에 한 번, 돌로 바뀜)과 바닥에 떨어진
 *       <b>철 주괴·원석·조각·블록</b>만 먹는다. 플레이어가 입고 든 장비는 절대 먹지 않는다.</li>
 *   <li><b>자란다</b>: 먹은 쇠만큼 커지고(최대 2배) 체력·방어가 오른다.</li>
 *   <li><b>돌려받기</b>: 먹은 쇠는 몸속에 쌓여, 쓰러뜨리면 <b>1.5배의 철 원석</b>으로 돌아온다.</li>
 *   <li><b>약점</b>: 쇠로 된 근접 무기는 절반만 들어가고, <b>불 피해는 3배</b>. (납탄 총은 그대로)</li>
 * </ul>
 */
public class BulgasariEntity extends Monster implements com.example.animalfolklore.midboss.MidbossLair.Bound {
    private static final EntityDataAccessor<Integer> DATA_EATING =
            SynchedEntityData.defineId(BulgasariEntity.class, EntityDataSerializers.INT);
    private static final int MAX_IRON = 32;            // 이만큼 먹으면 2배 크기
    private static final int ORE_COOLDOWN = 100;       // 5초
    private static final int EAT_ANIM = 20;
    /** 중간보스 크기: 처음 2.2배(키 약 3블록), 쇠를 다 먹으면 3.2배(약 4.5블록). */
    private static final double BASE_SCALE = 2.2;
    private static final double BASE_HEALTH = 480.0;

    private static final int SKILL_NONE = 0, SKILL_SPIKES = 1, SKILL_CHARGE_WINDUP = 2, SKILL_CHARGE = 3;
    private static final float SPIKE_DAMAGE = 10.0f, CHARGE_DAMAGE = 20.0f;
    private static final double SPIKE_RADIUS = 6.0;

    private int ironEaten;
    private int oreCooldown;
    private int skill, skillTicks, skillCooldown = 60, aloneTicks, angryTicks;
    private boolean warnedImmortal;
    private Vec3 chargeDir = Vec3.ZERO;
    private @Nullable BlockPos lair;
    private final com.example.animalfolklore.midboss.MidbossBar bossBar =
            new com.example.animalfolklore.midboss.MidbossBar(this, net.minecraft.world.BossEvent.BossBarColor.WHITE);

    public BulgasariEntity(EntityType<? extends BulgasariEntity> type, Level level) {
        super(type, level);
        this.xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.ARMOR, 16.0)                // 쇠바늘 털
                .add(Attributes.ARMOR_TOUGHNESS, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.SCALE, BASE_SCALE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true) {
            @Override
            public boolean canUse() {
                return BulgasariEntity.this.skill == SKILL_NONE && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return BulgasariEntity.this.skill == SKILL_NONE && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(4, new SeekIronGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        // 중립: 맞았을 때만 반격한다
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EATING, 0);
    }

    /** 먹는 동작 남은 틱. */
    public int getEatingTicks() {
        return this.entityData.get(DATA_EATING);
    }

    public int getIronEaten() {
        return this.ironEaten;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("IronEaten", this.ironEaten);
        if (this.lair != null) output.putLong("Lair", this.lair.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.ironEaten = input.getIntOr("IronEaten", 0);
        input.getLong("Lair").ifPresent(l -> this.lair = BlockPos.of(l));
        this.applyGrowth(false);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.lair == null && this.ironEaten == 0 && super.removeWhenFarAway(distanceToClosestPlayer); // 자리의 중간보스·쇠를 먹은 녀석은 남는다
    }

    /** 먹은 쇠만큼 크기·체력·방어를 올린다. */
    private void applyGrowth(boolean heal) {
        double growth = Math.min(this.ironEaten, MAX_IRON) / (double) MAX_IRON; // 0~1
        setBase(Attributes.SCALE, BASE_SCALE + growth);
        setBase(Attributes.MAX_HEALTH, BASE_HEALTH + growth * 240.0); // 최대 720
        setBase(Attributes.ARMOR, 16.0 + growth * 6.0);         // 최대 22
        setBase(Attributes.ATTACK_DAMAGE, 18.0 + growth * 8.0); // 최대 26
        if (heal) {
            this.heal(4.0f);
        }
    }

    private void setBase(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    // ------------------------------------------------------------------ 쇠 먹기

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int eating = this.getEatingTicks();
        if (eating > 0) {
            this.entityData.set(DATA_EATING, eating - 1);
        }
        if (this.oreCooldown > 0) {
            this.oreCooldown--;
        }
        if (this.getTarget() != null || this.tickCount % 10 != 0) {
            return;
        }
        // 바닥에 떨어진 쇠붙이를 먹는다
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(1.5), e -> ironValue(e.getItem()) > 0)) {
            ItemStack stack = drop.getItem();
            int units = ironValue(stack) * stack.getCount();
            this.eat(level, Math.max(1, units / 9), new ItemParticleOption(ParticleTypes.ITEM, stack)); // 주괴 하나 = 1
            drop.discard();
            return;
        }
        // 맨눈에 보이는 가까운 철광석을 먹는다 (5초에 한 번)
        if (this.oreCooldown <= 0 && EventHooks.canEntityGrief(level, this)) {
            BlockPos ore = this.findExposedOre(level, 2);
            if (ore != null) {
                BlockState state = level.getBlockState(ore);
                level.setBlock(ore, state.is(Blocks.DEEPSLATE_IRON_ORE) ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
                this.getLookControl().setLookAt(ore.getX() + 0.5, ore.getY() + 0.5, ore.getZ() + 0.5);
                this.eat(level, 1, new BlockParticleOption(ParticleTypes.BLOCK, state));
                this.oreCooldown = ORE_COOLDOWN;
            }
        }
    }

    private void eat(ServerLevel level, int units, net.minecraft.core.particles.ParticleOptions particle) {
        this.ironEaten = Math.min(this.ironEaten + units, 999);
        this.applyGrowth(true);
        this.entityData.set(DATA_EATING, EAT_ANIM);
        level.sendParticles(particle, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 12, 0.4, 0.3, 0.4, 0.08);
        this.playSound(SoundEvents.ANVIL_LAND, 0.4f, 1.6f);
        this.playSound(SoundEvents.GRINDSTONE_USE, 0.8f, 0.6f); // 와작와작
    }

    /**
     * 쇠붙이 값 (9 = 주괴 하나). 바닥에 있는 것만 먹으므로, 입거나 든 장비는 대상이 아니다.
     */
    static int ironValue(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.IRON_INGOT || item == Items.RAW_IRON) return 9;
        if (item == Items.IRON_NUGGET) return 1;
        if (item == Items.IRON_BLOCK || item == Items.RAW_IRON_BLOCK) return 81;
        // 바닥에 버려지거나 떨어진 쇠 장비 (만드는 데 든 주괴 수만큼)
        if (item == Items.IRON_HELMET) return 45;
        if (item == Items.IRON_CHESTPLATE) return 72;
        if (item == Items.IRON_LEGGINGS) return 63;
        if (item == Items.IRON_BOOTS) return 36;
        if (item == Items.CHAINMAIL_HELMET || item == Items.CHAINMAIL_BOOTS) return 18;
        if (item == Items.CHAINMAIL_CHESTPLATE || item == Items.CHAINMAIL_LEGGINGS) return 36;
        if (item == Items.IRON_SWORD || item == Items.IRON_HOE || item == Items.SHEARS) return 18;
        if (item == Items.IRON_AXE || item == Items.IRON_PICKAXE || item == Items.BUCKET) return 27;
        if (item == Items.IRON_SHOVEL) return 9;
        return 0;
    }

    /** 쇠로 된 장비인가 (불가사리에게 맞거나 불가사리를 때리면 내구도가 3배로 닳는다). */
    static boolean isIronGear(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS
                || item == Items.CHAINMAIL_HELMET || item == Items.CHAINMAIL_CHESTPLATE || item == Items.CHAINMAIL_LEGGINGS
                || item == Items.CHAINMAIL_BOOTS || isIronWeapon(stack) || item == Items.SHEARS;
    }

    /** 반경 안에서 공기와 맞닿은(맨눈에 보이는) 철광석. */
    @Nullable BlockPos findExposedOre(Level level, int radius) {
        BlockPos center = BlockPos.containing(this.getX(), this.getY() + 0.5, this.getZ());
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 2, radius))) {
            if (!level.getBlockState(pos).is(BlockTags.IRON_ORES)) {
                continue;
            }
            boolean exposed = false;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                if (level.getBlockState(pos.relative(dir)).isAir()) {
                    exposed = true;
                    break;
                }
            }
            double d = pos.distSqr(center);
            if (exposed && d < bestDist) {
                bestDist = d;
                best = pos.immutable();
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ 중간보스

    @Override
    public @Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(@Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        boolean fighting = target != null && target.isAlive() && this.distanceToSqr(target) < 40 * 40;
        if (this.angryTicks > 0) this.angryTicks--;
        this.bossBar.tick(level, this, fighting || this.angryTicks > 0);
        if (this.lair != null) {
            boolean anyone = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 64.0,
                    e -> e instanceof Player p && !p.isCreative() && !p.isSpectator()) != null;
            this.aloneTicks = anyone ? 0 : this.aloneTicks + 1;
            if (this.aloneTicks > com.example.animalfolklore.midboss.MidbossLair.ALONE_LIMIT) {
                this.bossBar.clear();
                this.discard();   // 마당 밑 쇠굴로 돌아간다
                return;
            }
        }
        if (this.skillCooldown > 0) this.skillCooldown--;
        if (!fighting) {
            this.skill = SKILL_NONE;
            return;
        }
        this.skillTicks++;
        switch (this.skill) {
            case SKILL_NONE -> {
                if (this.skillCooldown > 0) return;
                double d = this.distanceTo(target);
                if (d < SPIKE_RADIUS * 0.8 && this.random.nextBoolean()) {
                    this.startSkill(SKILL_SPIKES);
                    this.playSound(SoundEvents.ANVIL_PLACE, 1.5f, 0.5f);
                } else if (d > 6.0 && d < 24.0 && this.hasLineOfSight(target)) {
                    this.startSkill(SKILL_CHARGE_WINDUP);
                    this.playSound(SoundEvents.RAVAGER_ROAR, 2.0f, 0.6f);
                }
            }
            case SKILL_SPIKES -> {
                this.getNavigation().stop();
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(0.7), this.getZ(), 6,
                        this.getBbWidth() * 0.5, this.getBbHeight() * 0.3, this.getBbWidth() * 0.5, 0.05);
                if (this.skillTicks == 20) this.spikeBurst(level);
                if (this.skillTicks >= 30) this.endSkill(140);
            }
            case SKILL_CHARGE_WINDUP -> {
                this.getNavigation().stop();
                this.getLookControl().setLookAt(target, 60.0f, 60.0f);
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(),
                        8, this.getBbWidth() * 0.5, 0.05, this.getBbWidth() * 0.5, 0.1);
                if (this.skillTicks >= 18) {
                    Vec3 to = target.position().subtract(this.position());
                    this.chargeDir = new Vec3(to.x, 0, to.z).normalize();
                    float yaw = (float) (Math.atan2(this.chargeDir.z, this.chargeDir.x) * (180.0 / Math.PI)) - 90.0f;
                    this.setYRot(yaw);
                    this.setYBodyRot(yaw);
                    this.setYHeadRot(yaw);
                    this.startSkill(SKILL_CHARGE);
                }
            }
            case SKILL_CHARGE -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.chargeDir.x * 0.75, this.getDeltaMovement().y, this.chargeDir.z * 0.75);
                if (this.skillTicks % 3 == 0) this.playSound(SoundEvents.RAVAGER_STEP, 1.5f, 0.6f);
                for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5),
                        e -> e != this && e.isAlive() && !(e instanceof BulgasariEntity))) {
                    if (hit.hurtServer(level, this.damageSources().mobAttack(this), CHARGE_DAMAGE)) {
                        hit.knockback(2.2, -this.chargeDir.x, -this.chargeDir.z);
                        hit.push(0, 0.4, 0);
                        this.gnawIronGear(level, hit);
                        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 2.0f, 0.5f);
                    }
                    this.endSkill(120);
                    return;
                }
                if ((this.skillTicks > 3 && this.horizontalCollision) || this.skillTicks >= 26) {
                    this.endSkill(120);
                }
            }
            default -> this.endSkill(40);
        }
    }

    private void startSkill(int skill) {
        this.skill = skill;
        this.skillTicks = 0;
    }

    private void endSkill(int cooldown) {
        this.skill = SKILL_NONE;
        this.skillCooldown = cooldown + this.random.nextInt(40);
    }

    /** 쇠바늘 털을 곤두세워 둘레를 찌른다. */
    private void spikeBurst(ServerLevel level) {
        this.playSound(SoundEvents.TRIDENT_RETURN, 2.0f, 0.5f);
        this.playSound(SoundEvents.ANVIL_LAND, 1.0f, 1.4f);
        for (int i = 0; i < 40; i++) {
            double a = i / 40.0 * Math.PI * 2.0;
            for (double r = 1.0; r <= SPIKE_RADIUS; r += 1.25) {
                level.sendParticles(ParticleTypes.CRIT, this.getX() + Math.cos(a) * r, this.getY(0.4), this.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SPIKE_RADIUS, 2.0, SPIKE_RADIUS),
                e -> e != this && e.isAlive() && !(e instanceof BulgasariEntity) && e.distanceTo(this) < SPIKE_RADIUS + this.getBbWidth() * 0.5)) {
            if (e.hurtServer(level, this.damageSources().mobAttack(this), SPIKE_DAMAGE)) {
                com.example.animalfolklore.effect.BleedingEffect.apply(e, 60, this);
                this.gnawIronGear(level, e);
            }
        }
    }

    /**
     * 불사의 쇠 몸: 불이 붙어 있지 않으면 쓰러지지 않는다 (체력 1로 버틴다). 불 피해나 /kill은 그대로 들어간다.
     */
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof BulgasariEntity b) || !(b.level() instanceof ServerLevel level)) return;
        DamageSource src = event.getSource();
        if (b.isOnFire() || src.is(DamageTypeTags.IS_FIRE) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
        b.setHealth(1.0f);
        level.sendParticles(ParticleTypes.CRIT, b.getX(), b.getY(0.6), b.getZ(), 30, b.getBbWidth() * 0.5, b.getBbHeight() * 0.3, b.getBbWidth() * 0.5, 0.2);
        b.playSound(SoundEvents.ANVIL_USE, 1.5f, 0.6f);
        if (!b.warnedImmortal || b.tickCount % 200 == 0) {
            b.warnedImmortal = true;
            for (net.minecraft.server.level.ServerPlayer p : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, b.getBoundingBox().inflate(32))) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.bulgasari.immortal")
                        .withStyle(net.minecraft.ChatFormatting.GOLD), true);
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }

    // ------------------------------------------------------------------ 전투

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity) this.angryTicks = 200;
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 3.0f; // 불로 물리친다
        } else if (source.getDirectEntity() instanceof LivingEntity attacker && source.getDirectEntity() == source.getEntity()
                && !source.is(DamageTypeTags.IS_PROJECTILE)
                && isIronWeapon(attacker.getMainHandItem())) {
            amount *= 0.5f; // 쇠붙이는 먹어 버린다
            attacker.getMainHandItem().hurtAndBreak(2, attacker, net.minecraft.world.entity.EquipmentSlot.MAINHAND); // 내구도 3배(기본 1 + 2)
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
            this.playSound(SoundEvents.ANVIL_HIT, 0.5f, 1.8f);
        }
        return super.hurtServer(level, source, amount);
    }

    private static boolean isIronWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.IRON_SWORD || item == Items.IRON_AXE || item == Items.IRON_PICKAXE
                || item == Items.IRON_SHOVEL || item == Items.IRON_HOE
                || item == com.example.animalfolklore.registry.ModItems.CURSED_CLAW_BLADE.get(); // 철 검이 바탕
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 0.7f);
            if (target instanceof LivingEntity living) {
                this.gnawIronGear(level, living);
            }
        }
        return hit;
    }

    /**
     * 맞은 상대가 입고 든 쇠 장비의 내구도가 3배로 닳는다.
     * 갑옷은 맞을 때마다 보통 (피해/4, 최소 1)만큼 닳으니 그 2배를 더 깎고, 든 쇠 무기·도구도 같은 만큼 3배로 깎는다.
     */
    private void gnawIronGear(ServerLevel level, LivingEntity target) {
        int wear = Math.max(1, (int) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0f));
        boolean any = false;
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.isEmpty() || !isIronGear(stack)) {
                continue;
            }
            boolean armor = slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR;
            stack.hurtAndBreak(armor ? wear * 2 : wear * 3, target, slot);
            any = true;
        }
        if (any) {
            this.playSound(SoundEvents.GRINDSTONE_USE, 0.7f, 1.4f);
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
        }
    }

    /** 먹은 쇠를 1.5배의 철 원석으로 돌려준다 (드롭 테이블의 기본 드롭과 별도). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel sl) com.example.animalfolklore.midboss.MidbossLair.report(sl, this.lair);
        if (this.level() instanceof ServerLevel level && this.ironEaten > 0) {
            int raw = Mth.ceil(this.ironEaten * 1.5);
            while (raw > 0) {
                int n = Math.min(raw, 64);
                this.spawnAtLocation(level, new ItemStack(Items.RAW_IRON, n));
                raw -= n;
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    /** 근처(8블록)의 맨눈에 보이는 철광석이나 떨어진 쇠붙이 쪽으로 걸어간다. */
    static class SeekIronGoal extends Goal {
        private final BulgasariEntity bulgasari;
        private @Nullable BlockPos goal;

        SeekIronGoal(BulgasariEntity bulgasari) {
            this.bulgasari = bulgasari;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (bulgasari.getTarget() != null || bulgasari.tickCount % 40 != 0) {
                return false;
            }
            List<ItemEntity> drops = bulgasari.level().getEntitiesOfClass(ItemEntity.class, bulgasari.getBoundingBox().inflate(8.0),
                    e -> ironValue(e.getItem()) > 0);
            if (!drops.isEmpty()) {
                this.goal = drops.get(0).blockPosition();
                return true;
            }
            if (bulgasari.oreCooldown > 0) {
                return false;
            }
            this.goal = bulgasari.findExposedOre(bulgasari.level(), 8);
            return this.goal != null && bulgasari.findExposedOre(bulgasari.level(), 2) == null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.goal != null && bulgasari.getTarget() == null && !bulgasari.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.goal != null) {
                bulgasari.getNavigation().moveTo(this.goal.getX() + 0.5, this.goal.getY(), this.goal.getZ() + 0.5, 0.9);
            }
        }

        @Override
        public void stop() {
            this.goal = null;
        }
    }
}
