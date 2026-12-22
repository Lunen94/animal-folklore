package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.client.BeastArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 몸 장신구 겉옷(털옷·매머드 뼈 갑옷)과 머리 뒤 광배를 그린다. 광배는 빛을 받지 않고 늘 밝다. */
public class CraftWearLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier HALO = AnimalFolklore.id("textures/entity/worn/cheonsang_halo.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    /** 입체 겉옷 (tools/armor3d_designs.py): 털옷, 매머드 뼈 갑옷, 발톱 장갑, 물결비단 망토, 흰 범 허리띠. */
    private final BeastArmorModel coat, mammoth, gloves, cape, belt;
    private final HaloModel halo;

    public CraftWearLayer(RenderLayerParent<S, M> parent, BeastArmorModel coat, BeastArmorModel mammoth, HaloModel halo, BeastArmorModel gloves, BeastArmorModel cape, BeastArmorModel belt) {
        super(parent);
        this.coat = coat;
        this.mammoth = mammoth;
        this.halo = halo;
        this.gloves = gloves;
        this.cape = cape;
        this.belt = belt;
    }

    private void draw(BeastArmorModel model, String name, PoseStack pose, SubmitNodeCollector collector, int light, S state) {
        model.setupAnim(state);
        renderColoredCutoutModel(model, AnimalFolklore.id("textures/entity/beast_armor/" + name + ".png"), pose, collector, light, state, -1, 2);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.isInvisible) return;
        Integer kind = state.getRenderData(CraftRenderData.TOP);
        if (kind != null && kind == 1) draw(this.coat, "crimson_white_fur_coat", pose, collector, light, state);
        if (kind != null && kind == 2) draw(this.mammoth, "mammoth_bone_armor", pose, collector, light, state);
        Boolean halo = state.getRenderData(CraftRenderData.HALO);
        if (halo != null && halo) {
            this.halo.head.loadPose(this.getParentModel().head.storePose());
            renderColoredCutoutModel(this.halo, HALO, pose, collector, FULL_BRIGHT, state, -1, 3);
        }
        Boolean gloves = state.getRenderData(CraftRenderData.GLOVES);
        if (gloves != null && gloves) draw(this.gloves, "amarok_claw_gloves", pose, collector, light, state);
        Boolean cape = state.getRenderData(CraftRenderData.CAPE);
        if (cape != null && cape) draw(this.cape, "black_wave_silk_cape", pose, collector, light, state);
        Boolean belt = state.getRenderData(CraftRenderData.BELT);
        if (belt != null && belt) draw(this.belt, "light_white_tiger_belt", pose, collector, light, state);
    }
}
