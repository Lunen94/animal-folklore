package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.FireRatGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.FireRatRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 화서 (2026-12-27 새 모델): 불씨가 비치는 붉은 털의 커다란 쥐. 등줄기의 불꽃 갈기, 누런 앞니, 마디진 긴 꼬리 끝의 불꽃. 렌더러가 0.4배로 줄인다. 모양은 tools/boss3d/early3.py. */
public class FireRatModel extends EntityModel<FireRatRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fire_rat"), "main");
    private final Beast b;
    private final ModelPart body, firen, flame;
    private final ModelPart[] fire, ear;

    public FireRatModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, FireRatGeo.PATHS, FireRatGeo.RIG, "", root);
        this.body = p("body");
        this.firen = p("firen");
        this.flame = p("tflame");
        this.fire = chain("fire");
        this.ear = pair("ear_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), FireRatGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), FireRatGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    public static LayerDefinition createBodyLayer() {
        return FireRatGeo.layer();
    }

    @Override
    public void setupAnim(FireRatRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks, run = s.fleeing ? 1.0f : 0.0f;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.gait(s.walkAnimationPos * 1.6f, s.walkAnimationSpeed, 2.1f, 1.5f);   // 종종걸음
        b.headX += 0.04f * Mth.sin(t * 0.6f);                             // 코를 킁킁
        b.wagSpeed = 0.2f;
        b.wag = 0.2f;
        b.tailCurl += 0.06f + 0.05f * run;
        b.tailX += 0.35f * run;
        b.dy += 0.5f * run;
        b.neckX += 0.15f * run;
        b.open += 0.2f * run;
        b.apply(t);
        float big = s.fleeing ? 1.45f : 1.0f;                             // 놀라면 불길이 커진다
        for (int i = 0; i < this.fire.length; i++) this.fire[i].yScale = big * (1.0f + 0.16f * Mth.sin(t * 0.7f + i * 2.1f) + 0.06f * Mth.sin(t * 1.9f + i));
        this.firen.yScale = big * (1.0f + 0.16f * Mth.sin(t * 0.75f + 4.0f));
        float flick = 0.13f * Mth.sin(t * 0.9f);
        this.flame.xScale = this.flame.zScale = big * (1.0f + flick);
        this.flame.yScale = big * (1.0f - flick);
        this.flame.xRot -= 0.65f + 0.75f * run;                            // 불꽃은 위를 향한다
        float twitch = Mth.sin(t * 0.09f) > 0.94f ? Mth.sin(t * 1.5f) * 0.2f : 0.0f;
        this.ear[0].zRot += twitch;
        this.ear[1].zRot -= twitch * 0.6f;
        this.ear[0].xRot -= 0.4f * run;
        this.ear[1].xRot -= 0.4f * run;
    }
}
