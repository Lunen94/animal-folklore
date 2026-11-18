package com.example.animalfolklore.gear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * 한계 돌파: 모루 왼쪽에 마법부여된 장비, 오른쪽에 돌파석.
 * 상한에 닿은 마법부여(단계가 둘 이상 있는 것, 저주 제외)가 모두 한 단 오른다.
 * <ul>
 *   <li>한계 돌파석 (사방신 재료): 상한 +2 까지 (날카로움 VII, 보호 VI, 내구성 V …).</li>
 *   <li>신수의 돌파석 (기린의 비늘): 상한의 두 배까지 (날카로움 X, 보호 VIII, 내구성 VI …).</li>
 * </ul>
 * 바닐라 모루는 마법부여 책을 합칠 때 상한으로 깎아 버리므로, 돌파한 단계는 합친 뒤에도 지켜 준다 ({@link #keepBroken}).
 * 보호는 바닐라가 마법부여로 줄이는 피해를 80%에서 막으므로 V 넘게는 효과가 작다.
 */
public final class LimitBreak {
    private LimitBreak() {}

    static int cap(Holder<Enchantment> e, ItemStack stone) {
        int max = e.value().getMaxLevel();
        return stone.is(GearRegistry.QILIN_BREAK_STONE.get()) ? max * 2 : max + 2;
    }

    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft(), right = event.getRight();
        if (!right.is(GearRegistry.LIMIT_BREAK_STONE.get()) && !right.is(GearRegistry.QILIN_BREAK_STONE.get())) {
            keepBroken(event);
            return;
        }
        ItemEnchantments en = left.get(DataComponents.ENCHANTMENTS);
        if (left.isEmpty() || en == null || en.isEmpty()) return;
        ItemEnchantments.Mutable out = new ItemEnchantments.Mutable(en);
        int raised = 0;
        for (var entry : en.entrySet()) {
            Holder<Enchantment> e = entry.getKey();
            int lvl = entry.getIntValue();
            if (e.value().getMaxLevel() < 2 || e.is(EnchantmentTags.CURSE) || lvl < e.value().getMaxLevel() || lvl >= cap(e, right)) continue;
            out.set(e, lvl + 1);
            raised++;
        }
        if (raised == 0) return;
        ItemStack result = left.copy();
        result.set(DataComponents.ENCHANTMENTS, out.toImmutable());
        event.setOutput(result);
        event.setXpCost(6 + 4 * raised);
        event.setMaterialCost(1);
    }

    /** 책이나 같은 장비를 합칠 때 바닐라가 돌파한 단계를 상한으로 깎았으면 되돌린다. */
    static void keepBroken(AnvilUpdateEvent event) {
        ItemStack out = event.getVanillaResult().output();
        ItemEnchantments before = event.getLeft().get(DataComponents.ENCHANTMENTS);
        ItemEnchantments after = out.get(DataComponents.ENCHANTMENTS);
        if (out.isEmpty() || before == null || after == null) return;
        ItemEnchantments.Mutable fix = new ItemEnchantments.Mutable(after);
        boolean changed = false;
        for (var entry : before.entrySet()) {
            Holder<Enchantment> e = entry.getKey();
            int was = entry.getIntValue();
            if (was > e.value().getMaxLevel() && after.getLevel(e) > 0 && after.getLevel(e) < was) {
                fix.set(e, was);
                changed = true;
            }
        }
        if (!changed) return;
        ItemStack result = out.copy();
        result.set(DataComponents.ENCHANTMENTS, fix.toImmutable());
        event.setOutput(result);
        event.setXpCost(event.getVanillaResult().xpCost());
        event.setMaterialCost(event.getVanillaResult().materialCost());
    }
}
