package com.example.animalfolklore.mixin;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Just Enough Resources (1.21.10~1.21.11판) 버그 우회: 몹 드롭 화면에서 빈 칸에 마우스를 올리면
 * 드롭 목록보다 큰 칸 번호로 get() 해서 게임이 튕긴다 (IndexOutOfBoundsException, MobTooltip.java:22).
 * JER 본가는 26.3판에서 "빈 칸이면 아무것도 안 함"으로 고쳤다 (커밋 96d1a50). 같은 처리를 여기서 앞에 끼워 넣는다.
 * JER가 없으면(@Pseudo) 이 믹스인은 그냥 건너뛴다.
 */
@Pseudo
@Mixin(targets = "jeresources.jei.mob.MobTooltip", remap = false)
public class JerMobTooltipMixin {
    @Inject(method = "onRichTooltip", at = @At("HEAD"), cancellable = true, require = 0)
    private void animalfolklore$skipEmptySlot(IRecipeSlotView recipeSlotView, ITooltipBuilder tooltip, CallbackInfo ci) {
        if (recipeSlotView.isEmpty()) {
            ci.cancel();
        }
    }
}
