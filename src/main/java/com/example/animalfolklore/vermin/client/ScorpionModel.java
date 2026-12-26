package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantScorpionGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 전갈: 마디진 몸, 큰 집게, 등 위로 감긴 꼬리와 초록 독침. 집게를 벌렸다 닫고 꼬리를 앞으로 내리꽂는다. 모양은 tools/boss3d/vermin.py. */
public class ScorpionModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_scorpion"), "main");
    private final ModelPart body, telson;
    private final ModelPart[] tail, arm, claw, nip;
    private final ModelPart[][] legs = new ModelPart[4][];

    public ScorpionModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.telson = p("telson");
        this.tail = chain("tl");
        this.arm = pair("arm_");
        this.claw = pair("claw_");
        this.nip = pair("nip_");
        for (int i = 0; i < 4; i++) this.legs[i] = pair("lg" + i + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantScorpionGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantScorpionGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantScorpionGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantScorpionGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float hit = Crawl.lunge(s.attackTime), rear = s.hunting ? 1.0f : 0.0f;
        this.body.y += Mth.sin(t * 0.1f) * 0.15f - 0.4f * rear;
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].xRot += Mth.sin(t * 0.09f - i * 0.6f) * 0.035f + 0.05f * rear + (i < 2 ? 0.34f : -0.12f) * hit;
            this.tail[i].yRot += Mth.sin(t * 0.07f - i * 0.5f) * 0.04f;
        }
        this.telson.xRot -= 0.45f * Math.max(0.0f, hit);
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.arm[d].yRot += sd * (-0.2f * rear + 0.35f * Math.max(0.0f, hit) + 0.05f * Mth.sin(t * 0.08f + d));
            this.arm[d].zRot -= sd * 0.18f * rear;
            float snap = 0.1f + rear * (0.25f + 0.25f * Mth.sin(t * 0.5f + d * 2.0f)) - 0.3f * Math.max(0.0f, hit);
            this.nip[d].yRot -= sd * Math.max(-0.05f, snap);
            for (int i = 0; i < 4; i++) Crawl.step(this.legs[i][d], sd, pos * 1.3f + i * Mth.HALF_PI + d * Mth.PI, 0.38f * move, 0.4f * move);
        }
    }
}
