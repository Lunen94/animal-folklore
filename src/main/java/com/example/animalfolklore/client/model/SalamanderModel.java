package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.SalamanderGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.SalamanderRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 살라만더 (2026-12-27 새 모델): 식은 용암 껍질의 틈으로 불빛이 새는 도마뱀. 노란 불점, 목덜미의 불꽃 아가미, 등과 꼬리의 불꽃 지느러미. 불을 뱉을 때 앞몸을 들고 입을 벌린다. 렌더러가 0.5배로 줄인다. 모양은 tools/boss3d/early3.py. */
public class SalamanderModel extends EntityModel<SalamanderRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("salamander"), "main");
    private final ModelPart body, rump, head, jaw, tongue, flame;
    private final ModelPart[] tail, leg, low, foot, fire;
    private final ModelPart[] gillR = new ModelPart[3], gillL = new ModelPart[3];

    public SalamanderModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.rump = p("rump");
        this.head = p("head");
        this.jaw = p("jaw");
        this.tongue = p("tongue");
        this.flame = p("tflame");
        this.tail = chain("tail");
        this.leg = chain("leg");
        this.low = chain("low");
        this.foot = chain("foot");
        this.fire = chain("fire");
        for (int i = 0; i < 3; i++) {
            this.gillR[i] = p("gill" + i + "_r");
            this.gillL[i] = p("gill" + i + "_l");
        }
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), SalamanderGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), SalamanderGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    public static LayerDefinition createBodyLayer() {
        return SalamanderGeo.layer();
    }

    @Override
    public void setupAnim(SalamanderRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.4f), ph = s.walkAnimationPos * 0.9f, spit = s.spitting ? 1.0f : 0.0f;
        float w = Mth.sin(ph) * 0.28f * speed, breath = Mth.sin(t * 0.08f);   // S자로 몸을 비트는 도마뱀 걸음
        this.body.yRot += w;
        this.rump.yRot -= w * 1.9f;
        this.body.y += 0.15f * breath * (1.0f - speed);
        this.body.xRot -= 0.16f * spit;
        this.rump.xRot += 0.16f * spit;
        this.head.yRot += Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD - w * 1.3f;
        this.head.xRot += Mth.clamp(s.xRot, -30.0f, 30.0f) * Mth.DEG_TO_RAD * 0.6f - 0.22f * spit;
        this.jaw.xRot += 0.03f + 0.03f * breath + 0.62f * spit;
        this.tongue.xRot += -0.25f * spit + 0.05f * Mth.sin(t * 0.5f);
        for (int i = 0; i < 4; i++) {                                     // 대각선 두 발이 함께. 든 발은 앞으로, 디딘 발은 뒤로
            float side = i % 2 == 0 ? -1.0f : 1.0f, p = ph + (i == 0 || i == 3 ? 0.0f : Mth.PI), reach = Mth.cos(p) * 0.55f * speed, lift = Math.max(0.0f, Mth.sin(p)) * 0.4f * speed;
            this.leg[i].yRot += side * (reach + (i < 2 ? 0.18f : -0.25f)) - (i < 2 ? w : -w * 0.9f) * 0.5f;
            this.leg[i].zRot -= side * lift;
            this.low[i].zRot += side * lift * 0.6f;
            this.low[i].xRot += i < 2 ? 0.16f * spit : 0.0f;
            this.foot[i].zRot += side * lift * 0.4f;
        }
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += -w * (0.35f + 0.08f * i) + (0.05f + 0.03f * i) * Mth.sin(t * 0.08f - i * 0.8f);
            this.tail[i].xRot += i == 0 ? -0.05f : 0.02f + 0.02f * Mth.sin(t * 0.06f - i * 0.6f);
        }
        float big = 1.0f + 0.4f * spit;
        for (int i = 0; i < this.fire.length; i++) this.fire[i].yScale = big * (1.0f + 0.18f * Mth.sin(t * 0.6f + i * 1.9f));
        for (int i = 0; i < 3; i++) {
            float g = 0.12f * Mth.sin(t * 0.25f + i * 1.2f) - 0.4f * spit;   // 뱉을 때 아가미가 활짝
            this.gillR[i].yRot -= g;
            this.gillL[i].yRot += g;
        }
        float flick = 0.12f * Mth.sin(t * 0.8f);
        this.flame.xScale = 1.0f + flick;
        this.flame.yScale = big * (1.0f - flick);
    }
}
