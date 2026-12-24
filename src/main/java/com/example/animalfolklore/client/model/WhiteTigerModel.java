package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.WhiteTigerGeo;
import com.example.animalfolklore.client.renderer.WhiteTigerRenderState;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 백호: 쇠 등털과 쇠발톱의 흰 범. 모양은 tools/boss3d 에서 만든다. */
public class WhiteTigerModel extends EntityModel<WhiteTigerRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("white_tiger"), "main");
    private final Beast b;

    public WhiteTigerModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, WhiteTigerGeo.PATHS, WhiteTigerGeo.RIG, "", root);
    }

    public static LayerDefinition createBodyLayer() {
        return WhiteTigerGeo.layer();
    }

    @Override
    public void setupAnim(WhiteTigerRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.tailCurl += 0.05f;
        float age = s.stateAge;
        switch (s.bossState) {
            case WhiteTigerEntity.POUNCE -> {
                if (age < WhiteTigerEntity.POUNCE_CROUCH) {
                    float k = BossPose.ease(age / 8.0f);
                    b.crouch(k, 3.6f);
                    b.dz += 2.0f * k;
                    b.yaw += Mth.sin(t * 0.9f) * 0.07f * k;           // 엉덩이를 씰룩인다
                    b.headX -= 0.1f * k;
                    b.tailX += 0.55f * k;
                    b.wagSpeed = 0.7f;
                    b.wag = 0.18f;
                } else {
                    float f = age - WhiteTigerEntity.POUNCE_CROUCH, k = BossPose.ease(f / 4.0f);
                    b.leap(k, 8.5f, 9.0f);
                    b.pitch += Mth.lerp(Mth.clamp(f / 16.0f, 0, 1), -0.4f, 0.35f) * k;
                    b.open += 0.9f * k;
                    b.tailX += 0.4f * k;
                }
            }
            case WhiteTigerEntity.CLAWS -> {
                float p = (age % WhiteTigerEntity.CLAW) / WhiteTigerEntity.CLAW, hit = WhiteTigerEntity.CLAW_HIT / (float) WhiteTigerEntity.CLAW;
                b.swipe(p < hit ? 0.4f * p / hit : 0.4f + 0.6f * (p - hit) / (1 - hit), ((int) (age / WhiteTigerEntity.CLAW)) % 2 == 1, 1.2f);
                b.crouch(0.4f, 1.5f);
            }
            case WhiteTigerEntity.TAIL -> {
                float w = BossPose.ease(age / WhiteTigerEntity.TAIL_HIT), r = Mth.clamp((age - WhiteTigerEntity.TAIL_HIT) / 8.0f, 0, 1);
                b.crouch(w * (1 - r), 2.0f);
                b.tailY += 0.42f * w * (1 - r) - 0.5f * Mth.sin(r * Mth.PI);
                b.yaw += 0.35f * w * (1 - r) - 0.55f * Mth.sin(r * Mth.PI);
                b.tailX += 0.65f * w;
                b.headY -= 0.5f * w * (1 - r);
                b.wag = 0.03f;
            }
            case WhiteTigerEntity.ROAR, WhiteTigerEntity.BLADES -> {
                float hit = s.bossState == WhiteTigerEntity.ROAR ? WhiteTigerEntity.ROAR_HIT - 3.0f : 10.0f;
                float k = BossPose.ease(age / hit), o = BossPose.ease((age - hit) / 3.0f) * (1.0f - BossPose.ease((age - hit - 16.0f) / 6.0f));
                boolean sky = s.bossState == WhiteTigerEntity.BLADES;
                b.dz += 1.6f * k * (1 - o) - 1.6f * o;                 // 숨을 들이켰다가 앞으로 쏟아낸다
                b.dy += 1.0f * k;
                b.pitch -= (sky ? 0.3f : 0.1f) * k;
                b.headX -= sky ? 0.75f * k : 0.4f * k * (1 - o) - 0.15f * o;
                b.open += 0.15f * k + 0.95f * o;
                b.headZ += Mth.sin(t * 2.6f) * 0.05f * o;
                b.tz[0] -= 1.6f * k;
                b.tz[1] -= 1.6f * k;
                b.tailX += 0.7f * k;
            }
            case WhiteTigerEntity.SPIKES -> {
                float up = WhiteTigerEntity.SPIKES_HIT - 1.0f, k = BossPose.ease(age / (up - 2.0f)), r = Mth.clamp((age - up) / 3.0f, 0, 1), after = 1.0f - BossPose.ease((age - up - 8.0f) / 10.0f);
                b.rear(k * (1 - r), 0.75f, 5.5f);
                b.crouch(r * after, 2.4f);
                b.pitch += 0.12f * r * after;
                b.open += 0.6f * k * after;
                b.tailX -= 0.3f * k * (1 - r);
            }
            case WhiteTigerEntity.RESTING -> {
                float k = BossPose.ease(age / 24.0f);
                b.lie(k, 7.2f);
                b.headX += 0.12f * k;
                b.tailY += 0.32f * k;
                b.tailX += 0.35f * k;
                b.wagSpeed = 0.05f;
            }
            default -> {
                b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.6f, 2.6f);
                if (s.walkAnimationSpeed > 0.1f) b.headX += 0.08f;
            }
        }
        b.apply(t);
    }
}
