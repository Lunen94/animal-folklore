package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * 오행 상극: 물 → 불 → 쇠 → 나무 → 흙 → 물. 이기는 속성으로 치면 피해 1.5배.
 * <ul>
 *   <li>상대 속성: 몹 태그 animalfolklore:element/&lt;속성&gt; (주작 불, 현무·용왕 물, 백호 쇠, 청룡 나무, 기린 흙 …).</li>
 *   <li>내 속성: 든 무기, 그리고 입은 사방신·기린 장비 (아이템 태그 animalfolklore:element/&lt;속성&gt;). 어느 하나라도 이기면 된다.</li>
 * </ul>
 * 사방신을 현무 → 주작 → 백호 → 청룡 → 기린 순서로 잡으면 앞 보스의 장비가 다음 보스를 이긴다 (기린 장비는 다시 현무를).
 */
public final class ElementCycle {
    private ElementCycle() {}

    public enum Element {
        WATER, FIRE, METAL, WOOD, EARTH;

        final TagKey<Item> items = TagKey.create(Registries.ITEM, AnimalFolklore.id("element/" + name().toLowerCase()));
        final TagKey<EntityType<?>> mobs = TagKey.create(Registries.ENTITY_TYPE, AnimalFolklore.id("element/" + name().toLowerCase()));

        /** 이 속성이 이기는 속성. */
        Element beats() {
            return values()[(ordinal() + 1) % 5];
        }
    }

    public static final float BONUS = 1.5f;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    static @Nullable Element of(LivingEntity target) {
        for (Element e : Element.values()) if (target.getType().is(e.mobs)) return e;
        return null;
    }

    private static @Nullable Element winning(LivingEntity attacker, @Nullable ItemStack weapon, Element target) {
        for (Element e : Element.values()) {
            if (e.beats() != target) continue;
            if (weapon != null && weapon.is(e.items)) return e;
            for (EquipmentSlot s : ARMOR) if (attacker.getItemBySlot(s).is(e.items)) return e;
        }
        return null;
    }

    public static float multiplier(LivingEntity attacker, @Nullable ItemStack weapon, LivingEntity target) {
        Element t = of(target);
        return t != null && winning(attacker, weapon, t) != null ? BONUS : 1.0f;
    }

    static ParticleOptions particle(LivingEntity attacker, @Nullable ItemStack weapon) {
        for (Element e : Element.values()) {
            if ((weapon != null && weapon.is(e.items)) || attacker.getItemBySlot(EquipmentSlot.CHEST).is(e.items)) {
                return switch (e) {
                    case WATER -> ParticleTypes.SPLASH;
                    case FIRE -> ParticleTypes.FLAME;
                    case METAL -> ParticleTypes.CRIT;
                    case WOOD -> ParticleTypes.ELECTRIC_SPARK;
                    case EARTH -> ParticleTypes.WAX_ON;
                };
            }
        }
        return ParticleTypes.ENCHANTED_HIT;
    }
}
