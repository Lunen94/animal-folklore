package com.example.animalfolklore.client.geo;

import static com.example.animalfolklore.combat.BossPosePayload.*;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** 사람 모습 보스의 뼈대: 발을 땅에 붙이는 걸음, 숨쉬기, 예고된 기술의 준비·내지르기, 두 가지 휘두르기. 부위 이름은 tools/boss3d/humans.py. */
public final class Human {
    public final ModelPart hips, waist, chest, head, rArm, rFore, rHand, lArm, lFore, lHand;
    private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2], cape;
    private final ModelPart whole, pole;
    private final float hipY, l1, l2, ankle;

    public float dy, lean, twist, roll, headX, headY, spin, capeLift;
    /** 팔: {앞뒤, 옆으로 벌림(+), 안팎 비틀기, 팔꿈치(− 굽힘)}. */
    public final float[] r = new float[4], l = new float[4];
    /** 발: 앞뒤(− 앞), 들기, 벌림. 오른발 0, 왼발 1. */
    public final float[] tz = new float[2], lift = new float[2], side = new float[2];
    /** 긴 자루 무기의 기울기: 0 = 곧게 세움, 1.57 = 끝이 앞을 겨눔. */
    public float poleTilt;
    public boolean seated;

    /** pole = 오른손에 든 긴 자루 (없으면 null). */
    public Human(ModelPart root, String paths, String pole) {
        this.whole = root;
        java.util.function.Function<String, ModelPart> p = n -> Parts.find(root, paths, n);
        this.hips = p.apply("hips");
        this.waist = p.apply("waist");
        this.chest = p.apply("chest");
        this.head = p.apply("head");
        this.rArm = p.apply("right_arm");
        this.rFore = p.apply("right_fore");
        this.rHand = p.apply("right_hand");
        this.lArm = p.apply("left_arm");
        this.lFore = p.apply("left_fore");
        this.lHand = p.apply("left_hand");
        String[] sd = {"right", "left"};
        for (int i = 0; i < 2; i++) {
            this.leg[i] = p.apply(sd[i] + "_leg");
            this.shin[i] = p.apply(sd[i] + "_shin");
            this.foot[i] = p.apply(sd[i] + "_foot");
        }
        this.cape = Parts.chain(root, paths, "cape");
        this.pole = pole == null ? null : p.apply(pole);
        this.hipY = this.hips.y;
        this.l1 = this.shin[0].y;
        this.l2 = this.foot[0].y;
        this.ankle = 24.0f - this.hipY - this.leg[0].y - this.l1 - this.l2;
    }

    public void reset(float t) {
        float br = Mth.sin(t * 0.06f);
        this.dy = this.lean = this.twist = this.roll = this.headX = this.headY = this.spin = this.capeLift = this.poleTilt = 0;
        this.seated = false;
        set(this.r, -0.12f, 0.14f + 0.02f * br, 0, -0.3f);
        set(this.l, 0.04f, 0.16f + 0.02f * br, 0, -0.28f);
        for (int i = 0; i < 2; i++) this.tz[i] = this.lift[i] = this.side[i] = 0;
        this.tz[0] = 0.5f;
        this.tz[1] = -0.6f;
        this.lean = 0.012f * br;
        this.dy = 0.08f * br + 0.12f;
    }

    public static void set(float[] a, float x, float out, float twist, float elbow) {
        a[0] = x;
        a[1] = out;
        a[2] = twist;
        a[3] = elbow;
    }

    private static void to(float[] a, float k, float x, float out, float twist, float elbow) {
        a[0] = Mth.lerp(k, a[0], x);
        a[1] = Mth.lerp(k, a[1], out);
        a[2] = Mth.lerp(k, a[2], twist);
        a[3] = Mth.lerp(k, a[3], elbow);
    }

    public void look(float yRot, float xRot) {
        this.headY += Mth.clamp(yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD;
        this.headX += Mth.clamp(xRot, -40.0f, 40.0f) * Mth.DEG_TO_RAD * 0.8f;
    }

    /** 걷기. swingRight = 오른팔도 흔드는가 (긴 자루를 짚고 있으면 덜). */
    public void walk(float pos, float speed, float stride, float swingRight) {
        float a = Math.min(1.0f, speed * 1.4f);
        if (a < 0.01f) return;
        for (int i = 0; i < 2; i++) {
            float ph = pos * 0.55f + i * Mth.PI;
            this.tz[i] = Mth.lerp(a, this.tz[i], Mth.cos(ph) * stride);
            this.lift[i] += Math.max(0.0f, Mth.sin(ph)) * 2.2f * a;
        }
        float c = Mth.cos(pos * 0.55f);
        this.dy += (0.35f + Mth.cos(pos * 1.1f) * 0.35f) * a;
        this.lean += 0.08f * a;
        this.twist += -c * 0.12f * a;
        this.roll += Mth.sin(pos * 0.55f) * 0.03f * a;
        this.r[0] += c * 0.5f * a * swingRight;
        this.l[0] -= c * 0.5f * a;
        this.l[3] -= 0.2f * a;
        this.capeLift += 0.35f * a;
    }

    /** 휘두르기: 위에서 내려치기와 옆으로 베기를 번갈아. */
    public void attack(float a, boolean alt) {
        if (a <= 0) return;
        float up = a < 0.35f ? BossPose.ease(a / 0.35f) : 1.0f - BossPose.ease((a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin(Mth.clamp((a - 0.35f) / 0.65f, 0, 1) * Mth.PI);
        float k = Math.min(1.0f, up + hit);
        if (!alt) {
            to(this.r, k, -2.75f * up - 0.7f * hit, 0.15f, 0.0f, -0.7f * up - 0.1f * hit);
            this.lean += -0.12f * up + 0.35f * hit;
            this.twist += 0.35f * up - 0.4f * hit;
        } else {
            to(this.r, k, -1.35f, 1.1f * up - 0.5f * hit, 0.0f, -0.5f * up);
            this.twist += 0.6f * up - 0.7f * hit;
            this.lean += 0.12f * hit;
        }
        this.poleTilt += 0.3f * up + 1.75f * hit;
        this.tz[1] -= 2.4f * hit;
        this.dy += 0.7f * hit;
        this.l[0] += 0.5f * hit;
        this.headY -= (0.35f * up - 0.4f * hit);
        this.capeLift += 0.4f * hit;
    }

    /** 예고된 기술. lineThrow = 직선 예고를 돌진이 아니라 던지기·쏘기로 본다. */
    public void pose(BossPose p, float t, boolean lineThrow) {
        float k = p.k(), hit = p.hit(), on = Math.min(1.0f, k + hit);
        if (p.kind() == 0) return;
        switch (p.kind() == CHARGE && lineThrow ? THROW : p.kind()) {
            case SLAM, STOMP -> {     // 두 팔을 머리 위로 → 온몸으로 내려찍는다
                to(this.r, on, -2.95f * k - 0.55f * hit, 0.12f, -0.1f, -0.65f * k);
                to(this.l, on, -2.8f * k - 0.55f * hit, 0.12f, 0.1f, -0.8f * k);
                this.lean += -0.28f * k + 0.62f * hit;
                this.headX += -0.15f * k + 0.1f * hit;
                this.dy += -0.3f * k + 2.6f * hit;
                this.tz[1] -= 2.0f * on;
                this.tz[0] += 1.8f * on;
                this.poleTilt += -0.5f * k + 1.9f * hit;
                this.capeLift += 0.3f * k + 1.0f * hit;
            }
            case CAST, ROAR -> {      // 오른팔을 하늘로, 왼손은 앞으로 펴고 기운을 부른다
                to(this.r, on, -2.9f, 0.32f, 0.0f, -0.12f);
                to(this.l, on, -1.1f - 0.2f * hit, 0.75f, 0.0f, -0.35f);
                this.lean -= 0.14f * k;
                this.headX -= 0.3f * k;
                this.dy -= 0.2f * k;
                this.r[1] += Mth.sin(t * 1.7f) * 0.03f * k;
                this.tz[0] += 1.2f * k;
                this.capeLift += 0.6f * k + 0.8f * hit;
            }
            case BREATH -> {          // 두 손을 허리께로 모았다가 앞으로 민다
                to(this.r, on, 0.45f * k - 1.45f * hit, 0.25f, -0.25f, -1.9f * k);
                to(this.l, on, 0.45f * k - 1.45f * hit, 0.25f, 0.25f, -1.9f * k);
                this.lean += -0.2f * k + 0.3f * hit;
                this.dy += 0.8f * on;
                this.tz[1] -= 2.4f * on;
                this.tz[0] += 1.8f * on;
                this.poleTilt += 0.5f * k + 1.2f * hit;
                this.capeLift += 1.1f * hit;
            }
            case THROW -> {           // 몸을 비틀어 뒤로 당겼다가 앞으로 내지른다
                to(this.r, on, -2.05f * k - 1.55f * hit, 0.75f * k, 0.0f, -1.15f * k);
                to(this.l, on, -1.5f * k + 0.5f * hit, 0.2f, 0.0f, -0.1f);
                this.twist += 0.75f * k - 0.65f * hit;
                this.headY -= 0.75f * k - 0.65f * hit;
                this.lean += -0.14f * k + 0.32f * hit;
                this.tz[1] -= 2.6f * on;
                this.tz[0] += 2.2f * on;
                this.dy += 0.8f * on;
                this.poleTilt += 1.57f * on;
                this.capeLift += 0.3f * k + 0.8f * hit;
            }
            case CHARGE -> {          // 어깨를 낮춰 달려들 채비
                this.lean += 0.5f * k + 0.35f * hit;
                this.headX -= 0.4f * k;
                this.dy += 2.4f * k;
                to(this.r, k, 0.6f, 0.4f, 0.0f, -1.0f);
                to(this.l, k, -0.9f, 0.2f, 0.0f, -1.3f);
                this.tz[1] -= 3.0f * k;
                this.tz[0] += 3.0f * k;
                this.capeLift += 0.9f * on;
            }
            case SPIN, SWIPE, TOSS -> {
                this.twist += 0.8f * k;
                this.headY -= 0.6f * k;
                this.dy += 1.6f * on;
                to(this.r, on, -1.3f, 0.9f, 0.0f, -0.2f);
                to(this.l, on, -0.4f, 0.9f, 0.0f, -0.4f);
                this.spin += p.r() < 1 ? p.r() * Mth.TWO_PI : 0.0f;
                this.poleTilt += 1.4f * on;
                this.capeLift += 1.2f * hit;
            }
            default -> { }
        }
    }

    public void apply(float t) {
        this.whole.yRot += this.spin;
        this.hips.y = this.hipY + Math.max(-1.0f, this.dy);
        this.hips.yRot += this.twist * 0.3f;
        this.waist.xRot += this.lean * 0.45f;
        this.waist.yRot += this.twist * 0.3f;
        this.waist.zRot += this.roll;
        this.chest.xRot += this.lean * 0.55f;
        this.chest.yRot += this.twist * 0.4f;
        this.head.xRot += this.headX - this.lean * 0.8f;
        this.head.yRot += this.headY - this.twist;
        this.head.zRot -= this.roll;
        arm(this.rArm, this.rFore, this.r, 1.0f);
        arm(this.lArm, this.lFore, this.l, -1.0f);
        if (this.pole != null) {          // 자루는 팔이 어떻게 굽든 세상 기준으로 세우거나 겨눈다
            this.pole.xRot += this.poleTilt - this.r[0] - this.r[3] - this.lean;
            this.pole.zRot += -this.r[1] - this.roll;
        }
        for (int i = 0; i < 2; i++) {
            if (this.seated) {
                this.leg[i].xRot += -1.35f;
                this.leg[i].zRot += i == 0 ? 0.5f : -0.5f;
                this.shin[i].xRot += 1.15f;
                this.foot[i].xRot += 0.1f;
                continue;
            }
            float dz = this.tz[i], dy = 24.0f - this.ankle - this.lift[i] - this.hips.y - this.leg[i].y;
            float a = this.l1, b = this.l2, d = Mth.clamp(Mth.sqrt(dz * dz + dy * dy), 1.0f, a + b - 0.02f);
            float up = (float) Mth.atan2(dz, dy) - acos((a * a + d * d - b * b) / (2 * a * d)), knee = Mth.PI - acos((a * a + b * b - d * d) / (2 * a * b));
            this.leg[i].xRot += up;
            this.leg[i].yRot -= this.twist * 0.3f;
            this.leg[i].zRot += (i == 0 ? 0.05f : -0.05f) + this.side[i];
            this.shin[i].xRot += knee;
            this.foot[i].xRot += -up - knee + Math.min(0.6f, this.lift[i] * 0.2f);
        }
        int n = this.cape.length;
        for (int i = 0; i < n; i++) {     // 망토: 아래로 갈수록 한 박자 늦게 물결친다
            float f = (i + 1.0f) / n, w = Mth.sin(t * 0.09f - i * 0.8f), lift = Math.min(1.6f, this.capeLift);
            this.cape[i].xRot += (i == 0 ? 0.04f + this.lean * -0.6f : 0.0f) + lift * (i == 0 ? 0.55f : -0.06f) + w * (0.03f + 0.09f * lift) * f;
            this.cape[i].zRot += Mth.sin(t * 0.07f - i * 0.6f) * 0.02f * f;
        }
    }

    private static void arm(ModelPart arm, ModelPart fore, float[] a, float s) {
        arm.xRot += a[0];
        arm.zRot += s * a[1];
        arm.yRot += s * a[2];
        fore.xRot += a[3];
    }

    private static float acos(float v) {
        return (float) Math.acos(Mth.clamp(v, -1.0f, 1.0f));
    }

    /** 늘어진 머리칼·수염·옷자락. */
    public static void sway(ModelPart p, float t, float phase, float amp, float base) {
        p.xRot += base + Mth.sin(t * 0.08f + phase) * amp;
        p.zRot += Mth.sin(t * 0.06f + phase * 1.7f) * amp * 0.5f;
    }
}
