package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.JiangshiRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.JiangshiGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 강시 (2026-12-27 새 모델): 구름무늬 비단 관복과 학 흉배, 붉은 술과 공작 깃이 달린 관모, 이마의 부적, 땋은 머리. 두 팔을 앞으로 곧게 뻗고 다리를 모은 채 뛴다. 모양은 tools/boss3d/early.py. */
public class JiangshiModel extends EntityModel<JiangshiRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jiangshi"), "main");
    private final Human h;
    private final ModelPart paper, plume, tassel, skirtF, skirtB, skirtR, skirtL, beadR, beadL;
    private final ModelPart[] braid;

    public JiangshiModel(ModelPart root) {
        super(root);
        this.h = new Human(root, JiangshiGeo.PATHS, null);
        this.paper = p("paper");
        this.plume = p("plume");
        this.tassel = p("tassel");
        this.skirtF = p("skirtf");
        this.skirtB = p("skirtb");
        this.skirtR = p("skirts_r");
        this.skirtL = p("skirts_l");
        this.beadR = p("bead_r");
        this.beadL = p("bead_l");
        this.braid = Parts.chain(root, JiangshiGeo.PATHS, "braid");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), JiangshiGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return JiangshiGeo.layer();
    }

    @Override
    public void setupAnim(JiangshiRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, sway = Mth.sin(t * 0.08f) * 0.04f, hop = s.hopping ? 1.0f : 0.0f;
        h.reset(t);
        h.lean = 0.0f;
        h.look(s.yRot * 0.35f, Mth.clamp(s.xRot, -15.0f, 15.0f) * 0.6f);   // 목이 굳어 조금만 돌린다
        Human.set(h.r, -1.5f + sway - 0.18f * hop, 0.0f, 0.0f, 0.0f);
        Human.set(h.l, -1.5f - sway - 0.18f * hop, 0.0f, 0.0f, 0.0f);
        h.tz[0] = h.tz[1] = 0.3f * hop;                                    // 두 발을 모은 채 뻣뻣하게
        h.dy = s.hopping ? -0.1f : 0.25f;
        float a = Mth.sin(s.attackProgress * Mth.PI);                      // 뻗은 두 팔을 내리찍는다
        h.r[0] += -0.5f * Mth.sin(Math.min(1.0f, s.attackProgress * 2.5f) * Mth.PI) + a * 0.45f;
        h.l[0] += -0.5f * Mth.sin(Math.min(1.0f, s.attackProgress * 2.5f) * Mth.PI) + a * 0.45f;
        h.lean += 0.3f * a;
        h.headX += 0.1f * a;
        h.apply(t);
        this.paper.xRot += 0.04f * Mth.sin(t * 0.13f) - 0.55f * hop - h.lean * 0.6f;
        this.paper.zRot += 0.03f * Mth.sin(t * 0.1f + 1.0f);
        Human.sway(this.plume, t, 0.5f, 0.04f, 0.25f * hop);
        this.tassel.yScale = 1.0f + 0.06f * hop;
        this.skirtF.xRot += -0.06f * hop + 0.015f * Mth.sin(t * 0.08f);
        this.skirtB.xRot += 0.45f * hop + 0.015f * Mth.sin(t * 0.08f + 1.0f);
        this.skirtR.zRot += 0.16f * hop;
        this.skirtL.zRot -= 0.16f * hop;
        this.beadR.xRot -= 0.35f * hop + h.lean;
        this.beadL.xRot -= 0.35f * hop + h.lean;
        for (int i = 0; i < this.braid.length; i++) Human.sway(this.braid[i], t, -i * 0.9f, 0.04f, i == 0 ? 0.7f * hop : 0.15f * hop);
    }
}
