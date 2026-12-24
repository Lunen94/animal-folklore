package com.example.animalfolklore.entity;

import com.example.animalfolklore.kelite.KeliteRegistry;
import com.example.animalfolklore.uelite.UeliteRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 용마·우투리 다시 나오기 (사용자 지적 2026-12-24: 리젠이 안 된다).
 * 둘은 동물 분류라 바닐라 규칙으로는 새 땅이 생길 때만 나오고, 소·양이 동물 자리(둘레 10마리)를 채운 곳에서는 다시 나오지 않는다.
 * 그래서 1분마다 플레이어마다 한 번씩 굴려, 원래 나오는 바이옴이면 24~56블록 밖 땅 위에 한 마리를 놓는다.
 * 둘레 128블록 안에 길들이지 않은 같은 몹이 있으면 나오지 않는다(쌓이지 않게).
 */
public final class FriendRespawn {
    private static final int PERIOD = 1200;
    /** 평균 몇 분에 한 마리인가. */
    private static final int YONGMA_MINUTES = 10, UTTURI_MINUTES = 20;
    private static final double WILD_RANGE = 128.0;

    private FriendRespawn() {}

    public static void onTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % PERIOD != 0) return;
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive() || p.level().dimension() != Level.OVERWORLD) continue;
            ServerLevel level = p.level();
            if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) continue;
            if (level.getRandom().nextInt(YONGMA_MINUTES) == 0) tryNear(level, p.blockPosition(), KeliteRegistry.YONGMA.get());
            if (level.getRandom().nextInt(UTTURI_MINUTES) == 0) tryNear(level, p.blockPosition(), UeliteRegistry.UTTURI.get());
        }
    }

    private static boolean wild(Mob m) {
        return m.isAlive() && !(m instanceof AbstractHorse h && h.isTamed()) && !(m instanceof TamableAnimal t && t.isTame());
    }

    public static <T extends Mob> @Nullable T tryNear(ServerLevel level, BlockPos center, EntityType<T> type) {
        if (!level.getEntities(type, new AABB(center).inflate(WILD_RANGE), FriendRespawn::wild).isEmpty()) return null;
        var random = level.getRandom();
        for (int i = 0; i < 16; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 24 + random.nextDouble() * 32;
            int x = center.getX() + (int) (Math.cos(a) * r), z = center.getZ() + (int) (Math.sin(a) * r);
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!livesIn(level, at, type) || level.hasNearbyAlivePlayer(x + 0.5, at.getY(), z + 0.5, 20.0)) continue;
            if (!SpawnPlacements.isSpawnPositionOk(type, level, at) || !SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, at, random)) continue;
            if (!level.noCollision(type.getSpawnAABB(x + 0.5, at.getY(), z + 0.5))) continue;
            T mob = type.spawn(level, at, EntitySpawnReason.NATURAL);
            if (mob != null) return mob;
        }
        return null;
    }

    /** 바이옴의 스폰 목록에 있는 몹만 (목록은 biome_modifier 파일이 정한다). */
    private static boolean livesIn(ServerLevel level, BlockPos at, EntityType<?> type) {
        for (var w : level.getBiome(at).value().getMobSettings().getMobs(MobCategory.CREATURE).unwrap()) if (w.value().type() == type) return true;
        return false;
    }

    /** 개발용 (CI 서버 시험). */
    public static void selfTest(ServerLevel level) {
        try {
            var spot = level.findClosestBiome3d(b -> b.is(net.minecraft.world.level.biome.Biomes.PLAINS), new BlockPos(0, 64, 0), 6400, 32, 64);
            if (spot == null) { System.out.println("SMOKE respawn no plains"); return; }
            BlockPos c = spot.getFirst();
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) { level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true); level.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z); }
            int[] wait = {100};
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
                wait[0]--;
                if (wait[0] != 0 && wait[0] != -100) return;
                for (EntityType<? extends Mob> t : java.util.List.<EntityType<? extends Mob>>of(KeliteRegistry.YONGMA.get(), UeliteRegistry.UTTURI.get())) {
                    int before = level.getEntities(t, new AABB(c).inflate(WILD_RANGE), FriendRespawn::wild).size();
                    if (wait[0] == 0) level.getEntities(t, new AABB(c).inflate(WILD_RANGE), m -> true).forEach(net.minecraft.world.entity.Entity::discard);
                    Mob got = tryNear(level, c, t);
                    System.out.println("SMOKE respawn " + (wait[0] == 0 ? "cleared" : "again") + " " + EntityType.getKey(t) + " wild before " + before + " -> " + (got == null ? "none" : got.blockPosition() + " dist " + (int) Math.sqrt(got.blockPosition().distSqr(c.atY(got.getBlockY())))));
                }
            });
        } catch (Throwable t) {
            System.out.println("SMOKE respawn FAILED " + t);
        }
    }
}
