package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.PoludnitsaRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 폴루드니차 모델 (텍스처 128x64): 흰 긴 머리, 꽃 화관, 발끝까지 끌리는 찢어진 흰 신부 드레스, 오른손에 낫.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class PoludnitsaModel extends EntityModel<PoludnitsaRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("poludnitsa"), "main");

    private final ModelPart head, hairBack, skirt, rightArm, leftArm;

    public PoludnitsaModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.hairBack = this.head.getChild("hair_back");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(0, 16).addBox(-4.5f, -8.5f, -4.5f, 9.0f, 9.0f, 9.0f)      // 흰 머리
                        .texOffs(32, 0).addBox(-5.0f, -9.5f, -5.0f, 10.0f, 2.0f, 10.0f),   // 꽃 화관
                PartPose.ZERO);
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(36, 16).addBox(-4.5f, 0.0f, 0.0f, 9.0f, 16.0f, 1.0f),
                PartPose.offset(0.0f, -1.0f, 3.6f));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 34).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(24, 34).addBox(-5.5f, 0.0f, -3.5f, 11.0f, 13.0f, 7.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        PartDefinition right = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(60, 16).addBox(-1.5f, -2.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(-5.5f, 2.0f, 0.0f));
        right.addOrReplaceChild("sickle",
                CubeListBuilder.create()
                        .texOffs(72, 16).addBox(-0.5f, -0.5f, -9.0f, 1.0f, 1.0f, 10.0f)    // 자루
                        .texOffs(92, 16).addBox(-0.5f, -6.0f, -15.0f, 1.0f, 6.0f, 6.0f),   // 초승달 날
                PartPose.offset(0.0f, 10.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(60, 16).mirror().addBox(-1.5f, -2.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(5.5f, 2.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PoludnitsaRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos, speed = Math.min(state.walkAnimationSpeed, 1.0f);
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.1f;
        this.head.zRot = Mth.sin(t * 0.04f) * 0.06f;
        this.hairBack.xRot = 0.1f + Mth.sin(t * 0.1f) * 0.08f + speed * 0.3f;   // 바람에 날리는 머리
        this.skirt.xRot = Mth.cos(pos * 0.6f) * 0.12f * speed + Mth.sin(t * 0.07f) * 0.03f;
        this.skirt.zRot = Mth.sin(t * 0.05f) * 0.03f;
        this.leftArm.xRot = -Mth.cos(pos * 0.6f) * 0.5f * speed;
        this.leftArm.zRot = -0.08f;
        // 낫은 늘 앞으로 겨누듯 들고, 휘두를 때 크게 반원을 그린다
        this.rightArm.xRot = -0.35f + Mth.cos(pos * 0.6f) * 0.3f * speed;
        this.rightArm.yRot = 0.0f;
        this.rightArm.zRot = 0.08f;
        float a = state.attackTime;
        if (a > 0.0f) {
            float swing = Mth.sin(a * Mth.PI);
            this.rightArm.xRot = -1.9f * swing - 0.35f;
            this.rightArm.yRot = -0.9f + 1.8f * a;   // 오른쪽에서 왼쪽으로 쓸어 벤다
        }
    }
}
