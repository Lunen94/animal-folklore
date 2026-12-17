package com.example.animalfolklore.item;

import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 속성 막이 (하위 신수 방어구 한 부위 = 그 신수의 오라 차단, 진화해도 그대로):
 * <ul>
 *   <li><b>화염</b> (갑옷): 불타는 내열 비늘 갑옷 → 주작의 갑옷 → 기린의 갑옷. 주작의 열기 차단, 불 피해 -50%.</li>
 *   <li><b>칼바람</b> (신발): 쇠바늘 흰털 신발 → 백호의 신발 → 기린의 신발. 백호의 칼바람·출혈 피해 차단.</li>
 *   <li><b>냉기</b> (투구): 흐르는 물의 냉기 투구 → 현무의 투구 → 기린의 투구. 현무의 혹한·냉기 피해 차단, 물속 호흡.</li>
 *   <li><b>번개</b> (바지): 번개를 두른 깃털 바지 → 청룡의 각반 → 기린의 각반. 청룡의 번개 두르기·번개 피해 차단, 마비 확률 절반.</li>
 * </ul>
 * 기린의 기술은 이 막이를 30% 뚫는다.
 */
public final class ElementWard {
    /** 완전히 막는 값 (예전 네 부위 규칙과 같은 값). */
    public static final int FULL = 4;

    private ElementWard() {}

    // 하위 신수 방어구는 부위마다 한 세트뿐이고, 한 부위가 그 신수의 오라를 다 막는다. 진화한 사방신·기린 장비도 그대로 막는다.

    private static boolean wears(LivingEntity e, EquipmentSlot slot, Item... items) {
        ItemStack s = e.getItemBySlot(slot);
        for (Item i : items) if (s.is(i)) return true;
        return false;
    }

    /** 주작의 열기: 불타는 내열 비늘 갑옷 → 주작의 갑옷 → 기린의 갑옷. 막으면 {@link #FULL}. */
    public static int fire(LivingEntity entity) {
        return wears(entity, EquipmentSlot.CHEST, ModItems.HEATPROOF_SCALE_CHESTPLATE.get(), ModItems.BLAZING_HEATPROOF_SCALE_CHESTPLATE.get(), GearRegistry.VERMILION_CHESTPLATE.get(),
                GearRegistry.VERMILION_WINGED_CHESTPLATE.get(), GearRegistry.QILIN_CHESTPLATE.get(), GearRegistry.QILIN_WINGED_CHESTPLATE.get()) ? FULL : 0;
    }

    /** 백호의 칼바람·출혈: 쇠바늘 흰털 신발 → 백호의 신발 → 기린의 신발. */
    public static int metal(LivingEntity entity) {
        return wears(entity, EquipmentSlot.FEET, ModItems.BRISTLE_FUR_BOOTS.get(), ModItems.LUWU_BRISTLE_FUR_BOOTS.get(), GearRegistry.WHITE_TIGER_BOOTS.get(), GearRegistry.QILIN_BOOTS.get()) ? FULL : 0;
    }

    /** 오라 피해 배율: 부위마다 25%씩 줄고 네 부위면 0. */
    public static float auraFactor(int pieces) {
        return Math.max(0.0f, 1.0f - 0.25f * pieces);
    }

    /** 현무의 혹한·냉기: 흐르는 물의 냉기 투구 → 현무의 투구 → 기린의 투구 (2 = 완전히 막음). */
    public static int cold(LivingEntity entity) {
        return wears(entity, EquipmentSlot.HEAD, ModItems.FLOWING_FROST_HELMET.get(), ModItems.EARTH_FROST_HELMET.get(), GearRegistry.BLACK_TORTOISE_HELMET.get(), GearRegistry.QILIN_HELMET.get()) ? 2 : 0;
    }

    /** 청룡의 번개 두르기·번개: 번개를 두른 깃털 바지 → 청룡의 각반 → 기린의 각반 (2 = 완전히 막음). */
    public static int storm(LivingEntity entity) {
        return wears(entity, EquipmentSlot.LEGS, ModItems.STORM_FEATHER_LEGGINGS.get(), ModItems.THUNDER_STORM_FEATHER_LEGGINGS.get(), GearRegistry.AZURE_DRAGON_LEGGINGS.get(), GearRegistry.QILIN_LEGGINGS.get()) ? 2 : 0;
    }

    /** 폭풍의 하늘깃털바지 (번개폭풍 포함): 마비가 쌓일 확률이 절반. */
    public static boolean resistsParalysis(LivingEntity entity) {
        ItemStack legs = entity.getItemBySlot(EquipmentSlot.LEGS);
        return (legs.is(ModItems.STORM_FEATHER_LEGGINGS.get()) || legs.is(ModItems.THUNDER_STORM_FEATHER_LEGGINGS.get())) && entity.getRandom().nextBoolean();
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
