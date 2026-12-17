package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 몸 장신구 겉옷(털옷·매머드 뼈 갑옷)과 머리 뒤 광배를 그린다. 광배는 빛을 받지 않고 늘 밝다. */
public class CraftWearLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier COAT = AnimalFolklore.id("textures/entity/worn/crimson_white_fur_coat.png");
    private static final Identifier MAMMOTH = AnimalFolklore.id("textures/entity/worn/mammoth_bone_armor.png");
    private static final Identifier HALO = AnimalFolklore.id("textures/entity/worn/cheonsang_halo.png");
    private static final Identifier GLOVES = AnimalFolklore.id("textures/entity/worn/amarok_claw_gloves.png");
    private static final Identifier CAPE = AnimalFolklore.id("textures/entity/worn/black_wave_silk_cape.png");
    private static final Identifier BELT = AnimalFolklore.id("textures/entity/worn/light_white_tiger_belt.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private final HumanoidModel<S> top;
    private final HaloModel halo;
    private final HumanoidModel<S> gloves;
    private final CapeModel cape;
    private final BeltModel belt;

    public CraftWearLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> top, HaloModel halo, HumanoidModel<S> gloves, CapeModel cape, BeltModel belt) {
        super(parent);
        this.top = top;
        this.halo = halo;
        this.gloves = gloves;
        this.cape = cape;
        this.belt = belt;
        this.gloves.head.visible = false;
        this.gloves.hat.visible = false;
        this.gloves.body.visible = false;
        this.gloves.rightLeg.visible = false;
        this.gloves.leftLeg.visible = false;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible) return;
        Integer kind = state.getRenderData(CraftRenderData.TOP);
        if (kind != null && kind != 0) {
            this.top.setupAnim(state);
            this.top.head.visible = false;
            this.top.hat.visible = false;
            this.top.rightLeg.visible = false;
            this.top.leftLeg.visible = false;
            renderColoredCutoutModel(this.top, kind == 2 ? MAMMOTH : COAT, pose, collector, light, state, -1, 2);
        }
        Boolean halo = state.getRenderData(CraftRenderData.HALO);
        if (halo != null && halo) {
            this.halo.head.loadPose(this.getParentModel().head.storePose());
            renderColoredCutoutModel(this.halo, HALO, pose, collector, FULL_BRIGHT, state, -1, 3);
        }
        Boolean gloves = state.getRenderData(CraftRenderData.GLOVES);
        if (gloves != null && gloves) {
            this.gloves.setupAnim(state);
            renderColoredCutoutModel(this.gloves, GLOVES, pose, collector, light, state, -1, 2);
        }
        Boolean cape = state.getRenderData(CraftRenderData.CAPE);
        if (cape != null && cape) renderColoredCutoutModel(this.cape, CAPE, pose, collector, light, state, -1, 2);
        Boolean belt = state.getRenderData(CraftRenderData.BELT);
        if (belt != null && belt) renderColoredCutoutModel(this.belt, BELT, pose, collector, light, state, -1, 2);
    }
}
