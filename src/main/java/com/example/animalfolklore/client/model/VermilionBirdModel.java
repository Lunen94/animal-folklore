package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.VermilionBirdGeo;
import com.example.animalfolklore.client.renderer.VermilionBirdRenderState;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 주작: 오색 깃과 공작 꼬리의 붉은 신조. 날갯짓 식은 서버 히트박스(VermilionBirdEntity.tickParts)와 같다. 모양은 tools/boss3d 에서 만든다. */
public class VermilionBirdModel extends EntityModel<VermilionBirdRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("vermilion_bird"), "main");
    private final ModelPart[] wing = new ModelPart[2], outer = new ModelPart[2];   // 오른쪽, 왼쪽
    private final ModelPart[][] prim = new ModelPart[2][6];
    private final ModelPart body, head, jaw, tail, legR, legL;
    private final ModelPart[] neck, crest, crestB, fan;
    private final ModelPart[][] ribbon = new ModelPart[4][];

    public VermilionBirdModel(ModelPart root) {
        super(root);
        String[] sd = {"r", "l"};
        for (int i = 0; i < 2; i++) {
            this.wing[i] = p("wing_" + sd[i]);
            this.outer[i] = p("outer_" + sd[i]);
            for (int k = 0; k < 6; k++) this.prim[i][k] = p("prim" + k + "_" + sd[i]);
        }
        this.body = p("body");
        this.head = p("head");
        this.jaw = p("jaw");
        this.tail = p("tail");
        this.legR = p("leg_r");
        this.legL = p("leg_l");
        this.neck = Parts.chain(root, VermilionBirdGeo.PATHS, "neck");
        this.crest = Parts.chain(root, VermilionBirdGeo.PATHS, "crest");
        this.crestB = Parts.chain(root, VermilionBirdGeo.PATHS, "crestb");
        this.fan = Parts.chain(root, VermilionBirdGeo.PATHS, "fan");
        for (int i = 0; i < 4; i++) this.ribbon[i] = Parts.chain(root, VermilionBirdGeo.PATHS, "ribbon" + i + "_");
    }

    /** 날개 한 쌍. up·outer 양수 = 끝이 위로, sweep = 뒤로 젖힘, fold 0→1 = 몸에 접는다. */
    private void wings(float up, float outer, float sweep, float tip, float fold) {
        for (int i = 0; i < 2; i++) {
            float sd = i == 0 ? 1.0f : -1.0f;
            this.wing[i].zRot = sd * up * (1 - fold);
            this.wing[i].yRot = sd * Mth.lerp(fold, sweep, 1.5f);
            this.wing[i].xRot = -1.45f * fold;
            this.outer[i].zRot = sd * outer * (1 - fold);
            this.outer[i].yRot = sd * Mth.lerp(fold, sweep * 0.4f, 0.12f);
            this.outer[i].xScale = 1.0f - 0.38f * fold;
            for (int k = 0; k < 6; k++) {
                this.prim[i][k].zRot += sd * (tip + k * 0.025f) * (1 - fold);
                this.prim[i][k].yRot *= 1.0f - 0.55f * fold;
            }
        }
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), VermilionBirdGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return VermilionBirdGeo.layer();
    }

    @Override
    public void setupAnim(VermilionBirdRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float age = s.stateAge, speed = s.scattering ? 0.6f : 0.22f;
        float flap = Mth.sin(t * speed), lag = Mth.sin(t * speed - 0.8f), lag2 = Mth.sin(t * speed - 1.5f);
        float inner = s.scattering ? 0.9f + flap * 0.25f : 0.15f + flap * 0.55f, outer = s.scattering ? -0.3f + lag * 0.3f : lag * 0.4f;
        float yaw = Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD, open = 0.0f, sweep = 0.0f, legs = 0.0f, fanOut = 0.0f, stream = 0.0f, crest = 0.0f;
        this.body.y += s.perched ? 0.0f : -flap * 0.5f;
        this.neck[0].xRot += Mth.sin(t * 0.08f) * 0.06f;
        for (int i = 0; i < 3; i++) this.neck[i].yRot += yaw * 0.2f;
        this.head.yRot += yaw * 0.3f;
        if (!s.perched) switch (s.bossState) {
            case VermilionBirdEntity.BREATH -> {      // 목을 뒤로 S자로 당겼다가 곧게 뻗어 뿜는다
                float in = BossPose.ease(age / 16.0f), o = BossPose.ease((age - 20.0f) / 5.0f);
                this.neck[0].xRot += -0.45f * in * (1 - o) + 0.35f * o;
                this.neck[1].xRot += -0.35f * in * (1 - o) + 0.25f * o;
                this.neck[2].xRot += 0.35f * in * (1 - o) - 0.45f * o;
                this.head.xRot += 0.35f * in * (1 - o);
                open = 0.2f * in + 0.5f * o;
                crest = 0.5f * in;
                fanOut = 0.5f * in;
            }
            case VermilionBirdEntity.DIVE -> {        // 발톱을 앞으로 내밀고 날개를 뒤로 젖혀 내리꽂는다
                float up = BossPose.ease(age / 20.0f) * (1.0f - BossPose.ease((age - 30.0f) / 4.0f)), go = BossPose.ease((age - 30.0f) / 5.0f);
                this.body.xRot += -0.45f * up + 0.5f * go;
                this.neck[0].xRot += 0.35f * go;
                this.neck[2].xRot -= 0.35f * go;
                this.head.xRot += 0.3f * up - 0.3f * go;
                sweep = 0.75f * go;
                legs = -1.5f * up - 1.7f * go;
                open = 0.5f * go;
                stream = -0.12f * go;
            }
            case VermilionBirdEntity.METEOR, VermilionBirdEntity.FEATHERS -> {   // 몸을 세워 꼬리를 펼치고 운다
                float k = BossPose.ease(age / 10.0f) * (1.0f - BossPose.ease((age - 48.0f) / 10.0f));
                this.body.xRot -= 0.4f * k;
                this.head.xRot -= (s.bossState == VermilionBirdEntity.METEOR ? 0.65f : 0.2f) * k;
                open = 0.45f * k;
                fanOut = k;
                crest = k;
                stream = 0.1f * k;
                legs = -0.6f * k;
            }
            default -> {
                if (s.attacking) open = 0.45f;
            }
        }
        this.wings(inner, outer, sweep, lag2 * 0.25f, s.perched ? 1.0f : 0.0f);
        this.jaw.xRot += open;
        for (int i = 0; i < this.crest.length; i++) {
            this.crest[i].xRot += Mth.sin(t * 0.2f + i) * 0.06f + 0.55f * crest;
            this.crestB[i].xRot += Mth.sin(t * 0.2f + i - 0.8f) * 0.1f - 0.3f * crest;
        }
        this.tail.xRot += Mth.sin(t * 0.1f) * 0.05f - (s.perched ? 0.25f : 0.0f) + 0.35f * fanOut;
        for (int i = 0; i < this.fan.length; i++) {
            this.fan[i].yRot *= 1.0f + 1.1f * fanOut;
            this.fan[i].xRot += Math.abs(i - 3) * 0.05f * fanOut + Mth.sin(t * 0.12f + i * 0.5f) * 0.03f;
        }
        for (int j = 0; j < 4; j++) for (int i = 0; i < 3; i++) {
            float ph = t * (s.perched ? 0.08f : 0.15f) - i * 0.9f + j * 1.6f;
            this.ribbon[j][i].xRot += Mth.sin(ph) * (s.perched ? 0.06f : 0.12f) + stream + (s.perched ? -0.17f : 0.0f);
            this.ribbon[j][i].yRot += Mth.sin(ph * 0.7f) * 0.06f + this.ribbon[j][i].yRot * 0.6f * fanOut;
        }
        float leg = s.perched ? -0.9f : Mth.sin(t * 0.1f) * 0.05f + legs;
        this.legR.xRot += leg;
        this.legL.xRot += leg;
    }
}
