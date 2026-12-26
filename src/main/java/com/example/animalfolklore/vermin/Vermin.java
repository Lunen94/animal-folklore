package com.example.animalfolklore.vermin;

import com.example.animalfolklore.kfolk.GiantVerminEntity;
import com.example.animalfolklore.kfolk.KfolkRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 거대 독충 일곱 종(지네·구렁이·두꺼비·말벌·전갈·나방·독거미) 공통: 항아리에 함께 갇히면 하나만 남는 사이라,
 * 16블록 안에서 다른 종을 만나면 서로 싸운다. 같은 종끼리는 싸우지 않는다. 독충끼리 주는 피해는 1.5배.
 */
public final class Vermin {
    public static final float RIVAL_BONUS = 1.5f;
    private static final double RANGE = 16.0;

    private Vermin() {}

    public static boolean is(Entity e) {
        return e instanceof GiantVerminEntity || e instanceof FlyingVerminEntity || e instanceof GiantScorpionEntity || e instanceof GiantVenomSpiderEntity;
    }

    public static boolean rivals(Entity a, Entity b) {
        return is(a) && is(b) && a.getType() != b.getType();
    }

    /** 다른 종 독충을 노리는 목표. 플레이어(2순위)가 보이면 플레이어를 먼저 노린다. */
    public static NearestAttackableTargetGoal<Mob> rivalGoal(Mob self) {
        return new NearestAttackableTargetGoal<>(self, Mob.class, 10, true, false,
                (t, l) -> rivals(self, t) && !com.example.animalfolklore.entity.Allies.tamedMonster(t) && t.distanceToSqr(self) < RANGE * RANGE);
    }

    static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof LivingEntity a && rivals(a, event.getEntity())) event.setAmount(event.getAmount() * RIVAL_BONUS);
    }

    /** 자동 시험: 일곱 종 × 일곱 종을 마주 세워 다른 종만 노리는지, 피해가 1.5배인지 본다. */
    public static void selfTest(ServerLevel level) {
        List<EntityType<? extends Mob>> types = List.of(KfolkRegistry.CENTIPEDE.get(), KfolkRegistry.SERPENT.get(), KfolkRegistry.TOAD.get(),
                VerminRegistry.WASP.get(), VerminRegistry.SCORPION.get(), VerminRegistry.MOTH.get(), VerminRegistry.SPIDER.get());
        BlockPos at = new BlockPos(level.getRespawnData().pos().getX(), 250, level.getRespawnData().pos().getZ());
        int fights = 0, peace = 0, wrong = 0, hurt = 0;
        for (EntityType<? extends Mob> a : types) for (EntityType<? extends Mob> b : types) {
            Mob x = a.create(level, EntitySpawnReason.COMMAND), y = b.create(level, EntitySpawnReason.COMMAND);
            x.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            y.setPos(at.getX() + 4.5, at.getY(), at.getZ() + 0.5);
            level.addFreshEntity(x);
            level.addFreshEntity(y);
            boolean aims = false;
            for (WrappedGoal g : x.targetSelector.getAvailableGoals()) {
                for (int i = 0; i < 200 && !aims; i++) if (g.getGoal().canUse()) {
                    g.getGoal().start();
                    aims = x.getTarget() == y;
                }
            }
            if (aims != (a != b)) {
                wrong++;
                System.out.println("SMOKE vermin wrong " + EntityType.getKey(a) + " -> " + EntityType.getKey(b) + " aims=" + aims);
            } else if (aims) fights++; else peace++;
            float hp = y.getHealth();
            if (a != b && x.doHurtTarget(level, y) && y.getHealth() < hp) hurt++;
            if (a == VerminRegistry.WASP.get() && b == KfolkRegistry.SERPENT.get()) System.out.println("SMOKE vermin wasp hits serpent " + (hp - y.getHealth()));
            x.discard();
            y.discard();
        }
        com.example.animalfolklore.kelite.GuEntity gu = com.example.animalfolklore.kelite.KeliteRegistry.GU.get().create(level, EntitySpawnReason.COMMAND);
        String jar = gu.getBbWidth() + "x" + gu.getBbHeight();
        gu.hurtServer(level, level.damageSources().playerAttack(net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level)), 1.0f);
        System.out.println("SMOKE vermin fights " + fights + "/42 peace " + peace + "/7 wrong " + wrong + " hurt " + hurt + "/42 | gu jar " + jar + " out " + gu.inJar() + " " + gu.getBbWidth() + "x" + gu.getBbHeight());
    }

    /** 자동 시험: 발전과제가 모두 읽혔는지, 부모가 이어지는지 (tools/advancement_gen.py 가 만든 것). */
    public static void advancementTest(ServerLevel level) {
        java.util.Map<String, Integer> tabs = new java.util.TreeMap<>();
        int broken = 0;
        var all = level.getServer().getAdvancements();
        for (var h : all.getAllAdvancements()) {
            if (!h.id().getNamespace().equals("animalfolklore")) continue;
            tabs.merge(h.id().getPath().split("/")[0], 1, Integer::sum);
            if (h.value().display().isEmpty() || h.value().parent().isPresent() && all.get(h.value().parent().get()) == null || all.tree().get(h) == null) broken++;
        }
        System.out.println("SMOKE advancements " + tabs + " broken " + broken);
    }
}
