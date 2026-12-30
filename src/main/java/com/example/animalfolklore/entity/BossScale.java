package com.example.animalfolklore.entity;

import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 보스 크기 배율 (2026-12-24 사용자 결정: 온몸과 패턴이 보이게 줄인다. 키 6~9블록).
 * 사방신은 모델·몸 상자·부위 히트박스가 함께 이 배율을 쓰고, 나머지 보스는 SCALE 속성을 쓴다.
 */
public final class BossScale {
    /** 부위 상자의 기본 배율 (이무기). */
    public static final float S = 1.3f;
    /**
     * 사방신을 니드호그만 하게 다시 키움 (2026-12-30 사용자 결정): 백호 몸길이 약 35, 현무 약 34, 주작 꼬리깃까지 약 46, 청룡 몸길이 약 77블록.
     * 현무는 물 돔(안쪽 반지름 34)에 맞춰 처음 크기인 1.3 까지만.
     */
    public static final float TIGER = 1.7f, TORTOISE = 1.3f, VERMILION = 1.8f, AZURE = 1.95f;
    /** 백호의 공격 거리·범위: 몸보다 덜 줄인다. */
    public static final float TIGER_REACH = 1.5f;
    /** 백호 덮치기의 반경: 보고 피할 수 있게 몸만큼 키우지 않는다. */
    public static final double TIGER_POUNCE = 7.0;

    /** SCALE 속성을 쓰는 보스: {예전 값, 새 값}. 이미 나와 있던 보스도 불러올 때 새 크기가 된다. */
    private static final Map<String, double[]> RESIZED = Map.of(
            "luwu", new double[]{3.5, 1.4}, "qiongqi", new double[]{7.0, 2.8}, "taotie", new double[]{4.0, 1.8}, "bifang", new double[]{2.1, 1.05},
            "fenrir", new double[]{4.2, 2.1}, "taowu", new double[]{4.9, 2.45}, "surtr", new double[]{2.6, 1.45}, "hel", new double[]{5.2, 2.9}, "hundun", new double[]{6.5, 3.7});

    private BossScale() {
    }

    /**
     * 거대한 몸이 화로·돌 지붕 같은 장치에 걸려 제자리걸음하지 않게, 막힌 만큼 그냥 넘어간다.
     * 목적지는 싸움터 안으로만 잡히므로 벽 밖으로는 나가지 않는다. 움직이기 전 자리를 넘겨준다.
     */
    static void stride(net.minecraft.world.entity.Mob m, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 motion) {
        if (!m.horizontalCollision) return;
        m.setPos(from.x + motion.x, m.getY(), from.z + motion.z);
        m.setDeltaMovement(motion.x, m.getDeltaMovement().y, motion.z);
    }

    /** 자동 시험: 싸움터를 가로질러 걷는다 (장치에 걸리지 않는가). 남은 거리와 바닥에서 뜬 높이. */
    public static void walkTest(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos anchor, boolean tiger) {
        net.minecraft.world.entity.Mob m = (tiger ? com.example.animalfolklore.registry.ModEntities.WHITE_TIGER : com.example.animalfolklore.registry.ModEntities.BLACK_TORTOISE).get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        double far = tiger ? 18 : 24;
        StringBuilder out = new StringBuilder("SMOKE walk ").append(tiger ? "white_tiger" : "black_tortoise");
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 4;
            var c = net.minecraft.world.phys.Vec3.atBottomCenterOf(anchor);
            var way = new net.minecraft.world.phys.Vec3(Math.cos(a), 0, Math.sin(a)).scale(far);
            m.setPos(c.subtract(way).add(0, 0.1, 0));
            m.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            int t = 0;
            while (t < 600 && m.position().multiply(1, 0, 1).distanceTo(c.add(way).multiply(1, 0, 1)) > 1.0) {
                if (m instanceof WhiteTigerEntity w) w.walkTowards(c.add(way), 0.35);
                else ((BlackTortoiseEntity) m).walkTowards(c.add(way), 0.18);
                t++;
            }
            out.append(String.format(" %d ticks left %.1f up %.1f", t, m.position().multiply(1, 0, 1).distanceTo(c.add(way).multiply(1, 0, 1)), m.getY() - anchor.getY()));
        }
        System.out.println(out);
    }

    static float part(LivingEntity boss) {
        return boss instanceof WhiteTigerEntity ? TIGER : boss instanceof BlackTortoiseEntity ? TORTOISE : boss instanceof VermilionBirdEntity ? VERMILION : boss instanceof AzureDragonEntity ? AZURE : S;
    }

    /** 옛 공격력으로 저장된 신급 보스도 새 값을 쓴다 (2026-12-30): {예전 값, 새 값}. */
    private static final Map<String, double[]> STRONGER = Map.of("qilin", new double[]{20.0, 25.0}, "dragon_king", new double[]{22.0, 30.0}, "odin", new double[]{24.0, 32.0});

    public static void init() {
        NeoForge.EVENT_BUS.addListener(BossScale::onJoin);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity e)) return;
        var key = EntityType.getKey(e.getType());
        double[] hit = key.getNamespace().equals(com.example.animalfolklore.AnimalFolklore.MODID) ? STRONGER.get(key.getPath()) : null;
        var attack = hit == null ? null : e.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null && Math.abs(attack.getBaseValue() - hit[0]) < 0.01) attack.setBaseValue(hit[1]);
        double[] r = key.getNamespace().equals(com.example.animalfolklore.AnimalFolklore.MODID) ? RESIZED.get(key.getPath()) : null;
        var scale = r == null ? null : e.getAttribute(Attributes.SCALE);
        if (scale != null && Math.abs(scale.getBaseValue() - r[0]) < 0.01) scale.setBaseValue(r[1]);
    }
}
