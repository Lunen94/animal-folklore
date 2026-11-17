package com.example.animalfolklore.sea.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** 바다 설화 몹 공용 렌더 상태. */
public class SeaMobRenderState extends LivingEntityRenderState {
    public float swim;          // 헤엄치는 자세 0~1
    public boolean sitting;     // 인어: 바위에 걸터앉음
    public boolean singing;     // 세이렌: 노래
    public boolean revealed;    // 세이렌: 본모습
    public boolean dashing;     // 세이렌: 물줄기 급습 / 부 다리야: 솟구침
    public float attackTime;
    public float dance;         // 핀코야: 춤 진행 틱
    public float rise = 1.0f;   // 우미보즈: 솟아오른 정도
    public boolean mermaid;     // 같은 모델을 쓰는 인어/세이렌 구분
}
