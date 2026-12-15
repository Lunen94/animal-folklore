package com.example.animalfolklore.ship;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 거북선만의 힘: 들이받기(충파), 지붕 쇠꼬챙이, 용머리 화포. */
public final class TurtleShip {
    private TurtleShip() {}

    /** 지붕 높이 (배 기준): 여기 위에 올라온 적은 쇠꼬챙이에 찔린다. */
    private static final int ROOF_Y = 7;

    static boolean is(ShipEntity ship) {
        return "turtle_ship".equals(ship.designName());
    }

    static void tick(ServerLevel level, ShipEntity ship, float speed) {
        // 충파: 빠르게 가며 이물(용머리)에 닿은 것은 크게 다치고 튕겨 나간다
        if (speed > 0.1f && ship.tickCount % 2 == 0) {
            Vec3 bow = ship.toWorld(0, 2.5, -13.5);
            Vec3 fwd = ship.forward();
            AABB box = new AABB(bow, bow).inflate(2.2, 2.5, 2.2);
            Entity pilot = ship.getFirstPassenger();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != pilot && e.isAlive()
                    && !ShipCarry.aboard(ship, ship.position(), ship.shipYaw(), e))) {
                float dmg = 6 + 40 * speed;                       // 최고 속도면 22
                if (e.hurtServer(level, ship.damageSources().flyIntoWall(), dmg)) {
                    e.knockback(1.5 + speed * 4, -fwd.x, -fwd.z);
                    level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.NEUTRAL, 1.2f, 0.7f);
                    level.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + 1, e.getZ(), 12, 0.4, 0.4, 0.4, 0.2);
                }
            }
        }
        // 충파로 칼레우체를 들이받으면 선체 피해
        if (speed > 0.1f && ship.tickCount % 10 == 0) {
            Vec3 bow = ship.toWorld(0, 2.5, -13.5);
            for (CaleucheEntity c : level.getEntitiesOfClass(CaleucheEntity.class, new AABB(bow, bow).inflate(3.0, 3.0, 3.0))) {
                c.damageHull(level, (int) (10 + 80 * speed));
                level.playSound(null, bow.x, bow.y, bow.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.NEUTRAL, 2.0f, 0.5f);
            }
        }
        // 쇠꼬챙이: 지붕에 올라온 적대 몹은 1초마다 4
        if (ship.tickCount % 20 == 0) {
            AABB around = ship.getBoundingBox().inflate(ship.radius + 1, 12, ship.radius + 1);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, around, e -> e instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(e) && e.isAlive())) {
                Vec3 l = ship.toLocal(e.position());
                if (l.y >= ROOF_Y - 0.1 && ShipCarry.aboard(ship, ship.position(), ship.shipYaw(), e)) {
                    e.hurtServer(level, ship.damageSources().cactus(), 4.0f);
                }
            }
        }
    }

    /** 앞을 보고 쏘면 용머리 입에서 불타는 포탄 + 유황 연기. 쐈으면 true. */
    static boolean dragonFire(ServerLevel level, ShipEntity ship, ServerPlayer pilot) {
        Vec3 fwd = ship.forward();
        Vec3 look = pilot.getLookAngle();
        if (look.x * fwd.x + look.z * fwd.z < 0.6) return false;
        if (!ShipCannons.takeAmmo(ship, pilot)) return true;
        Vec3 mouth = ship.toWorld(0, 3.5, -15.0);
        CannonballProjectile ball = new CannonballProjectile(level, pilot);
        ball.setFiery(true);
        ball.setHomeShip(ship);
        ball.setPos(mouth.x, mouth.y, mouth.z);
        ball.setDeltaMovement(fwd.scale(2.4 + ship.speed()).add(0, 0.1 + look.y * 0.5, 0));
        level.addFreshEntity(ball);
        level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 30, 0.3, 0.3, 0.3, 0.15);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mouth.x, mouth.y, mouth.z, 25, 0.8, 0.5, 0.8, 0.03);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, mouth.x, mouth.y, mouth.z, 20, 0.5, 0.3, 0.5, 0.08);
        level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.2f, 1.4f);
        level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.0f, 0.5f);
        // 유황 연기: 앞쪽 적대 몹 눈을 가린다
        AABB smoke = new AABB(mouth, mouth.add(fwd.scale(10))).inflate(3);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, smoke, e -> e instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(e))) {
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 100));
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 100, 1));
        }
        return true;
    }
}
