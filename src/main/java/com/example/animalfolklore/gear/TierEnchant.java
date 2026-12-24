package com.example.animalfolklore.gear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * 진화한 장비의 마법부여 최대 단계: 하위 +1, 사방신 +2, 기린 +3, 진화 갑옷은 +1·+2·+3·+5 ({@link GearRegistry#tierBonus}).
 * 모루에서 상한에 닿은(또는 넘은) 마법부여에 그 마법부여의 <b>최고 단계</b>(책이나 장비)를 합치면 한 단씩 오른다.
 * 그 밖에 합칠 때도 바닐라가 상한으로 깎아 버리는 일이 없게 넘은 단계를 지켜 준다.
 * 단계가 하나뿐인 것(수선·화염 등), 저주, 갑옷 꿰뚫기(이미 X 까지)는 오르지 않는다.
 */
public final class TierEnchant {
    private TierEnchant() {}

    /** 찌르기는 V 까지 (사용자 결정 2026-12-23). */
    private static final net.minecraft.resources.ResourceKey<Enchantment> IMPALING = net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.ENCHANTMENT, net.minecraft.resources.Identifier.withDefaultNamespace("impaling"));

    static boolean grows(Holder<Enchantment> e) {
        return e.value().getMaxLevel() >= 2 && !e.is(EnchantmentTags.CURSE) && !e.is(GearRegistry.ARMOR_PIERCE) && !e.is(IMPALING);
    }

    private static ItemEnchantments enchants(ItemStack s) {
        ItemEnchantments stored = s.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored != null && !stored.isEmpty()) return stored;
        ItemEnchantments e = s.get(DataComponents.ENCHANTMENTS);
        return e == null ? ItemEnchantments.EMPTY : e;
    }

    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft(), right = event.getRight();
        int bonus = GearRegistry.tierBonus(left);
        if (bonus == 0 || right.isEmpty()) return;
        ItemStack out = event.getVanillaResult().output();
        if (out.isEmpty()) return;
        ItemEnchantments before = left.get(DataComponents.ENCHANTMENTS);
        ItemEnchantments after = out.get(DataComponents.ENCHANTMENTS);
        if (after == null) return;
        if (before == null) before = ItemEnchantments.EMPTY;
        ItemEnchantments add = enchants(right);
        ItemEnchantments.Mutable fix = new ItemEnchantments.Mutable(after);
        int raised = 0;
        boolean changed = false;
        for (var entry : before.entrySet()) {
            Holder<Enchantment> e = entry.getKey();
            int was = entry.getIntValue();
            int max = e.value().getMaxLevel();
            if (!grows(e) || after.getLevel(e) <= 0) continue;
            int level = Math.max(was, after.getLevel(e));
            // 상한에 닿은 마법부여에 최고 단계를 합치면 한 단 위로
            if (was >= max && add.getLevel(e) >= max && was < max + bonus) {
                level = was + 1;
                raised++;
            }
            if (level != after.getLevel(e)) {
                fix.set(e, level);
                changed = true;
            }
        }
        if (!changed) return;
        ItemStack result = out.copy();
        result.set(DataComponents.ENCHANTMENTS, fix.toImmutable());
        event.setOutput(result);
        event.setXpCost(event.getVanillaResult().xpCost() + 3 * raised);
        event.setMaterialCost(event.getVanillaResult().materialCost());
    }
}
