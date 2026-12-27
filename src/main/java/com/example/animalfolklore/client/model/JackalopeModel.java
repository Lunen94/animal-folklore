package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.JackalopeGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.JackalopeRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 잭알로프 (2026-12-27 새 모델): 검은 끝의 긴 귀와 흰 가슴·꼬리를 가진 산토끼, 귀 앞에 가지 친 사슴뿔 한 쌍. 렌더러가 0.5배로 줄인다. 모양은 tools/boss3d/early3.py. */
public class JackalopeModel extends EntityModel<JackalopeRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jackalope"), "main");
    private final ModelPart body, chest, neck, head, jaw, tail;
    private final ModelPart[] ear, tip, arm, paw, thigh, shank, foot;

    public JackalopeModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.chest = p("chest");
        this.neck = p("neck");
        this.head = p("head");
        this.jaw = p("jaw");
        this.tail = p("tail");
        this.ear = pair("ear_");
        this.tip = pair("eartip_");
        this.arm = pair("arm_");
        this.paw = pair("paw_");
        this.thigh = pair("thigh_");
        this.shank = pair("shank_");
        this.foot = pair("foot_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), JackalopeGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), JackalopeGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    public static LayerDefinition createBodyLayer() {
        return JackalopeGeo.layer();
    }

    @Override
    public void setupAnim(JackalopeRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.4f), ph = s.walkAnimationPos * 0.6f;
        float up = Math.max(0.0f, Mth.sin(ph)) * speed, c = Mth.cos(ph) * speed, charge = s.charging ? 1.0f : 0.0f, breath = Mth.sin(t * 0.35f) * (1.0f - speed);
        this.body.y -= up * 4.5f - 0.6f * charge * (1.0f - speed);        // 깡충: 뒷발로 차고 앞발로 받는다
        this.body.xRot += -0.28f * c + 0.1f * charge;
        this.chest.xRot += -0.12f * up + 0.02f * breath + 0.1f * charge;
        this.neck.xRot += 0.2f * c + 0.65f * charge;
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD + 0.1f * c + 0.35f * charge;   // 뿔을 앞세운다
        this.jaw.xRot += 0.04f + 0.03f * Mth.sin(t * 1.1f);
        this.tail.xRot += 0.35f * up;
        float twitch = Mth.sin(t * 0.07f) > 0.93f ? Mth.sin(t * 1.3f) * 0.25f : 0.0f;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0f : 1.0f, lag = i * 0.12f;
            this.ear[i].xRot += -0.45f * up - 0.95f * charge + 0.04f * Mth.sin(t * 0.1f + i);
            this.ear[i].zRot += side * (i == 0 ? twitch : -twitch * 0.5f) - side * 0.15f * charge;
            this.tip[i].xRot += -0.3f * up - 0.2f * charge;
            this.arm[i].xRot += 0.12f - 0.8f * up + 0.55f * c * (1.0f - lag) - this.body.xRot * 0.5f;
            this.paw[i].xRot += -0.12f + 0.7f * up;
            this.thigh[i].xRot += -0.35f + 0.85f * c * (1.0f - lag) + 0.25f * up;
            this.shank[i].xRot += 0.9f - 0.7f * Math.max(0.0f, c) + 0.2f * Math.max(0.0f, -c);
            this.foot[i].xRot += -0.55f + 0.9f * Math.max(0.0f, c) * Mth.clamp(up * 3.0f, 0.0f, 1.0f) - this.body.xRot * 0.5f;
        }
    }
}
