package com.example.animalfolklore.craft;

import com.example.animalfolklore.ancient.AncientRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** 매머드 가죽 하나만 조합대에 넣으면 가죽 1 (결과 칸) + 갈색 양털 1 (가죽이 있던 칸에 남는다). */
public class MammothHideRecipe extends CustomRecipe {
    public MammothHideRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return input.ingredientCount() == 1 && find(input) >= 0;
    }

    private static int find(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) if (input.getItem(i).is(AncientRegistry.MAMMOTH_WOOL.get())) return i;
        return -1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return new ItemStack(Items.LEATHER);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> out = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        int at = find(input);
        if (at >= 0) out.set(at, new ItemStack(Items.BROWN_WOOL));
        return out;
    }

    @Override
    public RecipeSerializer<MammothHideRecipe> getSerializer() {
        return CraftRegistry.MAMMOTH_HIDE_RECIPE.get();
    }
}
