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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * 속성 상성 (사용자 결정 2026-12-23): 불 &lt; 물 &lt; 바람 &lt; 쇠 &lt; 불, 그리고 넷 다 &lt; 금(황금). 이기는 속성으로 때리면 피해 1.5배, 지는 속성은 그대로.
 * <ul>
 *   <li>상대 속성: 몹 태그 animalfolklore:element/&lt;속성&gt;.</li>
 *   <li>때리는 속성: 피해 종류 태그(불·냉기·번개·출혈 …)가 먼저, 없으면 든 무기의 아이템 태그. 입은 방어구는 때리는 속성을 주지 않는다.</li>
 *   <li>막는 속성: 방어구의 속성치 ({@link DamageRules}). 물 속성치가 오르면 불 피해가 준다.</li>
 * </ul>
 */
public final class ElementCycle {
    private ElementCycle() {}

    public enum Element {
        FIRE, WATER, WIND, METAL, GOLD;

        final TagKey<Item> items = TagKey.create(Registries.ITEM, AnimalFolklore.id("element/" + key()));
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

    public static final float BONUS = 1.5f;

    static @Nullable Element of(LivingEntity target) {
        for (Element e : Element.values()) if (target.getType().is(e.mobs)) return e;
        return null;
    }

    static @Nullable Element of(ItemStack stack) {
        for (Element e : Element.values()) if (stack.is(e.items)) return e;
        return null;
    }

    /** 이 피해의 속성: 피해 종류 → 든 무기. */
    static @Nullable Element of(DamageSource source, @Nullable ItemStack weapon) {
        for (Element e : Element.values()) if (source.is(e.damage)) return e;
        return weapon == null ? null : of(weapon);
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
