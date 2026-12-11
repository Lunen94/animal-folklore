package com.example.animalfolklore.mixin;

import com.example.animalfolklore.gear.client.WeaponMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 신수 무기 전용 휘두르기의 손목: 손에 든 아이템을 그리기 바로 전에 손잡이 기준으로 돌린다 (WeaponMotion). */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    @Inject(method = "submitArmWithItem", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void animalfolklore$wrist(ArmedEntityRenderState state, ItemStackRenderState itemState, ItemStack stack, HumanoidArm arm,
                                      PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        WeaponMotion.applyWrist(state, stack, arm, pose);
    }
}
