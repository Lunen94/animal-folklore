package com.example.animalfolklore.entity;

import net.minecraft.util.Mth;

/**
 * 청룡의 몸 모양 (모델과 부위 히트박스가 함께 쓴다). 모델 좌표: x 왼쪽+, y 아래+ (발 = 24), z 앞-.
 * 몸 마디 점 N개가 앞(머리 쪽)에서 뒤로 12씩 이어지고, 시간에 따라 옆·위아래로 물결친다.
 * 물결 시간은 서버·클라이언트가 같은 월드 시간(게임 틱)을 써서 히트박스와 모습이 맞는다.
 */
public final class AzureDragonBody {
    public static final int N = 10;
    public static final float SEG = 12.0f;
    public static final float BASE_Y = 18.0f;
    public static final float SCALE = 4.5f * BossScale.AZURE;                  // 렌더러가 4.5배로 키운다
    public static final float UNIT = SCALE / 16.0f;

    private AzureDragonBody() {}

    /**
     * @param time  월드 시간 (틱, 부분 틱 포함)
     * @param fast  물결 빠르기 배수 (2단계·공격 중 빠르다)
     * @param coil  물결 크기 배수 (쉴 때 작다)
     */
    public static float[][] points(float time, float fast, float coil) {
        float[][] p = new float[N][3];
        float phase = time * 0.12f * fast;
        for (int i = 0; i < N; i++) {
            float k = Math.min(1.0f, i / 2.0f);                   // 목은 덜 흔들린다
            p[i][0] = 8.0f * coil * k * Mth.sin(phase - i * 0.75f);
            p[i][1] = BASE_Y + 4.0f * coil * Mth.sin(phase * 0.8f - i * 0.6f);
            p[i][2] = -54.0f + i * SEG;
        }
        return p;
    }

    /** 똬리: 꼬리가 바깥 아래에서 안쪽 위로 감겨 오르고 머리를 든다 (영물 청룡이 쉴 때). */
    public static float[][] coilPoints(float time) {
        float[][] p = new float[N][3];
        float angle = time * 0.01f, radius = 20.0f, y = 23.0f;
        for (int i = N - 1; i >= 0; i--) {          // 꼬리(바깥)부터 머리(안쪽)로
            p[i][0] = radius * Mth.sin(angle);
            p[i][1] = y;
            p[i][2] = radius * Mth.cos(angle);
            angle += SEG / Math.max(radius, 6.0f);   // 마디 길이만큼 돈다
            radius = Math.max(6.0f, radius - 1.6f);
            y -= i <= 2 ? 5.0f : 1.4f;               // 목과 머리는 쳐든다
        }
        float breathe = Mth.sin(time * 0.08f) * 0.6f;
        p[0][1] += breathe;
        return p;
    }
}
