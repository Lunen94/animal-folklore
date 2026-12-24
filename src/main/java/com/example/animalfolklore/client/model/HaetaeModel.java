package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.HaetaeGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.HaetaeRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 해태: 푸른 비늘과 곱슬 갈기, 외뿔의 짐승. 석상일 때는 광화문 해태상처럼 앉는다. 모양은 tools/boss3d 에서 만든다. */
public class HaetaeModel extends EntityModel<HaetaeRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("haetae"), "main");
    private final Beast b;
    private final ModelPart bell, flameR, flameL;

    public HaetaeModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, HaetaeGeo.PATHS, HaetaeGeo.RIG, "", root);
        this.bell = Parts.find(root, HaetaeGeo.PATHS, "bell");
        this.flameR = Parts.find(root, HaetaeGeo.PATHS, "flame_r");
        this.flameL = Parts.find(root, HaetaeGeo.PATHS, "flame_l");
    }

    public static LayerDefinition createBodyLayer() {
        return HaetaeGeo.layer();
    }

    @Override
    public void setupAnim(HaetaeRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        if (s.statue) {
            b.reset();
            b.sit(1.0f, 3.4f);
            b.open += 0.25f;
            b.wag = 0.0f;
            b.apply(0.0f);
            return;
        }
        b.look(s.yRot, s.xRot);
        if (s.pinning) {                              // 꿴 상대를 앞발로 번갈아 할퀸다
            float c = Mth.sin(t * 0.63f);
            b.rear(1.0f, 0.42f, 5.0f);
            b.hangY[0] += c * 2.6f;
            b.hangY[1] -= c * 2.6f;
            b.hangZ[0] -= c * 2.0f;
            b.hangZ[1] += c * 2.0f;
            b.yaw += c * 0.08f;
            b.headX += 0.2f;
            b.open += 0.6f;
        } else if (s.charging) {                      // 순간이동 직전: 뿔을 앞세우고 부르르
            b.crouch(1.0f, 3.0f);
            b.dz += 1.5f;
            b.headX += 0.5f + Mth.sin(t * 2.2f) * 0.05f;
            b.roll += Mth.sin(t * 2.7f) * 0.02f;
            b.open += 0.2f;
            b.tailX += 0.3f;
        } else {
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.0f, 2.2f);
            b.bite(s.biteProgress);
        }
        float hot = s.charging || s.pinning ? 1.0f : 0.0f;
        this.flameR.yScale = 1.0f + 0.12f * Mth.sin(t * 0.33f) + 0.35f * hot;
        this.flameL.yScale = 1.0f + 0.12f * Mth.sin(t * 0.33f + 1.7f) + 0.35f * hot;
        this.bell.zRot += Mth.sin(t * 0.3f) * (0.05f + 0.4f * Math.min(1.0f, s.walkAnimationSpeed));
        b.apply(t);
    }
}
