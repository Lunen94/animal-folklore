package com.example.animalfolklore.combat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 공격 예고 표시: 땅에 깔리는 빛나는 판. 공격이 닿을 자리를 그대로 보여 주고, 안쪽이 차올라 다 차는 순간 공격이 들어온다.
 * 피해는 주지 않는다. {@link Cue} 로 만든다. 저장하지 않는다.
 */
public class AttackMark extends Entity {
    /** 원(a=반지름) · 고리(a=바깥, b=안쪽) · 부채꼴(a=길이, b=반쪽 각도) · 직선(a=길이, b=너비) · 충격파(b→a 로 퍼지는 고리) · 자리(a=반지름, 차오르지 않고 머무는 원: 독 늪·안전한 원). */
    public static final int CIRCLE = 0, RING = 1, CONE = 2, LINE = 3, WAVE = 4, POOL = 5;

    private static final EntityDataAccessor<Integer> SHAPE = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIME = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> A = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> B = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.FLOAT);
    /** 땅이 울리는 세기 (충격파). */
    private static final EntityDataAccessor<Float> SHAKE = SynchedEntityData.defineId(AttackMark.class, EntityDataSerializers.FLOAT);

    /** 따라다닐 주인 (서버). 주인이 죽거나 사라지면 표시도 사라진다. */
    private @org.jspecify.annotations.Nullable Entity owner;
    private int follow, hold;
    /** 클라이언트: 땅 높이 표 (렌더러가 채운다). */
    public float @org.jspecify.annotations.Nullable [] heights;
    public double heightsX, heightsZ;
    public float heightsYaw;

    public AttackMark(EntityType<? extends AttackMark> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    AttackMark set(int shape, float a, float b, int time, int color, float shake) {
        this.entityData.set(SHAPE, shape);
        this.entityData.set(A, a);
        this.entityData.set(B, b);
        this.entityData.set(TIME, Math.max(1, time));
        this.entityData.set(COLOR, color);
        this.entityData.set(SHAKE, shake);
        return this;
    }

    /** follow: 0 = 제자리, 1 = 따라다님, 2 = 따라다니되 높이는 그대로 (나는 보스). hold = 다 찬 뒤 더 머무는 틱. */
    AttackMark owner(Entity owner, int follow, int hold) {
        this.owner = owner;
        this.follow = follow;
        this.hold = hold;
        return this;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SHAPE, CIRCLE);
        builder.define(COLOR, Cue.DANGER);
        builder.define(TIME, 20);
        builder.define(A, 1.0f);
        builder.define(B, 0.0f);
        builder.define(SHAKE, 0.0f);
    }

    public int shape() { return this.entityData.get(SHAPE); }
    public int color() { return this.entityData.get(COLOR); }
    public int time() { return this.entityData.get(TIME); }
    public float a() { return this.entityData.get(A); }
    public float b() { return this.entityData.get(B); }
    public float shake() { return this.entityData.get(SHAKE); }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel)) return;
        if (this.tickCount > this.time() + this.hold || this.owner != null && !this.owner.isAlive()) {
            this.discard();
            return;
        }
        if (this.follow > 0 && this.owner != null) {
            this.setPos(this.owner.getX(), this.follow == 2 ? this.getY() : this.owner.getY(), this.owner.getZ());
            this.setYRot(Mth.wrapDegrees(this.owner.getYRot()));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
