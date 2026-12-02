package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.BulgasariRenderState;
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
 * 불가사리 모델 (텍스처 128x64): 곰의 몸, 코끼리 코(세 마디), 작은 엄니, 범 무늬 다리, 소 꼬리,
 * 등을 따라 솟은 쇠바늘. 먹을 때는 고개를 숙이고 코를 말아 올린다.
 */
public class BulgasariModel extends EntityModel<BulgasariRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("bulgasari"), "main");

    private final ModelPart head;
    private final ModelPart trunk1;
    private final ModelPart trunk2;
    private final ModelPart trunk3;
    private final ModelPart tail;
    private final ModelPart[] legs = new ModelPart[4];

    public BulgasariModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.trunk1 = this.head.getChild("trunk1");
        this.trunk2 = this.trunk1.getChild("trunk2");
        this.trunk3 = this.trunk2.getChild("trunk3");
        this.tail = root.getChild("body").getChild("tail");
        String[] names = {"right_front_leg", "left_front_leg", "right_hind_leg", "left_hind_leg"};
        for (int i = 0; i < 4; i++) {
            this.legs[i] = root.getChild(names[i]);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -8.0f, 10.0f, 9.0f, 16.0f),
                PartPose.offset(0.0f, 11.0f, 2.0f));
        // 등의 쇠바늘 두 줄
        for (int i = 0; i < 5; i++) {
            for (int side = -1; side <= 1; side += 2) {
                body.addOrReplaceChild("spike_" + i + "_" + (side < 0 ? "r" : "l"),
                        CubeListBuilder.create().texOffs(24, 25).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                        PartPose.offsetAndRotation(side * 2.0f, -5.0f, -6.0f + i * 3.0f, 0.35f, 0.0f, side * 0.3f));
            }
        }
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(16, 25).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 8.0f, 0.4f, 0.0f, 0.0f));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(52, 0).addBox(-4.0f, -4.0f, -7.0f, 8.0f, 7.0f, 7.0f)
                        .texOffs(110, 0).addBox(-3.5f, 1.0f, -8.0f, 1.0f, 1.0f, 3.0f)              // 엄니
                        .texOffs(110, 0).mirror().addBox(2.5f, 1.0f, -8.0f, 1.0f, 1.0f, 3.0f),
                PartPose.offset(0.0f, 9.0f, -6.0f));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(118, 0).addBox(-1.0f, -2.0f, -1.5f, 1.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(-4.0f, -2.0f, -3.0f, 0.0f, -0.5f, -0.3f));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(118, 0).mirror().addBox(0.0f, -2.0f, -1.5f, 1.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(4.0f, -2.0f, -3.0f, 0.0f, 0.5f, 0.3f));
        PartDefinition trunk1 = head.addOrReplaceChild("trunk1",
                CubeListBuilder.create().texOffs(82, 0).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -7.0f, 0.15f, 0.0f, 0.0f));
        PartDefinition trunk2 = trunk1.addOrReplaceChild("trunk2",
                CubeListBuilder.create().texOffs(94, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.15f, 0.0f, 0.0f));
        trunk2.addOrReplaceChild("trunk3",
                CubeListBuilder.create().texOffs(102, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 4.0f, 0.0f, 0.2f, 0.0f, 0.0f));
        float[][] at = {{-2.9f, -3.5f}, {2.9f, -3.5f}, {-2.9f, 7.5f}, {2.9f, 7.5f}};   // 몸 옆면과 겹치지 않게
        String[] names = {"right_front_leg", "left_front_leg", "right_hind_leg", "left_hind_leg"};
        for (int i = 0; i < 4; i++) {
            CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 25);
            if (at[i][0] > 0) {
                leg.mirror();
            }
            root.addOrReplaceChild(names[i], leg.addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                    PartPose.offset(at[i][0], 15.0f, at[i][1]));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BulgasariRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6f) * 1.1f * speed;     // 묵직한 네 발 걸음
        this.legs[0].xRot = swing;
        this.legs[3].xRot = swing;
        this.legs[1].xRot = -swing;
        this.legs[2].xRot = -swing;
        // 코는 늘 살랑살랑
        float sway = Mth.sin(t * 0.08f) * 0.15f;
        this.trunk1.xRot = 0.15f + sway;
        this.trunk2.xRot = 0.15f + sway;
        this.trunk3.xRot = 0.2f + sway;
        this.tail.zRot = Mth.sin(t * 0.1f) * 0.2f;
        // 먹기: 고개를 숙이고 코를 말아 입으로 가져간다
        if (state.eating > 0.0f) {
            this.head.xRot += state.eating * 0.6f;
            this.trunk1.xRot = 0.15f - state.eating * 0.6f;
            this.trunk2.xRot = 0.15f - state.eating * 0.9f;
            this.trunk3.xRot = 0.2f - state.eating * 1.0f;
            this.head.y = 9.0f + Mth.sin(t * 1.2f) * state.eating * 0.6f;   // 와작와작
        }
        // 들이받기: 고개를 쳐든다
        float ram = Mth.sin(state.attackProgress * Mth.PI);
        this.head.xRot -= ram * 0.7f;
    }
}
