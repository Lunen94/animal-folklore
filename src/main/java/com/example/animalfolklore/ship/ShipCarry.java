package com.example.animalfolklore.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** 배 위(안)에 있는 것들을 배와 함께 옮긴다. */
public final class ShipCarry {
    private ShipCarry() {}

    /** 배 기준으로 보아 이 생물이 배 위에 서 있거나 배 안에 있는가. */
    static boolean aboard(ShipEntity ship, Vec3 origin, float yaw, Entity e) {
        Vec3 l = ShipEntity.toLocal(origin, yaw, e.position());
        int bx = Mth.floor(l.x + 0.5), bz = Mth.floor(l.z + 0.5);
        if (bx < ship.minX - 1 || bx > ship.maxX + 1 || bz < ship.minZ - 1 || bz > ship.maxZ + 1) return false;
        int by = Mth.floor(l.y - 0.05);
        if (by < ship.minY - 1 || by > ship.maxY + 1) return false;
        for (int y = by; y >= by - 3 && y >= ship.minY; y--) {
            if (ship.blocks.containsKey(new BlockPos(bx, y, bz))) return true;
        }
        return false;
    }

    /** before/beforeYaw 에서 지금 자리로 배가 옮겨 간 만큼 e 를 옮긴다. */
    static void move(ShipEntity ship, Vec3 before, float beforeYaw, Entity e) {
        Vec3 local = ShipEntity.toLocal(before, beforeYaw, e.position());
        Vec3 now = ship.toWorld(local.x, local.y, local.z);
        float dYaw = Mth.wrapDegrees(ship.shipYaw() - beforeYaw);
        e.setPos(now.x, now.y, now.z);
        if (dYaw != 0) {
            e.setYRot(e.getYRot() + dYaw);
            e.setYHeadRot(e.getYHeadRot() + dYaw);
        }
    }

    /** 서버: 플레이어가 아닌 것 (몹·아이템 등). */
    static void carryOthers(ServerLevel level, ShipEntity ship, Vec3 before, float beforeYaw) {
        for (Entity e : level.getEntities(ship, ship.getBoundingBox().inflate(1.0, 2.0, 1.0))) {
            if (e instanceof Player || e instanceof ShipEntity || e.isPassenger() || e.noPhysics) continue;
            if (aboard(ship, before, beforeYaw, e)) move(ship, before, beforeYaw, e);
        }
    }

    /** 손님: 이 화면의 플레이어. */
    static void carryLocalPlayer(ShipEntity ship) {
        Entity me = com.example.animalfolklore.ship.client.ShipClientHooks.localPlayer();
        if (me == null || me.isPassenger()) return;
        Vec3 before = ship.prevPos;
        float beforeYaw = ship.prevYaw;
        if (before.equals(ship.position()) && beforeYaw == ship.shipYaw()) return;
        if (me.distanceToSqr(ship) > (ship.radius + 6) * (ship.radius + 6)) return;
        if (aboard(ship, before, beforeYaw, me)) move(ship, before, beforeYaw, me);
    }
}
