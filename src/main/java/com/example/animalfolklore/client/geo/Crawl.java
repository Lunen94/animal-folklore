package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** 벌레 다리·더듬이·긴 몸의 공용 움직임. 쉬는 자세는 모양 파일(tools/boss3d/vermin.py)에 들어 있고 여기서는 거기에 더하기만 한다. */
public final class Crawl {
    private Crawl() {}

    /** 다리 한 걸음: side −1 오른쪽, +1 왼쪽. reach = 앞뒤로 젓는 폭, lift = 드는 높이. */
    public static void step(ModelPart leg, int side, float phase, float reach, float lift) {
        leg.yRot += side * Mth.cos(phase) * reach;
        leg.zRot -= side * Math.max(0.0f, Mth.sin(phase)) * lift;
    }

    public static float move(float speed) {
        return Math.min(1.0f, speed * 1.5f);
    }

    /** 휘두름 0→1→0. */
    public static float strike(float attack) {
        return attack <= 0 ? 0 : Mth.sin(Math.min(1.0f, attack) * Mth.PI);
    }

    /** 당겼다가(음수) 내지른다(양수). */
    public static float lunge(float a) {
        return a <= 0 ? 0 : a < 0.3f ? -Mth.sin(a / 0.3f * Mth.PI) * 0.4f : Mth.sin((a - 0.3f) / 0.7f * Mth.PI);
    }

    public static ModelPart[] pair(ModelPart root, String paths, String name) {
        return new ModelPart[]{Parts.find(root, paths, name + "r"), Parts.find(root, paths, name + "l")};
    }
}
