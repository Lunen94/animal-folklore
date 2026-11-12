package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.FireRatRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 화서 모델 (텍스처 64x32): 붉은 털 쥐, 등에 솟은 불꽃 털 셋, 위로 말린 꼬리 끝에 불꽃. */
public class FireRatModel extends EntityModel<FireRatRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fire_rat"), "main");

    private final ModelPart body, head, tail1, tail2, flame;
    private final ModelPart[] spikes = new ModelPart[3];
    private final ModelPart rightFront, leftFront, rightHind, leftHind;

    public FireRatModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.flame = this.tail2.getChild("flame");
        for (int i = 0; i < 3; i++) {
            this.spikes[i] = this.body.getChild("spike_" + i);
        }
        this.rightFront = root.getChild("right_front_leg");
        this.leftFront = root.getChild("left_front_leg");
        this.rightHind = root.getChild("right_hind_leg");
        this.leftHind = root.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -1.5f, -3.5f, 4.0f, 3.0f, 7.0f),
                PartPose.offset(0.0f, 20.5f, 0.0f));
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("spike_" + i,
                    CubeListBuilder.create().texOffs(26, 10).addBox(-0.5f, -3.0f, -1.0f, 1.0f, 3.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -1.5f, -2.0f + i * 2.0f, 0.4f, 0.0f, 0.0f));
        }
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(0, 10).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -0.5f, 3.5f, 0.15f, 0.0f, 0.0f));
        PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create().texOffs(0, 10).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.5f, 0.4f, 0.0f, 0.0f));
        tail2.addOrReplaceChild("flame",
                CubeListBuilder.create().texOffs(14, 10).addBox(-1.0f, -3.0f, -1.0f, 2.0f, 3.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 6.0f));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(22, 0).addBox(-1.5f, -1.5f, -4.0f, 3.0f, 3.0f, 4.0f)
                        .texOffs(36, 0).addBox(-1.0f, -0.5f, -6.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 20.0f, -3.5f));
        for (int side = -1; side <= 1; side += 2) {
            CubeListBuilder ear = CubeListBuilder.create().texOffs(44, 0);
            if (side > 0) {
                ear.mirror();
            }
            head.addOrReplaceChild(side < 0 ? "right_ear" : "left_ear",
                    ear.addBox(-1.0f, -2.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                    PartPose.offsetAndRotation(side * 1.3f, -1.5f, -1.5f, 0.0f, 0.0f, side * 0.3f));
            root.addOrReplaceChild(side < 0 ? "right_front_leg" : "left_front_leg",
                    CubeListBuilder.create().texOffs(22, 10).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                    PartPose.offset(side * 1.4f, 22.0f, -2.5f));
            root.addOrReplaceChild(side < 0 ? "right_hind_leg" : "left_hind_leg",
                    CubeListBuilder.create().texOffs(22, 10).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                    PartPose.offset(side * 1.4f, 22.0f, 2.5f));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FireRatRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD + Mth.sin(t * 0.6f) * 0.03f;   // 코를 킁킁
        float swing = Mth.cos(pos * 1.2f) * 1.1f * speed;
        this.rightFront.xRot = swing;
        this.leftHind.xRot = swing;
        this.leftFront.xRot = -swing;
        this.rightHind.xRot = -swing;
        this.body.y = 20.5f - Math.abs(Mth.sin(pos * 1.2f)) * speed * 0.6f;
        this.tail1.yRot = Mth.sin(t * 0.25f) * 0.3f;
        this.tail1.xRot = (state.fleeing ? 0.5f : 0.15f) + Mth.sin(t * 0.2f) * 0.08f;
        this.tail2.xRot = 0.4f + Mth.sin(t * 0.2f + 1.0f) * 0.1f;
        float flick = 1.0f + Mth.sin(t * 0.9f) * 0.15f;
        float big = state.fleeing ? 1.6f : 1.0f;
        this.flame.xScale = flick * big;
        this.flame.yScale = (2.0f - flick) * big;
        this.flame.zScale = flick * big;
        for (int i = 0; i < 3; i++) {
            this.spikes[i].yScale = 1.0f + Mth.sin(t * 0.7f + i * 2.1f) * 0.2f;
        }
    }
}
