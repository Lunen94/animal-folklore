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
    // 현무 전투망치: 몬헌 해머식 — 두 손으로 머리 뒤로 들어 올림 → 앞으로 크게 내려찍음 → 버팀
    static final float[] HAMMER_T = {0.0000F, 0.3000F, 0.4800F, 0.6000F, 0.7200F, 0.8800F, 1.0000F};
    static final float[] HAMMER_AX = {-0.2200F, -2.9000F, -2.6000F, -1.5000F, -0.8500F, -0.8000F, -0.2200F};
    static final float[] HAMMER_AY = {0.0000F, 0.1500F, 0.0000F, -0.2000F, -0.3000F, -0.2500F, 0.0000F};
    static final float[] HAMMER_AZ = {0.0500F, 0.2500F, 0.1000F, 0.0000F, 0.0000F, 0.0000F, 0.0500F};
    static final float[] HAMMER_BY = {0.0000F, 0.3500F, 0.1500F, -0.1500F, -0.2500F, -0.2000F, 0.0000F};
    static final float[] HAMMER_LX = {0.0000F, -2.6000F, -2.4000F, -1.4000F, -0.8500F, -0.7500F, 0.0000F};
    static final float[] HAMMER_LZ = {-0.1000F, 0.5500F, 0.5000F, 0.5500F, 0.6000F, 0.5000F, -0.1000F};
    static final float[] HAMMER_WX = {0.0000F, 0.1255F, -0.2332F, -0.2558F, -0.2385F, -0.2388F, 0.0000F};
    static final float[] HAMMER_WY = {0.0000F, 0.4391F, 0.6361F, 0.4837F, 0.4650F, 0.5109F, 0.0000F};
    static final float[] HAMMER_WZ = {0.0000F, -0.4022F, -0.5235F, -0.5951F, -0.7512F, -0.7078F, 0.0000F};
    static final float[] HAMMER_WW = {1.0000F, 0.7936F, 0.5168F, 0.5886F, 0.4031F, 0.4255F, 1.0000F};
    // 백호 클로: 짧고 빠른 주먹 — 살짝 당김 → 몸을 틀며 곧게 내지름 → 거둠
    static final float[] PUNCH_T = {0.0000F, 0.2500F, 0.5000F, 0.7500F, 1.0000F};
    static final float[] PUNCH_AX = {-0.2200F, -0.9500F, -1.6200F, -1.1500F, -0.2200F};
    static final float[] PUNCH_AY = {0.0000F, 0.1000F, 0.1200F, 0.0500F, 0.0000F};
    static final float[] PUNCH_AZ = {0.0500F, 0.1500F, 0.0000F, 0.0500F, 0.0500F};
    static final float[] PUNCH_BY = {0.0000F, 0.2500F, -0.4000F, -0.1500F, 0.0000F};
    static final float[] PUNCH_LX = {0.0000F, -0.9000F, -1.0500F, -0.9000F, 0.0000F};
    static final float[] PUNCH_LZ = {-0.1000F, 0.2500F, 0.3000F, 0.2500F, -0.1000F};
    static final float[] PUNCH_WX = {0.0000F, 0.0000F, 0.0000F, 0.0000F, 0.0000F};
    static final float[] PUNCH_WY = {0.0000F, 0.0000F, 0.0000F, 0.0000F, 0.0000F};
    static final float[] PUNCH_WZ = {0.0000F, 0.0000F, 0.0000F, 0.0000F, 0.0000F};
    static final float[] PUNCH_WW = {1.0000F, 1.0000F, 1.0000F, 1.0000F, 1.0000F};
}
