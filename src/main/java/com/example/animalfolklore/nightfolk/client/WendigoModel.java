package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.WendigoGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 웬디고 (2026-12-27 새 모델): 갈비뼈가 드러난 깡마른 몸, 사슴 두개골 머리와 여러 갈래의 큰 뿔, 어깨의 넝마 털가죽, 피 묻은 긴 손가락. 구부정하게 성큼성큼 걷는다. 모양은 tools/boss3d/early4.py. */
public class WendigoModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("wendigo"), "main");
    private final Human h;
    private final ModelPart neck, jaw, rag, maneR, maneL;

    public WendigoModel(ModelPart root) {
        super(root);
        this.h = new Human(root, WendigoGeo.PATHS, null);
        this.neck = p("neck");
        this.jaw = p("jaw");
        this.rag = p("rag0");
        this.maneR = p("mane_r");
        this.maneL = p("mane_l");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), WendigoGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return WendigoGeo.layer();
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        float hunt = s.hunting ? 1.0f : 0.0f;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.lean += 0.42f + 0.22f * hunt + 0.02f * breath;
        h.dy += 0.6f + 0.8f * hunt;
        h.head.zRot += 0.14f * Mth.sin(t * 0.04f);     // 고개를 기우뚱
        Human.set(h.r, -0.55f - 0.5f * hunt + 0.04f * breath, 0.16f + 0.12f * hunt, 0.0f, -0.35f);
        Human.set(h.l, -0.4f - 0.45f * hunt - 0.04f * breath, 0.16f + 0.12f * hunt, 0.0f, -0.4f);
        h.walk(step * 0.75f, s.walkAnimationSpeed, 4.6f, 0.7f);
        if (a > 0.0f) {                                // 긴 팔로 크게 할퀸다
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.7f * up - 1.3f * hit), Mth.lerp(k, h.r[1], 0.8f * up - 0.4f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.7f * up - 0.1f * hit));
            Human.set(h.l, Mth.lerp(k, h.l[0], -1.6f * up - 1.4f * hit), Mth.lerp(k, h.l[1], 0.5f * up - 0.2f * hit), 0.0f, h.l[3]);
            h.lean += -0.25f * up + 0.25f * hit;
            h.headX -= 0.2f * hit;
            h.twist += 0.35f * up - 0.4f * hit;
            h.headY -= 0.35f * up - 0.4f * hit;
        }
        h.apply(t);
        this.neck.xRot += 0.04f * breath + 0.12f * hunt;
        this.jaw.xRot += 0.04f + 0.03f * breath + 0.14f * hunt + 0.35f * k;
        Human.sway(this.rag, t, 0.4f, 0.08f, -h.lean * 0.3f + 0.3f * speed);
        Human.sway(this.maneR, t, 0.0f, 0.03f, -h.lean * 0.5f);
        Human.sway(this.maneL, t, 1.2f, 0.03f, -h.lean * 0.5f);
    }
}
