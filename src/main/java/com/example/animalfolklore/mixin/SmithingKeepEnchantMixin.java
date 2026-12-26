package com.example.animalfolklore.mixin;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.KeepEnchantRecipe;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 대장장이 작업대에서 우리 장비를 만들 때 '더할 것'이 마법부여된 장비면(불사조 날개) 그 마법부여도 옮긴다. 바탕의 것은 바닐라가 이미 옮긴다. */
@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingKeepEnchantMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void animalfolklore$keepAddition(SmithingRecipeInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack out = cir.getReturnValue();
        if (out == null || out.isEmpty() || !input.addition().isEnchanted()) return;
        if (BuiltInRegistries.ITEM.getKey(out.getItem()).getNamespace().equals(AnimalFolklore.MODID)) KeepEnchantRecipe.carry(out, List.of(input.addition()));
    }
}
