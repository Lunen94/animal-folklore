package com.example.animalfolklore.peril;

import com.example.animalfolklore.midboss.MidbossBar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 독립 중간보스 공통: 체력바(48블록, 싸우는 동안), 멀어져도 사라지지 않음, 낙하·끼임 피해 없음. */
public abstract class PerilBoss extends Monster {
    protected final MidbossBar bossBar;

    protected PerilBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bossBar = new MidbossBar(this, color);
        this.xpReward = 150;
    }

    /** 체력바를 보일지 (기본: 노리는 상대가 있을 때). */
    protected boolean showBar() {
        return this.getTarget() != null;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossBar.tick(level, this, this.showBar());
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return dist > 128 * 128 && this.getTarget() == null;   // 아주 멀어지고 싸우는 중이 아니면 사라진다 (다음 날 또 나온다)
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }
}
