package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** 한복 입은 귀신들의 머리카락·치맛자락·고름·소매를 흔든다. 있는 부위만 찾아 쓴다. 부위 이름은 tools/boss3d/early4.py. */
public final class Drape {
    private final ModelPart[] hair, lockR, lockL, sideR, sideL, braid, front, back, hemR, hemL, ribbon, beadR, beadL, over;
    private final ModelPart sleeveR, sleeveL;

    public Drape(ModelPart root, String paths) {
        this.hair = Parts.chain(root, paths, "hairb");
        this.lockR = Parts.chain(root, paths, "lockr");
        this.lockL = Parts.chain(root, paths, "lockl");
        this.sideR = Parts.chain(root, paths, "sider");
        this.sideL = Parts.chain(root, paths, "sidel");
        this.braid = Parts.chain(root, paths, "braid");
        this.front = Parts.chain(root, paths, "skirtf");
        this.back = Parts.chain(root, paths, "skirtb");
        this.hemR = Parts.chain(root, paths, "skirtr");
        this.hemL = Parts.chain(root, paths, "skirtl");
        this.ribbon = Parts.chain(root, paths, "rib");
        this.beadR = Parts.chain(root, paths, "beadr");
        this.beadL = Parts.chain(root, paths, "beadl");
        this.over = Parts.chain(root, paths, "over");
        this.sleeveR = Parts.has(paths, "sleeve_r") ? Parts.find(root, paths, "sleeve_r") : null;
        this.sleeveL = Parts.has(paths, "sleeve_l") ? Parts.find(root, paths, "sleeve_l") : null;
    }

    private static void chain(ModelPart[] c, float t, float phase, float amp, float first, float rest) {
        for (int i = 0; i < c.length; i++) Human.sway(c[i], t, phase - i * 0.85f, amp, i == 0 ? first : rest);
    }

    /** Human.apply 다음에 부른다. speed = 걷는 정도 0~1, wind = 공중·바람에 날리는 정도 0~1, step = 걸음 위상. */
    public void apply(Human h, float t, float speed, float wind, float step) {
        float hang = -h.headX * 0.75f, back = Math.max(-0.7f, -(h.headX + 0.2f * h.lean) * 0.85f + 0.45f * Math.max(0.0f, h.headX - 0.1f)), flow = 0.15f * speed + 0.12f * wind, amp = 0.025f + 0.05f * wind, s = Mth.sin(step) * speed;
        chain(this.hair, t, 0.0f, amp, back + flow, 0.35f * flow);
        chain(this.braid, t, 0.6f, amp, back + flow * 1.1f, 0.35f * flow);
        chain(this.lockR, t, 0.3f, amp, Math.min(0.0f, hang) * 0.8f, 0.0f);
        chain(this.lockL, t, 1.5f, amp, Math.min(0.0f, hang) * 0.8f, 0.0f);
        chain(this.sideR, t, 0.8f, amp, hang * 0.8f + flow * 0.4f, 0.05f * flow);
        chain(this.sideL, t, 2.1f, amp, hang * 0.8f + flow * 0.4f, 0.05f * flow);
        chain(this.front, t, 0.0f, 0.02f + amp * 0.4f, 0.04f * speed - 0.1f * Math.max(0.0f, s), 0.15f * speed + 0.15f * wind);
        chain(this.back, t, 1.1f, 0.02f + amp * 0.4f, 0.08f * speed + 0.08f * Math.max(0.0f, -s) + 0.08f * wind, 0.15f * speed + 0.15f * wind);
        for (int i = 0; i < this.hemR.length; i++) {
            this.hemR[i].zRot += 0.02f * Mth.sin(t * 0.07f - i) + 0.04f * wind;
            this.hemL[i].zRot -= 0.02f * Mth.sin(t * 0.07f + 1.0f - i) + 0.04f * wind;
        }
        chain(this.ribbon, t, 0.4f, 0.03f + amp, -h.lean * 0.6f + 0.1f * speed, 0.1f * flow);
        chain(this.over, t, 0.2f, 0.02f, -0.12f * Math.max(0.0f, s), 0.1f * speed);
        chain(this.beadR, t, 0.0f, 0.03f, hang, 0.0f);
        chain(this.beadL, t, 1.4f, 0.03f, hang, 0.0f);
        if (this.sleeveR != null) {                    // 소매 배래는 팔을 들어도 아래로 늘어진다
            this.sleeveR.xRot -= h.rArm.xRot + h.rFore.xRot + h.lean;
            this.sleeveL.xRot -= h.lArm.xRot + h.lFore.xRot + h.lean;
            Human.sway(this.sleeveR, t, 0.2f, amp, 0.0f);
            Human.sway(this.sleeveL, t, 1.6f, amp, 0.0f);
        }
    }
}
