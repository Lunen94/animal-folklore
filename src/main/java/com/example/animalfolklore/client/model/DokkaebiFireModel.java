package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.DokkaebiFireGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.renderer.DokkaebiFireRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 도깨비불 (2026-12-27 새 모델): 불덩이에 어른거리는 도깨비 얼굴, 뿔 같은 두 불꽃, 옆과 뒤를 감싼 푸른 불길, 둘레를 도는 작은 불씨 셋. 렌더러가 1/3배로 줄인다. 모양은 tools/boss3d/early3.py. */
public class DokkaebiFireModel extends EntityModel<DokkaebiFireRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("dokkaebi_fire"), "main");
    private final ModelPart core, shell, orbit;
    private final ModelPart[] lick, lap, spark, horn;

    public DokkaebiFireModel(ModelPart root) {
        super(root);
        this.core = p("core");
        this.shell = p("shell");
        this.orbit = p("orbit");
        this.lick = chain("lick");
        this.lap = chain("lap");
        this.spark = chain("spark");
        this.horn = pair("hornf_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), DokkaebiFireGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), DokkaebiFireGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return new ModelPart[]{p(name + "r"), p(name + "l")};
    }

    public static LayerDefinition createBodyLayer() {
        return DokkaebiFireGeo.layer();
    }

    @Override
    public void setupAnim(DokkaebiFireRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, speed = Math.min(1.0f, s.walkAnimationSpeed * 1.5f), float_ = Mth.sin(t * 0.13f) * 2.6f, tilt = 0.25f * speed;
        for (ModelPart q : new ModelPart[]{this.core, this.shell, this.orbit}) q.y += float_;   // 둥실둥실
        float yaw = s.yRot * Mth.DEG_TO_RAD * 0.8f + 0.12f * Mth.sin(t * 0.05f), roll = 0.1f * Mth.sin(t * 0.09f);
        this.core.yRot += yaw;
        this.core.zRot += roll;
        this.core.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f + tilt;
        this.shell.yRot += yaw;
        this.shell.zRot += roll;
        this.shell.xRot += tilt;
        float pulse = 1.0f + 0.04f * Mth.sin(t * 0.4f);
        this.core.xScale = this.core.zScale = pulse;
        for (int i = 0; i < this.lick.length; i++) {
            this.lick[i].yScale = 1.0f + 0.16f * Mth.sin(t * 0.45f + i * 1.7f) + 0.06f * Mth.sin(t * 1.3f + i * 2.9f);
            this.lick[i].xRot += 0.07f * Mth.sin(t * 0.3f + i * 1.1f);
        }
        for (int i = 0; i < this.lap.length; i++) {
            this.lap[i].yScale = 1.0f + 0.2f * Mth.sin(t * 0.5f + i * 2.1f);
            this.lap[i].xRot += 0.12f * Mth.sin(t * 0.27f + i) - 0.35f * speed;
            this.lap[i].zRot += 0.1f * Mth.sin(t * 0.33f + i * 1.8f);
        }
        for (int i = 0; i < 2; i++) this.horn[i].yScale = 1.0f + 0.15f * Mth.sin(t * 0.6f + i * 1.5f);
        this.orbit.yRot += t * 0.09f;
        for (int i = 0; i < this.spark.length; i++) {
            this.spark[i].y += 2.2f * Mth.sin(t * 0.11f + i * 2.1f);
            this.spark[i].yRot -= t * 0.09f;
            this.spark[i].yScale = 1.0f + 0.2f * Mth.sin(t * 0.7f + i * 2.4f);
        }
    }
}
