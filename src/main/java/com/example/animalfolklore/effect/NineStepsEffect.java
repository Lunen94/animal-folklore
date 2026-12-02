package com.example.animalfolklore.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 아홉 걸음의 맹독 (요르문간드): 토르는 세계뱀을 쓰러뜨리고 아홉 걸음을 떼기도 전에 그 독으로 쓰러졌다.
 * 걸린 동안 1블록 움직일 때마다 피해 1.5(방어 무시), 아홉 걸음을 걸으면 독이 다한다. 가만히 있으면 아프지 않다 (시간이 다하면 그대로 풀림).
 */
public class NineStepsEffect extends MobEffect {
    private static final String KEY = "animalfolklore_nine_steps";

    public NineStepsEffect() {
        super(MobEffectCategory.HARMFUL, 0x2E7D32);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amplifier) {
        CompoundTag d = e.getPersistentData();
        CompoundTag t = d.getCompoundOrEmpty(KEY);
        long now = level.getGameTime();
        if (!t.contains("X") || now - t.getLongOr("Tick", now) > 5) {   // 새로 걸렸다: 걸음을 다시 센다
            t = new CompoundTag();
            t.putDouble("X", e.getX());
            t.putDouble("Z", e.getZ());
            t.putDouble("Walk", 0.0);
            t.putInt("Steps", 0);
        }
        double dx = e.getX() - t.getDoubleOr("X", e.getX()), dz = e.getZ() - t.getDoubleOr("Z", e.getZ());
        double walk = t.getDoubleOr("Walk", 0.0) + Math.min(2.0, Math.sqrt(dx * dx + dz * dz));
        int steps = t.getIntOr("Steps", 0);
        while (walk >= 1.0 && steps < 9) {
            walk -= 1.0;
            steps++;
            e.hurtServer(level, e.damageSources().magic(), 1.5f);
            level.sendParticles(ParticleTypes.ITEM_SLIME, e.getX(), e.getY() + 0.2, e.getZ(), 4, 0.2, 0.05, 0.2, 0.0);
        }
        t.putDouble("X", e.getX());
        t.putDouble("Z", e.getZ());
        t.putDouble("Walk", walk);
        t.putInt("Steps", steps);
        t.putLong("Tick", now);
        if (steps >= 9) {
            d.remove(KEY);
            return false;   // 아홉 걸음: 독이 다했다
        }
        d.put(KEY, t);
        return true;
    }
}
