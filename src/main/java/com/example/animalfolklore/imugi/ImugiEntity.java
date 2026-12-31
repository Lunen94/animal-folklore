package com.example.animalfolklore.imugi;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.entity.BossEffects;
import com.example.animalfolklore.entity.BossPart;
import com.example.animalfolklore.palace.PalaceRegistry;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 이무기 (한국 설화): 천 년을 물속에서 기다려 용이 되려는 뱀. 사방신급 보스. 산골의 <b>이무기의 소</b>(폭포 아래 호수)에 산다.
 * <ul>
 *   <li><b>물어뜯기</b> 14 + 출혈, <b>독니</b> 18 + 독 II 8초 (머리를 젖혔다가 덮친다).</li>
 *   <li><b>조이기</b>: 목에 휘감아 속박 5초 (1초마다 5). 그동안 이무기에게 80 넘게 피해를 주면 풀려난다.</li>
 *   <li><b>꼬리 내려치기</b>: 몸을 돌려 꼬리를 들어 내리친다. 맞으면 20 + 기절 3초. 꼬리는 4초 동안 땅 위에 드러난다 (꼬리에 주는 피해 2.5배).</li>
 *   <li><b>고압의 물줄기</b>: 1초 모은 뒤 2초 동안 물줄기 (0.2초마다 6 + 밀침, 사거리 30).</li>
 * </ul>
 * <b>숨겨진 이무기</b>: 비 오는 날 여의주를 지니고 소에 가면 적의 없는 이무기가 떠오른다. 여의주를 건네면 <b>승천</b>을 시작하고,
 * 90초 동안 몰려드는 잡귀로부터 지켜 내면 신룡이 되어 하늘로 오른다 (지켜 준 사람에게 신룡의 가호와 신역의 제단).
 * 승천에 실패하거나 사람에게 맞으면 분노해 적이 된다.
 */
public class ImugiEntity extends PathfinderMob implements BossPart.Host {
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(ImugiEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FRIENDLY = SynchedEntityData.defineId(ImugiEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_DROP = SynchedEntityData.defineId(ImugiEntity.class, EntityDataSerializers.FLOAT);

    public static final int SWIM = 0, REAR = 1, REND = 2, FANG = 3, CONSTRICT = 4, TAIL_WINDUP = 5, TAIL_EXPOSED = 6, JET = 7, COIL = 8, ASCEND = 9;
    public static final int FANG_WINDUP = 12, TAIL_SLAM_AT = 28, EXPOSED_TIME = 80, JET_CHARGE = 20, JET_TIME = 40, CONSTRICT_TIME = 100;
    public static final int ASCEND_TIME = 1800;
    public static final float SPIRIT_MAX = 100.0f;
    // 기본 공격 30: 약패턴 = 15, 독니 = 큰 패턴 ×1.3, 꼬리 내려치기 = ×1.5
    private static final float WEAK = 15.0f, FANG_DMG = 39.0f, TAIL_DMG = 45.0f;
    private final com.example.animalfolklore.combat.Patterns.BigGate bigGate = new com.example.animalfolklore.combat.Patterns.BigGate(15, 5);
    private final java.util.List<Vec3> standMarks = new java.util.ArrayList<>();
    private final com.example.animalfolklore.arena.ArenaDevices devices = new com.example.animalfolklore.arena.ArenaDevices();
    /** 발악 1: 승천 시도 — 하늘로 솟구침 (체력 50%, 7초, 반칸형). 서 있던 자리의 낙뢰 표식을 벗어나거나 건물 안 */
    private final com.example.animalfolklore.combat.Desperation desp0 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.imugi.0", 0.5f, 7, com.example.animalfolklore.combat.Desperation.Kind.HALF, 40)
            .onStart((l, b, left, total) -> {
                this.standMarks.clear();
                for (Player p : l.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40))) this.standMarks.add(p.position());
            })
            .onTick((l, b, left, total) -> {
                if (left % 4 == 0) for (Vec3 m : this.standMarks) com.example.animalfolklore.combat.Desperation.drawCircle(l, m, 3, ParticleTypes.ELECTRIC_SPARK);
                if (left % 5 == 0) l.sendParticles(ParticleTypes.LARGE_SMOKE, b.getX(), b.getY() + 20, b.getZ(), 60, 20, 2, 20, 0);
            });
    /** 발악 2: 대홍수 (체력 20%, 10초, 전멸형). 12칸 위로 오르거나 배 위에 서라 */
    private final com.example.animalfolklore.combat.Desperation desp1 = new com.example.animalfolklore.combat.Desperation("desperation.animalfolklore.imugi.1", 0.2f, 10, com.example.animalfolklore.combat.Desperation.Kind.WIPE, 44)
            .devices(this.devices, com.example.animalfolklore.arena.GimmickPadBlock.Kind.HIGH)
            .onTick((l, b, left, total) -> {
                if (left % 2 == 0) l.sendParticles(ParticleTypes.FALLING_WATER, b.getX(), b.getY() + 16, b.getZ(), 120, 24, 2, 24, 0);
                if (left % 4 == 0) l.sendParticles(ParticleTypes.SPLASH, b.getX(), b.getY() + 1, b.getZ(), 80, 20, 1, 20, 0.2);
            });
    {
        this.desp0.safe(((com.example.animalfolklore.combat.Desperation.Safe) (l, b, e) -> {
            for (Vec3 m : this.standMarks) if (Math.hypot(e.getX() - m.x, e.getZ() - m.z) < 3) return false;
            return true;
        }).or(com.example.animalfolklore.combat.Desperation.covered(2)));
        this.desp1.safe(com.example.animalfolklore.combat.Desperation.high(this.desp1, 12).or(this.devices.towerTop()).or(com.example.animalfolklore.combat.Desperation.riding()));
    }
    static final String WAVE_TAG = "animalfolklore_ascension";
    private static final Set<ResourceKey<MobEffect>> POISON = Set.of(MobEffects.POISON.unwrapKey().orElseThrow());

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.imugi"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
    private final ServerBossEvent spiritBar = new ServerBossEvent(Component.translatable("bossbar.animalfolklore.imugi.spirit"),
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
    private final ServerBossEvent ascendBar = new ServerBossEvent(Component.translatable("bossbar.animalfolklore.imugi.ascend"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_20);

    private final BossPart head;
    private final BossPart[] segParts = new BossPart[ImugiBody.N - 1];
    private final BossPart tailTip;
    private final BossPart[] parts;

    private @Nullable BlockPos home;
    /** 이 이무기가 사는 소의 심장 (생성 알이면 없음). */
    private @Nullable BlockPos heart;
    private int stateTicks, clientAge, cooldown = 40, aloneTicks, dryTicks, warnCooldown;
    private boolean phaseTwo;
    private @Nullable LivingEntity foe;
    private @Nullable UUID constricted;
    private float constrictTaken;
    private Vec3 jetDir = Vec3.ZERO;
    private float spirit = SPIRIT_MAX;

    public ImugiEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setPersistenceRequired();
        this.setNoGravity(true);
        this.head = new BossPart(this, "head", 2.2f, 2.0f, 1.5f);
        for (int i = 0; i < this.segParts.length; i++) {
            this.segParts[i] = new BossPart(this, "body_" + i, 1.6f, 1.6f, 1.0f);
        }
        this.tailTip = new BossPart(this, "tail", 1.6f, 1.4f, 1.0f);
        List<BossPart> all = new ArrayList<>();
        all.add(this.head);
        all.addAll(List.of(this.segParts));
        all.add(this.tailTip);
        this.parts = all.toArray(new BossPart[0]);
        this.setId(this.getId());
        this.spiritBar.setVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1800.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, SWIM);
        builder.define(DATA_FRIENDLY, false);
        builder.define(DATA_DROP, 0.0f);
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public float stateAge() {
        return this.level().isClientSide() ? this.clientAge : this.stateTicks;
    }

    public float tailDrop() {
        return this.entityData.get(DATA_DROP);
    }

    public boolean isFriendly() {
        return this.entityData.get(DATA_FRIENDLY);
    }

    public boolean isAscending() {
        return this.getState() == ASCEND;
    }

    private void setState(int s) {
        this.entityData.set(DATA_STATE, s);
        this.stateTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) this.clientAge = 0;
    }

    /** 비 오는 날 나타나는 숨겨진 이무기로 만든다. */
    public void makeFriendly(BlockPos home) {
        this.home = home;
        this.entityData.set(DATA_FRIENDLY, true);
        this.setState(COIL);
    }

    public void setHome(BlockPos home) {
        this.home = home;
    }

    public @Nullable BlockPos heart() {
        return this.heart;
    }

    /** 호숫가에 여의주를 지닌(손이나 가방) 사람이 있는가. */
    static boolean pearlNear(ServerLevel level, BlockPos surface) {
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(surface).inflate(40, 24, 40), p -> !p.isSpectator())) {
            var inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(PalaceRegistry.DRAGON_PEARL.get())) return true;
            }
        }
        return false;
    }

    /** 소에서 이무기가 떠오른다 (비 오는 날 여의주를 지닌 사람이 오면 숨겨진 이무기). */
    public static void rise(ServerLevel level, BlockPos heart, BlockPos surface, net.minecraft.world.entity.LivingEntity near) {
        ImugiEntity imugi = ImugiRegistry.IMUGI.get().create(level, EntitySpawnReason.STRUCTURE);
        if (imugi == null) return;
        imugi.snapTo(surface.getX() + 0.5, surface.getY(), surface.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
        imugi.heart = heart;
        boolean hidden = level.isRaining() && pearlNear(level, surface);
        if (hidden) imugi.makeFriendly(surface);
        else imugi.setHome(surface);
        level.addFreshEntity(imugi);
        level.sendParticles(ParticleTypes.SPLASH, surface.getX() + 0.5, surface.getY() + 1, surface.getZ() + 0.5, 200, 4, 0.5, 4, 0.3);
        level.playSound(null, surface, hidden ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 4.0f, 0.4f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(surface).inflate(64))) {
            p.displayClientMessage(Component.translatable(hidden ? "message.animalfolklore.imugi.hidden" : "message.animalfolklore.imugi.appears")
                    .withStyle(hidden ? ChatFormatting.AQUA : ChatFormatting.DARK_GREEN), false);
        }
    }

    // ------------------------------------------------------------------ 부위

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, BossPart part, DamageSource source, float amount) {
        if (this.getState() == TAIL_EXPOSED) {
            if (part == this.tailTip) amount *= 2.5f;
            else for (int i = 6; i < this.segParts.length; i++) if (part == this.segParts[i]) amount *= 2.5f;
        }
        return this.hurtServer(level, source, amount);
    }

    float[][] points() {
        return ImugiBody.points(this.level().getGameTime(), this.getState(), this.stateAge(), this.tailDrop());
    }

    Vec3 modelToWorld(float mx, float my, float mz) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double left = mx * ImugiBody.UNIT, forward = -mz * ImugiBody.UNIT, up = (24.0f - my) * ImugiBody.UNIT;
        return new Vec3(this.getX() + Mth.cos(yaw) * left - Mth.sin(yaw) * forward, this.getY() + up,
                this.getZ() + Mth.sin(yaw) * left + Mth.cos(yaw) * forward);
    }

    private Vec3 headPoint(float[][] p) {
        return this.modelToWorld(p[0][0] + (p[0][0] - p[1][0]) * 0.6f, p[0][1] + (p[0][1] - p[1][1]) * 0.6f, p[0][2] + (p[0][2] - p[1][2]) * 0.6f);
    }

    private void tickParts() {
        float[][] p = this.points();
        int n = ImugiBody.N;
        place(this.head, this.headPoint(p));
        for (int i = 0; i < n - 1; i++) {
            place(this.segParts[i], this.modelToWorld((p[i][0] + p[i + 1][0]) * 0.5f, (p[i][1] + p[i + 1][1]) * 0.5f, (p[i][2] + p[i + 1][2]) * 0.5f));
        }
        float[] a = p[n - 1], b = p[n - 2];
        place(this.tailTip, this.modelToWorld(a[0] + (a[0] - b[0]) * 0.5f, a[1] + (a[1] - b[1]) * 0.5f, a[2] + (a[2] - b[2]) * 0.5f));
    }

    private static void place(BossPart part, Vec3 center) {
        part.moveTo(center.subtract(0.0, part.getBbHeight() * 0.5, 0.0));
    }

    public Vec3 mouth() {
        return this.head.getBoundingBox().getCenter();
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        // 신수의 저항 (이무기의 영역: 독)
        return BossEffects.canAffect(this, effect, POISON);
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        MobEffectInstance halved = BossEffects.halved(effect);
        boolean added = super.addEffect(halved, source);
        if (added) BossEffects.onAdded(this, halved);
        return added;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL)
                || source.is(DamageTypes.LIGHTNING_BOLT)) return false;
        Entity attacker = source.getEntity();
        if (this.isAscending()) {
            if (source.is(DamageTypes.GENERIC_KILL)) return super.hurtServer(level, source, amount);
            if (attacker instanceof Player p) {
                if (this.warnCooldown <= 0) {
                    p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.dont_hurt").withStyle(ChatFormatting.YELLOW), true);
                    this.warnCooldown = 40;
                }
                return false;
            }
            this.spirit = Math.max(0, this.spirit - amount);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_HURT, SoundSource.HOSTILE, 1.5f, 1.4f);
            if (this.spirit <= 0) this.failAscension(level);
            return false;
        }
        if (this.isFriendly() && attacker instanceof Player p && !p.isCreative()) {
            this.enrage(level, "message.animalfolklore.imugi.angered");
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.getState() == CONSTRICT) {
            this.constrictTaken += amount;
            if (this.constrictTaken >= 80) this.release(level);
        }
        if (hurt && attacker instanceof LivingEntity le && this.foe == null) this.foe = le;
        return hurt;
    }

    private void enrage(ServerLevel level, String message) {
        this.entityData.set(DATA_FRIENDLY, false);
        this.setState(REAR);
        this.cooldown = 30;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3.0f, 0.5f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.displayClientMessage(Component.translatable(message).withStyle(ChatFormatting.DARK_RED), false);
        }
    }

    private boolean isFoe(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof ImugiEntity) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof com.example.animalfolklore.standin.StandInEntity) return true;   // 시험용 대타
        return e == this.foe || (e instanceof Mob m && m.getTarget() == this);
    }

    // ------------------------------------------------------------------ 상호작용 (숨겨진 이무기)

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isFriendly() || this.isAscending()) return super.mobInteract(player, hand);
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        ServerLevel level = (ServerLevel) this.level();
        if (!stack.is(PalaceRegistry.DRAGON_PEARL.get())) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.imugi.wants_pearl").withStyle(ChatFormatting.AQUA), false);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.DOLPHIN_AMBIENT_WATER, SoundSource.NEUTRAL, 2.0f, 0.5f);
            return InteractionResult.SUCCESS;
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        this.startAscension(level);
        return InteractionResult.SUCCESS;
    }

    // ------------------------------------------------------------------ 승천 방어전

    private void startAscension(ServerLevel level) {
        this.setState(ASCEND);
        this.spirit = SPIRIT_MAX;
        level.setWeatherParameters(0, ASCEND_TIME + 600, true, true);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 4.0f, 0.5f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.ascend_start").withStyle(ChatFormatting.GOLD), false);
        }
    }

    private void tickAscension(ServerLevel level) {
        int t = this.stateTicks;
        BlockPos c = this.home != null ? this.home : this.blockPosition();
        this.setDeltaMovement(Vec3.ZERO);
        if (t % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2 + t / 60.0, this.getZ(), 6, 2.5, 3, 2.5, 0.02);
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY(), this.getZ(), 10, 3, 0.5, 3, 0.1);
        }
        if (t % 70 == 35) {
            LightningBolt bolt = Cue.QUIET_BOLT.get().create(level, EntitySpawnReason.EVENT);   // 소리 작은 번개
            if (bolt != null) {
                double a = this.random.nextDouble() * Math.PI * 2, r = 8 + this.random.nextDouble() * 16;
                bolt.snapTo(c.getX() + Math.cos(a) * r, level.getHeight(Heightmap.Types.MOTION_BLOCKING, c.getX() + (int) (Math.cos(a) * r), c.getZ() + (int) (Math.sin(a) * r)),
                        c.getZ() + Math.sin(a) * r);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        int players = Math.max(1, level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64), p -> !p.isSpectator()).size());
        if (t == 40) this.wave(level, c, 0, players);
        else if (t == 440) this.wave(level, c, 1, players);
        else if (t == 840) this.wave(level, c, 2, players);
        else if (t == 1240) this.wave(level, c, 3, players);
        if (t % 40 == 0) {   // 잡귀들은 이무기를 노린다
            for (Mob m : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(64), m -> m.getTags().contains(WAVE_TAG))) {
                if (m.getTarget() == null || (!(m.getTarget() instanceof Player) && m.getTarget() != this)) m.setTarget(this);
                else if (m.getTarget() instanceof Player && this.random.nextInt(3) == 0) m.setTarget(this);
            }
        }
        this.spiritBar.setProgress(this.spirit / SPIRIT_MAX);
        this.ascendBar.setProgress(Math.min(1.0f, t / (float) ASCEND_TIME));
        if (t >= ASCEND_TIME) this.succeedAscension(level);
    }

    private void wave(ServerLevel level, BlockPos c, int wave, int players) {
        List<EntityType<? extends Mob>> kinds = new ArrayList<>();
        switch (wave) {
            case 0 -> { add(kinds, EntityType.ZOMBIE, 3 + players); add(kinds, EntityType.DROWNED, 2 + players / 2); }
            case 1 -> { add(kinds, EntityType.SKELETON, 2 + players); add(kinds, EntityType.VINDICATOR, 2); add(kinds, EntityType.WITCH, 1); }
            case 2 -> { add(kinds, EntityType.PHANTOM, 3); add(kinds, EntityType.VINDICATOR, 2 + players / 2); add(kinds, EntityType.EVOKER, 1); }
            default -> { add(kinds, ModEntities.JIANGSHI.get(), 3 + players / 2); add(kinds, ModEntities.REDCAP.get(), 2); add(kinds, ModEntities.WATER_GHOST.get(), 1); }
        }
        for (EntityType<? extends Mob> type : kinds) {
            Mob mob = type.create(level, EntitySpawnReason.EVENT);
            if (mob == null) continue;
            Vec3 at = this.spawnSpot(level, c, type == EntityType.DROWNED);
            if (type == EntityType.PHANTOM) at = at.add(0, 12, 0);
            mob.snapTo(at.x, at.y, at.z, this.random.nextFloat() * 360, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(at)), EntitySpawnReason.EVENT, null);
            mob.addTag(WAVE_TAG);
            mob.setPersistenceRequired();
            mob.setTarget(this);
            level.addFreshEntity(mob);
            level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 1, at.z, 12, 0.4, 0.8, 0.4, 0.02);
        }
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.wave", wave + 1).withStyle(ChatFormatting.RED), true);
        }
        level.playSound(null, c, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 6.0f, 1.0f);
    }

    private static void add(List<EntityType<? extends Mob>> list, EntityType<? extends Mob> type, int count) {
        for (int i = 0; i < count; i++) list.add(type);
    }

    /** 호수 둘레 땅 (물속이면 물낯). */
    private Vec3 spawnSpot(ServerLevel level, BlockPos c, boolean water) {
        Vec3 fallback = null;
        for (int tries = 0; tries < 12; tries++) {
            double a = this.random.nextDouble() * Math.PI * 2, r = 12 + this.random.nextDouble() * 10;
            int x = c.getX() + (int) Math.round(Math.cos(a) * r), z = c.getZ() + (int) Math.round(Math.sin(a) * r);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            boolean wet = level.getFluidState(new BlockPos(x, y - 1, z)).isSource();
            Vec3 v = new Vec3(x + 0.5, y, z + 0.5);
            if (wet == water) return v;
            if (fallback == null) fallback = v;
        }
        return fallback != null ? fallback : Vec3.atBottomCenterOf(c.above());
    }

    private void clearWaves(ServerLevel level) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(96), m -> m.getTags().contains(WAVE_TAG))) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1, m.getZ(), 15, 0.3, 0.6, 0.3, 0.05);
            m.discard();
        }
    }

    private void failAscension(ServerLevel level) {
        this.removeAscendBars();
        this.enrage(level, "message.animalfolklore.imugi.ascend_failed");
    }

    private void succeedAscension(ServerLevel level) {
        this.removeAscendBars();
        this.clearWaves(level);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (bolt != null) {
            bolt.snapTo(this.getX(), this.getY(), this.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        DivineDragonEntity dragon = ImugiRegistry.DIVINE_DRAGON.get().create(level, EntitySpawnReason.EVENT);
        if (dragon != null) {
            dragon.snapTo(this.getX(), this.getY() + 12, this.getZ(), this.getYRot(), 0);
            dragon.setHome(this.home != null ? this.home : this.blockPosition());
            level.addFreshEntity(dragon);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 6.0f, 1.2f);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 8, this.getZ(), 400, 6, 10, 6, 0.3);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64), p -> !p.isSpectator())) {
            DivineBlessing.grant(p);
            ItemStack altar = new ItemStack(ImugiRegistry.SANCTUARY_ALTAR_ITEM.get());
            if (!p.getInventory().add(altar)) p.drop(altar, false);
            p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.ascended").withStyle(ChatFormatting.GOLD), false);
        }
        if (this.heart != null) ImugiPoolHeartBlock.report(level, this.heart, true);
        this.discard();
    }

    private void removeAscendBars() {
        this.spiritBar.removeAllPlayers();
        this.ascendBar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 행동

    @Override
    public void tick() {
        Vec3 before = this.position();
        super.tick();
        if (this.level().isClientSide()) this.clientAge++;
        else {
            this.stateTicks++;
            if (!this.isAscending()) BossEffects.afterTick(this, before);
        }
        this.tickParts();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = this.blockPosition();
        if (this.warnCooldown > 0) this.warnCooldown--;
        this.tickBars(level);
        if (this.isAscending()) {
            this.tickAscension(level);
            return;
        }
        if (this.isFriendly()) {
            this.tickFriendly(level);
            return;
        }
        if (!this.phaseTwo && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.phaseTwo = true;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3.0f, 0.4f);
        }
        if (this.constricted != null) this.tickConstrict(level);
        if (BossEffects.isStunned(this)) return;
        this.pickFoe(level);
        int s = this.getState();
        switch (s) {
            case FANG -> this.tickFang(level);
            case REND -> this.tickRend(level);
            case TAIL_WINDUP -> this.tickTailWindup(level);
            case TAIL_EXPOSED -> {
                if (this.stateTicks % 10 == 0) level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.tailTip.getX(), this.tailTip.getY() + 1.5, this.tailTip.getZ(), 1, 0.3, 0.2, 0.3, 0);
                if (this.stateTicks >= EXPOSED_TIME) this.setState(REAR);
            }
            case JET -> this.tickJet(level);
            case CONSTRICT -> {
                if (this.stateTicks >= CONSTRICT_TIME || this.constricted == null) this.release(level);
            }
            default -> this.tickIdle(level);
        }
    }

    private void tickFriendly(ServerLevel level) {
        this.setDeltaMovement(Vec3.ZERO);
        if (this.getState() != COIL) this.setState(COIL);
        if (!level.isRaining()) {
            if (++this.dryTicks > 600) {
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48))) {
                    p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.leaves").withStyle(ChatFormatting.GRAY), false);
                }
                level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1, this.getZ(), 120, 3, 0.5, 3, 0.2);
                this.discard();
            }
        } else this.dryTicks = 0;
        if (this.tickCount % 200 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.DOLPHIN_AMBIENT_WATER, SoundSource.NEUTRAL, 2.5f, 0.4f);
        }
    }

    private void pickFoe(ServerLevel level) {
        if (this.foe != null && (!this.foe.isAlive() || this.foe.distanceToSqr(this) > 48 * 48 || (this.foe instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            this.foe = null;
        }
        if (this.tickCount % 20 == 0 && (this.foe == null || !(this.foe instanceof Player))) {
            Player best = null;
            double d = 40 * 40;
            for (Player p : level.players()) {
                if (this.isFoe(p) && p.distanceToSqr(this) < d) {
                    d = p.distanceToSqr(this);
                    best = p;
                }
            }
            if (best == null) {   // 시험용 대타
                for (var s : level.getEntitiesOfClass(com.example.animalfolklore.standin.StandInEntity.class, this.getBoundingBox().inflate(40), net.minecraft.world.entity.LivingEntity::isAlive)) {
                    if (s.distanceToSqr(this) < d) { d = s.distanceToSqr(this); this.foe = s; }
                }
            }
            if (best != null) this.foe = best;
        }
        boolean anyone = !level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(96), p -> !p.isSpectator()).isEmpty();
        this.aloneTicks = anyone ? 0 : this.aloneTicks + 1;
        if (this.aloneTicks > 3600) this.discard();
    }

    private void tickIdle(ServerLevel level) {
        LivingEntity f = this.foe;
        int want = f == null ? SWIM : REAR;
        if (this.getState() != want) this.setState(want);
        if (f == null) {
            this.swimTo(Vec3.atBottomCenterOf(this.home), 0.08);
            return;
        }
        this.devices.tick(level, this, com.example.animalfolklore.arena.ArenaDevices.Layout.SHORE, this.home);
        if (this.desp0.tick(level, this) || this.desp1.tick(level, this)) return;
        Vec3 to = f.position().subtract(this.position());
        Vec3 flat = new Vec3(to.x, 0, to.z);
        Vec3 dest = flat.lengthSqr() > 36 ? f.position().subtract(flat.normalize().scale(6)) : this.position();
        this.swimTo(dest, this.phaseTwo ? 0.3 : 0.22);
        this.faceTowards(f.position(), 0.15f);
        if (--this.cooldown > 0) return;
        double d = this.mouth().distanceTo(f.position().add(0, f.getBbHeight() * 0.5, 0));
        float r = this.random.nextFloat();
        boolean big = this.bigGate.ready(this.tickCount);
        if (big && d <= 22) {   // 큰 패턴: 독니(가까이) / 꼬리 내려치기
            this.bigGate.bigUsed(this.tickCount);
            if (d <= 7) this.setState(FANG);
            else this.startTail(level);
        } else if (d <= 7) {
            this.bigGate.weakUsed();
            if (r < 0.6f || this.constricted != null) this.setState(REND);
            else this.startConstrict(level, f);
        } else if (d <= 22) {
            this.bigGate.weakUsed();
            this.startJet(level);
        } else if (d <= 32) {
            this.bigGate.weakUsed();
            this.startJet(level);
        } else {
            this.cooldown = 10;
            return;
        }
        this.cooldown = (int) ((40 + this.random.nextInt(30)) * (this.phaseTwo ? 0.6f : 1.0f));
    }

    /** 집(호수 가운데)에서 22블록 안, 같은 높이에서 움직인다. */
    private void swimTo(Vec3 dest, double speed) {
        BlockPos h = this.home;
        Vec3 c = Vec3.atBottomCenterOf(h);
        Vec3 off = new Vec3(dest.x - c.x, 0, dest.z - c.z);
        if (off.length() > 22) off = off.normalize().scale(22);
        Vec3 goal = new Vec3(c.x + off.x, h.getY(), c.z + off.z);
        Vec3 d = goal.subtract(this.position());
        Vec3 v = d.length() > speed ? d.normalize().scale(speed) : d;
        this.move(MoverType.SELF, v);
        this.setDeltaMovement(Vec3.ZERO);
        if (this.getState() == SWIM && v.horizontalDistanceSqr() > 1.0e-4) {
            this.faceYaw((float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0f, 0.06f);
        }
    }

    private void faceYaw(float yaw, float speed) {
        this.setYRot(Mth.rotLerp(speed, this.getYRot(), yaw));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void faceTowards(Vec3 point, float speed) {
        Vec3 d = point.subtract(this.position());
        this.faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f, speed);
    }

    private List<LivingEntity> foesNear(Vec3 c, double r) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), e -> this.isFoe(e) && e.getBoundingBox().getCenter().distanceTo(c) <= r + e.getBbWidth() * 0.5);
    }

    // ---- 물어뜯기 · 독니
    private void markBite(ServerLevel level, double r, int time) {
        Vec3 m = this.mouth();
        double y = this.foe != null ? this.foe.getY() : m.y;
        Cue.cone(level, this, y, Math.hypot(m.x - this.getX(), m.z - this.getZ()) + r, 26.0, time, 0, Cue.POISON);
    }

    private void tickRend(ServerLevel level) {
        if (this.stateTicks == 1) this.markBite(level, 4.0, 7);
        if (this.foe != null) this.faceTowards(this.foe.position(), 0.2f);
        if (this.stateTicks == 7) {
            level.playSound(null, this.mouth().x, this.mouth().y, this.mouth().z, SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 2.0f, 0.6f);
            for (LivingEntity e : this.foesNear(this.mouth(), 4.0)) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), WEAK)) BleedingEffect.apply(e, 100, this);
            }
        }
        if (this.stateTicks >= 16) this.setState(REAR);
    }

    private void tickFang(ServerLevel level) {
        if (this.foe != null && this.stateTicks < FANG_WINDUP) this.faceTowards(this.foe.position(), 0.3f);
        if (this.stateTicks == 1) this.markBite(level, 4.5, FANG_WINDUP + 2);
        if (this.stateTicks == 1) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SNIFFER_SCENTING, SoundSource.HOSTILE, 2.5f, 0.4f);
        if (this.stateTicks == FANG_WINDUP + 2) {
            Vec3 m = this.mouth();
            level.playSound(null, m.x, m.y, m.z, SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 2.5f, 0.4f);
            level.sendParticles(ParticleTypes.ITEM_SLIME, m.x, m.y, m.z, 20, 1, 1, 1, 0.1);
            for (LivingEntity e : this.foesNear(m, 4.5)) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), FANG_DMG)) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1), this);
                }
            }
        }
        if (this.stateTicks >= FANG_WINDUP + 12) this.setState(REAR);
    }

    // ---- 조이기
    private void startConstrict(ServerLevel level, LivingEntity f) {
        this.setState(CONSTRICT);
        this.constricted = f.getUUID();
        this.constrictTaken = 0;
        f.addEffect(new MobEffectInstance(ModEffects.BINDING, CONSTRICT_TIME, 0), this);
        level.playSound(null, f.getX(), f.getY(), f.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 2.0f, 0.4f);
        if (f instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("message.animalfolklore.imugi.constricted").withStyle(ChatFormatting.DARK_GREEN), true);
    }

    private void tickConstrict(ServerLevel level) {
        Entity e = level.getEntity(this.constricted);
        if (!(e instanceof LivingEntity le) || !le.isAlive() || this.getState() != CONSTRICT) {
            this.constricted = null;
            return;
        }
        float[][] p = this.points();
        Vec3 neck = this.modelToWorld(p[2][0], p[2][1], p[2][2]).subtract(0, le.getBbHeight() * 0.5, 0);
        if (le.position().distanceTo(neck) > 1.2) {
            if (le instanceof ServerPlayer sp) sp.teleportTo(neck.x, neck.y, neck.z);
            else le.setPos(neck.x, neck.y, neck.z);
        }
        le.setDeltaMovement(Vec3.ZERO);
        le.hurtMarked = true;
        if (this.stateTicks % 20 == 10) le.hurtServer(level, this.damageSources().mobAttack(this), 5.0f);
        if (this.stateTicks % 5 == 0) level.sendParticles(ParticleTypes.CRIT, le.getX(), le.getY() + 1, le.getZ(), 3, 0.4, 0.5, 0.4, 0.05);
    }

    private void release(ServerLevel level) {
        if (this.constricted != null && level.getEntity(this.constricted) instanceof LivingEntity le) {
            le.removeEffect(ModEffects.BINDING);
            le.setDeltaMovement(this.forward().scale(0.8).add(0, 0.5, 0));
            le.hurtMarked = true;
        }
        this.constricted = null;
        this.setState(REAR);
        this.cooldown = Math.max(this.cooldown, 30);
    }

    private Vec3 forward() {
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
    }

    // ---- 꼬리 내려치기: 몸을 돌려(꼬리를 상대 쪽으로) 들어 올렸다 내리친다
    private void startTail(ServerLevel level) {
        this.setState(TAIL_WINDUP);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.5f);
    }

    private void tickTailWindup(ServerLevel level) {
        int t = this.stateTicks;
        if (this.foe != null && t < 12) {
            Vec3 d = this.foe.position().subtract(this.position());
            this.faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) + 90.0f, 0.25f);   // 꼬리(뒤)를 상대 쪽으로
        }
        if (t == 12) {
            float[][] flat = ImugiBody.points(level.getGameTime(), TAIL_EXPOSED, 0, 0);
            Vec3 tip = this.modelToWorld(flat[ImugiBody.N - 3][0], flat[ImugiBody.N - 3][1], flat[ImugiBody.N - 3][2]);
            int g = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(tip.x), Mth.floor(tip.z));
            double waterY = this.getY() + (24 - ImugiBody.WATER_Y) * ImugiBody.UNIT;
            this.entityData.set(DATA_DROP, (float) Mth.clamp((waterY - g - 0.3) / ImugiBody.UNIT, -30, 30));
        }
        if (t == 13) {
            float[][] flat = ImugiBody.points(level.getGameTime(), TAIL_EXPOSED, 0, this.tailDrop());
            Vec3 a = this.modelToWorld(flat[6][0], flat[6][1], flat[6][2]), b = this.modelToWorld(flat[ImugiBody.N - 1][0], flat[ImugiBody.N - 1][1], flat[ImugiBody.N - 1][2]);
            Cue.line(level, this, new Vec3(a.x, b.y + 0.5, a.z), b.subtract(a), b.subtract(a).horizontalDistance() + 3.0, 6.4, TAIL_SLAM_AT - 13, Cue.DANGER);
            Cue.warn(level, this, true);
        }
        if (t > 12 && t < TAIL_SLAM_AT && t % 3 == 0) {   // 떨어질 자리 예고
            float[][] flat = ImugiBody.points(level.getGameTime(), TAIL_EXPOSED, 0, this.tailDrop());
            for (int i = 6; i < ImugiBody.N; i += 2) {
                Vec3 v = this.modelToWorld(flat[i][0], flat[i][1], flat[i][2]);
                level.sendParticles(ParticleTypes.CLOUD, v.x, v.y + 0.2, v.z, 3, 1.2, 0.05, 1.2, 0);
            }
        }
        if (t == TAIL_SLAM_AT) {
            this.setState(TAIL_EXPOSED);
            float[][] p = this.points();
            Cue.impact(level, this, this.tailTip.position(), 7.0, 2.0f, Cue.EARTH);
            level.playSound(null, this.tailTip.getX(), this.tailTip.getY(), this.tailTip.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 0.6f);
            List<LivingEntity> hit = new ArrayList<>();
            for (int i = 6; i < ImugiBody.N; i++) {
                Vec3 v = this.modelToWorld(p[i][0], p[i][1], p[i][2]);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), v.x, v.y + 0.3, v.z, 25, 1.2, 0.2, 1.2, 0.2);
                level.sendParticles(ParticleTypes.SPLASH, v.x, v.y + 0.3, v.z, 25, 1.2, 0.2, 1.2, 0.2);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(v, v).inflate(3.0, 3.0, 3.0), this::isFoe)) {
                    if (!hit.contains(e)) hit.add(e);
                }
            }
            for (LivingEntity e : hit) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), TAIL_DMG)) {
                    e.addEffect(new MobEffectInstance(ModEffects.STUN, 60, 0), this);
                }
            }
            for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48))) {
                sp.displayClientMessage(Component.translatable("message.animalfolklore.imugi.tail_exposed").withStyle(ChatFormatting.GREEN), true);
            }
        }
    }

    // ---- 고압의 물줄기
    private void startJet(ServerLevel level) {
        this.setState(JET);
        this.jetDir = this.foe != null ? this.foe.getEyePosition().subtract(this.mouth()).normalize() : this.forward();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 3.0f, 0.5f);
        Cue.line(level, this, this.foe != null ? this.foe.getY() : this.mouth().y, 30.0, 3.0, JET_CHARGE, JET_TIME, Cue.WATER);
    }

    private void tickJet(ServerLevel level) {
        int t = this.stateTicks;
        Vec3 m = this.mouth();
        if (this.foe != null) {
            this.faceTowards(this.foe.position(), 0.12f);
            Vec3 want = this.foe.getEyePosition().subtract(m).normalize();
            this.jetDir = this.jetDir.lerp(want, t < JET_CHARGE ? 0.5 : (this.phaseTwo ? 0.14 : 0.09)).normalize();
        }
        if (t < JET_CHARGE) {
            level.sendParticles(ParticleTypes.BUBBLE_POP, m.x, m.y, m.z, 6, 0.6, 0.6, 0.6, 0.05);
        } else {
            Vec3 end = m.add(this.jetDir.scale(30));
            var clip = level.clip(new ClipContext(m, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            double len = clip.getLocation().distanceTo(m);
            for (double s = 1; s < len; s += 0.8) {
                Vec3 v = m.add(this.jetDir.scale(s));
                level.sendParticles(ParticleTypes.SPLASH, v.x, v.y, v.z, 3, 0.15, 0.15, 0.15, 0.1);
                if (((int) (s * 10)) % 3 == 0) level.sendParticles(ParticleTypes.CLOUD, v.x, v.y, v.z, 1, 0.1, 0.1, 0.1, 0.01);
            }
            if (t % 10 == 0) level.playSound(null, m.x, m.y, m.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 2.0f, 0.6f);
            if (t % 4 == 0) {
                Vec3 to = m.add(this.jetDir.scale(len));
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(m, to).inflate(1.6), this::isFoe)) {
                    Vec3 c = e.getBoundingBox().getCenter();
                    double along = Mth.clamp(c.subtract(m).dot(this.jetDir), 0, len);
                    if (c.distanceTo(m.add(this.jetDir.scale(along))) <= 1.4 + e.getBbWidth() * 0.5) {
                        if (e.hurtServer(level, com.example.animalfolklore.combat.BossElement.WATER.by(level, this), 6.0f)) {
                            e.push(this.jetDir.x * 0.9, 0.15 + this.jetDir.y * 0.4, this.jetDir.z * 0.9);
                            e.hurtMarked = true;
                            e.clearFire();
                        }
                    }
                }
            }
        }
        if (t >= JET_CHARGE + JET_TIME) this.setState(REAR);
    }

    // ------------------------------------------------------------------ 체력바

    private void tickBars(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) return;
        boolean hostile = !this.isFriendly() && !this.isAscending();
        for (ServerPlayer p : level.players()) {
            boolean near = p.distanceToSqr(this) < 64 * 64;
            sync(this.bossBar, p, near && hostile);
            sync(this.spiritBar, p, near && this.isAscending());
            sync(this.ascendBar, p, near && this.isAscending());
        }
    }

    private static void sync(ServerBossEvent bar, ServerPlayer p, boolean show) {
        if (show && !bar.getPlayers().contains(p)) bar.addPlayer(p);
        else if (!show && bar.getPlayers().contains(p)) bar.removePlayer(p);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.heart != null && this.level() instanceof ServerLevel sl) ImugiPoolHeartBlock.report(sl, this.heart, false);
        this.bossBar.removeAllPlayers();
        this.removeAscendBars();
        if (this.constricted != null && this.level() instanceof ServerLevel sl) this.release(sl);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
        this.removeAscendBars();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
        this.spiritBar.removePlayer(player);
        this.ascendBar.removePlayer(player);
    }

    // ------------------------------------------------------------------ 저장

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putIntArray("Home", new int[]{this.home.getX(), this.home.getY(), this.home.getZ()});
        if (this.heart != null) out.putIntArray("Heart", new int[]{this.heart.getX(), this.heart.getY(), this.heart.getZ()});
        out.putBoolean("Friendly", this.isFriendly());
        out.putBoolean("PhaseTwo", this.phaseTwo);
        if (this.isAscending()) {
            out.putInt("Ascend", this.stateTicks);
            out.putFloat("Spirit", this.spirit);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getIntArray("Home").filter(a -> a.length == 3).ifPresent(a -> this.home = new BlockPos(a[0], a[1], a[2]));
        in.getIntArray("Heart").filter(a -> a.length == 3).ifPresent(a -> this.heart = new BlockPos(a[0], a[1], a[2]));
        this.entityData.set(DATA_FRIENDLY, in.getBooleanOr("Friendly", false));
        this.phaseTwo = in.getBooleanOr("PhaseTwo", false);
        int asc = in.getIntOr("Ascend", -1);
        if (asc >= 0) {
            this.setState(ASCEND);
            this.stateTicks = asc;
            this.spirit = in.getFloatOr("Spirit", SPIRIT_MAX);
        } else if (this.isFriendly()) {
            this.setState(COIL);
        }
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isFriendly() ? null : SoundEvents.ELDER_GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0f;
    }
}
