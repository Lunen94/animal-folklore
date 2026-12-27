package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.KappaRenderState;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.KappaGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 갓파 (2026-12-27 새 모델): 물이 담긴 접시(마르면 금이 간다)와 둘레 머리, 부리, 이끼 낀 등딱지, 물갈퀴 손발, 허리춤의 오이. 절을 하면 상체를 깊이 숙인다. 모양은 tools/boss3d/early2.py. */
public class KappaModel extends EntityModel<KappaRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kappa"), "main");
    private final Human h;
    private final ModelPart jaw, cuke, hairR, hairL, hairB;

    public KappaModel(ModelPart root) {
        super(root);
        this.h = new Human(root, KappaGeo.PATHS, null);
        this.jaw = p("jaw");
        this.cuke = p("cuke");
        this.hairR = p("hairs_r");
        this.hairL = p("hairs_l");
        this.hairB = p("hairb");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), KappaGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return KappaGeo.layer();
    }

    @Override
    public void setupAnim(KappaRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos * 1.2f;
        boolean swim = s.isInWater;
        float a = s.attackProgress, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.dy += 0.7f;                                  // 무릎을 굽히고 벌려 선다
        h.lean += 0.12f;
        h.side[0] = 0.12f;
        h.side[1] = -0.12f;
        Human.set(h.r, -0.25f, 0.3f, 0.0f, -0.6f);
        Human.set(h.l, -0.15f, 0.3f, 0.0f, -0.6f);
        h.walk(step, s.walkAnimationSpeed, 2.6f, 0.8f);
        h.roll += 0.09f * speed * Mth.sin(step * 0.55f);   // 뒤뚱뒤뚱
        if (swim) {                                    // 개구리헤엄
            float k = Mth.sin(t * 0.18f + s.walkAnimationPos * 0.4f);
            h.lean += 0.35f;
            h.headX -= 0.3f;
            Human.set(h.r, -1.3f - 0.5f * k, 0.7f - 0.4f * k, 0.0f, -0.4f);
            Human.set(h.l, -1.3f - 0.5f * k, 0.7f - 0.4f * k, 0.0f, -0.4f);
        }
        if (a > 0.0f) {                                // 두 손으로 붙잡는다
            float k = Math.min(1.0f, up + hit);
            Human.set(h.r, Mth.lerp(k, h.r[0], -1.2f * up - 1.5f * hit), Mth.lerp(k, h.r[1], 0.6f - 0.75f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.5f * up - 0.15f * hit));
            Human.set(h.l, Mth.lerp(k, h.l[0], -1.2f * up - 1.5f * hit), Mth.lerp(k, h.l[1], 0.6f - 0.75f * hit), 0.0f, Mth.lerp(k, h.l[3], -0.5f * up - 0.15f * hit));
            h.lean += 0.25f * hit - 0.1f * up;
            h.headX -= 0.1f * hit;
        }
        if (s.bow > 0.0f) {                            // 절: 상체를 깊이 숙이고 두 손을 무릎께에 모은다
            h.lean = Mth.lerp(s.bow, h.lean, 1.15f);
            h.headX = Mth.lerp(s.bow, h.headX, 1.15f);
            Human.set(h.r, Mth.lerp(s.bow, h.r[0], -1.15f), Mth.lerp(s.bow, h.r[1], -0.12f), 0.0f, Mth.lerp(s.bow, h.r[3], -0.1f));
            Human.set(h.l, Mth.lerp(s.bow, h.l[0], -1.15f), Mth.lerp(s.bow, h.l[1], -0.12f), 0.0f, Mth.lerp(s.bow, h.l[3], -0.1f));
        }
        h.apply(t);
        this.jaw.xRot += 0.03f + 0.03f * Mth.sin(t * 0.09f) + 0.4f * hit;
        this.cuke.xRot -= h.lean * 0.3f + 0.15f * speed * Mth.sin(step * 1.1f);
        float bob = speed * Mth.sin(step * 1.1f);
        Human.sway(this.hairR, t, 0.0f, 0.02f, 0.05f * bob);
        Human.sway(this.hairL, t, 1.0f, 0.02f, 0.05f * bob);
        Human.sway(this.hairB, t, 2.0f, 0.02f, 0.05f * bob);
    }
}
