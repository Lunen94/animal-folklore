package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.WaterGhostRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.WaterGhostGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 물귀신 (2026-12-27 새 모델): 물에 젖어 얼룩진 소복과 풀어진 치맛자락, 얼굴을 덮고 가슴까지 흘러내린 검은 머리와 물풀, 그 사이로 보이는 흰 눈. 걷지 않고 미끄러지듯 다가온다. 모양은 tools/boss3d/early2.py. */
public class WaterGhostModel extends EntityModel<WaterGhostRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("water_ghost"), "main");
    private final Human h;
    private final ModelPart lockR, lockL, lowR, lowL, sideR, sideL, strand, sleeveR, sleeveL, hemR, hemL;
    private final ModelPart[] hair, front, back, ribbon;

    public WaterGhostModel(ModelPart root) {
        super(root);
        this.h = new Human(root, WaterGhostGeo.PATHS, null);
        this.lockR = p("lock0_r");
        this.lockL = p("lock0_l");
        this.lowR = p("lock1_r");
        this.lowL = p("lock1_l");
        this.sideR = p("side0_r");
        this.sideL = p("side0_l");
        this.strand = p("strand");
        this.sleeveR = p("sleeve_r");
        this.sleeveL = p("sleeve_l");
        this.hemR = p("skirts0_r");
        this.hemL = p("skirts0_l");
        this.hair = Parts.chain(root, WaterGhostGeo.PATHS, "hairb");
        this.front = Parts.chain(root, WaterGhostGeo.PATHS, "skirtf");
        this.back = Parts.chain(root, WaterGhostGeo.PATHS, "skirtb");
        this.ribbon = Parts.chain(root, WaterGhostGeo.PATHS, "rib");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), WaterGhostGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return WaterGhostGeo.layer();
    }

    @Override
    public void setupAnim(WaterGhostRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), flow = s.isInWater ? 1.0f : 0.0f;
        h.reset(t);
        h.look(s.yRot * 0.6f, Mth.clamp(s.xRot, -20.0f, 20.0f) * 0.4f);
        h.headX += 0.2f;                               // 고개를 떨구고 갸웃
        h.head.zRot += 0.12f + 0.06f * Mth.sin(t * 0.03f);
        h.lean += 0.06f + 0.15f * speed;
        h.tz[0] = 0.8f + 0.8f * speed;                 // 발을 떼지 않는다
        h.tz[1] = 0.4f + 0.8f * speed;
        h.roll += 0.04f * Mth.sin(t * 0.05f);
        if (s.clinging) {                              // 껴안듯 두 팔로 감싼다
            Human.set(h.r, -1.55f, -0.25f, -0.35f, -0.55f + 0.04f * Mth.sin(t * 0.9f));
            Human.set(h.l, -1.55f, -0.25f, -0.35f, -0.55f - 0.04f * Mth.sin(t * 0.9f));
            h.lean += 0.25f;
            h.headX += 0.15f;
        } else if (s.chasing) {                        // 두 팔을 뻗고 손끝이 떨린다
            float shiver = Mth.sin(t * 0.9f) * 0.03f;
            Human.set(h.r, -1.45f + shiver, 0.06f, 0.0f, -0.12f);
            Human.set(h.l, -1.3f - shiver, 0.06f, 0.0f, -0.2f);
            h.lean += 0.12f;
        } else {
            Human.set(h.r, 0.02f + 0.05f * Mth.sin(t * 0.05f), 0.08f, 0.0f, -0.12f);
            Human.set(h.l, 0.02f - 0.05f * Mth.sin(t * 0.05f), 0.08f, 0.0f, -0.12f);
        }
        h.apply(t);
        float hang = -Math.max(0.0f, h.headX) * 0.75f, drift = 0.25f * speed + 0.35f * flow, amp = 0.025f + 0.07f * flow;
        Human.sway(this.lockR, t, 0.0f, amp, hang * 0.45f);
        Human.sway(this.lockL, t, 1.3f, amp, hang * 0.45f);
        Human.sway(this.lowR, t, -0.8f, amp, hang * 0.3f);
        Human.sway(this.lowL, t, 0.5f, amp, hang * 0.3f);
        Human.sway(this.strand, t, 0.6f, amp, hang * 0.5f);
        Human.sway(this.sideR, t, 0.7f, amp, hang * 0.8f + drift * 0.4f);
        Human.sway(this.sideL, t, 2.1f, amp, hang * 0.8f + drift * 0.4f);
        for (int i = 0; i < this.hair.length; i++) Human.sway(this.hair[i], t, -i * 0.8f, amp, i == 0 ? hang * 0.6f + drift : 0.1f * drift);
        for (int i = 0; i < this.front.length; i++) {
            Human.sway(this.front[i], t, -i * 1.1f, 0.03f + amp * 0.5f, i == 0 ? 0.05f * speed : 0.12f * speed);
            Human.sway(this.back[i], t, 1.0f - i * 1.1f, 0.03f + amp * 0.5f, i == 0 ? 0.18f * speed + 0.1f * flow : 0.15f * speed);
        }
        this.hemR.zRot += 0.03f * Mth.sin(t * 0.07f) + 0.05f * flow;
        this.hemL.zRot -= 0.03f * Mth.sin(t * 0.07f + 1.0f) + 0.05f * flow;
        for (int i = 0; i < this.ribbon.length; i++) Human.sway(this.ribbon[i], t, 0.4f - i * 0.9f, 0.04f + amp, i == 0 ? -h.lean * 0.6f : 0.0f);
        this.sleeveR.xRot -= h.rArm.xRot + h.rFore.xRot + h.lean;   // 소매 배래는 늘 아래로 늘어진다
        this.sleeveL.xRot -= h.lArm.xRot + h.lFore.xRot + h.lean;
        Human.sway(this.sleeveR, t, 0.2f, amp, 0.0f);
        Human.sway(this.sleeveL, t, 1.6f, amp, 0.0f);
    }
}
