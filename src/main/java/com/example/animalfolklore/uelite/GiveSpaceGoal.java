package com.example.animalfolklore.uelite;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * 우투리와 주인의 거리 (사용자 요청 2026-12-24: 너무 들러붙어 앞이 안 보이고 설치도 막는다).
 * 평소에는 주인 4블록 안에 들어오지 않고, 들어와 있으면 주인 뒤쪽으로 물러난다. 주인이 구운 콩을 들면 받아먹으러 다가온다.
 */
final class GiveSpaceGoal extends Goal {
    static final double SPACE = 4.0, CLEAR = 5.5, REACH = 2.4, CALL = 16.0;
    private final UtturiEntity mob;
    private int repath;

    GiveSpaceGoal(UtturiEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    static boolean calling(LivingEntity owner) {
        return owner.getMainHandItem().is(UeliteRegistry.ROASTED_BEANS.get()) || owner.getOffhandItem().is(UeliteRegistry.ROASTED_BEANS.get());
    }

    private boolean ready(LivingEntity owner) {
        return owner != null && owner.isAlive() && !owner.isSpectator() && this.mob.isTame() && !this.mob.isOrderedToSit() && !this.mob.isLeashed() && !this.mob.isPassenger()
                && (this.mob.getTarget() == null || !this.mob.getTarget().isAlive());
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = this.mob.getOwner();
        if (!this.ready(owner)) return false;
        double d = this.mob.distanceTo(owner);
        return calling(owner) ? d < CALL : d < SPACE;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity owner = this.mob.getOwner();
        if (!this.ready(owner)) return false;
        double d = this.mob.distanceTo(owner);
        return calling(owner) ? d < CALL : d < CLEAR;
    }

    @Override
    public void start() {
        this.repath = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity owner = this.mob.getOwner();
        if (owner == null) return;
        this.mob.getLookControl().setLookAt(owner, 10.0f, this.mob.getMaxHeadXRot());
        if (--this.repath > 0) return;
        this.repath = this.adjustedTickDelay(10);
        if (calling(owner)) {
            if (this.mob.distanceTo(owner) > REACH + owner.getBbWidth()) this.mob.getNavigation().moveTo(owner, 1.2);
            else this.mob.getNavigation().stop();
            return;
        }
        // 주인 등 뒤쪽 부채꼴에서 저마다 다른 자리 (여럿이 겹치지 않게). 길이 없으면 옆자리, 그래도 없으면 지금 있는 쪽으로 곧장 물러난다
        double back = Math.toRadians(owner.getYRot()) - Math.PI / 2;
        double mine = (Math.floorMod(this.mob.getId() * 47, 120) - 60) * Mth.DEG_TO_RAD;
        Vec3 away = this.mob.position().subtract(owner.position());
        double now = away.horizontalDistanceSqr() < 0.01 ? back : Math.atan2(away.z, away.x);
        for (double a : new double[]{back + mine, back - mine, now, now + 0.8, now - 0.8, back}) {
            BlockPos at = this.ground(owner.position().add(Math.cos(a) * 6.5, 0, Math.sin(a) * 6.5));
            if (at == null) continue;
            var path = this.mob.getNavigation().createPath(at, 1);
            if (path != null && path.canReach() && this.mob.getNavigation().moveTo(path, 1.25)) return;
        }
    }

    /** 그 자리에서 위아래 4칸 안의 서 있을 땅. */
    private BlockPos ground(Vec3 at) {
        BlockPos.MutableBlockPos p = BlockPos.containing(at.x, at.y + 4, at.z).mutable();
        for (int i = 0; i < 9; i++, p.move(0, -1, 0)) {
            var level = this.mob.level();
            BlockPos below = p.below();
            if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty() && level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) return p.immutable();
        }
        return null;
    }

    // ------------------------------------------------------------------ 개발용 (CI 서버 시험)

    static void selfTest(net.minecraft.server.level.ServerLevel level) {
        BlockPos c = new BlockPos(40, 210, 40);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-14, -1, -14), c.offset(14, 6, 14))) level.setBlock(p, (p.getY() < c.getY() ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16);
        var owner = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        owner.setPos(Vec3.atBottomCenterOf(c));
        level.addFreshEntity(owner);
        java.util.List<UtturiEntity> all = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            UtturiEntity u = UeliteRegistry.UTTURI.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            u.setPos(c.getX() + 0.5 + 0.8 * (i - 1), c.getY(), c.getZ() + 1.6);
            u.setTame(true, true);
            u.setOwner(owner);
            level.addFreshEntity(u);
            all.add(u);
        }
        StringBuilder out = new StringBuilder("SMOKE utturi owner " + (all.getFirst().getOwner() == owner) + " space");
        for (int t = 0; t < 160; t++) for (UtturiEntity u : all) u.tick();
        for (UtturiEntity u : all) out.append(String.format(" %.1f", u.distanceTo(owner)));
        owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(UeliteRegistry.ROASTED_BEANS.get()));
        for (int t = 0; t < 160; t++) for (UtturiEntity u : all) u.tick();
        out.append(" | beans");
        for (UtturiEntity u : all) out.append(String.format(" %.1f", u.distanceTo(owner)));
        owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        for (int t = 0; t < 160; t++) for (UtturiEntity u : all) u.tick();
        out.append(" | put away");
        for (UtturiEntity u : all) out.append(String.format(" %.1f", u.distanceTo(owner)));
        out.append(" | build ").append(level.isUnobstructed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), all.getFirst().blockPosition(), net.minecraft.world.phys.shapes.CollisionContext.empty()));
        System.out.println(out);
        all.forEach(net.minecraft.world.entity.Entity::discard);
        owner.discard();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-14, -1, -14), c.offset(14, 6, 14))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
    }

    /** 필방과 용마 우투리가 서로 따라 올라가지 않는지: 80초 동안 가장 높이 오른 높이 (예전 동작 / 지금). */
    static void climbTest(net.minecraft.server.level.ServerLevel level) {
        BlockPos c = new BlockPos(40, 120, 40);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-30, -1, -30), c.offset(30, -1, 30))) level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16);
        StringBuilder out = new StringBuilder("SMOKE utturi climb");
        for (int run = 0; run < 2; run++) {
            com.example.animalfolklore.combat.Patterns.uncapped = run == 0;
            try {
                var owner = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                owner.setPos(Vec3.atBottomCenterOf(c));
                level.addFreshEntity(owner);
                UtturiEntity u = UeliteRegistry.UTTURI.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                u.setPos(c.getX() + 3.5, c.getY(), c.getZ() + 0.5);
                u.setTame(true, true);
                u.setOwner(owner);
                u.dragonForTest();
                level.addFreshEntity(u);
                var boss = com.example.animalfolklore.midboss.MidbossRegistry.BIFANG.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                boss.setPos(c.getX() - 6.5, c.getY() + 3, c.getZ() + 0.5);
                level.addFreshEntity(boss);
                StringBuilder mid = new StringBuilder();
                double topU = 0, topB = 0;
                for (int t = 0; t < 1600 && u.isAlive() && boss.isAlive(); t++) {
                    u.setHealth(u.getMaxHealth());
                    boss.setHealth(boss.getMaxHealth());
                    boss.setTarget(u);
                    u.setTarget(boss);
                    if (t % 5 == 0) u.getNavigation().moveTo(boss, 1.35);   // 한 틱 안에서 돌리면 게임 시간이 멈춰 추격 목표가 다시 켜지지 않는다
                    boss.tick();
                    u.tick();
                    topU = Math.max(topU, u.getY() - c.getY());
                    topB = Math.max(topB, boss.getY() - c.getY());
                    if (t % 200 == 199) mid.append(String.format(" %.0f/%.0f", u.getY() - c.getY(), boss.getY() - c.getY()));
                }
                out.append(String.format(" | %s utturi %.0f bifang %.0f every10s%s", run == 0 ? "old" : "new", topU, topB, mid));
                u.discard();
                boss.discard();
                owner.discard();
            } finally {
                com.example.animalfolklore.combat.Patterns.uncapped = false;
            }
        }
        System.out.println(out);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-30, -1, -30), c.offset(30, -1, 30))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
    }
}
