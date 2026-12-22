package com.example.animalfolklore.gear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** 입는 장비를 입체 모델로 그린다 (플레이어·마네킹·갑옷 거치대). 세트마다 한 번, 입은 칸만 (WornGear 표). */
public class BeastArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private final BeastArmorModel[] models;

    public BeastArmorLayer(RenderLayerParent<S, M> parent, BeastArmorModel[] models) {
        super(parent);
        this.models = models;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        int h = WornGear.of(state.headEquipment), c = WornGear.of(state.chestEquipment), l = WornGear.of(state.legsEquipment), f = WornGear.of(state.feetEquipment);
        draw(h, h, c, l, f, pose, collector, light, state);
        if (c != h) draw(c, h, c, l, f, pose, collector, light, state);
        if (l != h && l != c) draw(l, h, c, l, f, pose, collector, light, state);
        if (f != h && f != c && f != l) draw(f, h, c, l, f, pose, collector, light, state);
    }

    private void draw(int s, int h, int c, int l, int f, PoseStack pose, SubmitNodeCollector collector, int light, S state) {
        if (s < 0) return;
        BeastArmorModel model = this.models[s];
        model.copyPose(this.getParentModel());
        model.show(h == s, c == s, l == s, f == s);
        renderColoredCutoutModel(model, WornGear.TEXTURES[s], pose, collector, light, state, -1, 1);
    }
}
