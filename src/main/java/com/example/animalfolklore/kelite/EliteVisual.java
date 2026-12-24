package com.example.animalfolklore.kelite;

/** 렌더러에 넘길 모습 정보 (모습 번호·상태 깃발). */
public interface EliteVisual {
    default int visualForm() {
        return 0;
    }

    /** 큰 기술을 준비하는 자세의 정도 0~1 (부드럽게 바뀐다). */
    default float visualAct(float partial) {
        return 0.0f;
    }

    default boolean visualFlag() {
        return false;
    }
}
