package com.example.animalfolklore.mixin;

import com.example.animalfolklore.gear.client.BookLayout;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 인벤토리의 제작법 책이 Curios 칸·능력치 창과 겹치지 않게 옮긴다 ({@link BookLayout}). 화덕·작업대 같은 다른 화면은 바닐라 그대로. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookLayoutMixin {
    @Shadow private int xOffset;
    @Shadow private int width;
    @Shadow private boolean widthTooNarrow;

    @Shadow public abstract boolean isVisible();

    @Inject(method = "initVisuals", require = 0, at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/gui/screens/recipebook/RecipeBookComponent;xOffset:I"))
    private void animalfolklore$book(CallbackInfo ci) {
        BookLayout l = this.widthTooNarrow ? null : BookLayout.current(this.width);
        if (l != null) this.xOffset = (this.width - 147) / 2 - l.book();
    }

    /** 바닐라는 xOffset == 86 으로 "책이 옆에 있다"를 가린다. 우리가 옮기면 값이 달라지므로 너비로 답한다 (ESC 가 책만 닫지 않게). */
    @Inject(method = "isOffsetNextToMainGUI", require = 0, at = @At("HEAD"), cancellable = true)
    private void animalfolklore$beside(CallbackInfoReturnable<Boolean> cir) {
        if (!this.widthTooNarrow && this.xOffset != 0) cir.setReturnValue(true);
    }

    @Inject(method = "updateScreenPosition", require = 0, at = @At("RETURN"), cancellable = true)
    private void animalfolklore$inventory(int width, int imageWidth, CallbackInfoReturnable<Integer> cir) {
        if (!this.isVisible() || this.widthTooNarrow) return;
        BookLayout l = BookLayout.current(width);
        if (l != null) cir.setReturnValue(l.left());
    }

    /** 책과 인벤토리 사이가 벌어졌으므로, 책 위를 눌렀을 때 들고 있던 아이템을 바닥에 버리지 않게. */
    @Inject(method = "hasClickedOutside", require = 0, at = @At("HEAD"), cancellable = true)
    private void animalfolklore$outside(double x, double y, int left, int top, int imageWidth, int imageHeight, CallbackInfoReturnable<Boolean> cir) {
        if (!this.isVisible() || this.widthTooNarrow) return;
        BookLayout l = BookLayout.current(this.width);
        if (l != null && x >= l.book() && x < left && y >= top && y < top + imageHeight) cir.setReturnValue(false);
    }
}
