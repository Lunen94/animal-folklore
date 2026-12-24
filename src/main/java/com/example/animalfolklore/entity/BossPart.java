package com.example.animalfolklore.entity;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jspecify.annotations.Nullable;

/**
 * 거대 보스의 몸 부위 히트박스 (엔더 드래곤의 부위처럼). 맞으면 피해를 본체에 넘긴다.
 * 부위마다 피해 배율이 있다 (예: 머리 1.5배 = 약점).
 */
public class BossPart extends PartEntity<Mob> {
    /** 부위를 가진 보스. */
    public interface Host {
        boolean hurtFromPart(ServerLevel level, BossPart part, DamageSource source, float amount);
    }

    public final String name;
    public final float damageMultiplier;
    private final EntityDimensions size;

    public BossPart(Mob parent, String name, float width, float height, float damageMultiplier) {
        super(parent);
        this.name = name;
        this.damageMultiplier = damageMultiplier;
        this.size = EntityDimensions.scalable(width * BossScale.part(parent), height * BossScale.part(parent));
        this.refreshDimensions();
    }

    /** 크기를 그대로 쓰는 부위 (거대 몹: {@link GiantBody}). */
    public BossPart(Mob parent, String name, EntityDimensions size, float damageMultiplier) {
        super(parent);
        this.name = name;
        this.damageMultiplier = damageMultiplier;
        this.size = size;
        this.refreshDimensions();
    }

    /** 본체 기준 위치로 옮긴다 (발 밑 중심 좌표). 이전 위치도 맞춰 부드럽게 보간되게 한다. */
    public void moveTo(Vec3 pos) {
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.xOld = this.getX();
        this.yOld = this.getY();
        this.zOld = this.getZ();
        this.setPos(pos.x, pos.y, pos.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public boolean isPickable() {
        // 본체가 쓰러지는 연출 중에는 총알·화살이 부위에 막히지 않고 지나간다
        return this.getParent().isAlive();
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source) || !(this.getParent() instanceof Host host)) {
            return false;
        }
        return host.hurtFromPart(level, this, source, amount * this.damageMultiplier);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
