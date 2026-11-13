package com.example.animalfolklore.item;

import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 속성 막이 방어구 (투구·갑옷·바지·신발 네 부위).
 * <ul>
 *   <li><b>화염</b>: 불타는 내열 비늘 세트. 부위마다 주작의 열기 -25% (네 부위면 완전 차단), 불 피해 -12.5% (네 부위면 -50%).</li>
 *   <li><b>칼바람</b>: 쇠바늘 흰털 세트. 부위마다 백호의 칼바람·출혈 효과 피해 -25% (네 부위면 완전 차단).</li>
 * </ul>
 */
public final class ElementWard {
    /** 네 부위를 다 입으면 막는다. */
    public static final int FULL = 4;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private ElementWard() {}

    private static int count(LivingEntity entity, Item... set) {
        int n = 0;
        for (int i = 0; i < SLOTS.length; i++) {
            if (entity.getItemBySlot(SLOTS[i]).is(set[i])) {
                n++;
            }
        }
        return n;
    }

    /** 입고 있는 불타는 내열 비늘 부위 수 (0~4). */
    public static int fire(LivingEntity entity) {
        return count(entity, ModItems.HEATPROOF_SCALE_HELMET.get(), ModItems.HEATPROOF_SCALE_CHESTPLATE.get(),
                ModItems.HEATPROOF_SCALE_LEGGINGS.get(), ModItems.HEATPROOF_SCALE_BOOTS.get());
    }

    /** 입고 있는 쇠바늘 흰털 부위 수 (0~4). */
    public static int metal(LivingEntity entity) {
        return count(entity, ModItems.BRISTLE_FUR_HELMET.get(), ModItems.BRISTLE_FUR_CHESTPLATE.get(),
                ModItems.BRISTLE_FUR_LEGGINGS.get(), ModItems.BRISTLE_FUR_BOOTS.get());
    }

    /** 오라 피해 배율: 부위마다 25%씩 줄고 네 부위면 0. */
    public static float auraFactor(int pieces) {
        return Math.max(0.0f, 1.0f - 0.25f * pieces);
    }

    /**
     * 방한 장비 수 (0~2). 현무의 혹한을 한 부위면 절반, 두 부위면 막는다. 장비는 아직 없다 (빅풋·웬디고 예정).
     */
    public static int cold(LivingEntity entity) {
        return 0;
    }

    /** 번개 막이 장비 수 (0~2). 청룡 2단계의 번개 두르기를 한 부위면 절반(마비 안 쌓임), 두 부위면 막는다. 장비는 아직 없다. */
    public static int storm(LivingEntity entity) {
        return 0;
    }

    /** 불 피해를 부위마다 12.5% 줄인다 (주작의 열기는 주작 쪽에서 따로 계산). */
    public static void onDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (!source.is(DamageTypeTags.IS_FIRE) || source.is(VermilionBirdEntity.HEAT_DAMAGE)) {
            return;
        }
        int pieces = fire(event.getEntity());
        if (pieces > 0) {
            event.setNewDamage(event.getNewDamage() * (1.0f - 0.125f * pieces));
        }
    }
}
