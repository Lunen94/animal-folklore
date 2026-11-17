package com.example.animalfolklore.ship;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 조타륜에서 이어진 블록들을 배로 묶기 / 배를 다시 블록으로 내려놓기. */
public final class ShipAssembly {
    private ShipAssembly() {}

    public static final int MAX_BLOCKS = 4096;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    /** 땅(자연 지형)이라 배에 붙이지 않는 블록. */
    static boolean terrain(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL)
                || s.is(Blocks.CLAY) || s.is(BlockTags.ICE) || s.is(Blocks.BEDROCK) || s.is(BlockTags.LEAVES) || s.is(BlockTags.CORAL_BLOCKS)
                || s.is(Blocks.SNOW_BLOCK) || s.is(Blocks.SNOW);
    }

    static boolean canCarry(ServerLevel level, BlockPos p, BlockState s) {
        if (s.isAir() || terrain(s) || s.getDestroySpeed(level, p) < 0) return false;
        // 물 블록 자체나 물풀(다시마·해초)은 빼고, 물에 잠긴 계단 같은 것은 넣는다
        if (!s.getFluidState().isEmpty() && !s.hasProperty(BlockStateProperties.WATERLOGGED)) return false;
        return true;
    }

    public static void assemble(ServerLevel level, BlockPos helmPos, Player player) {
        Set<BlockPos> found = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(helmPos);
        found.add(helmPos);
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (found.contains(n)) continue;
                if (!canCarry(level, n, level.getBlockState(n))) continue;
                found.add(n);
                if (found.size() > MAX_BLOCKS) {
                    fail(player, "too_big", MAX_BLOCKS);
                    return;
                }
                queue.add(n);
            }
        }
        boolean onWater = false;
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : found) {
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
            minY = Math.min(minY, p.getY());
            if (!found.contains(p.below()) && level.getFluidState(p.below()).is(FluidTags.WATER)) onWater = true;
        }
        if (!onWater) {
            fail(player, "not_on_water", 0);
            return;
        }
        if (maxX - minX > 120 || maxZ - minZ > 120) {
            fail(player, "too_big", MAX_BLOCKS);
            return;
        }
        BlockPos pivot = new BlockPos((minX + maxX) / 2, minY, (minZ + maxZ) / 2);
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        Map<BlockPos, CompoundTag> bes = new HashMap<>();
        for (BlockPos p : found) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(BlockStateProperties.WATERLOGGED)) s = s.setValue(BlockStateProperties.WATERLOGGED, false);
            BlockPos local = p.subtract(pivot);
            blocks.put(local, s);
            BlockEntity be = level.getBlockEntity(p);
            if (be != null) {
                bes.put(local, be.saveWithFullMetadata(level.registryAccess()));
                if (be instanceof Clearable c) c.clearContent();   // 상자 안 물건이 쏟아지지 않게 (저장해 두었다)
            }
        }
        // 매달린 블록(횃불 등)부터 걷어 낸다
        List<BlockPos> order = new ArrayList<>(found);
        order.sort((a, b) -> Boolean.compare(level.getBlockState(a).isCollisionShapeFullBlock(level, a), level.getBlockState(b).isCollisionShapeFullBlock(level, b)));
        int sea = level.getSeaLevel();
        for (BlockPos p : order) {
            boolean wet = p.getY() < sea && touchesWater(level, p, found);
            level.removeBlockEntity(p);
            level.setBlock(p, wet ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), FLAGS);
        }
        ShipEntity ship = ShipRegistry.SHIP.get().create(level, EntitySpawnReason.TRIGGERED);
        if (ship == null) return;
        BlockState helm = blocks.get(helmPos.subtract(pivot));
        Direction facing = helm != null && helm.hasProperty(ShipHelmBlock.FACING) ? helm.getValue(ShipHelmBlock.FACING) : Direction.NORTH;
        ship.snapTo(pivot.getX() + 0.5, pivot.getY(), pivot.getZ() + 0.5, 0, 0);
        ship.setBlocks(blocks, bes, helmPos.subtract(pivot), facing);
        level.addFreshEntity(ship);
        level.playSound(null, helmPos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.5f, 0.6f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.assembled", blocks.size()).withStyle(ChatFormatting.AQUA), true);
        player.startRiding(ship);
    }

    private static boolean touchesWater(ServerLevel level, BlockPos p, Set<BlockPos> ship) {
        for (Direction d : Direction.values()) {
            if (d == Direction.UP) continue;
            BlockPos n = p.relative(d);
            if (!ship.contains(n) && level.getFluidState(n).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    public static void disassemble(ServerLevel level, ShipEntity ship, Player player) {
        int k = Math.floorMod(Math.round(ship.shipYaw() / 90.0f), 4);
        Rotation rot = switch (k) { case 1 -> Rotation.CLOCKWISE_90; case 2 -> Rotation.CLOCKWISE_180; case 3 -> Rotation.COUNTERCLOCKWISE_90; default -> Rotation.NONE; };
        BlockPos pivot = new BlockPos(Mth.floor(ship.getX()), Mth.floor(ship.getY() + 0.5), Mth.floor(ship.getZ()));
        Map<BlockPos, BlockState> place = new HashMap<>();
        Map<BlockPos, BlockPos> fromLocal = new HashMap<>();
        for (Map.Entry<BlockPos, BlockState> e : ship.blocks.entrySet()) {
            BlockPos target = pivot.offset(e.getKey().rotate(rot));
            BlockState cur = level.getBlockState(target);
            if (!cur.isAir() && !cur.canBeReplaced() && cur.getFluidState().isEmpty()) {
                fail(player, "blocked", 0);
                return;
            }
            place.put(target, e.getValue().rotate(rot));
            fromLocal.put(target, e.getKey());
        }
        for (Entity p : ship.getPassengers()) p.stopRiding();
        // 단단한 블록부터, 매달린 블록은 나중에
        List<BlockPos> order = new ArrayList<>(place.keySet());
        order.sort((a, b) -> {
            boolean fa = place.get(a).isCollisionShapeFullBlock(level, a), fb = place.get(b).isCollisionShapeFullBlock(level, b);
            return fa != fb ? (fa ? -1 : 1) : Integer.compare(a.getY(), b.getY());
        });
        for (BlockPos t : order) {
            BlockState s = place.get(t);
            if (s.hasProperty(BlockStateProperties.WATERLOGGED) && level.getFluidState(t).is(FluidTags.WATER)) s = s.setValue(BlockStateProperties.WATERLOGGED, true);
            level.setBlock(t, s, Block.UPDATE_ALL);
            CompoundTag tag = ship.blockEntities.get(fromLocal.get(t));
            if (tag != null) {
                BlockEntity be = BlockEntity.loadStatic(t, s, tag, level.registryAccess());
                if (be != null) level.setBlockEntity(be);
            }
        }
        level.playSound(null, pivot, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.5f, 0.8f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.disassembled").withStyle(ChatFormatting.AQUA), true);
        ship.discard();
    }

    private static void fail(Player player, String key, int n) {
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship." + key, n).withStyle(ChatFormatting.RED), true);
    }
}
