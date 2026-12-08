package com.example.animalfolklore.kfolk;

import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 귀신류는 날이 밝으면 사라진다: 몽달귀신·손각시·달걀귀신·저승사자·도깨비불·물귀신.
 * 낮({@link Kfolk#isDay})에 하늘이 보이는 곳(물속이라도 위가 트였으면)에 있으면 연기처럼 흩어진다.
 * 구조물에 놓인 귀신(이름표·구조물 생성 등 사라지지 않게 된 것)과 그늘·동굴·집 안의 귀신은 남는다.
 */
public final class GhostDawn {
    private GhostDawn() {}

    private static final Set<String> GHOSTS = Set.of("mongdal_ghost", "son_gaksi", "egg_ghost", "jeoseung_saja", "dokkaebi_fire", "water_ghost");

    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel level) || m.tickCount % 20 != 7) return;
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        if (!"animalfolklore".equals(key.getNamespace()) || !GHOSTS.contains(key.getPath())) return;
        if (!Kfolk.isDay(level) || m.isPersistenceRequired() || !level.canSeeSky(m.blockPosition().above())) return;
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 14, 0.3, 0.5, 0.3, 0.03);
        level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 1.0f, 1.2f);
        m.discard();
    }
}
