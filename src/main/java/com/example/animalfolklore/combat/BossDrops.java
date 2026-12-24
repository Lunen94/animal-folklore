package com.example.animalfolklore.combat;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import org.jspecify.annotations.Nullable;

/**
 * 큰 몹의 전리품 지키기 (사용자 지적 2026-12-24: 필방이 용암 호수 위 하늘에서 죽어 아이템을 잃는다).
 * 최대 체력 100 이상인 이 모드의 몹이 공중·용암·허공 위에서 죽으면 전리품과 경험치를 잡은 사람 곁의 단단한 땅으로 옮긴다.
 * 전리품은 불·용암·폭발에 사라지지 않고, 빛나며, 10분 동안 남는다.
 */
public final class BossDrops {
    private static final float BIG = 100.0f;

    private BossDrops() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BossDrops::onDrops);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BossDrops::onExperience);
    }

    private static boolean big(LivingEntity e) {
        return e.getMaxHealth() >= BIG && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(AnimalFolklore.MODID);
    }

    private static void onDrops(LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || event.getDrops().isEmpty() || !big(dead)) return;
        Vec3 to = refuge(level, dead, killer(level, dead));
        for (ItemEntity item : event.getDrops()) {
            item.setInvulnerable(true);
            item.setGlowingTag(true);
            item.setExtendedLifetime();
            if (to != null) {
                item.setPos(to.x + (level.getRandom().nextDouble() - 0.5) * 0.6, to.y + 0.3, to.z + (level.getRandom().nextDouble() - 0.5) * 0.6);
                item.setDeltaMovement(0, 0.1, 0);
            }
        }
    }

    private static void onExperience(LivingExperienceDropEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || event.getDroppedExperience() <= 0 || !big(dead)) return;
        Vec3 to = refuge(level, dead, killer(level, dead));
        if (to == null) return;
        ExperienceOrb.award(level, to.add(0, 0.5, 0), event.getDroppedExperience());
        event.setDroppedExperience(0);
    }

    /** 잡은 사람, 없으면 가까운 사람. */
    private static @Nullable LivingEntity killer(ServerLevel level, LivingEntity dead) {
        if (dead.getKillCredit() instanceof Player p && p.isAlive() && p.level() == level && p.distanceTo(dead) < 128) return p;
        return level.getNearestPlayer(dead.getX(), dead.getY(), dead.getZ(), 96, e -> e.isAlive() && !e.isSpectator());
    }

    /** 옮길 곳. null = 죽은 자리가 안전하니 그대로 둔다. */
    static @Nullable Vec3 refuge(ServerLevel level, LivingEntity dead, @Nullable LivingEntity who) {
        BlockPos under = floor(level, dead.blockPosition().above(), 6);
        if (under != null && calm(level, under, 5)) return null;
        if (who != null) {
            Vec3 near = around(level, who.blockPosition(), 24);
            if (near != null) return near;
        }
        Vec3 near = around(level, dead.blockPosition(), 32);
        if (near != null) return near;
        return who != null ? who.position() : null;   // 땅이 어디에도 없으면 (엔드 허공의 겉날개 싸움) 그 사람 자리로
    }

    /** at 에서 가까운 순서로 안전한 땅을 찾는다. */
    private static @Nullable Vec3 around(ServerLevel level, BlockPos at, int max) {
        for (int margin = 2; margin >= 1; margin--) {
            for (int r = 0; r <= max; r += r < 4 ? 1 : 2) {
                int n = r == 0 ? 1 : r * 6;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    BlockPos f = floor(level, at.offset((int) Math.round(Math.cos(a) * r), 2, (int) Math.round(Math.sin(a) * r)), 48);
                    if (f != null && calm(level, f, margin)) return Vec3.atBottomCenterOf(f);
                }
            }
        }
        return null;
    }

    /** from 에서 아래로 내려가 처음 닿는 땅 위의 칸 (액체에 먼저 닿으면 null). */
    private static @Nullable BlockPos floor(ServerLevel level, BlockPos from, int depth) {
        if (!level.isLoaded(from)) return null;
        BlockPos.MutableBlockPos p = from.mutable();
        for (int i = 0; i <= depth && p.getY() > level.getMinY(); i++, p.move(Direction.DOWN)) {
            BlockState s = level.getBlockState(p);
            if (!s.getFluidState().isEmpty()) return null;
            BlockPos below = p.below();
            if (s.getCollisionShape(level, p).isEmpty() && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return p.immutable();
        }
        return null;
    }

    /** 둘레 r 칸에 굴러떨어질 용암·물이 없고, 바로 옆이 낭떠러지가 아니다. */
    private static boolean calm(ServerLevel level, BlockPos f, int r) {
        for (BlockPos p : BlockPos.betweenClosed(f.offset(-r, -2, -r), f.offset(r, 1, r))) {
            if (level.getFluidState(p).is(FluidTags.LAVA) || level.getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE)) return false;
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos s = f.relative(d);
            if (floor(level, s.above(), 4) == null) return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ 개발용 (CI 서버 시험)

    /** 용암 호수 위 하늘과 평지에서 필방·주작을 죽여 전리품 자리를 본다. */
    public static void selfTest(ServerLevel level) {
        BlockPos c = new BlockPos(40, 235, 40);
        var types = new net.minecraft.world.entity.EntityType<?>[]{com.example.animalfolklore.midboss.MidbossRegistry.BIFANG.get(), com.example.animalfolklore.registry.ModEntities.VERMILION_BIRD.get(), com.example.animalfolklore.midboss.MidbossRegistry.BIFANG.get()};
        for (int t = 0; t < types.length; t++) {
            boolean lake = t < 2;
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-24, -2, -24), c.offset(24, 22, 24))) {
                boolean in = Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ()) < 14 && lake;
                BlockState s = p.getY() < c.getY() - 1 ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : p.getY() == c.getY() - 1 ? (in ? net.minecraft.world.level.block.Blocks.LAVA : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState()
                        : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
                level.setBlock(p, s, 2 | 16);
            }
            net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(c).inflate(40);
            level.getEntitiesOfClass(ItemEntity.class, box).forEach(net.minecraft.world.entity.Entity::discard);
            level.getEntitiesOfClass(ExperienceOrb.class, box).forEach(net.minecraft.world.entity.Entity::discard);
            LivingEntity boss = (LivingEntity) types[t].create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            boss.setPos(c.getX() + 0.5, c.getY() + (lake ? 15 : 0), c.getZ() + 0.5);
            level.addFreshEntity(boss);
            boss.setHealth(1.0f);
            for (int k = 0; k < 4 && boss.isAlive(); k++) {   // 주작은 한 번 되살아난다
                boss.setHealth(0.5f);
                boss.invulnerableTime = 0;
                boss.hurtServer(level, level.damageSources().genericKill(), 1.0e7f);
            }
            int n = 0, dry = 0, safe = 0;
            double far = 0;
            for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, box)) {
                n++;
                double d = Math.hypot(i.getX() - c.getX() - 0.5, i.getZ() - c.getZ() - 0.5);
                far = Math.max(far, d);
                if ((!lake || d > 15) && i.getY() < c.getY() + 3) dry++;
                if (i.isInvulnerable() && !i.hurtServer(level, level.damageSources().lava(), 100.0f)) safe++;
                i.discard();
            }
            int xp = 0;
            for (ExperienceOrb o : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
                xp++;
                o.discard();
            }
            boss.discard();
            System.out.println("SMOKE drops " + types[t].toShortString() + (lake ? " over lava" : " on ground") + " dead " + !boss.isAlive() + " items " + n + " dry " + dry + " lava-proof " + safe + " farthest " + String.format("%.1f", far) + " orbs " + xp);
        }
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-24, -2, -24), c.offset(24, 22, 24))) if (!level.getBlockState(p).isAir()) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
    }
}
