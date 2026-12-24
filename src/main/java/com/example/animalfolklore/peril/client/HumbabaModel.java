package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.HumbabaGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.combat.BossPosePayload;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 훔바바: 삼나무 숲의 파수꾼. 얽힌 창자 얼굴, 사자 갈기, 뱀 꼬리, 몸을 도는 일곱 광휘(남은 수만큼 보인다). 모양은 tools/boss3d 에서 만든다. */
public class HumbabaModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("humbaba"), "main");
    private final Human h;
    private final ModelPart snake, snakeJaw, mane, beard;
    private final ModelPart[] tail, aura;

    public HumbabaModel(ModelPart root) {
        super(root);
        this.h = new Human(root, HumbabaGeo.PATHS, null);
        this.snake = p("snake");
        this.snakeJaw = p("sjaw");
        this.mane = p("mane");
        this.beard = p("beard0");
        this.tail = Parts.chain(root, HumbabaGeo.PATHS, "tail");
        this.aura = Parts.chain(root, HumbabaGeo.PATHS, "aura");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), HumbabaGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return HumbabaGeo.layer();
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Human h = this.h;
        BossPose q = s.pose;
        float k = BossPose.ease(s.modeAge / 6.0f), snap = 0.0f, bristle = 0.0f;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.dy += 0.6f;                                 // 구부정한 거인: 두 팔을 늘어뜨린다
        h.lean += s.hunting ? 0.24f : 0.12f;
        h.headX -= s.hunting ? 0.16f : 0.08f;
        Human.set(h.r, s.hunting ? -0.45f : -0.2f, 0.34f, 0, -0.55f);
        Human.set(h.l, s.hunting ? -0.35f : -0.12f, 0.34f, 0, -0.5f);
        h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.6f, 1.0f);
        if (s.mode == 1) {                            // 굳히는 눈빛
            h.lean -= 0.3f * k;
            h.headX -= 0.12f * k;
            Human.set(h.r, 0.2f, 0.34f + 0.5f * k, 0, -0.9f);
            Human.set(h.l, 0.2f, 0.34f + 0.5f * k, 0, -0.9f);
            bristle = k;
        } else if (s.mode == 2) {                     // 죽음의 숨
            h.lean += 0.4f * k;
            h.headX -= 0.25f * k;
            h.tz[1] -= 2.0f * k;
            bristle = 0.6f;
        } else if (q.is(BossPosePayload.SLAM)) {      // 홍수 같은 외침: 웅크려 모았다가 두 팔을 벌려 터뜨린다
            float in = q.k(), o = q.hit();
            h.dy += 2.6f * in;
            h.lean += 0.35f * in - 0.65f * o;
            h.headX += 0.2f * in - 0.55f * o;
            Human.set(h.r, -1.0f * in - 0.3f * o, 0.2f + 1.2f * o, 0, -1.6f * in - 0.3f);
            Human.set(h.l, -1.0f * in - 0.3f * o, 0.2f + 1.2f * o, 0, -1.6f * in - 0.3f);
            bristle = Math.min(1.0f, in + o);
        } else if (q.is(BossPosePayload.TOSS)) {      // 독수리 뒷발 차기
            h.lean += 0.7f * q.k() + 0.5f * q.hit();
            h.headX -= 0.5f * q.k();
            h.lift[0] += 2.5f * q.k() + 6.0f * q.hit();
            h.tz[0] += -1.5f * q.k() + 8.0f * q.hit();
        } else if (q.is(BossPosePayload.CHARGE)) {    // 숨을 크게 들이켠다
            h.lean -= 0.35f * q.k();
            h.headX -= 0.2f * q.k();
            bristle = q.k();
        } else {
            h.pose(q, t, true);
        }
        h.attack(s.attackTime, s.left);
        h.apply(t);
        this.mane.xScale = this.mane.yScale = 1.0f + 0.12f * bristle + 0.01f * Mth.sin(t * 0.1f);
        Human.sway(this.beard, t, 0.0f, 0.03f, -h.headX * 0.5f);
        // 뱀 꼬리: 따로 살아 움직이며 고개를 든다
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += Mth.sin(t * 0.1f - i * 0.7f) * 0.22f;
            this.tail[i].xRot += i == 0 ? 0.1f - h.lean * 0.4f : i < 3 ? -0.12f : -0.32f + Mth.sin(t * 0.08f - i) * 0.06f;
        }
        this.snake.xRot += 0.75f + Mth.sin(t * 0.13f) * 0.15f;
        this.snake.yRot += Mth.sin(t * 0.17f) * 0.3f;
        this.snakeJaw.xRot -= 0.1f + 0.35f * Math.max(0.0f, Mth.sin(t * 0.09f));
        for (int i = 0; i < this.aura.length; i++) {
            float a = t * 0.035f + i * Mth.TWO_PI / Math.max(1, s.count), r = 10.5f + 3.0f * bristle;
            this.aura[i].visible = i < s.count;
            this.aura[i].x = Mth.cos(a) * r;
            this.aura[i].z = Mth.sin(a) * r;
            this.aura[i].y = -8.0f + 2.5f * Mth.sin(t * 0.06f + i * 2.1f);
            this.aura[i].yRot = -a + t * 0.05f;
        }
    }
}
