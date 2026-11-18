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
 *   <li><b>번개</b>: 번개를 두른 깃털 세트. 갑옷·바지가 하나마다 번개 피해 -50% (둘 다면 청룡의 번개 두르기 차단).
 *       투구는 마비가 쌓일 확률 절반, 신발은 느린 낙하·가벼운 착지.</li>
 *   <li><b>냉기</b>: 흐르는 물의 냉기 세트. 갑옷·바지가 하나마다 냉기 피해 -50% (둘 다면 현무의 혹한 차단).
 *       투구는 물속 호흡, 신발은 물속 이동.</li>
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
        if (com.example.animalfolklore.gear.GearRegistry.fullQilin(entity)) return FULL;   // 기린 네 벌: 오행 조화
        return count(entity, ModItems.HEATPROOF_SCALE_HELMET.get(), ModItems.HEATPROOF_SCALE_CHESTPLATE.get(),
                ModItems.HEATPROOF_SCALE_LEGGINGS.get(), ModItems.HEATPROOF_SCALE_BOOTS.get());
    }

    /** 입고 있는 쇠바늘 흰털 부위 수 (0~4). */
    public static int metal(LivingEntity entity) {
        if (com.example.animalfolklore.gear.GearRegistry.fullQilin(entity)) return FULL;   // 기린 네 벌: 오행 조화
        return count(entity, ModItems.BRISTLE_FUR_HELMET.get(), ModItems.BRISTLE_FUR_CHESTPLATE.get(),
                ModItems.BRISTLE_FUR_LEGGINGS.get(), ModItems.BRISTLE_FUR_BOOTS.get());
    }

    /** 오라 피해 배율: 부위마다 25%씩 줄고 네 부위면 0. */
    public static float auraFactor(int pieces) {
        return Math.max(0.0f, 1.0f - 0.25f * pieces);
    }

    /**
     * 흐르는 물의 냉기 갑옷·바지 수 (0~2). 하나마다 냉기 피해 -50%, 둘 다면 현무의 혹한을 막는다.
     */
    public static int cold(LivingEntity entity) {
        if (com.example.animalfolklore.gear.GearRegistry.fullQilin(entity)) return 2;   // 기린 네 벌: 오행 조화
        int n = 0;
        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FLOWING_FROST_CHESTPLATE.get())) {
            n++;
        }
        if (entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.FLOWING_FROST_LEGGINGS.get())) {
            n++;
        }
        return n;
    }

    /** 번개를 두른 깃털 갑옷·바지 수 (0~2). 하나마다 번개 피해 -50%, 둘 다면 청룡의 번개 두르기를 막는다. */
    public static int storm(LivingEntity entity) {
        if (com.example.animalfolklore.gear.GearRegistry.fullQilin(entity)) return 2;   // 기린 네 벌: 오행 조화
        int n = 0;
        if (entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.STORM_FEATHER_CHESTPLATE.get())) {
            n++;
        }
        if (entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.STORM_FEATHER_LEGGINGS.get())) {
            n++;
        }
        return n;
    }

    /** 번개를 두른 깃털 투구: 마비가 쌓일 확률이 절반. */
    public static boolean resistsParalysis(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.STORM_FEATHER_HELMET.get()) && entity.getRandom().nextBoolean();
    }

    /** 불 피해를 부위마다 12.5%, 냉기 피해를 갑옷·바지마다 50% 줄인다 (주작의 열기·현무의 혹한은 보스 쪽에서 따로 계산). */
    public static void onDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (source.is(DamageTypeTags.IS_LIGHTNING) && !source.is(com.example.animalfolklore.entity.AzureDragonEntity.STORM_DAMAGE)
                && !source.is(com.example.animalfolklore.qilin.QilinEntity.THUNDER_DAMAGE)) {   // 기린의 번개는 보스 쪽에서 30% 무시해 계산
            int pieces = storm(event.getEntity());
            if (pieces > 0) {
                event.setNewDamage(event.getNewDamage() * Math.max(0.0f, 1.0f - 0.5f * pieces));
            }
            return;
        }
        if (source.is(DamageTypeTags.IS_FREEZING) && !source.is(com.example.animalfolklore.entity.BlackTortoiseEntity.FROST_DAMAGE)) {
            int pieces = cold(event.getEntity());
            if (pieces > 0) {
                event.setNewDamage(event.getNewDamage() * Math.max(0.0f, 1.0f - 0.5f * pieces));
            }
            return;
        }
        if (!source.is(DamageTypeTags.IS_FIRE) || source.is(VermilionBirdEntity.HEAT_DAMAGE)) {
            return;
        }
        int pieces = fire(event.getEntity());
        if (pieces > 0) {
            event.setNewDamage(event.getNewDamage() * (1.0f - 0.125f * pieces));
        }
    }
}
