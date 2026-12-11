package com.example.animalfolklore.gear;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 기린 지팡이 우클릭: 등 뒤에서 나타나 정면으로 달려나가는 기린의 영혼 (금빛 반투명). 1초 동안 약 26칸,
 * 몸에 닿는 적마다 한 번 피해 + 밀어냄. 저장되지 않는다.
 */
public class QilinSpiritEntity extends Mob {
    private static final int LIFE = 20;
    private Vec3 dir = new Vec3(0, 0, 1);
    private UUID owner;
    private final Set<UUID> hit = new HashSet<>();

    public QilinSpiritEntity(EntityType<? extends QilinSpiritEntity> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setSilent(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public void launch(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        Vec3 h = new Vec3(look.x, 0, look.z);
        this.dir = h.lengthSqr() < 1.0e-4 ? new Vec3(0, 0, 1) : h.normalize();
        this.owner = p.getUUID();
        Vec3 start = p.position().subtract(this.dir.scale(2.0));
        float yaw = (float) (Math.atan2(-this.dir.x, this.dir.z) * 180.0 / Math.PI);
        this.snapTo(start.x, p.getY(), start.z, yaw, 0.0f);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    @Override
    public void tick() {
        super.tick();
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount > LIFE || this.owner == null) {
            this.discard();
            return;
        }
        float speed = this.tickCount < 3 ? 0.6f : 1.45f;
        this.setPos(this.getX() + this.dir.x * speed, this.getY(), this.getZ() + this.dir.z * speed);
        this.walkAnimation.setSpeed(1.5f);
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(this.owner);
        level.sendParticles(new DustParticleOptions(QilinStaff.DUST_GOLD, 2.0f), this.getX(), this.getY() + 1.0, this.getZ(), 6, 0.6, 0.7, 0.6, 0.0);
        level.sendParticles(new DustParticleOptions(QilinStaff.DUST_JADE, 1.5f), this.getX(), this.getY() + 0.3, this.getZ(), 3, 0.5, 0.2, 0.5, 0.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6),
                x -> x.isAlive() && !x.getUUID().equals(this.owner) && !(x instanceof QilinSpiritEntity)
                        && !(x instanceof TamableAnimal t && t.getOwner() != null && this.owner.equals(t.getOwner().getUUID())))) {
            if (!this.hit.add(e.getUUID())) continue;
            DamageSource src = p != null ? this.damageSources().indirectMagic(this, p) : this.damageSources().magic();
            if (e.hurtServer(level, src, QilinStaff.SPIRIT_DAMAGE)) {
                e.push(this.dir.x * 1.2, 0.45, this.dir.z * 1.2);
                e.hurtMarked = true;
                if (p != null) QilinStaff.onHit(p, e);
                level.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 10, 0.2, 0.3, 0.2, 0.12);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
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
    public boolean removeWhenFarAway(double distance) {
        return true;
    }
}
