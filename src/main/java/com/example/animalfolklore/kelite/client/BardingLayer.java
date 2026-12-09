package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

/**
 * 마갑 겹 그림: 용마·슬레이프니르가 몸 칸에 걸친 마갑을 같은 모양을 조금 부풀린 모델에 마갑 그림으로 덧그린다.
 * 그림은 textures/entity/barding/<재질>.png (가죽은 물들인 색을 입힌다). 모르는 마갑은 철 그림.
 */
public class BardingLayer extends RenderLayer<EliteRenderState, EntityModel<? super EliteRenderState>> {
    private final EntityModel<EliteRenderState> armor;

    public BardingLayer(RenderLayerParent<EliteRenderState, EntityModel<? super EliteRenderState>> parent, EntityModel<EliteRenderState> armor) {
        super(parent);
        this.armor = armor;
    }

    /** 아이템 ID 경로 → 그림 이름. */
    public static String material(String itemPath) {
        if (itemPath.isEmpty()) return "";
        if (itemPath.equals("yongma_dragon_barding")) return "dragon";
        if (itemPath.equals("sleipnir_rune_barding")) return "rune";
        for (String m : new String[]{"leather", "copper", "golden", "diamond", "netherite", "iron"}) {
            if (itemPath.startsWith(m)) return m.equals("golden") ? "gold" : m;
        }
        return "iron";
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, EliteRenderState s, float yRot, float xRot) {
        if (s.barding.isEmpty()) return;
        Identifier tex = AnimalFolklore.id("textures/entity/barding/" + s.barding + ".png");
        coloredCutoutModelCopyLayerRender(this.armor, tex, pose, collector, light, s, s.bardingColor, 1);
    }
}
