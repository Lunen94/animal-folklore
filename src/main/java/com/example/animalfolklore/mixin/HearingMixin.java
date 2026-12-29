package com.example.animalfolklore.mixin;

import com.example.animalfolklore.craft.HumbabaGear;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 훔바바의 얼굴 부적: 찬 사람의 화면에서만 둘레의 적이 벽 너머로 빛난다. */
@Mixin(Minecraft.class)
public abstract class HearingMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void animalfolklore$hear(Entity e, CallbackInfoReturnable<Boolean> cir) {
        var p = ((Minecraft) (Object) this).player;
        if (!cir.getReturnValueZ() && p != null && HumbabaGear.hears(p, e)) cir.setReturnValue(true);
    }
}
