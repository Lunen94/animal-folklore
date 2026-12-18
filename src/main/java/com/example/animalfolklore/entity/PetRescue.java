package com.example.animalfolklore.entity;

import java.util.EnumSet;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 아군 펫이 물에 빠졌을 때 주인 곁으로 순간이동시키는 구조.
 *
 * <p>바닐라 따라다니기 목표는 주인 주변의 마른 땅만 순간이동 후보로 쓰기 때문에, 주인이 바다에 있거나
 * 펫이 물속에 있으면 후보가 전부 물이라 텔레포트가 일어나지 않는다. 이 목표는 우선순위가 높고 움직임 플래그가
 * 없어서 바닐라 따라다니기와 같이 돌아간다. 물속에 있는 펫은 주인과 4블록 이상 떨어지면 바로 옮기고,
 * 그 밖에는 12블록 이상 떨어졌을 때 옮긴다. 마른 땅이 있으면 먼저 쓰고, 주인이 물에 있으면 물 칸도 쓴다.
 *
 * <p>모든 {@link TamableAnimal}(길들인 늑대·고양이·삽살개·불사조·브라우니·고대 동료 등)에 자동으로 붙는다. 앉혀 두었거나
 * 바닐라 {@code unableToMoveToOwner()}가 참이면(다른 모드의 개집 경비 포함) 옮기지 않는다.
 */
public final class PetRescue {
    private PetRescue() {}

    /** 서버에 새로 생성되거나 저장에서 불러온 주인 있는 몹에 목표를 붙인다. */
    public static void onJoin(EntityJoinLevelEvent event) {
        // 길들인 동물(TamableAnimal)만. 말·켈피 같은 탈것은 마구간에 둔 채로 있어야 하므로 붙이지 않는다.
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof TamableAnimal mob)) {
            return;
        }
        for (WrappedGoal w : mob.goalSelector.getAvailableGoals()) {
            if (w.getGoal() instanceof Rescue) {
                return;
            }
        }
        mob.goalSelector.addGoal(1, new Rescue(mob, mob::getOwner));
    }

    /** 주인 곁의 순간이동 위치를 찾는다. 마른 땅을 우선하고, 주인이 물에 있을 때만 물 칸을 쓴다. 없으면 null. */
    public static Vec3 findSpot(Mob mob, LivingEntity owner) {
        Level level = mob.level();
        BlockPos base = owner.blockPosition();
        boolean ownerWet = owner.isInWater();
        Vec3 wet = null;
        for (int i = 0; i < 24; i++) {
            int dx = mob.getRandom().nextInt(7) - 3;
            int dz = mob.getRandom().nextInt(7) - 3;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                continue;
            }
            int dy = mob.getRandom().nextInt(3) - 1;
            BlockPos feet = base.offset(dx, dy, dz);
            BlockPos below = feet.below();
            boolean feetWet = !level.getFluidState(feet).isEmpty();
            if (feetWet && !ownerWet) {
                continue;
            }
            BlockState feetState = level.getBlockState(feet);
            BlockState headState = level.getBlockState(feet.above());
            boolean footing = level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                    || (ownerWet && !level.getFluidState(below).isEmpty());
            if (!footing || feetState.isSolid() || headState.isSolid()) {
                continue;
            }
            double tx = feet.getX() + 0.5;
            double ty = feet.getY();
            double tz = feet.getZ() + 0.5;
            AABB box = mob.getBoundingBox().move(tx - mob.getX(), ty - mob.getY(), tz - mob.getZ());
            if (!level.noCollision(mob, box)) {
                continue;
            }
            Vec3 at = new Vec3(tx, ty, tz);
            if (!feetWet) {
                return at;
            }
            if (wet == null) {
                wet = at;
            }
        }
        return wet;
    }

    /** 물에 빠진 펫 또는 멀리 떨어진 펫을 주인 곁으로 옮기는 목표. 움직임 플래그가 없어 다른 목표와 함께 돈다. */
    public static final class Rescue extends Goal {
        private final Mob mob;
        private final Supplier<LivingEntity> owner;
        private Vec3 target;
        private int cooldown;

        public Rescue(Mob mob, Supplier<LivingEntity> owner) {
            this.mob = mob;
            this.owner = owner;
            this.setFlags(EnumSet.noneOf(Flag.class));
        }

        @Override
        public boolean canUse() {
            if (this.cooldown > 0) {
                this.cooldown--;
                return false;
            }
            LivingEntity o = this.owner.get();
            if (o == null || !o.isAlive() || !this.mob.isAlive() || o.level() != this.mob.level()
                    || this.mob.isPassenger() || this.mob.isLeashed()) {
                return false;
            }
            // 바닐라 판정을 따른다: 앉아 있거나, 다른 모드가 붙잡아 둔 경우(농작물 모드 개집 경비 등) 옮기지 않는다
            if (this.mob instanceof TamableAnimal t && (t.isOrderedToSit() || t.unableToMoveToOwner())) {
                return false;
            }
            double d = this.mob.distanceTo(o);
            boolean fighting = this.mob.getTarget() != null && this.mob.getTarget().isAlive();
            // 물속에서 숨 쉬는 펫(용마 우투리 등)은 물에 있어도 건져 올리지 않는다
            boolean drowning = this.mob.isInWater() && !this.mob.canBreatheUnderwater() && !fighting && d >= 4.0;
            // 멀리 떨어졌을 때: 길들인 동물은 자기 판정(우투리는 24/48블록)을 따르고, 싸우는 중에는 옮기지 않는다
            boolean far = this.mob instanceof TamableAnimal ta ? ta.shouldTryTeleportToOwner() && (!fighting || ta instanceof com.example.animalfolklore.uelite.UtturiEntity) : !fighting && d >= 12.0;
            if (!(far || drowning)) {
                return false;
            }
            this.target = findSpot(this.mob, o);
            if (this.target == null) {
                this.cooldown = 10;
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            this.mob.teleportTo(this.target.x, this.target.y, this.target.z);
            this.mob.getNavigation().stop();
            this.mob.setDeltaMovement(Vec3.ZERO);
            this.mob.resetFallDistance();
            this.target = null;
            this.cooldown = 20;
        }
    }
}
