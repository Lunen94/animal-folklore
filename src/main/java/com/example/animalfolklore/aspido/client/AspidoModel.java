package com.example.animalfolklore.aspido.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.aspido.AspidochelonEntity;
import com.example.animalfolklore.client.geo.AspidocheloneGeo;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 아스피도켈론의 머리·지느러미발·꼬리 (등딱지는 등에 진 섬 블록이 대신한다). 앞이 -z. 모양은 tools/boss3d 에서 만든다. */
public class AspidoModel extends EntityModel<AspidoRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("aspidochelone"), "main");
    private final ModelPart neck, head, jaw;
    private final ModelPart[] front = new ModelPart[2], frontA = new ModelPart[2], frontB = new ModelPart[2], back = new ModelPart[2], backA = new ModelPart[2], tail;
    private final ModelPart[] moss;

    public AspidoModel(ModelPart root) {
        super(root);
        this.neck = p("neck");
        this.head = p("head");
        this.jaw = p("jaw");
        String[] n = {"r", "l"};
        for (int i = 0; i < 2; i++) {
            this.front[i] = p("front_" + n[i]);
            this.frontA[i] = p("fronta_" + n[i]);
            this.frontB[i] = p("frontb_" + n[i]);
            this.back[i] = p("back_" + n[i]);
            this.backA[i] = p("backa_" + n[i]);
        }
        this.tail = Parts.chain(root, AspidocheloneGeo.PATHS, "tail");
        this.moss = Parts.chain(root, AspidocheloneGeo.PATHS, "moss");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), AspidocheloneGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return AspidocheloneGeo.layer();
    }

    @Override
    public void setupAnim(AspidoRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float age = s.castAge, k = BossPose.ease(age / 10.0f), swim = Mth.sin(t * 0.05f), w1 = Mth.sin(t * 0.05f - 0.7f), w2 = Mth.sin(t * 0.05f - 1.3f);
        float headX = Mth.sin(t * 0.03f) * 0.05f, open = 0.05f + 0.03f * Mth.sin(t * 0.03f), fwd = 0.0f, up = 0.0f, spread = 0.0f;
        switch (s.cast) {
            case AspidochelonEntity.SUCK -> {         // 목을 빼고 바다를 들이켠다
                headX -= 0.12f * k;
                open = 0.95f * k + 0.05f * Mth.sin(t * 0.9f);
                fwd = 5.0f * k;
                spread = 0.3f * k;
            }
            case AspidochelonEntity.BITE -> {         // 움츠렸다가 내밀어 덥석
                float in = BossPose.ease(age / 5.0f), o = BossPose.ease((age - 7.0f) / 2.0f), end = 1.0f - BossPose.ease((age - 12.0f) / 8.0f);
                fwd = (-4.0f * in * (1 - o) + 9.0f * o) * end;
                headX += (-0.3f * in * (1 - o) + 0.1f * o) * end;
                open = 1.05f * in * (1 - o) + 0.06f;
            }
            case AspidochelonEntity.VINES, AspidochelonEntity.COLLAPSE -> {
                headX -= 0.42f * k;
                open = 0.65f * k;
                up = 3.0f * k;
                spread = 0.6f * k;
            }
            case AspidochelonEntity.GEYSER, AspidochelonEntity.FISH -> {   // 머리를 처박았다가 쳐든다
                float in = BossPose.ease(age / 10.0f) * (1.0f - BossPose.ease((age - 16.0f) / 5.0f)), o = BossPose.ease((age - 16.0f) / 5.0f);
                headX += 0.4f * in - 0.3f * o;
                up = -3.0f * in + 3.0f * o;
                open = 0.5f * o;
            }
            default -> { }
        }
        float yaw = Mth.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD;
        this.neck.z -= fwd * 0.5f;
        this.neck.y -= up * 0.5f;
        this.neck.yRot += yaw * 0.25f;
        this.neck.xRot += headX * 0.4f;
        this.head.z -= fwd;
        this.head.y -= up;
        this.head.yRot += yaw * 0.5f;
        this.head.xRot += headX;
        this.jaw.xRot += open;
        for (int i = 0; i < 2; i++) {
            float sd = i == 0 ? 1.0f : -1.0f;
            this.front[i].zRot += sd * (0.12f + swim * 0.32f + spread);
            this.front[i].yRot += sd * (-0.1f + Mth.cos(t * 0.05f) * 0.28f);
            this.front[i].xRot += Mth.cos(t * 0.05f) * 0.2f;
            this.frontA[i].zRot += sd * (w1 * 0.28f);
            this.frontB[i].zRot += sd * (w2 * 0.35f);
            this.back[i].zRot += sd * (0.08f - w1 * 0.2f + spread * 0.5f);
            this.back[i].yRot += sd * (0.35f + w1 * 0.15f);
            this.backA[i].zRot += sd * -w2 * 0.25f;
        }
        for (int i = 0; i < this.tail.length; i++) this.tail[i].yRot += Mth.sin(t * 0.05f - i * 0.6f) * 0.14f;
        for (int i = 0; i < this.moss.length; i++) this.moss[i].xRot += Mth.sin(t * 0.08f + i) * 0.12f - headX - open * 0.6f;
    }
}
