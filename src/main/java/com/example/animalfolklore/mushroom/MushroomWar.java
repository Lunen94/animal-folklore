package com.example.animalfolklore.mushroom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Set;

/**
 * 숲의 전쟁터: 숲에 있는 플레이어 곁(28~40블록)에 버섯 군대와 완두콩 군대가 마주 보고 나타난다.
 * <pre>
 *   버섯 편: 보로비크 1 + 젖버섯 4~6 (줄거리대로 따라 나선 것은 어린 젖버섯뿐)
 *   완두콩 편: 완두콩 차르 1 + 완두콩 병사 4~6
 *   30초마다 2.5% (숲에 머물면 마크 하루에 약 한 번), 근처(160블록)에 전쟁 중인 군대가 있으면 열리지 않는다.
 * </pre>
 */
public final class MushroomWar {
    private MushroomWar() {}

    private static final int CHECK = 600;
    private static final Set<ResourceKey<Biome>> FORESTS = Set.of(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST,
            Biomes.DARK_FOREST, Biomes.FLOWER_FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA);

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK != 0 || player.isSpectator()) return;
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD) return;
        Holder<Biome> biome = level.getBiome(player.blockPosition());
        if (FORESTS.stream().noneMatch(biome::is)) return;
        if (player.getRandom().nextFloat() >= 0.025f) return;
        if (!level.getEntitiesOfClass(WarFolkEntity.class, player.getBoundingBox().inflate(160.0), WarFolkEntity::isAtWar).isEmpty()) return;
        open(level, player);
    }

    /** 전쟁터를 연다 (명령·시험용으로도 부른다). */
    public static boolean open(ServerLevel level, ServerPlayer player) {
        double a = player.getRandom().nextDouble() * Mth.TWO_PI, r = 28 + player.getRandom().nextDouble() * 12;
        double cx = player.getX() + Math.cos(a) * r, cz = player.getZ() + Math.sin(a) * r;
        double side = a + Mth.HALF_PI;
        double ox = Math.cos(side) * 9, oz = Math.sin(side) * 9;   // 두 군대는 18블록 떨어져 마주 본다
        int n = 4 + player.getRandom().nextInt(3);
        int placed = spawnArmy(level, MushroomRegistry.BOROVIK.get(), MushroomRegistry.MILK_CAP.get(), cx + ox, cz + oz, n)
                + spawnArmy(level, MushroomRegistry.TSAR_GOROKH.get(), MushroomRegistry.PEA_SOLDIER.get(), cx - ox, cz - oz, n);
        if (placed == 0) return false;
        level.playSound(null, cx, player.getY(), cz, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 6.0f, 1.3f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(80.0))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.mushroom_war.open").withStyle(ChatFormatting.GOLD), false);
        }
        return true;
    }

    private static int spawnArmy(ServerLevel level, EntityType<WarFolkEntity> leader, EntityType<WarFolkEntity> soldier, double x, double z, int n) {
        int placed = 0;
        for (int i = 0; i <= n; i++) {
            EntityType<WarFolkEntity> type = i == 0 ? leader : soldier;
            double px = x + (i == 0 ? 0 : level.random.nextGaussian() * 2.5), pz = z + (i == 0 ? 0 : level.random.nextGaussian() * 2.5);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(px), Mth.floor(pz));
            BlockPos pos = BlockPos.containing(px, y, pz);
            if (!level.getFluidState(pos.below()).isEmpty() || !level.getBlockState(pos).isAir()) continue;
            WarFolkEntity e = type.create(level, EntitySpawnReason.EVENT);
            if (e == null) continue;
            e.snapTo(px, y, pz, level.random.nextFloat() * 360f, 0);
            e.setAtWar(true);
            level.addFreshEntity(e);
            placed++;
        }
        return placed;
    }
}
