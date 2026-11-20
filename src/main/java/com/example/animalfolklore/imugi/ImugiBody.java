package com.example.animalfolklore.imugi;

import net.minecraft.util.Mth;

/**
 * 이무기의 몸 모양 (모델과 부위 히트박스가 함께 쓴다). 모델 좌표: x 왼쪽+, y 아래+ (발 = 24), z 앞-.
 * 점 N개가 머리(0)에서 꼬리(N-1)로 SEG씩 이어진다. 서버·클라이언트가 같은 상태·상태 시간으로 계산한다.
 */
public final class ImugiBody {
    public static final int N = 12;
    public static final float SEG = 10.0f;
    public static final float SCALE = 3.2f;          // 렌더러 배율
    public static final float UNIT = SCALE / 16.0f;  // 모델 1칸 = 0.2블록
    static final float WATER_Y = 22.0f;

    private ImugiBody() {}

    /**
     * @param time  월드 시간 (부분 틱 포함)
     * @param state 이무기 상태 ({@link ImugiEntity} 상수)
     * @param age   그 상태가 된 뒤 지난 틱
     * @param drop  꼬리 내려치기 때 땅 높이 (모델 칸, 아래+)
     */
    public static float[][] points(float time, int state, float age, float drop) {
        float[][] p = new float[N][3];
        float phase = time * 0.1f;
        for (int i = 0; i < N; i++) {          // 기본: 물 위에서 옆으로 물결친다
            float k = Math.min(1.0f, i / 2.0f);
            p[i][0] = 7.0f * k * Mth.sin(phase - i * 0.7f);
            p[i][1] = WATER_Y + 1.2f * Mth.sin(phase * 0.7f - i * 0.5f);
            p[i][2] = i * SEG;
        }
        switch (state) {
            case ImugiEntity.COIL -> coil(p, time);
            case ImugiEntity.ASCEND -> ascend(p, time, age);
            case ImugiEntity.TAIL_WINDUP -> {
                rear(p, 0.5f, 0);
                tail(p, Math.min(1.0f, Math.max(0, age - 12) / 14.0f), 0, drop);
            }
            case ImugiEntity.TAIL_EXPOSED -> {
                rear(p, 0.3f, 0);
                tail(p, 0, 1, drop);
            }
            case ImugiEntity.FANG -> {
                float l = age < ImugiEntity.FANG_WINDUP ? -0.3f : Math.min(1.0f, (age - ImugiEntity.FANG_WINDUP) / 3.0f);
                rear(p, 1.0f - 0.6f * Math.max(0, l), l);
            }
            case ImugiEntity.REND -> rear(p, age < 6 ? 0.8f : 0.4f, age < 6 ? 0 : 0.8f);
            case ImugiEntity.JET, ImugiEntity.CONSTRICT, ImugiEntity.REAR -> rear(p, 1.0f, 0);
            default -> {
            }
        }
        return p;
    }

    /**
     * 몸을 세운다 (rise 0~1): 몸통은 물에서 거의 곧게 솟고, 목 위쪽이 앞으로 휘어 머리가 정면을 살짝 내려다본다
     * (코브라처럼 S자로 굽은 목, 하늘을 보지 않는다). lunge 만큼 머리를 앞·아래로 내지른다 (-면 뒤로 움츠린다).
     */
    static void rear(float[][] p, float rise, float lunge) {
        for (int i = 0; i < N; i++) {
            if (i < REAR_Z.length) {
                p[i][1] = Mth.lerp(rise, p[i][1], REAR_Y[i]);
                p[i][2] = Mth.lerp(rise, p[i][2], REAR_Z[i]);
                p[i][0] *= 1.0f - 0.7f * rise;
            } else {
                p[i][2] -= REAR_SHIFT * rise;          // 몸 전체가 머리 쪽으로 당겨진다
            }
        }
        for (int i = 0; i < 3; i++) {                   // 내지르기: 머리·목 위쪽만
            float k = (3 - i) / 3.0f;
            p[i][2] -= lunge * k * 22.0f;
            p[i][1] += lunge * k * 9.0f;
        }
    }

    /** 세운 자세의 점 (모델 칸, y 아래+, z 뒤+): 머리 → 목의 굽은 곳 → 곧은 몸통 → 물. */
    private static final float[] REAR_Z = {0.0f, 9.0f, 15.0f, 17.0f, 22.0f, 30.0f, 40.0f};
    private static final float[] REAR_Y = {-11.0f, -14.0f, -6.0f, 5.0f, 15.0f, 21.0f, WATER_Y};
    private static final float REAR_SHIFT = 20.0f;

    /** 꼬리(6~)를 들어 올리거나(raise) 땅에 곧게 내리친다(slam). */
    static void tail(float[][] p, float raise, float slam, float drop) {
        for (int i = 6; i < N; i++) {
            float up = raise * (i - 5) * 6.5f;
            float ground = WATER_Y + drop;
            p[i][1] = Mth.lerp(slam, p[i][1] - up, ground);
            p[i][0] = Mth.lerp(slam, p[i][0] * (1.0f - raise), 0.0f);
            p[i][2] = i * SEG;
        }
    }

    /** 똬리: 꼬리가 바깥에서 안으로 감기고 머리를 살짝 든다 (우호적일 때). */
    static void coil(float[][] p, float time) {
        float angle = time * 0.008f, radius = 18.0f;
        for (int i = N - 1; i >= 0; i--) {
            p[i][0] = radius * Mth.sin(angle);
            p[i][1] = WATER_Y;
            p[i][2] = radius * Mth.cos(angle);
            angle += SEG / Math.max(radius, 6.0f);
            radius = Math.max(6.0f, radius - 1.3f);
        }
        p[0][1] -= 9.0f + Mth.sin(time * 0.06f);
        p[1][1] -= 4.0f;
    }

    /** 승천: 몸이 나선을 그리며 하늘로 오른다 (시간이 갈수록 높이). */
    static void ascend(float[][] p, float time, float age) {
        float lift = Math.min(1.0f, age / 600.0f) * 40.0f;
        for (int i = 0; i < N; i++) {
            float a = time * 0.05f + i * 0.55f;
            float r = 10.0f + i * 0.6f;
            p[i][0] = r * Mth.sin(a);
            p[i][2] = r * Mth.cos(a);
            p[i][1] = WATER_Y - lift - (N - 1 - i) * 5.0f;
        }
    }
}
