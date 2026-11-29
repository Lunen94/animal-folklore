package com.example.animalfolklore.aspido;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 잠든 섬: 따뜻한 바다의 작은 섬 가운데(바다 높이) 숨은 "잠든 섬의 심장" 블록.
 * 섬 위에 밝은 빛(블록 빛 12 이상, 횃불 등)이 10초 넘게 있거나 플레이어가 30초 넘게 머물면 아스피도켈론이 깨어나 섬을 등에 지고 일어선다.
 * 바다에 있는 플레이어 둘레만 1초마다 살핀다.
 */
public final class SleepingIsland {
    private SleepingIsland() {}

    public static final int RADIUS = 8, BELOW = 4, ABOVE = 12;
    private static final int LIGHT_NEED = 200, STAY_NEED = 600;
    private static final Map<BlockPos, int[]> PROGRESS = new HashMap<>();

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || player.isSpectator()) return;
        ServerLevel level = player.level();
        BlockPos at = player.blockPosition();
        if (!level.getBiome(at).is(BiomeTags.IS_OCEAN)) return;
        int sea = level.getSeaLevel() - 1;
        BlockPos heart = null;
        for (int dx = -10; dx <= 10 && heart == null; dx++) {
            for (int dz = -10; dz <= 10 && heart == null; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos p = new BlockPos(at.getX() + dx, sea + dy, at.getZ() + dz);
                    if (level.getBlockState(p).is(AspidoRegistry.SLEEPING_HEART.get())) {
                        heart = p;
                        break;
                    }
                }
            }
        }
        if (heart == null) return;
        int[] prog = PROGRESS.computeIfAbsent(heart.immutable(), k -> new int[2]);
        // 섬 위의 빛
        boolean lit = false;
        for (int dx = -6; dx <= 6 && !lit; dx++) {
            for (int dz = -6; dz <= 6 && !lit; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    if (level.getBrightness(LightLayer.BLOCK, heart.offset(dx, dy, dz)) >= 12) {
                        lit = true;
                        break;
                    }
                }
            }
        }
        if (lit) prog[0] += 20;
        // 섬 위에 서 있는 플레이어
        double hx = heart.getX() + 0.5, hz = heart.getZ() + 0.5;
        boolean stay = Math.hypot(player.getX() - hx, player.getZ() - hz) <= 7 && player.getY() >= heart.getY() + 0.5 && player.getY() <= heart.getY() + 9;
        if (stay) prog[1] += 20;
        if ((lit && prog[0] == LIGHT_NEED / 2) || (stay && prog[1] == STAY_NEED / 2)) {
            level.playSound(null, heart, SoundEvents.ELDER_GUARDIAN_AMBIENT, SoundSource.HOSTILE, 2.0f, 0.4f);
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, hx, heart.getY(), hz, 60, 6, 0.3, 6, 0.1);
            player.displayClientMessage(Component.translatable("message.animalfolklore.aspidochelone.stir").withStyle(ChatFormatting.GRAY), true);
        }
        if (prog[0] >= LIGHT_NEED || prog[1] >= STAY_NEED) {
            PROGRESS.remove(heart);
            wake(level, heart);
        }
    }

    private static boolean partOfSea(BlockState s) {
        return s.isAir() || s.is(Blocks.WATER) || s.is(Blocks.KELP) || s.is(Blocks.KELP_PLANT) || s.is(Blocks.SEAGRASS)
                || s.is(Blocks.TALL_SEAGRASS) || s.is(Blocks.BUBBLE_COLUMN);
    }

    /** 섬 블록을 거두어 등에 지우고 아스피도켈론을 깨운다. */
    static void wake(ServerLevel level, BlockPos heart) {
        wakeAt(level, heart);
    }

    /** 섬을 거두어 깨운 아스피도켈론 (중간보스 자리에서도 쓴다). */
    public static @org.jetbrains.annotations.Nullable AspidochelonEntity wakeAt(ServerLevel level, BlockPos heart) {
        // 이미 깨어난 거북이 근처에 있으면 또 깨우지 않는다
        if (!level.getEntitiesOfClass(AspidochelonEntity.class, new AABB(heart).inflate(64), AspidochelonEntity::isAlive).isEmpty()) return null;
        Map<BlockPos, BlockState> island = new HashMap<>();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                for (int dy = -BELOW; dy <= ABOVE; dy++) {
                    BlockPos p = heart.offset(dx, dy, dz);
                    BlockState s = level.getBlockState(p);
                    if (partOfSea(s) || s.is(Blocks.BEDROCK)) continue;
                    if (s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE)) { level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS); continue; }   // 등에 불을 싣지 않는다
                    island.put(new BlockPos(dx, dy, dz), s);
                }
            }
        }
        for (BlockPos off : island.keySet()) {
            BlockPos p = heart.offset(off);
            level.setBlock(p, off.getY() <= 0 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        AspidochelonEntity turtle = AspidoRegistry.ASPIDOCHELONE.get().create(level, EntitySpawnReason.TRIGGERED);
        if (turtle == null) return null;
        turtle.wake(heart, island);
        turtle.snapTo(heart.getX() + 0.5, heart.getY() - AspidochelonEntity.SINK, heart.getZ() + 0.5, 0, 0);
        level.addFreshEntity(turtle);
        level.playSound(null, heart, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 4.0f, 0.4f);
        level.playSound(null, heart, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0f, 0.4f);
        level.sendParticles(ParticleTypes.SPLASH, heart.getX() + 0.5, heart.getY() + 1, heart.getZ() + 0.5, 400, 8, 1, 8, 0.4);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(heart).inflate(48))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.aspidochelone.awake").withStyle(ChatFormatting.DARK_GREEN), false);
            if (p.position().distanceTo(heart.getCenter()) < 10) {
                p.push(0, 0.6, 0);
                p.hurtMarked = true;
            }
        }
        return turtle;
    }

    /** 다시 잠든다: 등의 섬을 그 자리에 내려놓는다. */
    static void place(ServerLevel level, BlockPos heart, Map<BlockPos, BlockState> island) {
        boolean hasHeart = false;
        for (var e : island.entrySet()) {
            BlockPos p = heart.offset(e.getKey());
            if (partOfSea(level.getBlockState(p)) || level.getFluidState(p).is(FluidTags.WATER)) {
                level.setBlock(p, e.getValue(), Block.UPDATE_ALL);
            }
            hasHeart |= e.getValue().is(AspidoRegistry.SLEEPING_HEART.get());
        }
        if (!hasHeart) level.setBlock(heart, AspidoRegistry.SLEEPING_HEART.get().defaultBlockState(), Block.UPDATE_ALL);
    }
}
