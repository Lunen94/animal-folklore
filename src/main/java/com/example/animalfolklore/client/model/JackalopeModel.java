package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.JackalopeRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 잭알로프 모델 (텍스처 64x32): 갈색 산토끼 몸, 긴 귀, 귀 사이로 가지 친 사슴뿔 한 쌍. */
public class JackalopeModel extends EntityModel<JackalopeRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jackalope"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightFront;
    private final ModelPart leftFront;
    private final ModelPart rightHind;
    private final ModelPart leftHind;

    public JackalopeModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        this.rightFront = root.getChild("right_front_leg");
        this.leftFront = root.getChild("left_front_leg");
        this.rightHind = root.getChild("right_hind_leg");
        this.leftHind = root.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -2.5f, -4.0f, 5.0f, 5.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 19.0f, 0.5f, -0.15f, 0.0f, 0.0f));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(14, 13).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, -1.5f, 4.0f));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(26, 0).addBox(-2.0f, -3.0f, -4.0f, 4.0f, 4.0f, 5.0f),
                PartPose.offset(0.0f, 17.0f, -3.5f));
        for (int side = -1; side <= 1; side += 2) {
            boolean right = side < 0;
            CubeListBuilder ear = CubeListBuilder.create().texOffs(44, 0);
            CubeListBuilder beam = CubeListBuilder.create().texOffs(50, 0);
            CubeListBuilder tine = CubeListBuilder.create().texOffs(54, 0);
            if (!right) {
                ear.mirror();
                beam.mirror();
                tine.mirror();
            }
            head.addOrReplaceChild(right ? "right_ear" : "left_ear",
                    ear.addBox(-0.5f, -4.0f, -1.0f, 1.0f, 4.0f, 2.0f),
                    PartPose.offsetAndRotation(side * 1.6f, -3.0f, 0.5f, 0.5f, 0.0f, side * 0.25f));
            // 뿔: 귀 앞쪽에서 솟아 밖·뒤로 휘고, 가지가 둘
            PartDefinition antler = head.addOrReplaceChild(right ? "right_antler" : "left_antler",
                    beam.addBox(-0.5f, -5.0f, -0.5f, 1.0f, 5.0f, 1.0f),
                    PartPose.offsetAndRotation(side * 0.9f, -3.0f, -1.5f, 0.35f, 0.0f, side * 0.35f));
            antler.addOrReplaceChild("tine_low",
                    tine.addBox(-0.5f, -0.5f, -2.0f, 1.0f, 1.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -2.0f, 0.0f, -0.4f, 0.0f, 0.0f));
            antler.addOrReplaceChild("tine_high",
                    tine.addBox(-0.5f, -0.5f, -2.0f, 1.0f, 1.0f, 2.0f),
                    PartPose.offsetAndRotation(0.0f, -4.5f, 0.0f, -0.7f, side * 0.4f, 0.0f));
        }
        for (int side = -1; side <= 1; side += 2) {
            root.addOrReplaceChild(side < 0 ? "right_front_leg" : "left_front_leg",
                    CubeListBuilder.create().texOffs(0, 13).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                    PartPose.offset(side * 1.3f, 21.0f, -2.5f));
            root.addOrReplaceChild(side < 0 ? "right_hind_leg" : "left_hind_leg",
                    CubeListBuilder.create().texOffs(4, 13).addBox(-1.0f, 0.0f, -1.5f, 2.0f, 3.0f, 3.0f),
                    PartPose.offset(side * 1.8f, 21.0f, 2.5f));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(JackalopeRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float pos = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float hop = Math.abs(Mth.sin(pos * 0.6f)) * speed;      // 깡충깡충
        this.body.y = 19.0f - hop * 2.0f;
        this.head.y = 17.0f - hop * 2.0f;
        this.rightHind.xRot = Mth.cos(pos * 0.6f) * 1.2f * speed;
        this.leftHind.xRot = this.rightHind.xRot;
        this.rightFront.xRot = -this.rightHind.xRot * 0.8f;
        this.leftFront.xRot = this.rightFront.xRot;
        this.rightEar.xRot = 0.5f + Mth.sin(t * 0.1f) * 0.05f + hop * 0.4f;
        this.leftEar.xRot = this.rightEar.xRot;
        if (state.charging) {
            // 뿔을 앞세워 고개를 숙이고, 귀를 납작하게 젖힌다
            this.head.xRot = 0.7f;
            this.head.z = -4.5f;
            this.rightEar.xRot = 1.2f;
            this.leftEar.xRot = 1.2f;
            this.body.xRot = 0.05f;
            this.rightFront.xRot = -0.6f;
            this.leftFront.xRot = -0.6f;
            this.rightHind.xRot = 0.6f;
            this.leftHind.xRot = 0.6f;
        }
    }
}
