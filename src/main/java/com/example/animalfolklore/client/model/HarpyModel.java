package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.HarpyEntity;
import com.example.animalfolklore.client.geo.HarpyGeo;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.HarpyRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 하피 (2026-12-27 새 모델): 사람의 얼굴과 깃털 덮인 몸, 팔 대신 부채처럼 펼쳐지는 두 마디 날개, 머리의 깃 볏과 목둘레 솜깃, 비늘 덮인 새 다리와 갈고리 발톱, 꽁지깃. 모양은 tools/boss3d/early3.py. */
public class HarpyModel extends EntityModel<HarpyRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("harpy"), "main");
    private final ModelPart hips, chest, head, jaw, tail;
    private final ModelPart[] hair, ruff, fan, wing, outer, leg, shank, foot, lock;
    private final ModelPart[][] prim = new ModelPart[2][6];

    public HarpyModel(ModelPart root) {
        super(root);
        this.hips = p("hips");
        this.chest = p("chest");
        this.head = p("head");
        this.jaw = p("jaw");
        this.tail = p("tail");
        this.hair = chain("hairb");
        this.ruff = chain("ruff");
        this.fan = chain("fan");
        this.wing = pair("wing_");
        this.outer = pair("outer_");
        this.leg = pair("leg_");
        this.shank = pair("shank_");
        this.foot = pair("foot_");
        this.lock = pair("lock_");
        for (int i = 0; i < 6; i++) {
            this.prim[0][i] = p("prim" + i + "_r");
            this.prim[1][i] = p("prim" + i + "_l");
        }
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), HarpyGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), HarpyGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    public static LayerDefinition createBodyLayer() {
        return HarpyGeo.layer();
    }

    @Override
    public void setupAnim(HarpyRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        boolean gust = s.state == HarpyEntity.GUST, dive = s.state == HarpyEntity.DIVE, climb = s.state == HarpyEntity.CLIMB;
        float rate = gust ? 0.9f : climb ? 0.7f : 0.45f, flap = Mth.sin(t * rate), lag = Mth.sin(t * rate - 0.9f), lag2 = Mth.sin(t * rate - 1.6f), power = gust ? 0.75f : climb ? 0.7f : 0.5f;
        float pitch = dive ? 0.95f : gust ? -0.12f : climb ? 0.1f : 0.25f;
        this.hips.xRot += pitch;
        this.hips.y += dive ? 0.0f : -flap * 0.7f * power;              // 날개를 내리칠 때 몸이 떠오른다
        this.chest.xRot += dive ? 0.1f : 0.05f * flap;
        this.head.yRot += Mth.clamp(s.yRot, -70.0f, 70.0f) * Mth.DEG_TO_RAD;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD - pitch * 0.9f;
        this.jaw.xRot += gust ? 0.35f + 0.08f * Mth.sin(t * 1.7f) : dive ? 0.3f : 0.03f;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0f : 1.0f;
            if (dive) {                                                   // 날개를 뒤로 접고 내리꽂힌다
                this.wing[i].xRot += 0.35f;
                this.wing[i].yRot += side * -0.75f;
                this.wing[i].zRot += side * -0.45f;
                this.outer[i].yRot += side * -0.55f;
                for (int k = 0; k < 6; k++) this.prim[i][k].yRot += side * -0.08f * k;
            } else {
                this.wing[i].zRot += side * (-0.12f + flap * power);
                this.wing[i].xRot += gust ? 0.25f * flap : 0.12f * lag;
                this.outer[i].zRot += side * (0.05f + lag * power * 0.8f);
                this.outer[i].yRot += side * (-0.12f + 0.12f * flap);
                for (int k = 0; k < 6; k++) this.prim[i][k].zRot += side * lag2 * power * 0.35f * (1.0f - k * 0.1f);
            }
            float sway = Mth.sin(t * 0.1f + i * 2.0f) * 0.06f;
            this.leg[i].xRot += (dive ? -1.9f : gust ? -0.5f : 0.35f) - pitch * 0.6f + sway;   // 덮칠 때 발톱을 앞으로
            this.shank[i].xRot += dive ? 0.35f : gust ? 0.7f : 0.45f + sway;
            this.foot[i].xRot += dive ? -0.5f : -0.1f;
            Human.sway(this.lock[i], t, i * 1.3f, 0.04f, dive ? 0.5f : 0.05f * lag);
        }
        for (int i = 0; i < this.hair.length; i++) Human.sway(this.hair[i], t, -i * 0.8f, 0.04f, i == 0 ? (dive ? 0.9f : gust ? 0.35f : 0.12f) + 0.06f * lag : dive ? 0.1f : 0.04f * lag2);
        for (int i = 0; i < this.ruff.length; i++) this.ruff[i].xRot += 0.05f * Mth.sin(t * 0.2f + i * 1.1f);
        this.tail.xRot += (dive ? 0.55f : 0.0f) + 0.1f * Mth.sin(t * 0.2f);
        for (int i = 0; i < this.fan.length; i++) this.fan[i].yRot += (i - 2) * (gust ? 0.12f : dive ? -0.1f : 0.03f * flap);
    }
}
