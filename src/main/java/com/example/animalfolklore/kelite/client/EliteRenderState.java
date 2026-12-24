package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.wfolk.client.WfolkRenderState;

public class EliteRenderState extends WfolkRenderState {
    public int form;
    public boolean flag;
    /** 큰 기술을 준비하는 자세의 정도 0~1. */
    public float act;
    /** 몸 칸 마갑 그림 이름 ("" = 없음)과 덧입힐 색 (가죽 마갑의 물들인 색, 그 밖엔 흰색). */
    public String barding = "";
    public int bardingColor = -1;
}
