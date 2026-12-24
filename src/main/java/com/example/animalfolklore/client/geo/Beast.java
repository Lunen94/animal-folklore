package com.example.animalfolklore.client.geo;

import static com.example.animalfolklore.combat.BossPosePayload.*;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * 네발짐승의 뼈대. 발이 놓일 자리를 정하면 무릎·팔꿈치를 계산해 굽힌다(발이 땅에서 미끄러지지 않는다).
 * 쓰는 법: {@link #reset} → {@link #gait}/{@link #pose} 등으로 값을 정하고 → {@link #apply}. 다리 0 오른앞 · 1 왼앞 · 2 오른뒤 · 3 왼뒤. 부위 이름은 tools/boss3d/rig.py.
 */
public final class Beast {
    public final ModelPart body, neck, head, jaw;
    public final ModelPart[] tail, leg = new ModelPart[4], low = new ModelPart[4], foot = new ModelPart[4];
    private final ModelPart whole;
    private final float bx, by, bz;
    private final float[] hx = new float[4], hy = new float[4], hz = new float[4], l1 = new float[4], l2 = new float[4], ha = new float[4], rest = new float[4];

    /** 몸: 내려앉기(+ 아래), 앞뒤, 숙임(+ 앞이 내려감), 기울임, 옆 돌림. whole = 온몸을 돌림(라디안). */
    public float dy, dz, pitch, roll, yaw, spin;
    public float neckX, neckY, neckZ, headX, headY, headZ, open, tailX, tailY, tailCurl;
    public float wagSpeed = 0.1f, wag = 0.12f;
    /** 발: 앞뒤(− 앞), 들기, 발끝 숙임, 옆으로 벌림. hang 1 = 땅 대신 엉덩이·어깨 관절에 매달린 자리(hangZ, hangY). */
    public final float[] tz = new float[4], lift = new float[4], toe = new float[4], out = new float[4], hang = new float[4], hangZ = new float[4], hangY = new float[4];

    public Beast(ModelPart root, String paths, float[] rig, String prefix, ModelPart whole) {
        this.whole = whole;
        this.body = Parts.find(root, paths, prefix + "body");
        this.neck = Parts.has(paths, prefix + "neck") ? Parts.find(root, paths, prefix + "neck") : null;
        this.head = Parts.find(root, paths, prefix + "head");
        this.jaw = Parts.find(root, paths, prefix + "jaw");
        this.tail = Parts.chain(root, paths, prefix + "tail");
        this.bx = this.body.x;
        this.by = this.body.y;
        this.bz = this.body.z;
        for (int i = 0; i < 4; i++) {
            this.leg[i] = Parts.find(root, paths, prefix + "leg" + i);
            this.low[i] = Parts.find(root, paths, prefix + "low" + i);
            this.foot[i] = Parts.find(root, paths, prefix + "foot" + i);
            this.hx[i] = this.leg[i].x;
            this.hy[i] = this.leg[i].y;
            this.hz[i] = this.leg[i].z;
            this.l1[i] = this.low[i].y;
            this.l2[i] = this.foot[i].y;
            this.ha[i] = rig[i < 2 ? 0 : 2];
            this.rest[i] = rig[i < 2 ? 1 : 3];
        }
    }

    public void reset() {
        this.dy = this.dz = this.pitch = this.roll = this.yaw = this.spin = 0;
        this.neckX = this.neckY = this.neckZ = this.headX = this.headY = this.headZ = this.open = this.tailX = this.tailY = this.tailCurl = 0;
        this.wagSpeed = 0.1f;
        this.wag = 0.12f;
        for (int i = 0; i < 4; i++) {
            this.tz[i] = this.lift[i] = this.toe[i] = this.out[i] = this.hang[i] = 0;
            this.hangZ[i] = -3.0f;
            this.hangY[i] = (this.l1[i] + this.l2[i]) * 0.8f;
        }
    }

    public void look(float yRot, float xRot) {
        float y = Mth.clamp(yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD, x = Mth.clamp(xRot, -40.0f, 40.0f) * Mth.DEG_TO_RAD;
        float n = this.neck == null ? 0.0f : 0.55f;
        this.neckY += y * n;
        this.headY += y * (1.0f - n);
        this.neckX += x * n * 0.5f;
        this.headX += x * (0.8f - n * 0.4f);
    }

    /** 숨쉬기와 꼬리. */
    public void idle(float t) {
        this.dy += Mth.sin(t * 0.07f) * 0.12f;
        this.headX += Mth.sin(t * 0.07f - 0.6f) * 0.02f;
        this.open += 0.03f + 0.02f * Mth.sin(t * 0.07f);
    }

    /** 걷기·달리기: 대각선 두 발이 함께 나가고, 디딘 발은 땅에 붙어 뒤로 밀린다. */
    public void gait(float pos, float speed, float stride, float high) {
        float a = Math.min(1.0f, speed * 1.3f);
        if (a < 0.01f) return;
        for (int i = 0; i < 4; i++) {
            float ph = pos * 0.62f + (i == 0 || i == 3 ? 0.0f : Mth.PI) + (i > 1 ? 0.35f : 0.0f), s = Mth.sin(ph);
            this.tz[i] += Mth.cos(ph) * stride * a;
            this.lift[i] += Math.max(0.0f, s) * high * a;
            this.toe[i] += Math.max(0.0f, s) * 0.5f * a;
        }
        this.dy += (Mth.cos(pos * 1.24f) * 0.35f + 0.3f) * a;
        this.pitch += Mth.sin(pos * 1.24f) * 0.02f * a;
        this.roll += Mth.sin(pos * 0.62f) * 0.03f * a;
        this.yaw += Mth.cos(pos * 0.62f) * 0.04f * a;
        this.headX += -Mth.sin(pos * 1.24f) * 0.03f * a;
        this.tailX += 0.15f * a;
    }

    /** 전력 질주: 앞발 둘·뒷발 둘이 모였다 뻗는다. */
    public void gallop(float t, float rate, float stride, float high, float k) {
        float p = t * rate, c = Mth.sin(p);
        for (int i = 0; i < 4; i++) {
            float ph = p + (i > 1 ? 2.4f : 0.0f) + (i % 2) * 0.5f;
            this.tz[i] += Mth.cos(ph) * stride * k;
            this.lift[i] += Math.max(0.0f, Mth.sin(ph)) * high * k;
            this.toe[i] += Math.max(0.0f, Mth.sin(ph)) * 0.8f * k;
        }
        this.dy += -Math.max(0.0f, c) * high * 0.35f * k;
        this.pitch += Mth.cos(p) * 0.12f * k;
        this.headX += -Mth.cos(p) * 0.1f * k;
        this.tailX += 0.45f * k;
    }

    /** 몸을 낮추고 웅크린다. */
    public void crouch(float k, float depth) {
        this.dy += depth * k;
        this.tz[0] -= depth * 0.5f * k;
        this.tz[1] -= depth * 0.5f * k;
        this.tz[2] -= depth * 0.35f * k;
        this.tz[3] -= depth * 0.35f * k;
        this.pitch += 0.06f * k;
    }

    /** 앞몸을 일으킨다. angle 만큼 젖히고 앞발을 든다. */
    public void rear(float k, float angle, float reach) {
        this.pitch -= angle * k;
        this.dy -= angle * 5.0f * k;
        for (int i = 0; i < 2; i++) {
            this.hang[i] = Math.max(this.hang[i], k);
            this.hangZ[i] = -reach;
            this.hangY[i] = (this.l1[i] + this.l2[i]) * 0.55f;
            this.toe[i] += 0.7f * k;
        }
        this.tz[2] += 1.5f * k;
        this.tz[3] += 1.5f * k;
        this.headX += angle * 0.6f * k;
    }

    /** 공중에 뜬 자세: 앞발은 앞으로, 뒷발은 뒤로 쭉. */
    public void leap(float k, float front, float back) {
        for (int i = 0; i < 4; i++) {
            this.hang[i] = Math.max(this.hang[i], k);
            this.hangZ[i] = i < 2 ? -front : back;
            this.hangY[i] = (this.l1[i] + this.l2[i]) * (i < 2 ? 0.45f : 0.55f);
            this.toe[i] += (i < 2 ? -0.5f : 1.1f) * k;
        }
        this.tailX += 0.4f * k;
    }

    /** 앞발 하나로 후려친다. a = 0→1. */
    public void swipe(float a, boolean left, float power) {
        if (a <= 0) return;
        int i = left ? 1 : 0, s = left ? 1 : -1;
        float up = a < 0.4f ? BossPose.ease(a / 0.4f) : 1.0f - BossPose.ease((a - 0.4f) / 0.35f), hit = a < 0.4f ? 0.0f : Mth.sin(Mth.clamp((a - 0.4f) / 0.6f, 0, 1) * Mth.PI);
        this.hang[i] = Math.max(this.hang[i], Math.min(1.0f, up + hit));
        this.hangZ[i] = -4.0f - 5.0f * up * power - 3.0f * hit;
        this.hangY[i] = (this.l1[i] + this.l2[i]) * (0.15f + 0.65f * hit);
        this.out[i] += s * (0.5f * up - 0.6f * hit) * power;
        this.toe[i] += -0.8f * up + 0.8f * hit;
        this.yaw += s * (0.18f * up - 0.25f * hit) * power;
        this.roll += s * 0.12f * up * power;
        this.pitch -= 0.1f * up;
        this.open += 0.35f * (up + hit);
        this.headY += -s * 0.2f * hit;
    }

    /** 물기: 목을 뺐다가 내지르며 턱을 닫는다. */
    public void bite(float a) {
        if (a <= 0) return;
        float s = Mth.sin(a * Mth.PI), pre = Mth.sin(Math.min(1.0f, a * 2.2f) * Mth.PI);
        this.open += pre * 0.85f;
        this.dz -= s * 2.4f;
        this.neckX += s * 0.3f - pre * 0.25f;
        this.headX -= pre * 0.3f;
        for (int i = 0; i < 4; i++) this.tz[i] -= s * 0.6f;
    }

    /** 예고된 기술의 준비 → 내지르기. size = 몸 크기 비율(1 = 몸통 10). */
    public void pose(BossPose p, float t) {
        float k = p.k(), hit = p.hit();
        if (p.kind() == 0) return;
        float shake = Mth.sin(t * 2.3f) * 0.025f * k;
        switch (p.kind()) {
            case CHARGE -> {   // 머리를 낮추고 앞발로 땅을 긁는다 → 튀어 나간다
                this.crouch(k, 2.6f);
                int i = Mth.sin(t * 0.22f) > 0 ? 0 : 1;
                float s = Mth.sin(t * 0.88f);
                this.tz[i] += (Mth.cos(t * 0.88f) * 2.2f - 1.0f) * k;
                this.lift[i] += Math.max(0.0f, s) * 1.6f * k;
                this.neckX += 0.35f * k;
                this.headX += (this.neck == null ? 0.35f : 0.1f) * k;
                this.tailX += 0.5f * k;
                this.wag = 0.04f;
                this.dz += 1.6f * k - 3.0f * hit;
                this.leap(hit * 0.8f, 9.0f, 9.0f);
                this.pitch -= 0.15f * hit;
                this.open += 0.25f * k + 0.6f * hit;
            }
            case SLAM -> {     // 두 앞발을 치켜들고 일어섰다가 내리찍는다
                this.rear(k, 0.62f, 5.0f);
                this.pitch += 0.2f * hit;
                this.dy += 2.2f * hit;
                this.tz[0] -= 2.0f * hit;
                this.tz[1] -= 2.0f * hit;
                this.open += 0.5f * k + 0.3f * hit;
                this.tailX -= 0.3f * k;
            }
            case CAST, ROAR -> {   // 버티고 서서 고개를 젖혀 울부짖는다
                this.dy += 0.8f * k;
                this.pitch -= 0.12f * k;
                this.neckX -= 0.45f * k;
                this.headX -= (this.neck == null ? 0.55f : 0.25f) * k;
                this.open += (p.kind() == ROAR ? 0.35f : 0.5f) * k + 0.8f * hit;
                this.tz[0] -= 1.4f * k;
                this.tz[1] -= 1.4f * k;
                this.tz[2] += 1.0f * k;
                this.tz[3] += 1.0f * k;
                this.headZ += shake * 2.0f;
                this.tailX += 0.7f * k;
            }
            case BREATH -> {   // 숨을 들이켜 목을 뒤로 → 앞으로 내뿜는다
                this.crouch(k, 1.2f);
                this.dz += 2.0f * k - 2.0f * hit;
                this.pitch -= 0.16f * k - 0.12f * hit;
                this.neckX += -0.5f * k + 0.35f * hit;
                this.headX += (this.neck == null ? -0.45f : 0.1f) * k + 0.15f * hit;
                this.open += 0.2f * k + 1.0f * hit;
            }
            case SPIN -> {     // 몸을 비틀었다가 한 바퀴
                this.crouch(k, 1.8f);
                this.yaw += 0.35f * k;
                this.tailY += 0.35f * k;
                this.spin += p.r() * Mth.TWO_PI * (p.r() < 1 ? 1 : 0);
                this.tailY -= 0.25f * hit;
                this.tailX += 0.35f * hit;
                this.headY -= 0.5f * k;
            }
            case STOMP -> {    // 두 앞발로 번갈아 짓밟는다
                float s = Mth.sin(t * 0.52f);
                this.lift[0] += Math.max(0.0f, s) * 5.0f * k;
                this.lift[1] += Math.max(0.0f, -s) * 5.0f * k;
                this.roll += s * 0.1f * k;
                this.pitch -= Math.abs(s) * 0.12f * k;
                this.open += 0.4f * k;
                this.headX += 0.2f * k;
            }
            case SWIPE, THROW -> this.swipe(p.r() > 0 ? 0.4f + 0.6f * p.r() : 0.4f * k, false, 1.0f);
            case TOSS -> {     // 고개를 깊이 숙였다가 쳐올린다
                this.crouch(k, 2.2f);
                this.neckX += 0.3f * k - 0.6f * hit;
                this.headX += 0.6f * k - 0.9f * hit;
                this.pitch += 0.12f * k - 0.3f * hit;
            }
            default -> { }
        }
        this.roll += shake;
    }

    /** 앉기: 앞발은 버티고 엉덩이를 내린다. */
    public void sit(float k, float drop) {
        this.pitch -= 0.5f * k;
        this.dy += drop * k;
        this.dz += 1.0f * k;
        this.tz[2] -= 4.5f * k;
        this.tz[3] -= 4.5f * k;
        this.tz[0] += 0.5f * k;
        this.tz[1] += 0.5f * k;
        this.headX += 0.45f * k;
        this.tailX -= 0.5f * k;
    }

    /** 엎드리기: 배를 땅에 붙이고 앞발을 뻗는다. */
    public void lie(float k, float drop) {
        this.dy += drop * k;
        for (int i = 0; i < 2; i++) this.tz[i] -= 5.0f * k;
        for (int i = 2; i < 4; i++) {
            this.tz[i] -= 2.5f * k;
            this.out[i] += (i == 2 ? -0.25f : 0.25f) * k;
        }
    }

    public void apply(float t) {
        this.whole.yRot += this.spin;
        this.body.x = this.bx;
        this.body.y = this.by + this.dy;
        this.body.z = this.bz + this.dz;
        this.body.xRot += this.pitch;
        this.body.yRot += this.yaw;
        this.body.zRot += this.roll;
        if (this.neck != null) {
            this.neck.xRot += this.neckX - this.pitch * 0.5f;
            this.neck.yRot += this.neckY - this.yaw;
            this.neck.zRot += this.neckZ;
            this.head.xRot += this.headX - this.pitch * 0.5f;
            this.head.yRot += this.headY;
        } else {
            this.head.xRot += this.headX - this.pitch;
            this.head.yRot += this.headY - this.yaw;
        }
        this.head.zRot += this.headZ - this.roll;
        this.jaw.xRot += Mth.clamp(this.open, 0.0f, 1.25f);
        int n = this.tail.length;
        for (int i = 0; i < n; i++) {
            float f = (i + 1.0f) / n;
            this.tail[i].xRot += (i == 0 ? this.tailX - this.pitch * 0.6f : 0.0f) + this.tailCurl + Mth.sin(t * this.wagSpeed * 0.8f - i * 0.6f) * this.wag * 0.35f * f;
            this.tail[i].yRot += this.tailY + Mth.sin(t * this.wagSpeed - i * 0.6f) * this.wag * (0.6f + f);
        }
        float cp = Mth.cos(this.pitch), sp = Mth.sin(this.pitch), cy = Mth.cos(this.yaw), sy = Mth.sin(this.yaw), cr = Mth.cos(this.roll), sr = Mth.sin(this.roll);
        for (int i = 0; i < 4; i++) {
            // 관절 자리: 몸이 숙고 돌고 기운 만큼 옮긴다 (Rz·Ry·Rx)
            float ox = this.hx[i] - this.bx, oy = this.hy[i] - this.by, oz = this.hz[i] - this.bz;
            float y1 = oy * cp - oz * sp, z1 = oy * sp + oz * cp, x2 = ox * cy + z1 * sy, z2 = -ox * sy + z1 * cy, x3 = x2 * cr - y1 * sr, y3 = x2 * sr + y1 * cr;
            float px = this.body.x + x3, py = this.body.y + y3, pz = this.body.z + z2;
            float gz = this.hz[i] + this.rest[i] + this.tz[i] - pz, gy = 24.0f - this.ha[i] - this.lift[i] - py;
            float h = this.hang[i], dz = Mth.lerp(h, gz, this.hangZ[i]), dy = Mth.lerp(h, gy, this.hangY[i]);
            float a = this.l1[i], b = this.l2[i], d = Mth.clamp(Mth.sqrt(dz * dz + dy * dy), Math.abs(a - b) + 0.05f, a + b - 0.02f);
            float sign = i < 2 ? 1.0f : -1.0f;
            float up = (float) Mth.atan2(dz, dy) + sign * acos((a * a + d * d - b * b) / (2 * a * d)), knee = -sign * (Mth.PI - acos((a * a + b * b - d * d) / (2 * a * b)));
            ModelPart l = this.leg[i];
            l.x = px;
            l.y = py;
            l.z = pz;
            l.xRot = up;
            l.yRot = 0;
            l.zRot = this.out[i];
            this.low[i].xRot = knee;
            this.foot[i].xRot = -up - knee + this.toe[i];
        }
    }

    private static float acos(float v) {
        return (float) Math.acos(Mth.clamp(v, -1.0f, 1.0f));
    }
}
