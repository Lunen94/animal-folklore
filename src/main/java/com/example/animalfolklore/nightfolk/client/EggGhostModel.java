package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Drape;
import com.example.animalfolklore.client.geo.EggGhostGeo;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 달걀귀신 (2026-12-27 새 모델): 때 묻은 소복, 허리 아래까지 늘어진 검은 머리, 눈·코·입 없이 매끈한 얼굴. 돌아보기 전에는 두 손에 얼굴을 묻고 흐느낀다. 모양은 tools/boss3d/early4.py. */
public class EggGhostModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("egg_ghost"), "main");
    private final Human h;
    private final Drape drape;

    public EggGhostModel(ModelPart root) {
        super(root);
        this.h = new Human(root, EggGhostGeo.PATHS, null);
        this.drape = new Drape(root, EggGhostGeo.PATHS);
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), EggGhostGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return EggGhostGeo.layer();
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        h.reset(t);
        h.tz[0] = h.tz[1] = 0.3f + 0.6f * speed;       // 발을 떼지 않고 스르르
        this.root().y -= 0.9f + 0.7f * Mth.sin(t * 0.08f);
        if (!s.turned) {
            float sob = Math.max(0.0f, Mth.sin(t * 0.12f)) * Mth.sin(t * 0.9f);
            h.headX += 0.42f + 0.03f * sob;
            h.lean += 0.22f + 0.025f * sob;
            Human.set(h.r, -0.92f + 0.03f * sob, -0.14f, -0.3f, -1.95f);
            Human.set(h.l, -0.92f - 0.03f * sob, -0.14f, -0.3f, -1.95f);
        } else {                                       // 돌아본 뒤: 고개를 꺾고 두 팔을 뻗어 다가온다
            h.look(s.yRot, s.xRot);
            h.head.zRot += 0.26f * Mth.sin(t * 0.05f);
            h.lean += 0.06f + 0.12f * speed;
            Human.set(h.r, -1.45f + 0.05f * Mth.sin(t * 0.1f) - 0.5f * up + 0.25f * hit, 0.05f, 0.0f, -0.12f);
            Human.set(h.l, -1.35f - 0.05f * Mth.sin(t * 0.1f) - 0.5f * up + 0.25f * hit, 0.05f, 0.0f, -0.2f);
            h.lean += -0.1f * up + 0.3f * hit;
        }
        h.apply(t);
        this.drape.apply(h, t, speed, s.turned ? 0.35f : 0.1f, step * 0.55f);
    }
}
