package com.example.animalfolklore.gear.client;

/** tools/weapon_motion.py 가 만든 무기 모션 장면 표 (손으로 고치지 말 것). 시각 t 는 휘두르기 진행(0~1). */
final class WeaponMotionTables {
    private WeaponMotionTables() {}

    // 기린 지팡이: 옆으로 뻗어 눕혀 젖힘 → 몸 앞을 가로질러 왼쪽까지 휩쓸기 → 세우며 돌아옴 (사용자 영상 2026-12-11)
    static final float[] STAFF_T = {0.0000F, 0.2500F, 0.4500F, 0.6500F, 0.8200F, 1.0000F};
    static final float[] STAFF_AX = {-0.2200F, -0.5500F, -1.5000F, -1.3500F, -0.7000F, -0.2200F};
    static final float[] STAFF_AY = {0.0000F, 0.0000F, 0.2500F, -0.7500F, -0.3500F, 0.0000F};
    static final float[] STAFF_AZ = {0.0500F, 1.0500F, 0.2500F, -0.1000F, 0.0000F, 0.0500F};
    static final float[] STAFF_BY = {0.0000F, 0.5000F, 0.1500F, -0.5500F, -0.2500F, 0.0000F};
    static final float[] STAFF_LX = {0.0000F, -0.2000F, -0.1000F, 0.3500F, 0.1500F, 0.0000F};
    static final float[] STAFF_LZ = {-0.1000F, -0.4500F, -0.3000F, -0.2000F, -0.1000F, -0.1000F};
    static final float[] STAFF_WX = {0.0000F, 0.3069F, 0.2962F, 0.5596F, 0.1517F, 0.0000F};
    static final float[] STAFF_WY = {0.0000F, 0.7407F, 0.9412F, 0.8238F, 0.7021F, 0.0000F};
    static final float[] STAFF_WZ = {0.0000F, -0.3204F, -0.1616F, 0.0124F, 0.6427F, 0.0000F};
    static final float[] STAFF_WW = {1.0000F, 0.5045F, 0.0190F, 0.0902F, -0.2664F, 1.0000F};
}
