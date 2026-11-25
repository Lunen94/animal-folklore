package com.example.animalfolklore.friend;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 시무르그의 토템: 깃털을 꽂은 자리에 30초 동안 서서, 둘레 {@link #RADIUS}블록 안의 플레이어와 몬스터가 아닌 생물을
 * 1초마다 체력 {@link #HEAL}씩 <b>직접</b> 치유한다 (재생 효과가 아니라서 재생과 겹치고, 재생을 막는 것에도 막히지 않는다).
 * 부서지지 않고, 밀리지 않고, 시간이 다하면 깃털처럼 흩어진다.
 */
public class SimurghTotem extends Mob {
    public static final int LIFETIME = 600;   // 30초
    public static final double RADIUS = 6.0;
    public static final float HEAL = 2.0f;

    private int life = LIFETIME;

    public SimurghTotem(EntityType<? extends SimurghTotem> type, Level level) {
        super(type, level);
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
    }

    public int life() {
        return this.life;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        this.setDeltaMovement(0, 0, 0);
        if (--this.life <= 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.3, 0.6, 0.3, 0.08);
            this.discard();
            return;
        }
        if (this.life % 20 == 0) {
            for (LivingEntity l : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(RADIUS, 3.0, RADIUS),
                    e -> e != this && e.isAlive() && !(e instanceof Enemy) && !(e instanceof SimurghTotem) && e.distanceToSqr(this) <= RADIUS * RADIUS + 9)) {
                if (l.getHealth() < l.getMaxHealth()) {
                    l.heal(HEAL);
                    level.sendParticles(ParticleTypes.HEART, l.getX(), l.getY() + l.getBbHeight() + 0.3, l.getZ(), 1, 0.2, 0.1, 0.2, 0);
                }
            }
            // 둘레를 그리는 빛 고리
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2 / 24 + this.life * 0.05;
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX() + Math.cos(a) * RADIUS, this.getY() + 0.2, this.getZ() + Math.sin(a) * RADIUS,
                        1, 0, 0, 0, 0);
            }
            if (this.life % 100 == 0) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), FriendRegistry.TOTEM_CHIME.get(), SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
        }
        if (this.life % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.6, this.getZ(), 1, 0.25, 0.2, 0.25, 0.02);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Life", this.life);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getIntOr("Life", LIFETIME);
    }
}
