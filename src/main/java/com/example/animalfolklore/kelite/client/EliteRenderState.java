package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.wfolk.client.WfolkRenderState;

public class EliteRenderState extends WfolkRenderState {
    public int form;
    /** 예고된 기술의 준비 자세. */
    public com.example.animalfolklore.client.geo.BossPose pose = com.example.animalfolklore.client.geo.BossPose.NONE;
    /** 이번 휘두르기가 왼쪽 차례인가. */
    public boolean left;
    public boolean flag;
    /** 큰 기술을 준비하는 자세의 정도 0~1. */
    public float act;
    /** 몸 칸 마갑 그림 이름 ("" = 없음)과 덧입힐 색 (가죽 마갑의 물들인 색, 그 밖엔 흰색). */
    public String barding = "";
    public int bardingColor = -1;
}
