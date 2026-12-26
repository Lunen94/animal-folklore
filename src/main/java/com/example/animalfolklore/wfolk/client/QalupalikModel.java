package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.QalupalikGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * 칼루팔릭 (사용자가 준 그림대로 2026-12-26): 젖은 비늘 살갗과 지느러미, 해초 머리카락, 부리 같은 입, 긴 손톱이 난 물갈퀴 손,
 * 밧줄로 묶은 오리털 옷과 등의 커다란 주머니(아마우티). 개구리처럼 무릎을 벌리고 웅크려 걷고, 물속에서는 몸을 눕혀 헤엄친다. 모양은 tools/boss3d/folk.py.
 */
public class QalupalikModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("qalupalik"), "main");
    private final Human h;
    private final ModelPart jaw, crest, lockR, lockL, sideR, sideL, skirt, knot, pouch;
    private final ModelPart[] hair, tail;

    public QalupalikModel(ModelPart root) {
        super(root);
        this.h = new Human(root, QalupalikGeo.PATHS, null);
        this.jaw = p("jaw");
        this.crest = p("crest");
        this.lockR = p("lock0_r");
        this.lockL = p("lock0_l");
        this.sideR = p("lock1_r");
        this.sideL = p("lock1_l");
        this.skirt = p("skirtf");
        this.knot = p("knot");
        this.pouch = p("pouch");
        this.hair = Parts.chain(root, QalupalikGeo.PATHS, "hairb");
        this.tail = Parts.chain(root, QalupalikGeo.PATHS, "tailf");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), QalupalikGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return QalupalikGeo.layer();
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.07f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f);
        boolean swim = s.isInWater && s.airborne;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.dy += s.hunting ? 1.8f : 1.2f;              // 무릎을 벌리고 웅크린다
        h.lean += s.hunting ? 0.66f : 0.55f;
        h.side[0] = 0.3f;
        h.side[1] = -0.3f;
        h.tz[0] = -1.4f;
        h.tz[1] = 1.2f;
        if (s.hunting) {                              // 두 손을 앞으로 벌려 손짓하듯 꾄다
            Human.set(h.r, -1.15f + 0.08f * breath, 0.42f, 0.0f, -0.55f - 0.1f * Mth.sin(t * 0.13f));
            Human.set(h.l, -1.0f - 0.08f * breath, 0.42f, 0.0f, -0.6f + 0.1f * Mth.sin(t * 0.13f));
        } else {
            Human.set(h.r, -0.55f + 0.03f * breath, 0.3f, 0.0f, -0.75f);
            Human.set(h.l, -0.35f + 0.03f * breath, 0.26f, 0.0f, -0.6f);
        }
        if (!swim) h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.4f, 0.7f);
        if (s.attackTime > 0.0f) {                    // 두 손톱으로 위에서 낚아챈다
            float a = s.attackTime, up = a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
            Human.set(h.r, Mth.lerp(hit, Mth.lerp(up, h.r[0], -2.5f), -1.25f), 0.35f - 0.45f * hit, 0.0f, h.r[3] * (1.0f - hit) - 0.3f * up);
            Human.set(h.l, Mth.lerp(hit, Mth.lerp(up, h.l[0], -2.2f), -1.15f), 0.35f - 0.45f * hit, 0.0f, h.l[3] * (1.0f - hit) - 0.3f * up);
            h.lean += -0.25f * up + 0.3f * hit;
            h.headX -= 0.2f * hit;
            this.jaw.xRot += 0.5f * hit;
        }
        float flow = swim ? 0.5f + 0.4f * speed : 0.25f * speed;
        if (swim) {
            float kick = s.walkAnimationPos * 0.5f + t * 0.12f, lay = 0.35f + 0.55f * speed;
            h.lean = 0.2f + 0.1f * breath;
            h.headX -= lay * 0.8f;
            h.dy = 0.4f + 0.5f * breath;
            Human.set(h.r, -1.9f - 0.5f * Mth.cos(kick), 0.5f + 0.4f * Mth.sin(kick), 0.0f, -0.3f);
            Human.set(h.l, -1.9f + 0.5f * Mth.cos(kick), 0.5f - 0.4f * Mth.sin(kick), 0.0f, -0.3f);
            h.tz[0] = 2.0f + 2.5f * Mth.sin(kick);
            h.tz[1] = 2.0f - 2.5f * Mth.sin(kick);
            h.lift[0] = 2.0f + 1.2f * Mth.cos(kick);
            h.lift[1] = 2.0f - 1.2f * Mth.cos(kick);
            h.apply(t);
            h.hips.xRot += lay;                       // 몸 전체를 눕힌다
        } else {
            h.apply(t);
        }
        this.jaw.xRot += 0.05f + 0.04f * breath + (s.hunting ? 0.1f + 0.06f * Mth.sin(t * 0.4f) : 0.0f);
        this.crest.yScale = 1.0f + (s.hunting ? 0.25f : 0.0f) + 0.05f * breath;
        float hang = -(h.lean * 0.2f + h.headX) * 0.8f;   // 머리카락은 머리가 숙여져도 아래로 늘어진다
        Human.sway(this.lockR, t, 0.0f, 0.03f, hang * 0.6f + flow * 0.4f);
        Human.sway(this.lockL, t, 1.3f, 0.03f, hang * 0.6f + flow * 0.4f);
        Human.sway(this.sideR, t, 0.7f, 0.03f, hang * 0.6f + flow * 0.4f);
        Human.sway(this.sideL, t, 2.1f, 0.03f, hang * 0.6f + flow * 0.4f);
        for (int i = 0; i < this.hair.length; i++) Human.sway(this.hair[i], t, -i * 0.9f, 0.03f + 0.05f * flow, i == 0 ? Math.max(0.0f, hang) * 0.5f + flow : 0.08f * flow);
        for (int i = 0; i < this.tail.length; i++) Human.sway(this.tail[i], t, 1.0f - i * 0.8f, 0.03f + 0.07f * flow, i == 0 ? flow * 0.5f : 0.0f);
        this.skirt.xRot += Math.min(0.0f, -0.35f * speed * Math.abs(Mth.cos(s.walkAnimationPos * 0.55f))) - 0.12f;
        Human.sway(this.knot, t, 0.4f, 0.05f, -0.1f);
        this.pouch.xRot += 0.02f * breath + 0.05f * speed * Mth.sin(s.walkAnimationPos * 1.1f);
    }
}
