package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.RedcapRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.RedcapGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 레드캡 (2026-12-27 새 모델): 구부정한 작은 노인. 핏물이 흐르는 겹겹의 고깔모자(마르면 갈색), 매부리코와 흰 수염, 쇠장화와 피 묻은 미늘창. 모양은 tools/boss3d/early.py. */
public class RedcapModel extends EntityModel<RedcapRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("redcap"), "main");
    private final Human h;
    private final ModelPart rag, earR, earL, skirtF, skirtB, hairB;
    private final ModelPart[] tip, beard;

    public RedcapModel(ModelPart root) {
        super(root);
        this.h = new Human(root, RedcapGeo.PATHS, "pike");
        this.rag = p("rag");
        this.earR = p("ear_r");
        this.earL = p("ear_l");
        this.skirtF = p("skirtf");
        this.skirtB = p("skirtb");
        this.hairB = p("hairb");
        this.tip = Parts.chain(root, RedcapGeo.PATHS, "tip");
        this.beard = Parts.chain(root, RedcapGeo.PATHS, "beard");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), RedcapGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return RedcapGeo.layer();
    }

    @Override
    public void setupAnim(RedcapRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos * 1.4f;   // 종종걸음
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.lean += s.aggressive ? 0.62f : 0.5f;                             // 굽은 등
        if (s.aggressive) {                                                // 창을 두 손으로 겨눈다
            Human.set(h.r, -0.55f, 0.25f, 0.0f, -0.95f);
            Human.set(h.l, -1.0f, -0.1f, -0.35f, -0.75f);
            h.poleTilt = 1.35f;
        } else {
            Human.set(h.r, -0.75f, 0.2f, 0.0f, -0.6f);
            Human.set(h.l, -0.25f, 0.2f, 0.0f, -0.8f);
            h.poleTilt = 0.06f;
        }
        h.walk(step, s.walkAnimationSpeed, 2.2f, s.aggressive ? 0.0f : 0.2f);
        h.roll += 0.05f * speed * Mth.sin(step * 0.55f);
        float a = s.attackProgress;
        if (a > 0.0f) {                                                    // 당겼다가 찌른다
            float up = a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
            h.poleTilt = Mth.lerp(Math.max(up, hit), h.poleTilt, 1.5f);
            Human.set(h.r, h.r[0] + 0.6f * up - 0.85f * hit, h.r[1], 0.0f, h.r[3] - 0.5f * up + 0.75f * hit);
            h.l[0] += 0.3f * up - 0.4f * hit;
            h.lean += -0.15f * up + 0.2f * hit;
            h.twist += 0.3f * up - 0.35f * hit;
            h.tz[1] -= 1.8f * hit;
        }
        h.apply(t);
        float bob = speed * Mth.sin(step * 1.1f);
        for (int i = 0; i < this.tip.length; i++) Human.sway(this.tip[i], t, -i * 0.8f, 0.035f, 0.09f * bob);   // 모자 끝이 달랑달랑
        for (int i = 0; i < this.beard.length; i++) Human.sway(this.beard[i], t, 0.6f - i * 0.8f, 0.03f, i == 0 ? 0.08f * bob : 0.05f * bob);
        Human.sway(this.hairB, t, 1.4f, 0.03f, 0.1f * speed);
        Human.sway(this.rag, t, 0.3f, 0.06f, 0.1f * bob);
        float twitch = Mth.sin(t * 0.05f) > 0.97f ? Mth.sin(t * 1.6f) * 0.2f : 0.0f;
        this.earR.zRot += twitch + 0.05f * bob;
        this.earL.zRot -= twitch + 0.05f * bob;
        this.skirtF.xRot -= 0.3f * speed * Math.abs(Mth.cos(step * 0.55f));
        this.skirtB.xRot += 0.3f * speed * Math.abs(Mth.sin(step * 0.55f));
    }
}
