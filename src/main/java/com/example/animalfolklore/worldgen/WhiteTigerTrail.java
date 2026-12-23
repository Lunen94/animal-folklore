package com.example.animalfolklore.worldgen;

import com.example.animalfolklore.AnimalFolklore;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 길 안내(돌길·석등·홍살문·연기)가 없던 때 생긴 백호 신전에, 사람이 산에 다가오면 한 번 세워 준다 (사용자 지적 2026-12-24). */
public final class WhiteTigerTrail {
    private WhiteTigerTrail() {}

    /** 이번 실행에서 이미 살펴본 신전. */
    private static final Set<Long> DONE = new HashSet<>();

    public static void init() {
        NeoForge.EVENT_BUS.addListener(WhiteTigerTrail::onTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> DONE.clear());
    }

    private static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 0 || !(p.level() instanceof ServerLevel level)) return;
        var start = level.structureManager().getStructureWithPieceAt(p.blockPosition(), s -> s.is(AnimalFolklore.id("white_tiger_shrine")));
        if (!start.isValid()) return;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof WhiteTigerShrinePiece shrine && !DONE.contains(shrine.centerKey()) && shrine.refit(level)) DONE.add(shrine.centerKey());
        }
    }
}
