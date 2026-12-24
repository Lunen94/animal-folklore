package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.TaotieGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 도철: 청동 그릇 무늬의 거대한 얼굴이 몸의 대부분. 모양은 tools/boss3d 에서 만든다. */
public class TaotieModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("taotie"), "main");
    private final Beast b;
    private final ModelPart head, body, throat, tongue;
    private final float hy, hz;

    public TaotieModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, TaotieGeo.PATHS, TaotieGeo.RIG, "", root);
        this.head = Parts.find(root, TaotieGeo.PATHS, "head");
        this.body = Parts.find(root, TaotieGeo.PATHS, "body");
        this.throat = Parts.find(root, TaotieGeo.PATHS, "throat");
        this.tongue = Parts.find(root, TaotieGeo.PATHS, "tongue");
        this.hy = this.head.y;
        this.hz = this.head.z;
    }

    public static LayerDefinition createBodyLayer() {
        return TaotieGeo.layer();
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        float hx = s.xRot * Mth.DEG_TO_RAD * 0.4f, hyaw = Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.6f, lift = 0.0f, fwd = 0.0f, tongue = 0.0f;
        BossPose p = s.pose;
        if (s.mode == 1) {                            // 삼키기: 턱을 땅까지 떨어뜨리고 빨아들인다
            float k = BossPose.ease(s.modeAge / 8.0f);
            b.crouch(k, 1.6f);
            hx -= 0.42f * k;
            lift = 3.0f * k;
            fwd = -1.5f * k;
            b.open += (1.05f + Mth.sin(t * 0.7f) * 0.08f) * k;
            tongue = k;
            b.roll += Mth.sin(t * 1.9f) * 0.02f * k;
        } else if (s.mode == 2) {                     // 배부름: 늘어져 헐떡인다
            float breath = Mth.sin(t * 0.2f);
            b.dy += 2.2f;
            hx += 0.14f;
            lift = -2.0f;
            b.open += 0.35f + breath * 0.12f;
            tongue = 0.8f;
            this.body.xScale = 1.24f + 0.05f * breath;
            this.body.yScale = 1.14f + 0.04f * breath;
        } else if (s.mode == 3) {                     // 굽신
            b.crouch(1.0f, 3.0f);
            hx += 0.35f + Mth.sin(t * 0.5f) * 0.12f;
            lift = -2.6f;
        } else {
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 2.6f, 1.8f);
            b.pose(p, t);
            float a = s.attackTime, bite = Mth.sin(a * Mth.PI), pre = Mth.sin(Math.min(1.0f, a * 2.2f) * Mth.PI);
            b.open += pre * 0.9f;
            hx += -pre * 0.3f + bite * 0.12f;
            lift += pre * 1.6f;
            fwd -= bite * 3.0f;
            hx += 0.35f * p.k() - 0.5f * p.hit();     // 뿔 들이받기: 숙였다가 쳐올린다
            lift += -1.8f * p.k() + 1.8f * p.hit();
        }
        this.head.y = this.hy + b.dy - lift;
        this.head.z = this.hz + b.dz + fwd;
        b.headX += hx + b.pitch;
        b.headY += hyaw + b.yaw;
        this.tongue.zScale = 1.0f + 0.5f * tongue;
        this.tongue.xRot += tongue * (0.18f + 0.12f * Mth.sin(t * 0.5f));
        this.throat.xScale = this.throat.yScale = 1.0f + 0.05f * Mth.sin(t * 0.3f);
        b.apply(t);
    }
}
