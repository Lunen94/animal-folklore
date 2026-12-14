package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 포포바와 날개 장식을 기타 칸에 낀 플레이어의 등에 악마 날개를 그린다. 낀 여부는 렌더 상태의 {@link FolkGearClient#WINGS} 값. */
public class DemonWingsLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/popobawa_wings.png");
    private final DemonWingsModel model;

    public DemonWingsLayer(RenderLayerParent<S, M> parent, DemonWingsModel model) {
        super(parent);
        this.model = model;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (!Boolean.TRUE.equals(state.getRenderData(FolkGearClient.WINGS)) || state.isInvisible) return;
        this.model.body.loadPose(this.getParentModel().body.storePose());
        this.model.setupAnim(state);
        renderColoredCutoutModel(this.model, TEX, pose, collector, light, state, -1, 1);
    }
}
