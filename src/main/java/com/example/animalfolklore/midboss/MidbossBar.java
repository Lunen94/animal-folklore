package com.example.animalfolklore.midboss;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

/** 중간보스 체력바: 가까운(48블록) 플레이어에게만, 싸우는 동안만 보인다. */
public final class MidbossBar {
    private final ServerBossEvent bar;

    public MidbossBar(LivingEntity mob, BossEvent.BossBarColor color) {
        this.bar = new ServerBossEvent(mob.getType().getDescription(), color, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    public void tick(ServerLevel level, LivingEntity mob, boolean show) {
        this.bar.setProgress(Math.max(0.0f, mob.getHealth() / mob.getMaxHealth()));
        if (mob.tickCount % 10 != 0) return;
        for (ServerPlayer p : level.players()) {
            boolean see = show && p.distanceToSqr(mob) < 48 * 48;
            if (see && !this.bar.getPlayers().contains(p)) this.bar.addPlayer(p);
            else if (!see && this.bar.getPlayers().contains(p)) this.bar.removePlayer(p);
        }
    }

    public void setName(Component name) {
        this.bar.setName(name);
    }

    public void remove(ServerPlayer player) {
        this.bar.removePlayer(player);
    }

    public void clear() {
        this.bar.removeAllPlayers();
    }
}
