package com.example.animalfolklore.palace;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.entity.BossEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 용왕 (한국 설화, 별주부전): 바다 밑 용궁의 임금. <b>신급</b> 중립 (체력 2400, 방어 22, 공격 22).
 * <ul>
 *   <li>평소에는 옥좌 앞에 서서 손님을 맞는다. 말을 걸면 용궁 이야기를 하고, 토끼발은 메기 신하에게 건네라고 한다.</li>
 *   <li>용왕이나 <b>메기 신하</b>를 때리면 노한다 (보스 체력바). 20초 동안 상대가 없으면 노여움을 풀고 옥좌로 돌아가 체력을 되찾는다.</li>
 *   <li>기술: 홀 내려치기, <b>해일</b>(앞쪽 부채꼴 10블록, 피해 20·밀쳐냄·느려짐), <b>물기둥</b>(상대 발밑과 둘레 다섯 곳이 1.5초 뒤 솟구침, 피해 18),
 *       체력 절반 아래에서 <b>용궁 수병</b>(삼지창 든 드라운드 4) 부르기 한 번, <b>용왕의 노여움</b>(벼락 셋, 피해 24).</li>
 *   <li>신수의 저항: 해로운 효과 시간 절반, 움직임 효과 막음, 기절 뒤 10초 면역. 물의 임금이라 물에 빠지지 않는다.</li>
 * </ul>
 */
public class DragonKingEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_ANGRY = SynchedEntityData.defineId(DragonKingEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CAST = SynchedEntityData.defineId(DragonKingEntity.class, EntityDataSerializers.INT);
    public static final int CAST_WAVE = 1, CAST_GEYSER = 2, CAST_WRATH = 3, CAST_SUMMON = 4;
    private static final double LEASH = 30.0;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.animalfolklore.dragon_king"),
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
    private @Nullable BlockPos home;
    private float homeYaw;
    private int calmTicks;
    private int castTicks;
    private int skillCooldown = 60;
    private int meleeCooldown;
    private boolean summoned;
    private int talk;
    private final List<Vec3> geysers = new ArrayList<>();

    public DragonKingEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 1000;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2400.0)
                .add(Attributes.ARMOR, 22.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 30.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANGRY, false);
        builder.define(DATA_CAST, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    public boolean isAngry() {
        return this.entityData.get(DATA_ANGRY);
    }

    /** 지금 쓰는 기술 (0 = 없음). 렌더러가 자세를 바꾼다. */
    public int cast() {
        return this.entityData.get(DATA_CAST);
    }

    public boolean isPhaseTwo() {
        return this.getHealth() <= this.getMaxHealth() * 0.5f;
    }

    // ------------------------------------------------------------------ 성질

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return BossEffects.canAffect(this, effect, java.util.Set.of());
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        MobEffectInstance halved = BossEffects.halved(effect);
        boolean added = super.addEffect(halved, source);
        if (added) BossEffects.onAdded(this, halved);
        return added;
    }

    @Override
    public void tick() {
        Vec3 before = this.position();
        super.tick();
        if (!this.level().isClientSide()) BossEffects.afterTick(this, before);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && attacker != this && !(attacker instanceof CatfishMinisterEntity)) {
            this.provoke(attacker);
        }
        return hurt;
    }

    /** 용왕이나 신하를 해친 자에게 노한다. */
    public void provoke(LivingEntity attacker) {
        if (attacker instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (!this.isAngry() && this.level() instanceof ServerLevel level) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 3.0f, 0.6f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0))) {
                p.sendSystemMessage(Component.translatable("message.animalfolklore.dragon_king.angry").withStyle(ChatFormatting.DARK_AQUA));
            }
        }
        this.entityData.set(DATA_ANGRY, true);
        this.setTarget(attacker);
        this.calmTicks = 0;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isAngry()) return InteractionResult.PASS;
        if (this.level() instanceof ServerLevel) {
            ItemStack stack = player.getItemInHand(hand);
            String key = stack.is(Items.RABBIT_FOOT) ? "rabbit_foot" : "talk." + (this.talk++ % 4);
            com.example.animalfolklore.talk.Talk.say(player, this, com.example.animalfolklore.talk.Talk.GOLD, Component.translatable("message.animalfolklore.dragon_king." + key));
            this.getLookControl().setLookAt(player);
        }
        return InteractionResult.SUCCESS;
    }

    // ------------------------------------------------------------------ 저장

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putLong("Home", this.home.asLong());
        out.putFloat("HomeYaw", this.homeYaw);
        out.putBoolean("Summoned", this.summoned);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getLong("Home").ifPresent(h -> this.home = BlockPos.of(h));
        this.homeYaw = in.getFloatOr("HomeYaw", 0.0f);
        this.summoned = in.getBooleanOr("Summoned", false);
    }

    // ------------------------------------------------------------------ 행동

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) {
            this.home = this.blockPosition();
            this.homeYaw = this.getYRot();
        }
        this.updateBossBar(level);
        if (this.castTicks > 0) {
            this.tickCast(level);
            return;
        }
        LivingEntity target = this.getTarget();
        boolean valid = target != null && target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))
                && target.distanceToSqr(Vec3.atCenterOf(this.home)) < LEASH * LEASH * 1.6;
        if (!this.isAngry() || !valid) {
            if (this.isAngry() && ++this.calmTicks > 400) {
                this.entityData.set(DATA_ANGRY, false);
                this.setTarget(null);
                this.calmTicks = 0;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.HOSTILE, 2.0f, 0.7f);
            }
            if (!this.isAngry()) {
                this.goHome();
                if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(this.getMaxHealth() * 0.02f);
            }
            return;
        }
        this.calmTicks = 0;
        double dist = this.distanceTo(target);
        this.getLookControl().setLookAt(target, 30.0f, 30.0f);
        if (dist > 4.0) this.getNavigation().moveTo(target, 1.0);
        else this.getNavigation().stop();

        if (this.meleeCooldown > 0) this.meleeCooldown--;
        if (dist < 4.5 && this.meleeCooldown == 0) {
            this.swing(InteractionHand.MAIN_HAND);
            this.doHurtTarget(level, target);
            this.meleeCooldown = 25;
        }
        if (--this.skillCooldown > 0) return;
        this.skillCooldown = (this.isPhaseTwo() ? 60 : 90) + this.random.nextInt(40);
        if (this.isPhaseTwo() && !this.summoned) {
            this.startCast(level, CAST_SUMMON, 30);
        } else {
            int roll = this.random.nextInt(this.isPhaseTwo() ? 3 : 2);
            if (roll == 2) this.startCast(level, CAST_WRATH, 30);
            else if (roll == 0 && dist < 11) this.startCast(level, CAST_WAVE, 30);
            else this.startCast(level, CAST_GEYSER, 30);
        }
    }

    private void goHome() {
        if (this.home == null) return;
        Vec3 h = Vec3.atBottomCenterOf(this.home);
        if (this.position().distanceToSqr(h) > 2.0) {
            if (this.getNavigation().isDone()) this.getNavigation().moveTo(h.x, h.y, h.z, 0.8);
        } else if (this.getNavigation().isDone()) {
            this.setYRot(Mth.approachDegrees(this.getYRot(), this.homeYaw, 6.0f));
            this.setYBodyRot(this.getYRot());
        }
    }

    private void startCast(ServerLevel level, int kind, int ticks) {
        this.entityData.set(DATA_CAST, kind);
        this.castTicks = ticks;
        this.getNavigation().stop();
        this.geysers.clear();
        LivingEntity target = this.getTarget();
        switch (kind) {
            case CAST_WAVE -> {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.6f);
                Cue.cone(level, this, this.getY(), 10.5, 40.0, ticks, 0, Cue.WATER);
            }
            case CAST_GEYSER -> {
                if (target != null) {
                    this.geysers.add(target.position());
                    for (int i = 0; i < 4; i++) {
                        double a = this.random.nextDouble() * Mth.TWO_PI, r = 2.5 + this.random.nextDouble() * 4.0;
                        this.geysers.add(target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
                    }
                }
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.5f);
            }
            case CAST_WRATH -> {
                for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> !p.isCreative() && !p.isSpectator())) {
                    if (this.geysers.size() < 3) this.geysers.add(p.position());
                }
                while (this.geysers.size() < 3 && target != null) {
                    this.geysers.add(target.position().add(this.random.nextGaussian() * 3, 0, this.random.nextGaussian() * 3));
                }
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 1.5f, 1.4f);
            }
            case CAST_SUMMON -> {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 4.0f, 1.2f);
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0))) {
                    p.sendSystemMessage(Component.translatable("message.animalfolklore.dragon_king.summon").withStyle(ChatFormatting.DARK_AQUA));
                }
            }
            default -> { }
        }
        for (Vec3 g : this.geysers) Cue.circle(level, this, g, 1.9, ticks, kind == CAST_WRATH ? Cue.WIND : Cue.WATER);
    }

    private void tickCast(ServerLevel level) {
        int kind = this.cast();
        this.castTicks--;
        LivingEntity target = this.getTarget();
        if (target != null) this.getLookControl().setLookAt(target, 30.0f, 30.0f);
        // 예고
        if (kind == CAST_GEYSER || kind == CAST_WRATH) {
            for (Vec3 g : this.geysers) {
                if (this.castTicks % 3 == 0) {
                    for (int i = 0; i < 10; i++) {
                        double a = i * Mth.TWO_PI / 10 + this.castTicks * 0.2;
                        level.sendParticles(kind == CAST_GEYSER ? ParticleTypes.BUBBLE_POP : ParticleTypes.ELECTRIC_SPARK,
                                g.x + Math.cos(a) * 1.5, g.y + 0.1, g.z + Math.sin(a) * 1.5, 1, 0, 0.05, 0, 0.0);
                    }
                }
            }
        } else if (kind == CAST_WAVE && this.castTicks % 2 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 4.2, this.getZ(), 10, 0.6, 0.3, 0.6, 0.1);
        }
        if (this.castTicks > 0) return;
        this.entityData.set(DATA_CAST, 0);
        DamageSource src = com.example.animalfolklore.combat.BossElement.WATER.by(level, this);
        switch (kind) {
            case CAST_WAVE -> {
                this.swing(InteractionHand.MAIN_HAND);
                Vec3 look = Vec3.directionFromRotation(0, this.getYRot());
                for (int r = 1; r <= 10; r++) {
                    for (int i = -r; i <= r; i++) {
                        Vec3 side = new Vec3(-look.z, 0, look.x).scale(i * 0.6);
                        Vec3 p = this.position().add(look.scale(r)).add(side);
                        level.sendParticles(ParticleTypes.SPLASH, p.x, this.getY() + 0.6, p.z, 4, 0.3, 0.4, 0.3, 0.2);
                        if (r % 3 == 0) level.sendParticles(ParticleTypes.BUBBLE, p.x, this.getY() + 1.0, p.z, 2, 0.3, 0.5, 0.3, 0.05);
                    }
                }
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 3.0f, 0.5f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(10.0), this::isFoe)) {
                    Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1);
                    if (to.length() > 10.5 || to.length() < 0.01) continue;
                    if (to.normalize().dot(look) < Math.cos(Math.toRadians(40))) continue;
                    if (e.hurtServer(level, src, 50.0f)) {
                        e.knockback(2.2, -to.x, -to.z);
                        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
                    }
                }
            }
            case CAST_GEYSER -> {
                for (Vec3 g : this.geysers) {
                    level.sendParticles(ParticleTypes.SPLASH, g.x, g.y + 1.0, g.z, 60, 0.6, 1.6, 0.6, 0.4);
                    level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, g.x, g.y + 0.5, g.z, 40, 0.5, 2.0, 0.5, 0.3);
                    level.playSound(null, g.x, g.y, g.z, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 2.0f, 0.8f);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(g, g).inflate(1.6, 3.0, 1.6), this::isFoe)) {
                        if (e.hurtServer(level, src, 40.0f)) {
                            e.setDeltaMovement(e.getDeltaMovement().add(0, 1.1, 0));
                            e.hurtMarked = true;
                        }
                    }
                }
            }
            case CAST_WRATH -> {
                for (Vec3 g : this.geysers) {
                    Cue.bolt(level, g);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(g, g).inflate(1.8, 3.0, 1.8), this::isFoe)) {
                        e.hurtServer(level, com.example.animalfolklore.combat.BossElement.LIGHTNING.by(level, this), 62.0f);
                    }
                }
            }
            case CAST_SUMMON -> {
                this.summoned = true;
                for (int i = 0; i < 4; i++) {
                    Mob guard = EntityType.DROWNED.create(level, EntitySpawnReason.MOB_SUMMONED);
                    if (guard == null) continue;
                    double a = i * Mth.HALF_PI + 0.4;
                    guard.snapTo(this.getX() + Math.cos(a) * 3, this.getY(), this.getZ() + Math.sin(a) * 3, this.getYRot(), 0);
                    guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
                    guard.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
                    guard.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
                    guard.setDropChance(EquipmentSlot.HEAD, 0.0f);
                    guard.setCustomName(Component.translatable("entity.animalfolklore.dragon_king.guard"));
                    if (this.getTarget() != null) guard.setTarget(this.getTarget());
                    level.addFreshEntity(guard);
                    level.sendParticles(ParticleTypes.SPLASH, guard.getX(), guard.getY() + 1, guard.getZ(), 30, 0.4, 0.8, 0.4, 0.2);
                }
            }
            default -> { }
        }
        this.geysers.clear();
    }

    private boolean isFoe(LivingEntity e) {
        if (e == this || e instanceof CatfishMinisterEntity || !e.isAlive()) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        return e == this.getTarget();
    }

    // ------------------------------------------------------------------ 체력바 · 죽음

    private void updateBossBar(ServerLevel level) {
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 20 != 0) return;
        for (ServerPlayer player : level.players()) {
            boolean show = this.isAngry() && player.distanceToSqr(this) < 64.0 * 64.0;
            if (show && !this.bossBar.getPlayers().contains(player)) this.bossBar.addPlayer(player);
            else if (!show && this.bossBar.getPlayers().contains(player)) this.bossBar.removePlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64.0))) {
                p.sendSystemMessage(Component.translatable("message.animalfolklore.dragon_king.death").withStyle(ChatFormatting.DARK_AQUA));
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 소리

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isAngry() ? SoundEvents.ELDER_GUARDIAN_AMBIENT : null;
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
        return 0.6f;
    }
}
