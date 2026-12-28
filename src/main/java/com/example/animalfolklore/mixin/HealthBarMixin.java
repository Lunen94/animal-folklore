package com.example.animalfolklore.mixin;

import com.example.animalfolklore.gear.client.ShellShieldHud;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 체력바의 하트 자리를 적어 두었다가 보호막만큼 하늘색으로 덮는다 ({@link ShellShieldHud}). 떨리는 하트도 그대로 따라간다. */
@Mixin(Gui.class)
public abstract class HealthBarMixin {
    @Unique private GuiGraphics animalfolklore$graphics;

    @Inject(method = "renderHearts", require = 0, at = @At("HEAD"))
    private void animalfolklore$begin(CallbackInfo ci) {
        ShellShieldHud.begin();
    }

    @Inject(method = "renderHeart", require = 0, at = @At("HEAD"))
    private void animalfolklore$heart(GuiGraphics g, @Coerce Object type, int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo ci) {
        this.animalfolklore$graphics = g;
        if (((Enum<?>) type).ordinal() == 0) ShellShieldHud.heart(x, y);   // CONTAINER: 하트마다 한 번
    }

    @Inject(method = "renderHearts", require = 0, at = @At("RETURN"))
    private void animalfolklore$cover(CallbackInfo ci) {
        if (this.animalfolklore$graphics != null) ShellShieldHud.cover(this.animalfolklore$graphics);
        this.animalfolklore$graphics = null;
    }
}
