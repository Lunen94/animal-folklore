package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantToadGeo;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 두꺼비: 사마귀 돋은 등, 가로로 찢어진 눈, 부푸는 목주머니. 웅크렸다 뛰고, 입을 벌려 혀를 쏜다. 모양은 tools/boss3d/vermin.py. */
public class ToadModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_toad"), "main");
    private final ModelPart body, head, jaw, throat, tongue;
    private final ModelPart[] eye, arm, fore, thigh, foot;

    public ToadModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.head = p("head");
        this.jaw = p("jaw");
        this.throat = p("throat");
        this.tongue = p("tongue");
        this.eye = pair("eyet_");
        this.arm = pair("arm_");
        this.fore = pair("fore_");
        this.thigh = pair("thigh_");
        this.foot = pair("foot_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantToadGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantToadGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantToadGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantToadGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float puff = Math.max(0.0f, Mth.sin(t * 0.16f)), hop = Math.abs(Mth.sin(pos * 0.5f)) * Math.min(1.0f, s.walkAnimationSpeed * 1.4f), bite = Crawl.strike(s.attackTime);
        this.body.y -= hop * 4.0f;
        this.body.xRot -= hop * 0.25f;
        this.body.xScale = this.body.zScale = 1.0f + 0.015f * Mth.sin(t * 0.16f);
        this.throat.yScale = 1.0f + 0.35f * puff;
        this.throat.zScale = 1.0f + 0.18f * puff;
        this.head.yRot += Mth.clamp(s.yRot, -28, 28) * Mth.DEG_TO_RAD;
        this.head.xRot -= 0.35f * bite;
        float open = s.tongue > 0 ? 1.0f : bite;
        this.jaw.xRot += 0.55f * open;
        this.tongue.visible = s.tongue > 0;
        this.tongue.xRot = s.xRot * Mth.DEG_TO_RAD - this.body.xRot - this.head.xRot;   // 고개를 젖혀도 혀는 노리는 쪽으로 곧게
        this.tongue.zScale = Math.max(1.0f, s.tongue * 16.0f);
        float blink = (t % 90) < 4 ? 0.45f : 1.0f;
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.eye[d].yScale = blink;
            this.arm[d].xRot -= 0.7f * hop;
            this.arm[d].zRot += sd * 0.15f * hop;
            this.fore[d].xRot += 0.5f * hop;
            this.thigh[d].xRot += 0.75f * hop;             // 뒷다리를 쭉 편다
            this.foot[d].xRot += 0.6f * hop;
        }
    }
}
