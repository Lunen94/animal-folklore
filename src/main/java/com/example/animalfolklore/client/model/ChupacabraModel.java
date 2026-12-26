package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.ChupacabraRenderState;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.ChupacabraGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 추파카브라 (2026-12-27 새 모델): 갈비가 드러난 마른 몸, 치켜 올라간 커다란 붉은 눈, 긴 송곳니, 캥거루처럼 꺾인 뒷다리, 등줄기의 가시. 사냥할 때 가시가 곤두선다. 모양은 tools/boss3d/early.py. */
public class ChupacabraModel extends EntityModel<ChupacabraRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("chupacabra"), "main");
    private final ModelPart body, chest, neck, head, jaw, earR, earL;
    private final ModelPart[] ridge, tail, arm, fore, hand, thigh, shin, foot, toe;
    private final float bodyY;

    public ChupacabraModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.chest = p("chest");
        this.neck = p("neck");
        this.head = p("head");
        this.jaw = p("jaw");
        this.earR = p("ear_r");
        this.earL = p("ear_l");
        this.ridge = Parts.chain(root, ChupacabraGeo.PATHS, "ridge");
        this.tail = Parts.chain(root, ChupacabraGeo.PATHS, "tail");
        this.arm = pair("arm_");
        this.fore = pair("fore_");
        this.hand = pair("hand_");
        this.thigh = pair("thigh_");
        this.shin = pair("shin_");
        this.foot = pair("foot_");
        this.toe = pair("toe_");
        this.bodyY = this.body.y;
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), ChupacabraGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return ChupacabraGeo.layer();
    }

    @Override
    public void setupAnim(ChupacabraRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, breath = Mth.sin(t * 0.08f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), pos = s.walkAnimationPos * 0.6662f, hunt = s.hunting ? 1.0f : 0.0f;
        float a = s.biteProgress, bite = Mth.sin(a * Mth.PI), pre = Mth.sin(Math.min(1.0f, a * 2.2f) * Mth.PI), lean = 0.12f * hunt + 0.1f * speed;
        this.body.y = this.bodyY + 0.15f * breath - 0.6f * speed * Math.abs(Mth.sin(pos));
        this.body.xRot += lean;
        this.body.zRot += 0.05f * speed * Mth.sin(pos);
        this.chest.xRot += 0.02f * breath + 0.15f * bite;
        this.chest.yRot -= 0.1f * speed * Mth.cos(pos);
        this.neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.4f;
        this.neck.xRot += 0.15f * bite - 0.3f * pre;
        this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.6f;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.8f - lean - 0.25f * bite;
        this.jaw.xRot += 0.04f * breath + 0.18f * hunt + 0.6f * pre;
        float twitch = Mth.sin(t * 0.06f) > 0.96f ? Mth.sin(t * 1.5f) * 0.2f : 0.0f;
        this.earR.zRot += twitch;
        this.earL.zRot -= twitch * 0.6f;
        this.earR.xRot -= 0.4f * hunt;
        this.earL.xRot -= 0.4f * hunt;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0f : 1.0f, ph = pos + i * Mth.PI, c = Mth.cos(ph) * speed, up = Math.max(0.0f, -Mth.sin(ph)) * speed;
            this.thigh[i].xRot += c * 0.75f - up * 0.25f;                  // 디딘 발은 뒤로, 든 발은 접어서 앞으로
            this.shin[i].xRot += up * 0.7f;
            this.foot[i].xRot += -c * 0.35f - up * 0.35f;
            this.toe[i].xRot += -c * 0.4f + up * 0.5f;
            this.arm[i].xRot += -lean - c * 0.3f - 0.35f * hunt - 0.7f * pre + 0.15f * bite;
            this.arm[i].zRot += side * -0.2f * pre;
            this.fore[i].xRot += 0.05f * Mth.sin(t * 0.09f + i) + 0.3f * hunt - 0.1f * bite;
            this.hand[i].xRot += 0.08f * Mth.sin(t * 0.11f + i * 2.0f);
        }
        for (int i = 0; i < this.ridge.length; i++) {                      // 사냥 중: 가시를 곤두세우고 떤다
            this.ridge[i].xRot += (hunt - 1.0f) * (i == 0 ? 0.5f : 0.6f) + (0.03f + 0.03f * hunt) * Mth.sin(t * (0.1f + 0.5f * hunt) - i * 0.7f);
            this.ridge[i].yScale = 1.0f + 0.25f * hunt;
        }
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += (0.1f + 0.05f * i) * Mth.sin(t * 0.08f - i * 0.7f) + 0.08f * speed * Mth.cos(pos - i * 0.5f);
            this.tail[i].xRot += i == 0 ? -lean + 0.15f * hunt : 0.0f;
        }
    }
}
