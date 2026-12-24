package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.LuwuGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.midboss.LuwuEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 육오: 사람 얼굴에 범의 몸, 부채처럼 펼친 아홉 꼬리. 모양은 tools/boss3d 에서 만든다. */
public class LuwuModel extends EntityModel<LuwuRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("luwu"), "main");
    private final Beast b;
    private static final int TAILS = 9;
    private final ModelPart tails;
    private final ModelPart[][] tail = new ModelPart[TAILS][];

    public LuwuModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, LuwuGeo.PATHS, LuwuGeo.RIG, "", root);
        this.tails = Parts.find(root, LuwuGeo.PATHS, "tails");
        for (int i = 0; i < TAILS; i++) this.tail[i] = Parts.chain(root, LuwuGeo.PATHS, "tail" + i + "_");
    }

    public static LayerDefinition createBodyLayer() {
        return LuwuGeo.layer();
    }

    @Override
    public void setupAnim(LuwuRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        float raise = 0.0f, fan = 0.0f, curl = 0.0f, sweep = 0.0f, wild = 1.0f, age = s.stateAge, k = BossPose.ease(age / 10.0f);
        switch (s.state) {
            case LuwuEntity.SIT -> {                  // 엎드린 스핑크스
                b.lie(1.0f, 7.0f);
                raise = -0.95f;
                fan = -0.06f;
                wild = 0.5f;
            }
            case LuwuEntity.WAKE -> {
                float up = BossPose.ease(age / 12.0f), roar = up * (1.0f - BossPose.ease((age - 26.0f) / 12.0f));
                b.lie(1.0f - up, 7.0f);
                b.headX -= 0.5f * roar;
                b.open += 0.8f * roar;
                b.pitch -= 0.15f * roar;
                raise = Mth.lerp(up, -0.95f, 0.45f);
                fan = 0.1f * roar;
            }
            case LuwuEntity.ROAR -> {
                float o = BossPose.ease((age - 16.0f) / 3.0f);
                b.dz += 1.8f * k * (1 - o) - 1.4f * o;
                b.pitch -= 0.16f * k;
                b.headX -= 0.55f * k * (1 - o) + 0.15f * o;
                b.open += 0.1f * k + 0.8f * o;
                b.headZ += Mth.sin(t * 2.6f) * 0.05f * o;
                raise = 0.45f * k;
                fan = 0.1f * k;
                wild = 2.0f;
            }
            case LuwuEntity.POUNCE_WIND -> {
                b.crouch(k, 3.6f);
                b.dz += 2.0f * k;
                b.yaw += Mth.sin(t * 0.9f) * 0.06f * k;
                raise = -0.35f * k;
                wild = 2.5f;
            }
            case LuwuEntity.POUNCE -> {
                b.leap(BossPose.ease(age / 4.0f), 8.5f, 9.0f);
                b.pitch += Mth.lerp(Mth.clamp(age / 16.0f, 0, 1), -0.35f, 0.3f);
                b.open += 0.5f;
                raise = -0.7f;
                fan = -0.08f;
            }
            case LuwuEntity.TAIL_WIND -> {
                b.crouch(k, 2.2f);
                b.yaw += 0.4f * k;
                b.headY -= 0.5f * k;
                raise = 0.65f * k;
                fan = 0.12f * k;
                curl = 0.12f * k;
            }
            case LuwuEntity.TAIL_SWEEP -> {
                float r = Mth.clamp(age / 8.0f, 0, 1);
                b.spin += BossPose.ease(r) * Mth.TWO_PI;
                b.crouch(1 - r, 2.2f);
                raise = -0.6f;
                fan = 0.05f;
                curl = -0.05f;
            }
            case LuwuEntity.BOUNDARY, LuwuEntity.KUNLUN -> {      // 꼬리를 활짝 펴고 기운을 부른다
                b.rear(k * (s.state == LuwuEntity.KUNLUN ? 0.9f : 0.35f), 0.5f, 5.0f);
                b.headX -= 0.25f * k;
                b.open += 0.35f * k;
                raise = 0.6f * k;
                fan = 0.14f * k + 0.02f * Mth.sin(t * 0.6f);
                curl = 0.05f * k;
                wild = 2.5f;
            }
            default -> {
                b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.4f, 2.6f);
                b.pose(s.pose, t);
                b.swipe(s.attackTime, s.left, 1.0f);
                raise = -0.2f * Math.min(1.0f, s.walkAnimationSpeed);
            }
        }
        this.tails.yRot += sweep;
        this.tails.xRot -= b.pitch * 0.7f;
        for (int i = 0; i < TAILS; i++) {
            float c = i - 4;
            for (int j = 0; j < this.tail[i].length; j++) {
                ModelPart p = this.tail[i][j];
                if (j == 0) {
                    p.xRot += raise;
                    p.yRot += c * fan;
                }
                p.xRot += curl + Mth.sin(t * 0.09f * wild - j * 0.7f + i * 0.9f) * 0.05f * wild;
                p.yRot += Mth.sin(t * 0.07f * wild - j * 0.6f + i * 0.7f) * 0.06f * wild;
            }
        }
        b.apply(t);
    }
}
