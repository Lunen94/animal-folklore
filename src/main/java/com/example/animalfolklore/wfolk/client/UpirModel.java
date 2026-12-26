package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.UpirGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 우피르 (2026-12-27 새 모델): 창백한 얼굴과 송곳니, 깃을 세운 찢긴 외투, 세 마디 박쥐 날개. 평소엔 날개를 접고, 활강할 때 활짝 편다. 모양은 tools/boss3d/early.py. */
public class UpirModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("upir"), "main");
    private final Human h;
    private final ModelPart jaw, medal, coatR, coatL;
    private final ModelPart[] hair, right, left;

    public UpirModel(ModelPart root) {
        super(root);
        this.h = new Human(root, UpirGeo.PATHS, null);
        this.jaw = p("jaw");
        this.medal = p("medal");
        this.coatR = p("coat_r");
        this.coatL = p("coat_l");
        this.hair = Parts.chain(root, UpirGeo.PATHS, "hairb");
        this.right = new ModelPart[]{p("wing_r"), p("wing1_r"), p("wing2_r")};
        this.left = new ModelPart[]{p("wing_l"), p("wing1_l"), p("wing2_l")};
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), UpirGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return UpirGeo.layer();
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f);
        boolean fly = s.airborne && !s.isInWater;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.lean += s.hunting ? 0.24f : 0.05f;
        if (s.hunting) {                              // 두 손톱을 세워 내민다
            Human.set(h.r, -1.05f + 0.05f * breath, 0.35f, 0.0f, -0.65f);
            Human.set(h.l, -0.9f - 0.05f * breath, 0.35f, 0.0f, -0.75f);
        } else {
            Human.set(h.r, -0.15f, 0.2f, 0.0f, -0.45f);
            Human.set(h.l, 0.0f, 0.2f, 0.0f, -0.4f);
        }
        if (!fly) h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.2f, s.hunting ? 0.25f : 0.8f);
        else {                                        // 활강: 몸을 눕히고 다리를 뒤로 모은다
            h.lean += 0.4f;
            h.headX -= 0.35f;
            h.tz[0] = 3.2f;
            h.tz[1] = 2.4f;
            h.lift[0] = 2.6f;
            h.lift[1] = 1.8f;
        }
        float a = s.attackTime, hit = 0.0f;
        if (a > 0.0f) {                               // 움켜잡고 문다
            float up = a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f);
            hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
            Human.set(h.r, Mth.lerp(hit, Mth.lerp(up, h.r[0], -2.2f), -1.35f), 0.6f - 0.7f * hit, 0.0f, h.r[3] * (1.0f - hit) - 0.4f * up);
            Human.set(h.l, Mth.lerp(hit, Mth.lerp(up, h.l[0], -2.0f), -1.3f), 0.6f - 0.7f * hit, 0.0f, h.l[3] * (1.0f - hit) - 0.4f * up);
            h.lean += -0.2f * up + 0.4f * hit;
            h.headX -= 0.25f * hit;
        }
        h.capeLift += fly ? 0.9f : 0.0f;
        h.apply(t);
        this.jaw.xRot += 0.03f * breath + (s.hunting ? 0.18f : 0.0f) + 0.45f * hit;
        this.medal.xRot -= h.lean * 0.5f;
        float open = fly ? 1.0f : s.hunting ? 0.55f + 0.25f * hit : 0.0f, beat = fly ? Mth.sin(t * 0.55f) * 0.35f : (0.03f + 0.05f * open) * Mth.sin(t * 0.09f) + 0.05f * speed * Mth.sin(s.walkAnimationPos * 1.1f);
        wing(this.right, -1.0f, open, beat, fly);
        wing(this.left, 1.0f, open, beat, fly);
        float coat = 0.12f * speed * Mth.cos(s.walkAnimationPos * 0.55f);
        this.coatR.xRot += coat + (fly ? 0.5f : 0.03f * breath);
        this.coatL.xRot += -coat + (fly ? 0.45f : 0.03f * breath);
        for (int i = 0; i < this.hair.length; i++) Human.sway(this.hair[i], t, -i * 0.9f, 0.025f, i == 0 ? Math.max(0.0f, -h.headX * 0.3f) + 0.15f * speed + (fly ? 0.4f : 0.0f) : 0.0f);
    }

    /** open 0 = 등 뒤로 접음, 1 = 활짝. beat = 날갯짓(+ 아래로). side −1 오른쪽, +1 왼쪽. */
    private static void wing(ModelPart[] w, float side, float open, float beat, boolean fly) {
        w[0].yRot += side * (-0.55f + 0.75f * open);
        w[0].zRot += side * (0.45f - 0.6f * open + beat);
        w[1].yRot += side * (-0.75f + 1.05f * open);
        w[2].yRot += side * (-0.7f + 1.0f * open);
        if (fly) w[0].xRot += 0.55f;
        w[1].zRot += side * beat * 0.7f;
        w[2].zRot += side * beat * 0.6f;
    }
}
