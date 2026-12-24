package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BlackTortoiseGeo;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.Serpent;
import com.example.animalfolklore.client.renderer.BlackTortoiseRenderState;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 현무: 육각 등딱지의 거북을 뱀이 휘감았다. 뱀 마디 점(SNAKE)은 서버 히트박스와 같다. 모양은 tools/boss3d 에서 만든다. */
public class BlackTortoiseModel extends EntityModel<BlackTortoiseRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("black_tortoise"), "main");
    /** 뱀 몸의 마디 점 (모델 좌표, y 아래가 +). BlackTortoiseEntity.SNAKE_POINTS 와 같다. */
    private static final float[][] SNAKE = {
            {0, 18, 9.5f}, {3, 16, 13}, {7, 14, 10}, {7.5f, 13, 4}, {5, 11, -1}, {0, 9.5f, -3}, {-5, 11, -4},
            {-7.5f, 13, -7}, {-7, 10, -11}, {-5, 6, -14}, {-2, 3.5f, -18}, {0, 4.5f, -22}, {0, 8, -25}};
    private final Beast b;
    private final ModelPart[] snake;
    private final ModelPart snakeHead, snakeJaw, tongue, hoodR, hoodL;
    private final float neckZ;

    public BlackTortoiseModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, BlackTortoiseGeo.PATHS, BlackTortoiseGeo.RIG, "", root);
        this.snake = Parts.chain(root, BlackTortoiseGeo.PATHS, "snake");
        this.snakeHead = p("shead");
        this.snakeJaw = p("sjaw");
        this.tongue = p("stongue");
        this.hoodR = p("hood_r");
        this.hoodL = p("hood_l");
        this.neckZ = this.b.neck.z;
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), BlackTortoiseGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return BlackTortoiseGeo.layer();
    }

    @Override
    public void setupAnim(BlackTortoiseRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Beast b = this.b;
        float age = s.stateAge;
        int st = s.bossState;
        boolean shell = st == BlackTortoiseEntity.SHELL || st == BlackTortoiseEntity.RESTING;
        float hide = shell ? 1.0f : 0.0f, drop = 3.0f * hide;
        b.reset();
        b.idle(t);
        b.wagSpeed = 0.07f;
        if (!shell) b.look(s.yRot, s.xRot);
        if (s.swimming && !shell) {                   // 헤엄: 네 발로 노를 젓고 몸이 느리게 오르내린다
            b.pitch += 0.1f + 0.05f * Mth.sin(t * 0.09f);
            b.roll += 0.04f * Mth.sin(t * 0.07f);
            for (int i = 0; i < 4; i++) {
                float ph = t * 0.16f + (i == 0 || i == 3 ? 0.0f : Mth.PI);
                b.hang[i] = 1.0f;
                b.hangY[i] = 2.6f + Mth.sin(ph) * 1.4f;
                b.hangZ[i] = Mth.cos(ph) * 3.2f;
                b.out[i] = (i % 2 == 0 ? 1 : -1) * (0.5f + 0.25f * Mth.sin(ph));
                b.toe[i] = Mth.sin(ph) * 0.5f;
            }
        } else if (shell) {                           // 등딱지에 숨는다
            b.dy += 3.0f;
            for (int i = 0; i < 4; i++) {
                b.hang[i] = 1.0f;
                b.hangY[i] = 0.6f;
                b.hangZ[i] = i < 2 ? 1.6f : -1.6f;
            }
            b.headX += 0.1f;
        } else {
            b.gait(s.walkAnimationPos * 0.6f, s.walkAnimationSpeed, 2.0f, 1.4f);
        }
        switch (st) {
            case BlackTortoiseEntity.WAVE -> {        // 앞몸을 일으켰다가 두 앞발로 내리찍는다
                float up = BossPose.ease(age / 17.0f), r = Mth.clamp((age - 20.0f) / 3.0f, 0, 1), end = 1.0f - BossPose.ease((age - 28.0f) / 12.0f);
                b.rear(up * (1 - r), 0.42f, 3.4f);
                b.crouch(r * end, 1.4f);
                b.pitch += 0.08f * r * end;
                b.open += 0.55f * up * end;
                b.neckX -= 0.25f * up * (1 - r);
            }
            case BlackTortoiseEntity.BREATH -> {      // 서리를 들이켰다가 목을 뻗어 뿜는다
                float in = BossPose.ease(age / 16.0f), o = BossPose.ease((age - 20.0f) / 4.0f);
                b.neckX -= 0.55f * in * (1 - o) - 0.02f * o;
                b.headX += 0.2f * in * (1 - o);
                b.dz += 1.0f * in * (1 - o) - 1.2f * o;
                b.open += 0.2f * in + 0.85f * o;
                b.headZ += Mth.sin(t * 2.2f) * 0.03f * o;
            }
            case BlackTortoiseEntity.CHARGE -> {
                float w = BossPose.ease(age / 12.0f), go = BossPose.ease((age - 20.0f) / 3.0f);
                b.dz += 1.6f * w * (1 - go);
                b.neckX += 0.18f * w;
                b.open += 0.35f * w + 0.4f * go;
                b.pitch += 0.12f * go;
            }
            case BlackTortoiseEntity.WHIRLPOOL -> {
                float bite = BossPose.ease((age - 50.0f) / 8.0f) * (1.0f - BossPose.ease((age - 74.0f) / 6.0f));
                b.yaw += Mth.sin(t * 0.25f) * 0.12f;
                b.neckX -= 0.3f * bite;
                b.open += 0.9f * bite;
            }
            case BlackTortoiseEntity.FLOODING, BlackTortoiseEntity.SPIKES, BlackTortoiseEntity.EMERGING -> {
                float k = BossPose.ease(age / 8.0f) * (st == BlackTortoiseEntity.SPIKES ? 1.0f - BossPose.ease((age - 20.0f) / 10.0f) : 1.0f);
                b.neckX -= 0.6f * k;
                b.headX += 0.15f * k;
                b.open += (0.55f + 0.1f * Mth.sin(t * 0.5f)) * k;
                b.pitch -= 0.08f * k;
            }
            default -> { }
        }
        b.neck.z = this.neckZ + 5.0f * hide;
        b.apply(t);

        // 뱀: 쳐들기(raise)와 내리물기(strike)
        float raise = 0.0f, strike = 0.0f;
        if (st == BlackTortoiseEntity.SNAKE) {
            float a = age % 26.0f;
            raise = a < 20.0f ? BossPose.ease(a / 14.0f) : 0.0f;
            strike = a >= 20.0f ? Math.max(0.0f, 1.0f - (a - 20.0f) / 6.0f) : 0.0f;
        }
        int n = SNAKE.length;
        float[][] q = new float[n][3];
        for (int i = 0; i < n; i++) {
            float k = Math.max(0.0f, (i - 7.0f) / (n - 8.0f));
            q[i][0] = SNAKE[i][0] + Mth.sin(t * 0.12f + i * 0.6f) * 0.8f * k;
            q[i][1] = SNAKE[i][1] + drop + Mth.sin(t * 0.09f + i * 0.5f) * 0.6f * k - raise * 3.0f * k + strike * 2.0f * k;
            q[i][2] = SNAKE[i][2] - strike * 6.0f * k + raise * 2.5f * k * k;
        }
        float[][] sm = Serpent.smooth(q, 2);
        // 마디 0 이 꼬리다: 거꾸로 이으면 배가 등딱지 쪽을 본다
        float[][] rev = new float[sm.length][];
        ModelPart[] segs = new ModelPart[this.snake.length];
        for (int i = 0; i < sm.length; i++) rev[i] = sm[sm.length - 1 - i];
        for (int i = 0; i < segs.length; i++) segs[i] = this.snake[segs.length - 1 - i];
        Serpent.place(segs, rev, 2.5f, null);
        float[] tip = q[n - 1], gaze = {-tip[0], 15.0f + drop + strike * 4.0f - tip[1] - raise * 4.0f, -31.0f - strike * 6.0f - tip[2]};
        Serpent.head(this.snakeHead, tip, gaze, new float[]{0, 1, 0});
        this.snakeJaw.xRot += 0.05f + raise * 0.6f + strike * 0.2f;
        this.tongue.zScale = raise > 0.3f ? 0.1f : 0.4f + 0.6f * Math.max(0.0f, Mth.sin(t * 0.2f));
        this.hoodR.yRot += 0.25f * raise;
        this.hoodL.yRot -= 0.25f * raise;
        this.hoodR.xScale = this.hoodL.xScale = 1.0f + 0.6f * raise;
    }
}
