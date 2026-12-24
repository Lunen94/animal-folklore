package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 수르트 (모양: tools/boss3d/surtr.py). 무겁게 걷고, 큰 패턴 때 대검을 머리 위로 치켜든다 (s.act 0→1). 불꽃 수염·갈기·검의 불이 일렁인다. */
public class SurtrModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("surtr"), "main");
    private final ModelPart hips, chest, head, rArm, lArm, rFore, lFore, rLeg, lLeg, rShin, lShin, sword, sflame, core, clothF, clothB;
    private final ModelPart[] beard = new ModelPart[5], mane = new ModelPart[4];

    public SurtrModel(ModelPart root) {
        super(root);
        this.hips = p("hips"); this.chest = p("chest"); this.head = p("head");
        this.rArm = p("right_arm"); this.lArm = p("left_arm"); this.rFore = p("right_fore"); this.lFore = p("left_fore");
        this.rLeg = p("right_leg"); this.lLeg = p("left_leg"); this.rShin = p("right_shin"); this.lShin = p("left_shin");
        this.sword = p("sword"); this.sflame = p("sflame"); this.core = p("core"); this.clothF = p("cloth_f"); this.clothB = p("cloth_b");
        for (int i = 0; i < 5; i++) this.beard[i] = p("beard" + i);
        for (int i = 0; i < 4; i++) this.mane[i] = p("mane" + i);
    }

    private ModelPart p(String name) {
        return NorseBossGeo.find(this.root(), NorseBossGeo.SURTR_PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return NorseBossGeo.surtr();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, spd = Math.min(1.0f, s.walkAnimationSpeed * 1.4f), w = s.walkAnimationPos * 0.42f;
        float swing = Mth.cos(w) * spd, breathe = Mth.sin(t * 0.055f), k = s.act, i = 1.0f - k;
        // 걷기: 무릎이 접히고, 디딜 때마다 몸이 가라앉는다
        this.rLeg.xRot += swing * 0.75f - 0.06f - 0.24f * k;
        this.lLeg.xRot += -swing * 0.75f + 0.06f + 0.24f * k;
        this.rLeg.zRot += 0.05f + 0.05f * k;
        this.lLeg.zRot -= 0.05f + 0.05f * k;
        this.rShin.xRot += Math.max(0.0f, Mth.sin(w)) * spd * 0.9f;
        this.lShin.xRot += Math.max(0.0f, -Mth.sin(w)) * spd * 0.9f;
        this.hips.y += Math.abs(Mth.sin(w)) * spd * 0.9f;
        this.hips.zRot += Mth.sin(w) * spd * 0.03f;
        this.chest.yRot += swing * 0.1f;
        this.chest.xRot += breathe * 0.02f - 0.2f * k;
        // 머리
        this.head.yRot += Mth.clamp(s.yRot, -55.0f, 55.0f) * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.8f + 0.2f * k;
        // 팔: 평소엔 검을 앞으로 비껴 들고, 치켜들 때는 두 손 모두 머리 위로
        float a = Mth.sin(s.attackTime * Mth.PI), chop = Mth.sin(Mth.sqrt(s.attackTime) * Mth.PI);
        this.rArm.xRot += i * (-0.25f - swing * 0.35f - chop * 1.9f + a * 0.5f) - 2.55f * k;
        this.rArm.yRot += -chop * 0.35f * i;
        this.rArm.zRot += i * (0.14f + breathe * 0.02f) - 0.42f * k;
        this.lArm.xRot += i * (0.05f + swing * 0.5f - a * 0.3f) - 2.55f * k;
        this.lArm.zRot += i * (-0.16f - breathe * 0.02f) + 0.42f * k;
        this.rFore.xRot += -0.35f * i - 0.55f * k;
        this.lFore.xRot += i * (-0.2f - 0.25f * spd) - 0.55f * k;
        this.sword.xRot += 1.25f * k;
        this.sword.zRot += 0.35f * k;
        this.clothF.xRot += -Math.abs(swing) * 0.35f + breathe * 0.02f;
        this.clothB.xRot += Math.abs(swing) * 0.3f + 0.05f * spd;
        // 불
        for (int q = 0; q < 5; q++) {
            this.beard[q].yScale = 1.0f + 0.16f * Mth.sin(t * 0.35f + q * 1.9f);
            this.beard[q].zRot += 0.06f * Mth.sin(t * 0.22f + q * 1.3f);
        }
        for (int q = 0; q < 4; q++) {
            this.mane[q].yScale = 1.05f + 0.22f * Mth.sin(t * 0.4f + q * 1.7f) + 0.5f * k;
            this.mane[q].zRot += 0.07f * Mth.sin(t * 0.27f + q * 2.1f);
        }
        this.sflame.zScale = 0.85f + 0.2f * Mth.sin(t * 0.45f) + 0.7f * k;
        float beat = 1.0f + 0.12f * Mth.sin(t * 0.16f) + 0.35f * k;
        this.core.xScale = this.core.yScale = beat;
    }
}
