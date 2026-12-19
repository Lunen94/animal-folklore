package com.example.animalfolklore.world;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * 태그 animalfolklore:protected 구조물은 부서지지 않는다 (사용자 결정 2026-11-20). 2026-12-20부터 용궁만 남김
 * (사방신·이무기·기린·위그드라실 보호 해제: 발악 안전 조건대로 블록을 쌓을 수 있게).
 * <ul>
 *   <li>어떤 폭발도 구조물 안의 블록을 부수지 않는다 (총기모드 로켓·크리퍼·TNT·보스 기술 모두). 피해·밀려남은 그대로.</li>
 *   <li>서바이벌 플레이어는 구조물 안에서 블록을 캐거나 놓을 수 없다 (크리에이티브는 된다).</li>
 * </ul>
 * 구조물 조각의 상자 안이라도 자연 지형(흙·풀·모래·자갈·돌·광석·풀포기·꽃·잎·눈·얼음·네더랙 등)은 보호하지 않는다
 * — 상자가 둘레 땅까지 덮어서 땅바닥까지 잠기던 문제 (사용자 지적 2026-12-10). 블록 놓기는 구조물 블록에 붙여 놓을 때만 막는다.
 * 모드 코드가 직접 바꾸는 블록(제단 상태, 아스피도켈론의 바다 꺼짐 등)은 상관없다.
 */
public final class StructureProtection {
    private StructureProtection() {}

    public static final TagKey<Structure> PROTECTED = TagKey.create(Registries.STRUCTURE, AnimalFolklore.id("protected"));

    /** 구조물 상자 안의 자리인가 (블록 종류와 상관없이). */
    private static boolean inStructure(LevelAccessor level, BlockPos pos) {
        return level instanceof ServerLevel sl && sl.isLoaded(pos)
                && sl.structureManager().getStructureWithPieceAt(pos, PROTECTED).isValid();
    }

    /** 자연 지형 블록: 구조물 상자 안이어도 캐고 놓을 수 있다. */
    public static boolean isNatural(net.minecraft.world.level.block.state.BlockState st) {
        // 다른 모드 블록(무덤 모드의 무덤 등)은 구조물이 지은 것이 아니므로 보호하지 않는다 (사용자 지적 2026-12-19: 청룡 신전에서 죽은 무덤을 못 부숨)
        String ns = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getNamespace();
        if (!ns.equals("minecraft") && !ns.equals(AnimalFolklore.MODID)) return true;
        if (st.isAir() || !st.getFluidState().isEmpty() && st.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) return true;
        return st.is(BlockTags.DIRT) || st.is(BlockTags.SAND) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.REPLACEABLE)
                || st.is(BlockTags.FLOWERS) || st.is(BlockTags.SAPLINGS) || st.is(BlockTags.LEAVES) || st.is(BlockTags.SNOW) || st.is(BlockTags.ICE)
                || st.is(BlockTags.COAL_ORES) || st.is(BlockTags.IRON_ORES) || st.is(BlockTags.COPPER_ORES) || st.is(BlockTags.GOLD_ORES)
                || st.is(BlockTags.REDSTONE_ORES) || st.is(BlockTags.LAPIS_ORES) || st.is(BlockTags.DIAMOND_ORES) || st.is(BlockTags.EMERALD_ORES)
                || st.is(Blocks.GRAVEL) || st.is(Blocks.CLAY) || st.is(Blocks.SUGAR_CANE) || st.is(Blocks.CACTUS) || st.is(Blocks.SWEET_BERRY_BUSH)
                || st.is(Blocks.NETHERRACK) || st.is(Blocks.SOUL_SAND) || st.is(Blocks.SOUL_SOIL) || st.is(Blocks.SANDSTONE) || st.is(Blocks.RED_SANDSTONE)
                || st.is(Blocks.POWDER_SNOW) || st.is(Blocks.SNOW_BLOCK) || st.is(Blocks.KELP) || st.is(Blocks.KELP_PLANT) || st.is(Blocks.SEAGRASS) || st.is(Blocks.TALL_SEAGRASS);
    }

    /** 보호받는 블록: 구조물 상자 안의, 자연 지형이 아닌 블록 (구조물이 지어 놓은 것). */
    public static boolean isProtected(LevelAccessor level, BlockPos pos) {
        return !isNatural(level.getBlockState(pos)) && inStructure(level, pos);
    }

    /** 이 자리에 블록을 놓으면 구조물 블록에 붙는가. */
    private static boolean touchesStructure(LevelAccessor level, BlockPos pos) {
        if (!inStructure(level, pos)) return false;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!isNatural(level.getBlockState(pos.relative(d)))) return true;
        }
        return false;
    }

    public static void onDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        event.getAffectedBlocks().removeIf(p -> isProtected(level, p));
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        Player p = event.getPlayer();
        if (p == null || p.isCreative() || p.isSpectator()) return;
        if (isProtected(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
            p.displayClientMessage(Component.translatable("message.animalfolklore.protected").withStyle(ChatFormatting.GOLD), true);
        }
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        Entity e = event.getEntity();
        if (!(e instanceof Player p) || p.isCreative() || p.isSpectator()) return;
        if (touchesStructure(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
            p.displayClientMessage(Component.translatable("message.animalfolklore.protected").withStyle(ChatFormatting.GOLD), true);
        }
    }
}
