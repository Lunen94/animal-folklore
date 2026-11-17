package com.example.animalfolklore.sea.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 인어·세이렌 공용 모델 (텍스처 64x64): 사람 상반신 + 세 마디 물고기 꼬리 + 꼬리지느러미, 등까지 내려오는 긴 머리.
 * 섰을 때 꼬리 끝이 땅(Y=24)에 닿는다. 렌더러가 0.85배로 줄여 그린다.
 */
public class MerfolkModel extends EntityModel<SeaMobRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("merfolk"), "main");
    private final ModelPart all, head, hairBack, body, rightArm, leftArm, tail1, tail2, tail3, fin;

    public MerfolkModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        this.body = this.all.getChild("body");
        this.head = this.body.getChild("head");
        this.hairBack = this.head.getChild("hair_back");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.fin = this.tail3.getChild("fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = all.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16).addBox(-3.5f, 0, -2, 7, 8, 4), PartPose.offset(0, 2, 0));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                        .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.45f)),
                PartPose.ZERO);
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5f, 0, 0, 9, 14, 1),
                PartPose.offset(0, -6.5f, 3.8f));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.5f, -1, -1.5f, 3, 9, 3),
                PartPose.offset(-5, 1, 0));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.5f, -1, -1.5f, 3, 9, 3),
                PartPose.offset(5, 1, 0));
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 29).addBox(-3, 0, -2, 6, 6, 4), PartPose.offset(0, 8, 0));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(20, 29).addBox(-2.5f, 0, -1.5f, 5, 5, 3), PartPose.offset(0, 6, 0));
        PartDefinition t3 = t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(36, 29).addBox(-1.5f, 0, -1, 3, 3, 2), PartPose.offset(0, 5, 0));
        t3.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(22, 46).addBox(-5, 0, 0, 10, 5, 0), PartPose.offset(0, 2, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SeaMobRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD - (s.singing ? 0.35f : 0) - s.swim * 1.0f;
        this.hairBack.xRot = 0.15f + Mth.sin(t * 0.08f) * 0.08f + s.swim * 0.9f;
        float k = s.swim > 0.1f ? 1.0f : 0.35f;
        this.tail1.xRot = Mth.sin(t * 0.25f) * 0.22f * k;
        this.tail2.xRot = Mth.sin(t * 0.25f - 0.8f) * 0.32f * k;
        this.tail3.xRot = Mth.sin(t * 0.25f - 1.6f) * 0.42f * k;
        this.fin.xRot = 1.2f + Mth.sin(t * 0.25f - 2.2f) * 0.4f * k;
        this.all.y = 0;
        if (s.sitting) {
            // 바위에 걸터앉음: 꼬리를 앞으로 뻗고 몸을 낮춘다
            this.all.y = 10;
            this.tail1.xRot = -1.35f;
            this.tail2.xRot = 0.25f + Mth.sin(t * 0.05f) * 0.05f;
            this.tail3.xRot = 0.35f + Mth.sin(t * 0.07f) * 0.15f;
        }
        // 팔
        this.rightArm.xRot = Mth.sin(t * 0.06f) * 0.05f;
        this.leftArm.xRot = -Mth.sin(t * 0.06f) * 0.05f;
        this.rightArm.zRot = 0.12f;
        this.leftArm.zRot = -0.12f;
        if (s.swim > 0.1f) {
            this.rightArm.xRot = 2.8f * s.swim;
            this.leftArm.xRot = 2.8f * s.swim;
            this.rightArm.zRot = 0.35f;
            this.leftArm.zRot = -0.35f;
        }
        if (s.singing) {
            this.rightArm.xRot = -0.6f; this.rightArm.zRot = 0.6f + Mth.sin(t * 0.1f) * 0.1f;
            this.leftArm.xRot = -0.6f; this.leftArm.zRot = -0.6f - Mth.sin(t * 0.1f) * 0.1f;
        }
        if (s.dashing || s.attackTime > 0) {
            float a = s.dashing ? 1.0f : Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -2.2f * a; this.leftArm.xRot = -2.2f * a;
            this.rightArm.zRot = 0.2f; this.leftArm.zRot = -0.2f;
        }
    }
}
