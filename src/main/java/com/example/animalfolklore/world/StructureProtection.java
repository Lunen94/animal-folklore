package com.example.animalfolklore.world;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * 사방신·신급 보스의 구조물(태그 animalfolklore:protected)은 부서지지 않는다 (사용자 결정 2026-11-20).
 * <ul>
 *   <li>어떤 폭발도 구조물 안의 블록을 부수지 않는다 (총기모드 로켓·크리퍼·TNT·보스 기술 모두). 피해·밀려남은 그대로.</li>
 *   <li>서바이벌 플레이어는 구조물 안에서 블록을 캐거나 놓을 수 없다 (크리에이티브는 된다).</li>
 * </ul>
 * 구조물 조각의 상자 안이면 보호한다. 모드 코드가 직접 바꾸는 블록(제단 상태, 아스피도켈론의 바다 꺼짐 등)은 상관없다.
 */
public final class StructureProtection {
    private StructureProtection() {}

    public static final TagKey<Structure> PROTECTED = TagKey.create(Registries.STRUCTURE, AnimalFolklore.id("protected"));

    public static boolean isProtected(LevelAccessor level, BlockPos pos) {
        return level instanceof ServerLevel sl && sl.isLoaded(pos)
                && sl.structureManager().getStructureWithPieceAt(pos, PROTECTED).isValid();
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
        if (isProtected(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
            p.displayClientMessage(Component.translatable("message.animalfolklore.protected").withStyle(ChatFormatting.GOLD), true);
        }
    }
}
