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
        Vec3 start = p.position().subtract(this.dir.scale(3.0));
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
        this.energyTrail(level);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5),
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

    /**
     * 에너지파 느낌: 몸 둘레를 감고 도는 두 가닥 빛 물결 + 지나간 자리에 남는 물결무늬 띠 + 흩날리는 빛 알갱이.
     * 알갱이는 작게(0.5~0.8) 촘촘히 뿌려 폭죽처럼 큼직한 덩어리가 안 보이게 한다.
     */
    private void energyTrail(ServerLevel level) {
        Vec3 side = new Vec3(-this.dir.z, 0, this.dir.x);
        double cy = this.getY() + 1.7;
        double t0 = this.tickCount * 0.9;
        for (int s = 0; s < 2; s++) {                                   // 몸을 감는 두 가닥 나선
            for (int k = 0; k < 6; k++) {
                double back = k * 0.35;
                double a = t0 - k * 0.5 + s * Math.PI;
                double r = 1.5 + 0.2 * Math.sin(a * 0.5);
                Vec3 q = this.position().subtract(this.dir.scale(back)).add(side.scale(Math.cos(a) * r));
                int col = s == 0 ? QilinStaff.DUST_GOLD : 0xFFF6D8;
                level.sendParticles(new DustParticleOptions(col, 0.75f), q.x, cy + Math.sin(a) * r, q.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
        }
        for (int k = 0; k < 10; k++) {                                  // 뒤로 길게 남는 물결 띠
            double back = 1.0 + k * 0.45;
            double w = Math.sin(this.tickCount * 0.8 - k * 0.7) * 0.6;
            Vec3 q = this.position().subtract(this.dir.scale(back));
            level.sendParticles(new DustParticleOptions(k % 2 == 0 ? QilinStaff.DUST_GOLD : 0xFFE38A, 0.6f),
                    q.x + side.x * w, cy + w * 0.5, q.z + side.z * w, 2, 0.08, 0.08, 0.08, 0.0);
        }
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), cy, this.getZ(), 3, 0.9, 1.0, 0.9, 0.02);   // 반짝이는 빛 알갱이
        level.sendParticles(new DustParticleOptions(QilinStaff.DUST_JADE, 0.5f), this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.8, 0.1, 0.8, 0.0);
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
