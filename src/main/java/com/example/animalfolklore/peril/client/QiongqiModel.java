package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.QiongqiGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 궁기: 검붉은 범에 박쥐 날개 한 쌍. 모양은 tools/boss3d 에서 만든다. */
public class QiongqiModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("qiongqi"), "main");
    private final Beast b;
    private final ModelPart[] wing = new ModelPart[6];   // 오른 셋, 왼 셋

    public QiongqiModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, QiongqiGeo.PATHS, QiongqiGeo.RIG, "", root);
        String[] n = {"wing_r", "wing1_r", "wing2_r", "wing_l", "wing1_l", "wing2_l"};
        for (int i = 0; i < 6; i++) this.wing[i] = Parts.find(root, QiongqiGeo.PATHS, n[i]);
    }

    public static LayerDefinition createBodyLayer() {
        return QiongqiGeo.layer();
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.tailCurl += 0.03f;
        BossPose p = s.pose;
        float fly = s.flying ? 1.0f : 0.0f, act = Math.min(1.0f, p.k() + p.hit());
        if (s.flying) {
            b.leap(1.0f, 4.5f, 6.0f);
            b.dy += -Mth.sin(t * 0.42f) * 1.2f;
            b.pitch += -0.12f + (p.is(com.example.animalfolklore.combat.BossPosePayload.SLAM) ? 0.45f * p.k() : 0.0f);
            b.open += 0.4f * act;
        } else {
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.4f, 2.6f);
            b.pose(p, t);
            b.swipe(s.attackTime, s.left, 1.1f);
        }
        // 날개: 접으면 등에 붙고, 날면 위팔 → 아래팔 → 끝이 한 박자씩 늦게 친다. 돌풍을 준비할 때는 활짝 젖혔다가 앞으로 친다
        float flap = Mth.sin(t * 0.42f), open = Math.max(fly, act);
        for (int i = 0; i < 2; i++) {
            float sd = i == 0 ? 1.0f : -1.0f;      // 오른쪽 날개는 z 회전 + 가 위로
            ModelPart a = this.wing[i * 3], c = this.wing[i * 3 + 1], e = this.wing[i * 3 + 2];
            float up = Mth.lerp(open, 0.85f, 0.25f + flap * 0.65f * fly + (s.flying ? 0.0f : 0.7f * p.k() - 0.9f * p.hit()));
            a.zRot += sd * up;
            a.yRot += sd * Mth.lerp(open, 0.75f, 0.1f - 0.5f * p.hit());
            c.zRot += sd * Mth.lerp(open, -0.35f, -0.2f + Mth.sin(t * 0.42f - 0.8f) * 0.45f * fly);
            c.yRot += sd * Mth.lerp(open, 0.55f, -0.15f);
            e.zRot += sd * Mth.lerp(open, -0.2f, -0.15f + Mth.sin(t * 0.42f - 1.5f) * 0.4f * fly);
            e.yRot += sd * Mth.lerp(open, 0.6f, -0.25f);
        }
        b.apply(t);
    }
}
