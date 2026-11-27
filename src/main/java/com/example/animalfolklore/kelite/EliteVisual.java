package com.example.animalfolklore.kelite;

/** 렌더러에 넘길 모습 정보 (모습 번호·상태 깃발). */
public interface EliteVisual {
    default int visualForm() {
        return 0;
    }

    default boolean visualFlag() {
        return false;
    }
}
