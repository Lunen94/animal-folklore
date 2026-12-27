package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.EodukshiniRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.EodukshiniGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 어둑시니 (2026-12-27 새 모델): 연기처럼 피어오르는 어둠 덩어리. 휑한 두 눈과 귀까지 찢어진 입, 무릎 아래까지 늘어진 팔, 보랏빛 금. 크기는 SCALE 속성이 알아서 키우고 줄인다. 모양은 tools/boss3d/early2.py. */
public class EodukshiniModel extends EntityModel<EodukshiniRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("eodukshini"), "main");
    private final Human h;
    private final ModelPart smokeR, smokeL, smoke2R, smoke2L, tatf, tatb, tatsR, tatsL;
    private final ModelPart[] wisp;

    public EodukshiniModel(ModelPart root) {
        super(root);
        this.h = new Human(root, EodukshiniGeo.PATHS, null);
        this.smokeR = p("smoke_r");
        this.smokeL = p("smoke_l");
        this.smoke2R = p("smoke2_r");
        this.smoke2L = p("smoke2_l");
        this.tatf = p("tatf");
        this.tatb = p("tatb");
        this.tatsR = p("tats_r");
        this.tatsL = p("tats_l");
        this.wisp = Parts.chain(root, EodukshiniGeo.PATHS, "wisp");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), EodukshiniGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return EodukshiniGeo.layer();
    }

    @Override
    public void setupAnim(EodukshiniRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), slow = Mth.sin(t * 0.05f);
        float a = s.attackProgress, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.headX += 0.12f;                              // 늘 내려다본다
        h.lean += 0.14f + 0.03f * slow;
        Human.set(h.r, -0.1f + 0.07f * slow, 0.12f, 0.0f, -0.22f);
        Human.set(h.l, -0.1f - 0.07f * slow, 0.12f, 0.0f, -0.22f);
        if (s.aggressive) {                            // 긴 두 팔을 앞으로 뻗어 덮친다
            Human.set(h.r, -1.35f + 0.08f * slow, 0.28f, 0.0f, -0.35f);
            Human.set(h.l, -1.2f - 0.08f * slow, 0.28f, 0.0f, -0.45f);
            h.lean += 0.14f;
        }
        h.walk(s.walkAnimationPos * 0.8f, s.walkAnimationSpeed, 3.0f, s.aggressive ? 0.1f : 0.5f);
        if (a > 0.0f) {
            float k = Math.min(1.0f, up + hit);
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.6f * up - 1.1f * hit), 0.5f * up - 0.1f * hit, 0.0f, -0.5f * up - 0.1f * hit);
            Human.set(h.l, Mth.lerp(k, h.l[0], -2.5f * up - 1.1f * hit), 0.5f * up - 0.1f * hit, 0.0f, -0.5f * up - 0.1f * hit);
            h.lean += -0.2f * up + 0.35f * hit;
            h.headX -= 0.2f * hit;
        }
        h.capeLift += 0.12f + 0.4f * speed;
        h.apply(t);
        for (int i = 0; i < this.wisp.length; i++) {   // 피어오르는 어둠
            this.wisp[i].yScale = 1.0f + 0.22f * Mth.sin(t * 0.11f + i * 1.9f) + (s.aggressive ? 0.25f : 0.0f);
            Human.sway(this.wisp[i], t * 1.3f, i * 1.4f, 0.09f, 0.35f * speed);
        }
        ModelPart[] smoke = {this.smokeR, this.smokeL, this.smoke2R, this.smoke2L};
        for (int i = 0; i < 4; i++) {
            smoke[i].yScale = 1.0f + 0.25f * Mth.sin(t * 0.09f + i * 2.3f);
            Human.sway(smoke[i], t * 1.2f, i * 1.7f + 0.5f, 0.08f, -0.3f * speed);
        }
        Human.sway(this.tatf, t, 0.0f, 0.05f, -0.25f * speed * Math.abs(Mth.cos(s.walkAnimationPos * 0.44f)));
        Human.sway(this.tatb, t, 1.2f, 0.05f, 0.3f * speed);
        Human.sway(this.tatsR, t, 2.0f, 0.04f, 0.1f * speed);
        Human.sway(this.tatsL, t, 3.1f, 0.04f, 0.1f * speed);
    }
}
