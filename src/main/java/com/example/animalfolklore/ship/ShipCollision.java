package com.example.animalfolklore.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/**
 * 배 블록의 충돌 상자 (Entity.collide 에서 믹스인으로 더한다).
 * 배가 90°의 배수로 놓여 있으면 블록 모양 그대로, 비스듬하면 돌아간 블록을 감싸는 상자로 어림한다 (갑판 높이는 그대로라 걷는 데 문제없다).
 */
public final class ShipCollision {
    private ShipCollision() {}

    public static List<VoxelShape> add(List<VoxelShape> base, Entity self, AABB area, Level level) {
        if (self instanceof ShipEntity) return base;
        List<ShipEntity> ships = level.getEntitiesOfClass(ShipEntity.class, area.inflate(2.0));
        if (ships.isEmpty()) return base;
        List<VoxelShape> out = new ArrayList<>(base);
        for (ShipEntity ship : ships) {
            if (self.getVehicle() == ship) continue;
            collect(ship, area, out);
        }
        return out;
    }

    private static void collect(ShipEntity ship, AABB area, List<VoxelShape> out) {
        float yaw = ship.shipYaw();
        double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a);
        // area 를 배 기준으로 옮겨 훑을 블록 범위를 구한다
        Vec3 o = ship.position();
        double minLx = Double.MAX_VALUE, maxLx = -Double.MAX_VALUE, minLz = Double.MAX_VALUE, maxLz = -Double.MAX_VALUE;
        for (double x : new double[]{area.minX, area.maxX}) {
            for (double z : new double[]{area.minZ, area.maxZ}) {
                Vec3 l = ShipEntity.toLocal(o, yaw, new Vec3(x, 0, z));
                minLx = Math.min(minLx, l.x); maxLx = Math.max(maxLx, l.x);
                minLz = Math.min(minLz, l.z); maxLz = Math.max(maxLz, l.z);
            }
        }
        int x0 = Math.max(ship.minX, Mth.floor(minLx - 0.5)), x1 = Math.min(ship.maxX, Mth.floor(maxLx + 1.5));
        int z0 = Math.max(ship.minZ, Mth.floor(minLz - 0.5)), z1 = Math.min(ship.maxZ, Mth.floor(maxLz + 1.5));
        int y0 = Math.max(ship.minY, Mth.floor(area.minY - o.y) - 1), y1 = Math.min(ship.maxY, Mth.floor(area.maxY - o.y) + 1);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        double ac = Math.abs(c), as = Math.abs(s);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = y0; y <= y1; y++) {
                    BlockState st = ship.blocks.get(m.set(x, y, z));
                    if (st == null) continue;
                    VoxelShape shape = st.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                    if (shape.isEmpty()) continue;
                    for (AABB b : shape.toAabbs()) {     // 계단은 두 상자 → 반 칸씩 걸어 오를 수 있다
                        // 블록 안 모양의 수평 가운데·반지름 (배 기준, 칸 가운데가 (x, z))
                        double cx = x - 0.5 + (b.minX + b.maxX) / 2, cz = z - 0.5 + (b.minZ + b.maxZ) / 2;
                        double hx = (b.maxX - b.minX) / 2, hz = (b.maxZ - b.minZ) / 2;
                        double wx = o.x + cx * c - cz * s, wz = o.z + cx * s + cz * c;
                        double ex = hx * ac + hz * as, ez = hx * as + hz * ac;
                        out.add(Shapes.create(wx - ex, o.y + y + b.minY, wz - ez, wx + ex, o.y + y + b.maxY, wz + ez));
                    }
                }
            }
        }
    }
}
