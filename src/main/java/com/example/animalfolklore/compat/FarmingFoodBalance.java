package com.example.animalfolklore.compat;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * 간단한 농작물 모드(simplefarming)가 함께 있으면 바닐라 음식 허기가 반으로 줄어든다.
 * 그에 맞춰 이 모드 음식도 허기·포만도를 반으로 줄인다 (허기는 반올림, 최소 1). 레지스트리 ID로만 확인하고 import하지 않는다.
 */
public final class FarmingFoodBalance {
    private FarmingFoodBalance() {}

    public static void onModifyComponents(ModifyDefaultComponentsEvent event) {
        if (!ModList.get().isLoaded("simplefarming")) return;
        for (Item item : BuiltInRegistries.ITEM) {
            if (!AnimalFolklore.MODID.equals(BuiltInRegistries.ITEM.getKey(item).getNamespace())) continue;
            FoodProperties food = item.components().get(DataComponents.FOOD);
            if (food == null) continue;
            FoodProperties half = new FoodProperties(Math.max(1, Math.round(food.nutrition() / 2.0f)), food.saturation() / 2.0f, food.canAlwaysEat());
            event.modify(item, b -> b.set(DataComponents.FOOD, half));
        }
    }
}
