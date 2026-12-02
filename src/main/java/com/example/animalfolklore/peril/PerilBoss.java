package com.example.animalfolklore.peril;

import com.example.animalfolklore.midboss.MidbossBar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 독립 중간보스 공통: 체력바(48블록, 싸우는 동안), 멀어져도 사라지지 않음, 낙하·끼임 피해 없음. */
public abstract class PerilBoss extends Monster implements com.example.animalfolklore.entity.BossPart.Host, com.example.animalfolklore.midboss.MidbossLair.Bound {
    protected final MidbossBar bossBar;
    /** 배만 한 거인이면 모델 모양대로 부위 판정 (SCALE 속성 > 1이고 부위 파일이 있을 때). */
    protected final com.example.animalfolklore.entity.@org.jspecify.annotations.Nullable GiantBody giant;

    protected PerilBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bossBar = new MidbossBar(this, color);
        this.xpReward = 150;
        this.giant = com.example.animalfolklore.entity.GiantBody.create(this, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
        if (this.giant != null) {
            this.setId(ENTITY_COUNTER.getAndAdd(this.giant.parts.length + 1) + 1);
            this.refreshDimensions();
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return this.giant != null;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?> @org.jspecify.annotations.Nullable [] getParts() {
        return this.giant != null ? this.giant.parts : null;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.giant != null) this.giant.setIds(id);
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, com.example.animalfolklore.entity.BossPart part, DamageSource source, float amount) {
        return this.hurtServer(level, source, amount);
    }

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return com.example.animalfolklore.entity.GiantBody.bodyDimensions(super.getDefaultDimensions(pose), this.getScale());
    }

    @Override
    protected net.minecraft.world.phys.AABB getAttackBoundingBox(double reach) {
        return com.example.animalfolklore.entity.GiantBody.attackBox(super.getAttackBoundingBox(reach), this.getScale(), this.getType().getWidth());
    }

    /** 몸이 커진 만큼 기술 거리를 늘리는 배수 (1 = 그대로). */
    protected double reach() {
        return Math.max(1.0, this.getScale() * 0.6);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.giant != null) this.giant.tick();
    }

    /** 체력바를 보일지 (기본: 노리는 상대가 있을 때). */
    protected boolean showBar() {
        return this.getTarget() != null;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossBar.tick(level, this, this.showBar());
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return dist > 128 * 128 && this.getTarget() == null;   // 아주 멀어지고 싸우는 중이 아니면 사라진다 (다음 날 또 나온다)
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return false;
        return super.hurtServer(level, source, amount);
    }

    // ---- 보금자리 (midboss/Den): 쓰러지면 보금자리 돌이 7일 쉰다 ----
    private net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair;

    @Override
    public net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.lair != null) out.putLong("DenPos", this.lair.asLong());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        long l = in.getLongOr("DenPos", Long.MIN_VALUE);
        this.lair = l == Long.MIN_VALUE ? null : net.minecraft.core.BlockPos.of(l);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel sl) com.example.animalfolklore.midboss.MidbossLair.report(sl, this.lair);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }
}
