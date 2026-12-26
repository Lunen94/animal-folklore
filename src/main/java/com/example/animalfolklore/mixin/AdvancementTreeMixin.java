package com.example.animalfolklore.mixin;

import com.example.animalfolklore.gear.TabOrder;
import java.util.Set;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 발전과제 화면이 탭을 받아 가기 직전에 탭 순서를 정리한다 (여러 모드의 탭이 뒤섞이지 않게). */
@Mixin(AdvancementTree.class)
public abstract class AdvancementTreeMixin {
    @Shadow @Final private Set<AdvancementNode> roots;

    @Inject(method = "setListener", at = @At("HEAD"))
    private void animalfolklore$sortTabs(CallbackInfo ci) {
        TabOrder.sort(this.roots);
    }
}
