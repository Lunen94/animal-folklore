package com.example.animalfolklore.norse;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** 결투 답 명령(/afduel yes|no 엔티티UUID — 대화 버튼이 부른다), 권역 보호(몹 스폰·블록 부수기·놓기). */
public final class NorseEvents {
    private NorseEvents() {}

    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afduel")
                .then(Commands.argument("answer", StringArgumentType.word())
                        .then(Commands.argument("id", StringArgumentType.word()).executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            boolean yes = "yes".equals(StringArgumentType.getString(ctx, "answer"));
                            UUID id;
                            try {
                                id = UUID.fromString(StringArgumentType.getString(ctx, "id"));
                            } catch (IllegalArgumentException e) {
                                return 0;
                            }
                            Entity e = ((ServerLevel) p.level()).getEntity(id);
                            if (e instanceof DuelBoss boss) boss.answer(p, yes);
                            return 1;
                        }))));
    }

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
