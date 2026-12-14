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
 * 귀신류는 햇빛에 탄다 (바닐라 언데드와 같은 밝기 기준, {@link com.example.animalfolklore.entity.SunBurn}):
 * 몽달귀신·손각시·달걀귀신·저승사자·도깨비불·물귀신. 그늘·동굴·집 안·물속·비 오는 날에는 타지 않는다.
 */
public final class GhostDawn {
    private GhostDawn() {}

    private static final Set<String> GHOSTS = Set.of("mongdal_ghost", "son_gaksi", "egg_ghost", "jeoseung_saja", "dokkaebi_fire", "water_ghost");

    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel)) return;
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        if (!"animalfolklore".equals(key.getNamespace()) || !GHOSTS.contains(key.getPath())) return;
        com.example.animalfolklore.entity.SunBurn.tick(m);
    }
}
