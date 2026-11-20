package com.example.animalfolklore.imugi;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 이무기가 사는 호수 찾기. 20초마다 플레이어 둘레 24~64블록에서 호수를 살핀다:
 * <ul>
 *   <li>바다·강이 아닌 곳의 고인 물 (물낯이 넓고 깊이 4칸 이상),</li>
 *   <li>둘레 32블록 안에 물낯보다 18칸 넘게 솟은 산이 있거나, 12블록 안에 위에서 쏟아지는 물(폭포)이 있다.</li>
 * </ul>
 * 찾으면 25% 확률로 이무기가 나타난다 (둘레 256블록에 이미 있으면 안 나온다, 한 사람 기준 하루에 한 번).
 * 그때 비가 오고 있으면 적의 없는 <b>숨겨진 이무기</b>가 나타난다.
 */
public final class ImugiLakes {
    private ImugiLakes() {}

    private static final String LAST = "animalfolklore:imugi_last";
    private static final int PERIOD = 400, COOLDOWN = 24000;
    private static final float CHANCE = 0.25f;

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % PERIOD != 17 || player.isSpectator()) return;
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD) return;
        long now = level.getGameTime();
        if (now - player.getPersistentData().getLongOr(LAST, -COOLDOWN) < COOLDOWN) return;
        RandomSource r = player.getRandom();
        if (r.nextFloat() >= CHANCE) return;
        if (!level.getEntitiesOfClass(ImugiEntity.class, player.getBoundingBox().inflate(256)).isEmpty()) return;
        for (int tries = 0; tries < 10; tries++) {
            double a = r.nextDouble() * Math.PI * 2, d = 24 + r.nextDouble() * 40;
            BlockPos lake = findLake(level, player.blockPosition().offset((int) (Math.cos(a) * d), 0, (int) (Math.sin(a) * d)));
            if (lake == null) continue;
            spawn(level, lake, player);
            player.getPersistentData().putLong(LAST, now);
            return;
        }
    }

    /** 그 자리가 이무기 호수면 물낯 바로 아래 칸, 아니면 null. */
    public static BlockPos findLake(ServerLevel level, BlockPos at) {
        if (!level.isLoaded(at)) return null;
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, at.getX(), at.getZ());
        BlockPos surface = new BlockPos(at.getX(), top - 1, at.getZ());
        if (!isSource(level, surface)) return null;
        var biome = level.getBiome(surface);
        if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN) || biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BEACH)) return null;
        for (int i = 1; i <= 3; i++) if (!isSource(level, surface.below(i))) return null;   // 깊이 4 이상
        int wide = 0;
        for (int dx = -8; dx <= 8; dx += 2) {
            for (int dz = -8; dz <= 8; dz += 2) {
                BlockPos p = new BlockPos(surface.getX() + dx, top - 1, surface.getZ() + dz);
                if (level.isLoaded(p) && isSource(level, p)) wide++;
            }
        }
        if (wide < 45) return null;   // 81칸 중 45칸 넘게 물낯
        if (!mountain(level, surface) && !waterfall(level, surface)) return null;
        return surface.below();
    }

    private static boolean isSource(ServerLevel level, BlockPos p) {
        FluidState f = level.getFluidState(p);
        return f.is(FluidTags.WATER) && f.isSource();
    }

    private static boolean mountain(ServerLevel level, BlockPos s) {
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            for (int d = 8; d <= 32; d += 6) {
                int x = s.getX() + (int) (Math.cos(a) * d), z = s.getZ() + (int) (Math.sin(a) * d);
                if (!level.isLoaded(new BlockPos(x, s.getY(), z))) continue;
                if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) >= s.getY() + 18) return true;
            }
        }
        return false;
    }

    private static boolean waterfall(ServerLevel level, BlockPos s) {
        for (int dx = -12; dx <= 12; dx += 2) {
            for (int dz = -12; dz <= 12; dz += 2) {
                for (int dy = 3; dy <= 12; dy += 3) {
                    BlockPos p = s.offset(dx, dy, dz);
                    if (!level.isLoaded(p)) continue;
                    FluidState f = level.getFluidState(p);
                    if (f.is(FluidTags.WATER) && !f.isSource() && f.getValue(net.minecraft.world.level.material.FlowingFluid.FALLING)) return true;
                }
            }
        }
        return false;
    }

    public static void spawn(ServerLevel level, BlockPos home, ServerPlayer near) {
        ImugiEntity imugi = ImugiRegistry.IMUGI.get().create(level, EntitySpawnReason.EVENT);
        if (imugi == null) return;
        imugi.snapTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, near.getRandom().nextFloat() * 360, 0);
        boolean hidden = level.isRaining();
        if (hidden) imugi.makeFriendly(home);
        else imugi.setHome(home);
        level.addFreshEntity(imugi);
        level.playSound(null, home, hidden ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 4.0f, 0.4f);
        near.displayClientMessage(Component.translatable(hidden ? "message.animalfolklore.imugi.hidden" : "message.animalfolklore.imugi.appears")
                .withStyle(hidden ? ChatFormatting.AQUA : ChatFormatting.DARK_GREEN), false);
    }
}
