package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** 긴 몸: 점을 부드럽게 이어 마디를 놓는다. 꼬리에서 머리로 배의 방향을 이어 가므로 몸을 세우거나 감아도 배가 뒤집히거나 비틀리지 않는다. */
public final class Serpent {
    private Serpent() {}

    /** 점 사이를 sub 개로 나눠 곡선으로 잇는다 (Catmull-Rom). */
    public static float[][] smooth(float[][] p, int sub) {
        int n = p.length;
        float[][] o = new float[(n - 1) * sub + 1][3];
        for (int i = 0; i < n - 1; i++) {
            float[] a = p[Math.max(0, i - 1)], b = p[i], c = p[i + 1], d = p[Math.min(n - 1, i + 2)];
            for (int k = 0; k < sub; k++) {
                float t = k / (float) sub;
                for (int q = 0; q < 3; q++)
                    o[i * sub + k][q] = 0.5f * (2 * b[q] + (c[q] - a[q]) * t + (2 * a[q] - 5 * b[q] + 4 * c[q] - d[q]) * t * t + (3 * b[q] - a[q] - 3 * c[q] + d[q]) * t * t * t);
            }
        }
        o[o.length - 1] = p[n - 1].clone();
        return o;
    }

    /** 마디를 놓고 머리 쪽 끝의 {뻗은 방향(뒤로), 배 방향} 을 돌려준다. tail 이 있으면 꼬리 끝에 이어 붙인다. */
    public static float[][] place(ModelPart[] segs, float[][] p, float len, ModelPart tail) {
        float[] belly = {0, 1, 0}, d = {0, 0, 1};
        for (int i = segs.length - 1; i >= 0; i--) {
            float[] a = p[i], b = p[i + 1];
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], l = Math.max(1.0e-4f, Mth.sqrt(dx * dx + dy * dy + dz * dz));
            d = new float[]{dx / l, dy / l, dz / l};
            belly = ortho(belly, d);
            if (i == segs.length - 1 && tail != null) {
                at(tail, b);
                rotate(tail, belly, d);
            }
            at(segs[i], a);
            rotate(segs[i], belly, d);
            segs[i].zScale = l / len;
        }
        return new float[][]{d, belly};
    }

    /** 머리를 놓는다. 머리 상자는 -z 로 뻗는다. forward = 얼굴이 향하는 쪽. */
    public static void head(ModelPart head, float[] at, float[] forward, float[] belly) {
        float l = Math.max(1.0e-4f, Mth.sqrt(forward[0] * forward[0] + forward[1] * forward[1] + forward[2] * forward[2]));
        float[] back = {-forward[0] / l, -forward[1] / l, -forward[2] / l};
        at(head, at);
        rotate(head, ortho(belly, back), back);
    }

    private static void at(ModelPart p, float[] a) {
        p.x = a[0];
        p.y = a[1];
        p.z = a[2];
    }

    private static float[] ortho(float[] b, float[] d) {
        float k = b[0] * d[0] + b[1] * d[1] + b[2] * d[2];
        float x = b[0] - d[0] * k, y = b[1] - d[1] * k, z = b[2] - d[2] * k, l = Mth.sqrt(x * x + y * y + z * z);
        if (l < 1.0e-3f) return Math.abs(d[1]) < 0.9f ? ortho(new float[]{0, 1, 0}, d) : ortho(new float[]{0, 0, -1}, d);
        return new float[]{x / l, y / l, z / l};
    }

    /** y 축 = belly, z 축 = d 가 되게 (ModelPart 는 Rz·Ry·Rx). */
    private static void rotate(ModelPart p, float[] y, float[] z) {
        float xx = y[1] * z[2] - y[2] * z[1], xy = y[2] * z[0] - y[0] * z[2], xz = y[0] * z[1] - y[1] * z[0];
        p.yRot = (float) Math.asin(Mth.clamp(-xz, -1.0f, 1.0f));
        p.xRot = (float) Mth.atan2(y[2], z[2]);
        p.zRot = (float) Mth.atan2(xy, xx);
    }
}
