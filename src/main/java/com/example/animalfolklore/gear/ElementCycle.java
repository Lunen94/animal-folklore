package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * 속성 상성 (사용자 결정 2026-12-23): 불 &lt; 물 &lt; 바람 &lt; 쇠 &lt; 불, 그리고 넷 다 &lt; 금(황금). 이기는 속성으로 때리면 피해 1.15배, 지는 속성은 그대로.
 * <ul>
 *   <li>상대 속성: 몹 태그 animalfolklore:element/&lt;속성&gt;.</li>
 *   <li>상성은 <b>속성 피해</b>에만 붙는다: 피해 종류 태그 animalfolklore:element/&lt;속성&gt; (화염·냉기·번개 …)와 무기에 덧붙은 속성 피해 ({@link DamageRules}).</li>
 *   <li>막는 속성: 몹은 등급별 속성 저항, 사람은 방어구의 속성치. 물 속성치가 오르면 불 피해가 준다.</li>
 * </ul>
 */
public final class ElementCycle {
    private ElementCycle() {}

    public enum Element {
        FIRE, WATER, WIND, METAL, GOLD;

        final TagKey<EntityType<?>> mobs = TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("element/" + key()));
        final TagKey<DamageType> damage = TagKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("element/" + key()));

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        /** 이 속성이 그 속성을 이기는가. */
        public boolean beats(Element o) {
            return switch (this) {
                case WATER -> o == FIRE;
                case WIND -> o == WATER;
                case METAL -> o == WIND;
                case FIRE -> o == METAL;
                case GOLD -> o != GOLD;
            };
        }
    }

    public static final float BONUS = 1.15f;

    /** 이 몹의 속성 (없으면 null). */
    public static @Nullable Element kind(LivingEntity target) {
        return of(target);
    }

    static @Nullable Element of(LivingEntity target) {
        for (Element e : Element.values()) if (target.getType().is(e.mobs)) return e;
        return null;
    }

    /** 이 몹의 속성들 (사용자 결정 2026-12-31: 둘 이상일 수 있다). */
    public static java.util.List<Element> kinds(LivingEntity target) {
        return java.util.Arrays.stream(Element.values()).filter(e -> target.getType().is(e.mobs)).toList();
    }

    static boolean beaten(LivingEntity target, Element attack) {
        for (Element e : Element.values()) if (attack.beats(e) && target.getType().is(e.mobs)) return true;
        return false;
    }

    /** 이 피해가 속성 피해이면 그 속성. 마법으로 정한 피해는 속성이 없다. */
    public static @Nullable Element of(DamageSource source) {
        if (source.is(DamageRules.MAGIC)) return null;
        for (Element e : Element.values()) if (source.is(e.damage)) return e;
        return null;
    }

    static ParticleOptions particle(Element e) {
        return switch (e) {
            case WATER -> ParticleTypes.SPLASH;
            case FIRE -> ParticleTypes.FLAME;
            case METAL -> ParticleTypes.CRIT;
            case WIND -> ParticleTypes.ELECTRIC_SPARK;
            case GOLD -> ParticleTypes.WAX_ON;
        };
    }
}
