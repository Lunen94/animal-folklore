package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GuGeo;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 고독(蠱毒): 부적으로 봉한 큰 항아리에서 나오는 금잠고(金蚕蠱). 황금 누에의 몸에 지네의 다리와 독턱, 거미의 여덟 눈, 전갈의 집게와 독침, 구렁이의 꼬리, 나방의 날개, 말벌의 줄무늬, 두꺼비의 사마귀가 섞였다 (사용자 요청 2026-12-26). 모양은 tools/boss3d/vermin.py. */
public class GuModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gu"), "main");
    private final ModelPart jar, body, head, telson;
    private final ModelPart[] back, front, tail, jaw, arm, nip, wing, ant, tags = new ModelPart[4];
    private final ModelPart[][] legs = new ModelPart[5][];

    public GuModel(ModelPart root) {
        super(root);
        this.jar = p("jar");
        this.body = p("mid");
        this.head = p("head");
        this.telson = p("telson");
        this.back = chain("bk");
        this.front = chain("fr");
        this.tail = chain("tl");
        this.jaw = pair("jaw_");
        this.arm = pair("arm_");
        this.nip = pair("nip_");
        this.wing = pair("wing_");
        this.ant = pair("ant0_");
        for (int i = 0; i < 4; i++) this.tags[i] = p("tal" + i);
        for (int i = 0; i < 5; i++) this.legs[i] = pair(i == 0 ? "lg_fr0_" : "lg_bk" + (i - 1) + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GuGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GuGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GuGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GuGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        this.jar.visible = s.flag;
        this.body.visible = !s.flag;
        if (s.flag) {                                       // 가끔 안에서 무언가 부딪혀 덜컥거린다
            float fit = Math.max(0.0f, Mth.sin(t * 0.05f) - 0.75f) * 4.0f;
            this.jar.zRot += Mth.sin(t * 0.9f) * 0.035f * fit;
            this.jar.xRot += Mth.cos(t * 1.1f) * 0.025f * fit;
            for (int i = 0; i < 4; i++) this.tags[i].xRot -= 0.06f + 0.05f * Mth.sin(t * 0.07f + i) + 0.12f * fit * Math.abs(Mth.sin(t * 0.9f + i));
            return;
        }
        float hit = Crawl.lunge(s.attackTime), rear = s.hunting ? 1.0f : 0.0f, breath = Mth.sin(t * 0.08f);
        for (int i = 0; i < this.back.length; i++) {         // 누에처럼 꿈틀꿈틀: 마디가 차례로 솟는다
            this.back[i].xRot += Mth.sin(pos * 0.9f - i * 0.9f) * 0.09f * move + 0.012f * breath;
            this.back[i].yRot += Mth.sin(t * 0.16f - i * 0.7f) * 0.05f;
        }
        for (int i = 0; i < this.front.length; i++) {
            this.front[i].xRot += (i == 2 ? 0.1f : -0.1f) * rear + (i == 1 ? 0.45f : i == 0 ? 0.15f : -0.1f) * hit + 0.02f * Mth.sin(t * 0.09f + i);
            this.front[i].yRot += Mth.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD * 0.2f;
        }
        this.head.yRot += Mth.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD * 0.4f;
        this.head.xRot -= 0.2f * Math.max(0.0f, hit);
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].xRot += Mth.sin(t * 0.1f - i * 0.6f) * 0.04f + 0.04f * rear + (i < 2 ? 0.3f : -0.08f) * hit;
            this.tail[i].yRot += Mth.sin(t * 0.12f - i * 0.7f) * 0.1f;
        }
        this.telson.xRot -= 0.35f * Math.max(0.0f, hit);
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.jaw[d].yRot -= sd * (0.15f * rear * (1.0f + Mth.sin(t * 0.35f)) + 0.5f * Math.max(0.0f, hit));
            this.arm[d].yRot += sd * (-0.15f * rear + 0.45f * Math.max(0.0f, hit) + 0.06f * Mth.sin(t * 0.07f + d * 1.5f));
            this.arm[d].xRot += 0.06f * breath;
            this.nip[d].yRot -= sd * (0.12f + rear * (0.2f + 0.2f * Mth.sin(t * 0.45f + d * 2.0f)));
            this.wing[d].zRot -= sd * (0.12f * Mth.sin(t * 0.2f) + rear * 0.35f * Mth.sin(t * 1.6f));
            this.ant[d].xRot += 0.12f * Mth.sin(t * 0.15f + d);
            for (int i = 0; i < 5; i++) Crawl.step(this.legs[i][d], sd, pos * 1.3f + i * 0.9f + d * Mth.PI, 0.05f + 0.4f * move, 0.04f + 0.4f * move);
        }
    }
}
