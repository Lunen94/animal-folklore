package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.OdinGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 오딘: 외눈의 왕. 어깨에 두 까마귀, 손에 궁니르. 슬레이프니르에 타면 앉는다. 모양은 tools/boss3d 에서 만든다. */
public class OdinModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("odin_boss"), "main");
    private final Human h;
    private final ModelPart beard, hair, kilt, kiltB, ravenR, ravenL;
    private final ModelPart[][] wings = new ModelPart[2][2];

    public OdinModel(ModelPart root) {
        super(root);
        this.h = new Human(root, OdinGeo.PATHS, "spear");
        this.beard = p("beard0");
        this.hair = p("hairb");
        this.kilt = p("kilt");
        this.kiltB = p("kiltb");
        this.ravenR = p("raven_r");
        this.ravenL = p("raven_l");
        for (int i = 0; i < 2; i++) {
            this.wings[0][i] = p("rwing" + i + "_r");
            this.wings[1][i] = p("rwing" + i + "_l");
        }
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), OdinGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return OdinGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Human h = this.h;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        Human.set(h.r, -0.55f, 0.35f, 0, -0.75f);     // 창을 짚고 선 왕
        h.seated = s.riding;
        if (s.riding) {
            h.r[0] -= 0.3f;
            h.poleTilt = 0.35f;
            h.capeLift += 0.3f + Math.min(1.0f, s.walkAnimationSpeed);
            this.kilt.xRot -= 1.0f;
            this.kilt.xScale = 1.25f;
            this.kiltB.xRot += 0.7f;
        } else {
            h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.0f, 0.25f);
            this.kilt.xRot += 0.05f * Mth.sin(s.walkAnimationPos * 0.55f) * Math.min(1.0f, s.walkAnimationSpeed);
            this.kiltB.zRot += 0.05f * Mth.sin(s.walkAnimationPos * 0.55f - 0.8f) * Math.min(1.0f, s.walkAnimationSpeed);
        }
        h.pose(s.pose, t, true);
        h.attack(s.attackTime, s.left);
        h.apply(t);
        Human.sway(this.beard, t, 0.0f, 0.03f, -h.headX * 0.5f);
        Human.sway(this.hair, t, 1.0f, 0.03f, 0.12f * h.capeLift);
        // 까마귀: 두리번거리고, 큰 기술 때는 날개를 편다
        float flare = Math.min(1.0f, s.pose.k() + s.pose.hit() + (s.attackTime > 0 ? 0.6f : 0.0f)), flap = Mth.sin(t * 1.1f) * 0.35f * flare;
        this.ravenR.yRot += Mth.sin(t * 0.07f) * 0.5f;
        this.ravenL.yRot += Mth.sin(t * 0.06f + 2.0f) * 0.5f;
        this.ravenR.xRot += Math.max(0.0f, Mth.sin(t * 0.11f)) * 0.25f;
        this.ravenL.xRot += Math.max(0.0f, Mth.sin(t * 0.13f + 1.0f)) * 0.25f;
        for (int i = 0; i < 2; i++) {
            this.wings[i][0].zRot += 1.35f * flare + flap;
            this.wings[i][1].zRot -= 1.35f * flare + flap;
        }
    }
}
