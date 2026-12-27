package com.example.animalfolklore.norse;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** 권역 보호(몹 스폰·블록 부수기·놓기). */
public final class NorseEvents {
    private NorseEvents() {}

    public static void onSpawn(FinalizeSpawnEvent event) {
        if (event.getLevel().isClientSide()) return;
        var t = ThroneBlockEntity.domainAt(event.getLevel().getLevel(), event.getEntity().blockPosition());
        if (t != null && !(event.getEntity() instanceof OdinEntity) && !(event.getEntity() instanceof SleipnirEntity)) event.setSpawnCancelled(true);
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        Player p = event.getPlayer();
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getState().is(NorseRegistry.ODIN_THRONE.get())) { event.setCanceled(true); return; }
        var t = ThroneBlockEntity.domainAt(level, event.getPos());
        if (t != null && !t.admits(p)) event.setCanceled(true);
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Player p)) return;
        var t = ThroneBlockEntity.domainAt(level, event.getPos());
        if (t != null && !t.admits(p)) event.setCanceled(true);
    }
}
