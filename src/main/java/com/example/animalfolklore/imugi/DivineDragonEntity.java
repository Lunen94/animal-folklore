package com.example.animalfolklore.imugi;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 신룡: 승천에 성공한 이무기. 신급, 우호. 이무기가 살던 호수 하늘 위를 천천히 맴돈다.
 * 무엇에도 다치지 않는다 (/kill 만 통한다). 가끔 호수 가까이 내려왔다가 다시 오른다.
 */
public class DivineDragonEntity extends PathfinderMob {
    private @Nullable BlockPos home;
    private float angle;
    private int swoop;

    public DivineDragonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4000.0)
                .add(Attributes.ARMOR, 30.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    public void setHome(BlockPos home) {
        this.home = home;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return source.is(DamageTypes.GENERIC_KILL) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = this.blockPosition().below(12);
        if (this.swoop > 0) this.swoop--;
        else if (this.random.nextInt(6000) == 0) this.swoop = 400;
        this.angle += 0.006f;
        double radius = 36, height = this.swoop > 0 ? 14 : 42 + Mth.sin(this.tickCount * 0.01f) * 6;
        Vec3 goal = new Vec3(this.home.getX() + 0.5 + Math.cos(this.angle) * radius, this.home.getY() + height,
                this.home.getZ() + 0.5 + Math.sin(this.angle) * radius);
        Vec3 d = goal.subtract(this.position());
        Vec3 v = d.length() > 0.5 ? d.normalize().scale(Math.min(0.5, d.length() * 0.05 + 0.15)) : d;
        this.move(MoverType.SELF, v);
        this.setDeltaMovement(Vec3.ZERO);
        if (v.horizontalDistanceSqr() > 1.0e-4) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0f;
            this.setYRot(Mth.rotLerp(0.08f, this.getYRot(), yaw));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        if (this.tickCount % 10 == 0) level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2, this.getZ(), 3, 2, 1, 2, 0.01);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.home != null) out.putIntArray("Home", new int[]{this.home.getX(), this.home.getY(), this.home.getZ()});
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getIntArray("Home").filter(a -> a.length == 3).ifPresent(a -> this.home = new BlockPos(a[0], a[1], a[2]));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected float getSoundVolume() {
        return 4.0f;
    }
}
