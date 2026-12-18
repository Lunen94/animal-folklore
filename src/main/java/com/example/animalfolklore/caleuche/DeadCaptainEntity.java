package com.example.animalfolklore.caleuche;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 칼레우체의 망자 선장 (엘리트). 칼레우체 갑판을 오가다 배가 붙으면 넘어와 싸운다.
 * <b>마구잡이 휘젓기</b>: 가끔 2초 동안 미친 듯이 이리저리 뛰며 둘레 3.5블록을 0.25초마다 벤다 (6 + 밀침).
 */
public class DeadCaptainEntity extends GhostSailorEntity {
    private int flailTicks, flailCooldown = 100, hookCooldown = 80;

    public DeadCaptainEntity(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    public boolean isFlailing() {
        return this.flailTicks > 0;
    }

    @Override
    protected float reach() {
        return 2.8f;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.flailCooldown > 0) this.flailCooldown--;
        LivingEntity t = this.getTarget();
        // 갈고리 던지기 (약패턴 6초): 5~14블록 상대를 4블록 끌어당김
        if (--this.hookCooldown <= 0 && this.flailTicks == 0 && t != null && t.distanceTo(this) > 5 && t.distanceTo(this) < 14 && this.hasLineOfSight(t)) {
            this.hookCooldown = 120;
            this.swing(InteractionHand.MAIN_HAND);
            Vec3 a = this.getEyePosition(), b = t.getEyePosition();
            for (int i = 0; i <= 14; i++) {
                Vec3 p = a.lerp(b, i / 14.0);
                level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_NUGGET)), p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) {
                Vec3 pull = this.position().subtract(t.position()).normalize().scale(0.9);
                t.setDeltaMovement(pull.x, 0.3, pull.z);
                t.hurtMarked = true;
            }
            level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6f, 1.6f);
        }
        if (this.flailTicks == 0 && this.flailCooldown <= 0 && t != null && t.distanceTo(this) < 6) {
            this.flailTicks = 40;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 2.5f, 0.5f);
        }
        if (this.flailTicks > 0) {
            this.flailTicks--;
            if (this.flailTicks % 5 == 0) {
                double a = this.random.nextDouble() * Math.PI * 2;
                this.setDeltaMovement(Math.cos(a) * 0.55, 0.12, Math.sin(a) * 0.55);
                this.hurtMarked = true;
                this.swing(this.flailTicks % 10 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1, this.getZ(), 4, 1.5, 0.3, 1.5, 0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2f, 0.7f);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.5, 1.5, 3.5),
                        e -> e != this && e.isAlive() && !(e instanceof GhostSailorEntity) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, e)) {
                        Vec3 k = e.position().subtract(this.position()).normalize();
                        e.knockback(0.6, -k.x, -k.z);
                    }
                }
            }
            if (this.flailTicks == 0) this.flailCooldown = 160 + this.random.nextInt(80);
        }
    }
}
