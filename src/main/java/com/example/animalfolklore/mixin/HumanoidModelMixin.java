package com.example.animalfolklore.mixin;

import com.example.animalfolklore.gear.client.WeaponMotion;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 신수 무기 전용 휘두르기: 바닐라 자세 계산이 끝난 뒤 팔·몸통을 덮어쓴다 (WeaponMotion). */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"), require = 0)
    private void animalfolklore$weaponMotion(HumanoidRenderState state, CallbackInfo ci) {
        WeaponMotion.applyBody((HumanoidModel<?>) (Object) this, state);
    }
}
