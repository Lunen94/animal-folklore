package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.BeastGear;
import com.example.animalfolklore.gear.GearRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** 신수 갑주 + 사신수 소재 진화 갑옷을 입체 모델로 그린다 (플레이어·마네킹·갑옷 거치대). 세트마다 한 번, 입은 칸만. */
public class BeastArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private static final Identifier[] TEX = new Identifier[6];
    static {
        for (int i = 0; i < 5; i++) TEX[i] = AnimalFolklore.id("textures/entity/beast_armor/" + BeastGear.SETS[i] + ".png");
        TEX[5] = AnimalFolklore.id("textures/entity/beast_armor/evo_guardian.png");
    }
    private final BeastArmorModel[] models;

    public BeastArmorLayer(RenderLayerParent<S, M> parent, BeastArmorModel[] models) {
        super(parent);
        this.models = models;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        int h = BeastGear.setOf(state.headEquipment, 0), c = BeastGear.setOf(state.chestEquipment, 1),
                l = BeastGear.setOf(state.legsEquipment, 2), f = BeastGear.setOf(state.feetEquipment, 3);
        // 사신수 소재 진화 갑옷 (현무의 투구·주작의 갑옷·청룡의 각반·백호의 신발): 부위마다 따로 입는다
        boolean eh = state.headEquipment.is(GearRegistry.BLACK_TORTOISE_HELMET.get());
        boolean ec = state.chestEquipment.is(GearRegistry.VERMILION_CHESTPLATE.get()) || state.chestEquipment.is(GearRegistry.VERMILION_WINGED_CHESTPLATE.get());
        boolean el = state.legsEquipment.is(GearRegistry.AZURE_DRAGON_LEGGINGS.get());
        boolean ef = state.feetEquipment.is(GearRegistry.WHITE_TIGER_BOOTS.get());
        if (eh || ec || el || ef) {
            BeastArmorModel model = this.models[5];
            model.copyPose(this.getParentModel());
            model.show(eh, ec, el, ef);
            renderColoredCutoutModel(model, TEX[5], pose, collector, light, state, -1, 1);
        }
        if (h < 0 && c < 0 && l < 0 && f < 0) return;
        for (int s = 0; s < 5; s++) {
            if (h != s && c != s && l != s && f != s) continue;
            BeastArmorModel model = this.models[s];
            model.copyPose(this.getParentModel());
            model.show(h == s, c == s, l == s, f == s);
            renderColoredCutoutModel(model, TEX[s], pose, collector, light, state, -1, 1);
        }
    }
}
