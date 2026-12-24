package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 헬 (모양: tools/boss3d/hel.py). 미끄러지듯 걷는 여왕: 오른손에 지팡이, 저주를 걸 때 주검의 왼손을 치켜들고 손바닥에 넋불을 피운다 (s.act 0→1). */
public class HelModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("hel_queen"), "main");
    private final ModelPart hips, gown1, gown2, train, chest, cape, head, hairB, lockR, lockL, rArm, rFore, drape, lArm, lFore, lHand, palmFire, staff, orb, orbFire;

    public HelModel(ModelPart root) {
        super(root);
        this.hips = p("hips"); this.gown1 = p("gown1"); this.gown2 = p("gown2"); this.train = p("train"); this.chest = p("chest"); this.cape = p("cape");
        this.head = p("head"); this.hairB = p("hair_b"); this.lockR = p("lock_r"); this.lockL = p("lock_l");
        this.rArm = p("right_arm"); this.rFore = p("right_fore"); this.drape = p("right_drape"); this.lArm = p("left_arm"); this.lFore = p("left_fore"); this.lHand = p("left_hand");
        this.palmFire = p("palm_fire"); this.staff = p("staff"); this.orb = p("orb"); this.orbFire = p("orb_fire");
    }

    private ModelPart p(String name) {
        return NorseBossGeo.find(this.root(), NorseBossGeo.HEL_PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return NorseBossGeo.hel();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, spd = Math.min(1.0f, s.walkAnimationSpeed * 1.5f), w = s.walkAnimationPos * 0.4f;
        float breathe = Mth.sin(t * 0.05f), sway = Mth.sin(w) * spd, k = s.act, i = 1.0f - k, a = Mth.sin(s.attackTime * Mth.PI);
        this.head.yRot += Mth.clamp(s.yRot, -55.0f, 55.0f) * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.8f - 0.1f * k;
        this.head.zRot += 0.05f;
        this.hairB.xRot += Math.max(0.0f, -this.head.xRot) + 0.05f * breathe + 0.12f * spd;
        this.lockR.xRot -= this.head.xRot * 0.8f;
        this.lockL.xRot -= this.head.xRot * 0.8f;
        // 드레스와 망토: 걸음에 맞춰 층마다 한 박자씩 늦게 흔들린다
        this.hips.y += Math.abs(sway) * 0.25f;
        this.hips.zRot += sway * 0.02f;
        this.gown1.zRot += Mth.sin(w - 0.5f) * spd * 0.035f;
        this.gown2.zRot += Mth.sin(w - 1.0f) * spd * 0.045f;
        this.gown2.xRot += 0.04f * spd;
        this.train.xRot += 0.18f * spd + breathe * 0.015f;
        this.train.zRot += Mth.sin(w - 1.4f) * spd * 0.06f;
        this.cape.xRot += 0.22f * spd + breathe * 0.02f;
        this.chest.xRot += breathe * 0.01f;
        // 지팡이 든 오른팔: 지팡이는 늘 곧게 선다
        float raise = -0.62f + breathe * 0.02f - 0.25f * k - a * 0.4f;
        this.rArm.xRot += raise;
        this.rArm.zRot += 0.16f;
        this.rFore.xRot += -0.55f;
        this.staff.xRot += 0.55f - raise;
        this.staff.zRot -= 0.16f;
        this.drape.xRot += 0.5f;
        // 주검의 왼팔: 평소엔 배 앞에 손바닥을 받치고, 저주 때는 옆으로 높이
        this.lArm.xRot += (-0.25f - a * 1.1f) * i - 0.35f * k;
        this.lArm.zRot += -0.2f * i - 2.0f * k;
        this.lFore.xRot += -0.95f * i;
        this.lFore.zRot += -0.65f * k;
        this.lHand.xRot += -1.5f * i;
        float f = Math.max(k * 1.7f, a * 1.1f) * (1.0f + 0.12f * Mth.sin(t * 0.5f));
        this.palmFire.visible = f > 0.02f;
        this.palmFire.xScale = this.palmFire.yScale = this.palmFire.zScale = f;
        this.palmFire.xRot = Mth.PI * k + (1.0f - k) * 1.5f;
        this.palmFire.y += -1.5f * (1.0f - k);
        this.orb.yRot += t * 0.05f;
        this.orbFire.yScale = 1.0f + 0.18f * Mth.sin(t * 0.33f) + 0.5f * k;
        this.orbFire.yRot += 0.15f * Mth.sin(t * 0.12f);
    }
}
