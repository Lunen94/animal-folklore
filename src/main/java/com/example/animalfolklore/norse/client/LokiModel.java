package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.LokiGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 로키(사람 모습): 굽은 금뿔 투구, 녹색 옷, 왼손의 초록 불. 모양은 tools/boss3d 에서 만든다. */
public class LokiModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("loki_boss"), "main");
    private final Human h;
    private final ModelPart hair, kilt, tailR, tailL, fire;

    public LokiModel(ModelPart root) {
        super(root);
        this.h = new Human(root, LokiGeo.PATHS, null);
        this.hair = p("hairb");
        this.kilt = p("kilt");
        this.tailR = p("tail_r");
        this.tailL = p("tail_l");
        this.fire = p("flame0");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), LokiGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return LokiGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Human h = this.h;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        Human.set(h.l, -0.55f + 0.05f * Mth.sin(t * 0.09f), 0.3f, 0, -1.05f);   // 손바닥 위에 불을 굴린다
        h.roll += 0.04f * Mth.sin(t * 0.05f);
        h.headY += 0.08f * Mth.sin(t * 0.04f);
        h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.0f, 1.0f);
        h.pose(s.pose, t, true);
        h.attack(s.attackTime, s.left);
        h.apply(t);
        float w = Mth.sin(s.walkAnimationPos * 0.55f) * Math.min(1.0f, s.walkAnimationSpeed), k = s.pose.k();
        this.fire.xRot += Mth.PI - h.l[0] - h.l[3] - h.lean;     // 불은 늘 위로 탄다
        this.fire.yScale = 0.9f + 0.18f * Mth.sin(t * 0.4f) + 0.9f * k;
        this.fire.xScale = this.fire.zScale = 1.0f + 0.5f * k;
        this.kilt.xRot += 0.1f * h.capeLift;
        this.tailR.xRot += -0.12f * Math.max(0.0f, w) + 0.03f * Mth.sin(t * 0.07f);
        this.tailL.xRot += -0.12f * Math.max(0.0f, -w) + 0.03f * Mth.sin(t * 0.07f + 1.0f);
        Human.sway(this.hair, t, 1.0f, 0.04f, 0.15f * h.capeLift);
    }
}
