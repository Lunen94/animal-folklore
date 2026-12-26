package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.KoboldGeo;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * 코볼트 (사용자 지적 2026-12-26: 손에 든 것이 곡괭이로 보이지 않는다): 뾰족한 붉은 두건, 수염, 허리 등불, 푸른 광석 자루를 진 작은 광부.
 * 쇠 곡괭이는 멀리서도 알아보게 크고, 평소에는 비스듬히 들다가 내리칠 때 날을 앞으로 세운다. 모양은 tools/boss3d/folk.py.
 */
public class KoboldModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kobold"), "main");
    private final Human h;
    private final ModelPart pick, lamp, beard, earR, earL, apron, tail, sack;
    private final ModelPart[] tip;

    public KoboldModel(ModelPart root) {
        super(root);
        this.h = new Human(root, KoboldGeo.PATHS, null);
        this.pick = p("pick");
        this.lamp = p("lamp");
        this.beard = p("beard");
        this.earR = p("ear_r");
        this.earL = p("ear_l");
        this.apron = p("apron");
        this.tail = p("tailp");
        this.sack = p("sack");
        this.tip = Parts.chain(root, KoboldGeo.PATHS, "tip");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), KoboldGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return KoboldGeo.layer();
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.lean += s.hunting ? 0.16f : 0.06f;
        Human.set(h.r, s.hunting ? -0.7f : -0.4f, 0.42f, 0.0f, s.hunting ? -0.85f : -0.8f);
        Human.set(h.l, s.hunting ? -0.5f : 0.1f, 0.24f, 0.0f, s.hunting ? -0.8f : -0.4f);
        h.walk(step, s.walkAnimationSpeed, 1.7f, 0.25f);
        h.dy += 0.5f * speed * Math.abs(Mth.sin(step * 0.55f));
        h.roll += 0.06f * speed * Mth.sin(step * 0.55f);   // 짧은 다리로 뒤뚱뒤뚱
        float a = s.attackTime;
        if (a > 0.0f) {                                     // 어깨 너머로 치켜들었다가 땅을 파듯 내리찍는다
            float up = a < 0.4f ? Mth.sin(a / 0.4f * Mth.HALF_PI) : Math.max(0.0f, 1.0f - (a - 0.4f) / 0.15f), hit = a < 0.4f ? 0.0f : Mth.sin((a - 0.4f) / 0.6f * Mth.PI);
            float x = Mth.lerp(hit, Mth.lerp(up, h.r[0], -2.7f), -0.75f), e = Mth.lerp(hit, Mth.lerp(up, h.r[3], -0.7f), -0.15f);
            Human.set(h.r, x, 0.1f, 0.0f, e);
            Human.set(h.l, Mth.lerp(Math.max(up, hit), h.l[0], x + 0.15f), 0.0f, 0.0f, e - 0.1f);
            h.lean += -0.2f * up + 0.4f * hit;
            h.dy += 0.5f * hit;
            this.pick.zRot *= 1.0f - Math.max(up, hit);
            this.pick.yRot *= 1.0f - Math.max(up, hit);
        }
        h.apply(t);
        float bob = speed * Mth.sin(step * 1.1f);
        Human.sway(this.lamp, t, 0.0f, 0.05f, 0.35f * bob);
        this.lamp.zRot -= 0.12f;
        Human.sway(this.beard, t, 0.6f, 0.03f, -Math.min(0.0f, h.headX) * 0.4f + 0.06f * bob);
        Human.sway(this.apron, t, 1.0f, 0.02f, -0.25f * speed * Math.abs(Mth.cos(step * 0.55f)));
        Human.sway(this.tail, t, 2.0f, 0.02f, 0.25f * speed * Math.abs(Mth.sin(step * 0.55f)));
        this.sack.xRot += 0.04f * bob;
        float twitch = Mth.sin(t * 0.045f) > 0.97f ? Mth.sin(t * 1.6f) * 0.25f : 0.0f;
        this.earR.zRot += twitch + 0.05f * bob;
        this.earL.zRot -= twitch + 0.05f * bob;
        for (int i = 0; i < this.tip.length; i++) Human.sway(this.tip[i], t, -i * 0.8f, 0.03f, 0.08f * bob);
    }
}
