package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.DraugrRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.DraugrGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 드라우그 (2026-12-27 새 모델): 서리 낀 뿔투구(한쪽 뿔은 부러짐)와 고드름 맺힌 수염, 녹슨 사슬갑옷과 털 망토, 드러난 갈비뼈, 두 손의 룬 도끼. 격노하면 온몸의 금에서 푸른 한기가 샌다. 렌더러가 1.2배로 키운다. 모양은 tools/boss3d/early2.py. */
public class DraugrModel extends EntityModel<DraugrRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("draugr"), "main");
    private final Human h;
    private final ModelPart jaw, skirtF, skirtB, skirtR, skirtL, hairB, axeR, axeL;
    private final ModelPart[] beard;

    public DraugrModel(ModelPart root) {
        super(root);
        this.h = new Human(root, DraugrGeo.PATHS, null);
        this.jaw = p("jaw");
        this.skirtF = p("skirtf");
        this.skirtB = p("skirtb");
        this.skirtR = p("skirts_r");
        this.skirtL = p("skirts_l");
        this.hairB = p("hairb");
        this.axeR = p("axe_r");
        this.axeL = p("axe_l");
        this.beard = Parts.chain(root, DraugrGeo.PATHS, "beard");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), DraugrGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return DraugrGeo.layer();
    }

    @Override
    public void setupAnim(DraugrRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), rage = s.enraged ? 1.0f : 0.0f, step = s.walkAnimationPos * 0.85f;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.lean += 0.1f + 0.14f * rage;                 // 구부정
        h.side[0] = 0.06f;
        h.side[1] = -0.06f;
        Human.set(h.r, -0.3f - 0.35f * rage, 0.2f + 0.03f * Mth.sin(t * 0.07f), 0.0f, -0.55f);
        Human.set(h.l, -0.15f - 0.35f * rage, 0.2f + 0.03f * Mth.sin(t * 0.07f), 0.0f, -0.55f);
        h.walk(step, s.walkAnimationSpeed, 3.2f, 0.5f);
        h.dy += 0.3f * speed * Math.abs(Mth.sin(step * 0.55f));   // 무겁게 터벅터벅
        if (a > 0.0f) {                                // 한쪽 도끼를 머리 위로 들었다가 내리찍는다
            float[] arm = s.leftSwing ? h.l : h.r, off = s.leftSwing ? h.r : h.l;
            float k = Math.min(1.0f, up + hit), side = s.leftSwing ? -1.0f : 1.0f;
            Human.set(arm, Mth.lerp(k, arm[0], -2.8f * up - 0.75f * hit), 0.12f, 0.0f, Mth.lerp(k, arm[3], -0.8f * up - 0.1f * hit));
            off[0] += 0.35f * hit - 0.25f * up;
            h.twist += side * (0.35f * up - 0.4f * hit);
            h.headY -= side * (0.35f * up - 0.4f * hit);
            h.lean += -0.18f * up + 0.42f * hit;
            h.tz[s.leftSwing ? 0 : 1] -= 2.2f * hit;
            h.dy += 0.8f * hit;
        }
        h.capeLift += 0.3f * hit;
        h.apply(t);
        this.jaw.xRot += 0.04f + 0.03f * Mth.sin(t * 0.07f) + 0.16f * rage + 0.3f * hit;
        float bob = speed * Mth.sin(step * 1.1f);
        for (int i = 0; i < this.beard.length; i++) Human.sway(this.beard[i], t, -i * 0.8f, 0.015f, i == 0 ? -0.12f * Math.max(0.0f, h.headX) + 0.05f * bob : 0.04f * bob);
        Human.sway(this.hairB, t, 1.0f, 0.02f, 0.1f * speed);
        this.skirtF.xRot -= 0.35f * speed * Math.abs(Mth.cos(step * 0.55f)) + 0.2f * hit;
        this.skirtB.xRot += 0.3f * speed * Math.abs(Mth.sin(step * 0.55f)) + 0.1f * hit;
        this.skirtR.zRot += 0.04f * speed;
        this.skirtL.zRot -= 0.04f * speed;
        this.axeR.xRot += 0.35f;                       // 날을 조금 들어 땅에 끌리지 않게
        this.axeL.xRot += 0.35f;
    }
}
