package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 등 날개 장식 (악마·드래곤)을 그린다. 몸통 자세(웅크리기·수영·탑승 기울기)는 플레이어 모델의 body 를 그대로 복사해 따라간다. */
public class BoneWingsLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier DEMON_TEX = AnimalFolklore.id("textures/entity/wings/demon.png");
    private static final Identifier DRAGON_TEX = AnimalFolklore.id("textures/entity/wings/dragon.png");
    private final BoneWingsModel demon, dragon;

    public BoneWingsLayer(RenderLayerParent<S, M> parent, BoneWingsModel demon, BoneWingsModel dragon) {
        super(parent);
        this.demon = demon;
        this.dragon = dragon;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        Integer kind = state.getRenderData(WingRenderData.KIND);
        if (kind == null || kind == 0 || state.isInvisible) return;
        BoneWingsModel model = kind == 2 ? this.dragon : this.demon;
        model.body.loadPose(this.getParentModel().body.storePose());
        model.setupAnim(state);
        renderColoredCutoutModel(model, kind == 2 ? DRAGON_TEX : DEMON_TEX, pose, collector, light, state, -1, 1);
    }
}
