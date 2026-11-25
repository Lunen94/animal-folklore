package com.example.animalfolklore.caleuche;

import com.example.animalfolklore.ship.CaleucheEntity;
import com.example.animalfolklore.ship.ShipEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 밤바다(19시~새벽 5시)에서 배를 몰면 30초마다 10% 확률로 칼레우체가 안개 속에서 나타난다.
 * 둘레 256블록에 이미 있으면 안 나오고, 한 사람 기준 마크 하루에 한 번.
 */
public final class CaleucheEncounter {
    private CaleucheEncounter() {}

    public static final float CHANCE = 0.10f;
    private static final String LAST = "animalfolklore:caleuche_last";

    public static boolean isNight(ServerLevel level) {
        long t = level.getDayTime() % 24000L;
        return t >= 13000L && t <= 23000L;
    }

    public static void check(ServerLevel level, ShipEntity ship, ServerPlayer pilot) {
        if (ship instanceof CaleucheEntity || !isNight(level)) return;
        var biome = level.getBiome(ship.blockPosition());
        if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_DEEP_OCEAN)) return;
        long now = level.getGameTime();
        if (now - pilot.getPersistentData().getLongOr(LAST, -24000L) < 24000L) return;
        if (level.getRandom().nextFloat() >= CHANCE) return;
        if (!level.getEntitiesOfClass(CaleucheEntity.class, ship.getBoundingBox().inflate(256)).isEmpty()) return;
        for (int tries = 0; tries < 8; tries++) {
            double a = level.getRandom().nextDouble() * Math.PI * 2;
            if (summonNear(level, ship.position(), a, 64) != null) {
                pilot.getPersistentData().putLong(LAST, now);
                return;
            }
        }
    }

    /** 중심에서 a 방향 dist 블록 바다 위에 중심을 바라보는 칼레우체를 띄운다. */
    public static @Nullable CaleucheEntity summonNear(ServerLevel level, Vec3 center, double a, double dist) {
        int x = Mth.floor(center.x + Math.cos(a) * dist), z = Mth.floor(center.z + Math.sin(a) * dist);
        Integer surface = null;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(center.y) + 8; y >= Mth.floor(center.y) - 16; y--) {
            m.set(x, y, z);
            if (level.getFluidState(m).is(FluidTags.WATER) && !level.getFluidState(m.above()).is(FluidTags.WATER)) {
                surface = y;
                break;
            }
        }
        if (surface == null) return null;
        // 뱃머리(설계에서 -z)가 중심을 보게: 앞 방향 각 = -90° + yaw
        double want = Math.toDegrees(Math.atan2(center.z - (z + 0.5), center.x - (x + 0.5)));
        float yaw = (float) (want + 90.0);
        CaleucheEntity ship = CaleucheEntity.spawn(level, new Vec3(x + 0.5, surface, z + 0.5), yaw);
        if (ship == null) return null;
        level.playSound(null, x, surface, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 6.0f, 0.5f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, ship.getBoundingBox().inflate(dist + 48))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.caleuche.appears").withStyle(ChatFormatting.DARK_AQUA), false);
        }
        return ship;
    }
}
