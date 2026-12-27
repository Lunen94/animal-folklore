package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** fire_rat (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class FireRatGeo {
    private FireRatGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;neck=body/neck;head=body/neck/head;jaw=body/neck/head/jaw;eye_r=body/neck/head/eye_r;whisk_r=body/neck/head/whisk_r;ear_r=body/neck/head/ear_r;eye_l=body/neck/head/eye_l;whisk_l=body/neck/head/whisk_l;ear_l=body/neck/head/ear_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;fire0=body/fire0;fire1=body/fire1;fire2=body/fire2;firen=body/neck/firen;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5;tflame=body/tail0/tail1/tail2/tail3/tail4/tail5/tflame";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.5f, -0.4f, 1.8f, 0.4f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(29, 0).addBox(-3.3f, -3.4f, -6.0f, 6.6f, 6.8f, 5.4f).texOffs(0, 0).addBox(-3.9f, -4.0f, -1.2f, 7.8f, 7.8f, 6.6f).texOffs(223, 0).addBox(-3.2f, -3.2f, 5.0f, 6.4f, 6.2f, 1.8f),
                PartPose.offset(0.0f, 16.4f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(185, 0).addBox(-2.8f, -2.6f, -2.4f, 5.6f, 5.6f, 3.4f).texOffs(0, 15).addBox(-3.3f, -2.8f, -1.0f, 6.6f, 6.2f, 1.6f),
                PartPose.offsetAndRotation(0.0f, -0.8f, -5.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(136, 0).addBox(-2.5f, -2.6f, -4.0f, 5.0f, 4.8f, 4.4f).texOffs(46, 15).addBox(-1.7f, -1.4f, -6.4f, 3.4f, 3.2f, 3.0f).texOffs(0, 23).addBox(-1.05f, -0.8f, -7.8f, 2.1f, 2.3f, 1.8f).texOffs(152, 23).addBox(-0.6f, -0.9f, -8.2f, 1.2f, 1.0f, 0.7f).texOffs(118, 23).addBox(-0.7f, 1.4f, -7.5f, 1.4f, 1.7f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -2.0f, 0.1f, 0.0f, 0.0f));
        p2.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(136, 15).addBox(-1.1f, 0.0f, -3.0f, 2.2f, 1.0f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, -3.4f, 0.04f, 0.0f, 0.0f));
        p2.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(28, 23).addBox(-0.75f, -0.7f, -0.5f, 1.5f, 1.4f, 0.9f),
                PartPose.offsetAndRotation(-2.1f, -0.9f, -3.7f, 0.0f, 0.5f, 0.0f));
        p2.addOrReplaceChild("whisk_r", CubeListBuilder.create().texOffs(122, 23).addBox(-4.0f, -0.9f, 0.0f, 4.0f, 2.0f, 0.0f),
                PartPose.offsetAndRotation(-1.2f, 0.4f, -6.6f, 0.0f, 0.4f, 0.0f));
        p2.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(222, 15).addBox(-1.8f, -3.4f, -0.35f, 3.6f, 3.8f, 0.7f).texOffs(16, 23).addBox(-1.3f, -2.9f, -0.5f, 2.6f, 3.0f, 0.3f).texOffs(138, 23).addBox(-1.4f, -3.9f, -0.3f, 2.8f, 0.7f, 0.6f),
                PartPose.offsetAndRotation(-2.0f, -2.0f, -0.8f, -0.15f, 0.35f, -0.45f));
        p2.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(33, 23).addBox(-0.75f, -0.7f, -0.5f, 1.5f, 1.4f, 0.9f),
                PartPose.offsetAndRotation(2.1f, -0.9f, -3.7f, 0.0f, -0.5f, 0.0f));
        p2.addOrReplaceChild("whisk_l", CubeListBuilder.create().texOffs(130, 23).addBox(0.0f, -0.9f, 0.0f, 4.0f, 2.0f, 0.0f),
                PartPose.offsetAndRotation(1.2f, 0.4f, -6.6f, 0.0f, -0.4f, 0.0f));
        p2.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(231, 15).addBox(-1.8f, -3.4f, -0.35f, 3.6f, 3.8f, 0.7f).texOffs(22, 23).addBox(-1.3f, -2.9f, -0.5f, 2.6f, 3.0f, 0.3f).texOffs(145, 23).addBox(-1.4f, -3.9f, -0.3f, 2.8f, 0.7f, 0.6f),
                PartPose.offsetAndRotation(2.0f, -2.0f, -0.8f, -0.15f, -0.35f, 0.45f));
        PartDefinition p10 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(17, 15).addBox(-1.2f, -1.8f, -1.4f, 2.4f, 5.0f, 2.8f),
                PartPose.offset(-2.2f, 17.6f, -4.4f));
        PartDefinition p11 = p10.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(112, 15).addBox(-0.65f, -0.6f, -0.7f, 1.3f, 3.7f, 1.4f),
                PartPose.offset(0.0f, 2.9f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(148, 15).addBox(-0.95f, 0.4f, -2.4f, 1.9f, 1.1f, 3.4f).texOffs(38, 23).addBox(-0.6f, -0.4f, -0.6f, 1.2f, 1.5f, 1.2f),
                PartPose.offset(0.0f, 2.7f, 0.0f));
        p12.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(43, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(-0.62f, 1.0f, -2.3f, 0.2f, 0.2f, 0.0f));
        p12.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(48, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -2.3f, 0.2f, -0.0f, 0.0f));
        p12.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(53, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.62f, 1.0f, -2.3f, 0.2f, -0.2f, 0.0f));
        PartDefinition p16 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(28, 15).addBox(-1.2f, -1.8f, -1.4f, 2.4f, 5.0f, 2.8f),
                PartPose.offset(2.2f, 17.6f, -4.4f));
        PartDefinition p17 = p16.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(118, 15).addBox(-0.65f, -0.6f, -0.7f, 1.3f, 3.7f, 1.4f),
                PartPose.offset(0.0f, 2.9f, 0.0f));
        PartDefinition p18 = p17.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(159, 15).addBox(-0.95f, 0.4f, -2.4f, 1.9f, 1.1f, 3.4f).texOffs(58, 23).addBox(-0.6f, -0.4f, -0.6f, 1.2f, 1.5f, 1.2f),
                PartPose.offset(0.0f, 2.7f, 0.0f));
        p18.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(63, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(-0.62f, 1.0f, -2.3f, 0.2f, 0.2f, 0.0f));
        p18.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(68, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -2.3f, 0.2f, -0.0f, 0.0f));
        p18.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(73, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.62f, 1.0f, -2.3f, 0.2f, -0.2f, 0.0f));
        PartDefinition p22 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(64, 0).addBox(-1.5f, -2.8f, -2.4f, 3.0f, 6.0f, 5.0f),
                PartPose.offset(-2.6f, 17.0f, 4.4f));
        PartDefinition p23 = p22.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(124, 15).addBox(-0.65f, -0.6f, -0.7f, 1.3f, 4.0f, 1.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(170, 15).addBox(-0.95f, 0.7f, -2.4f, 1.9f, 1.1f, 3.4f).texOffs(78, 23).addBox(-0.6f, -0.4f, -0.6f, 1.2f, 1.8f, 1.2f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        p24.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(83, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(-0.62f, 1.3f, -2.3f, 0.2f, 0.2f, 0.0f));
        p24.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(88, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -2.3f, 0.2f, -0.0f, 0.0f));
        p24.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(93, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.62f, 1.3f, -2.3f, 0.2f, -0.2f, 0.0f));
        PartDefinition p28 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(80, 0).addBox(-1.5f, -2.8f, -2.4f, 3.0f, 6.0f, 5.0f),
                PartPose.offset(2.6f, 17.0f, 4.4f));
        PartDefinition p29 = p28.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(130, 15).addBox(-0.65f, -0.6f, -0.7f, 1.3f, 4.0f, 1.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(181, 15).addBox(-0.95f, 0.7f, -2.4f, 1.9f, 1.1f, 3.4f).texOffs(98, 23).addBox(-0.6f, -0.4f, -0.6f, 1.2f, 1.8f, 1.2f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        p30.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(103, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(-0.62f, 1.3f, -2.3f, 0.2f, 0.2f, 0.0f));
        p30.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(108, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -2.3f, 0.2f, -0.0f, 0.0f));
        p30.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(113, 23).addBox(-0.22f, -0.25f, -1.4f, 0.44f, 0.55f, 1.6f),
                PartPose.offsetAndRotation(0.62f, 1.3f, -2.3f, 0.2f, -0.2f, 0.0f));
        p0.addOrReplaceChild("fire0", CubeListBuilder.create().texOffs(155, 0).addBox(0.0f, -4.4f, -1.0f, 0.0f, 5.0f, 5.0f).texOffs(203, 0).addBox(-1.5f, -3.168f, -1.0f, 0.0f, 3.768f, 5.0f).texOffs(213, 0).addBox(1.5f, -3.168f, -1.0f, 0.0f, 3.768f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, -5.0f, -0.12f, 0.0f, 0.0f));
        p0.addOrReplaceChild("fire1", CubeListBuilder.create().texOffs(53, 0).addBox(0.0f, -6.0f, -1.0f, 0.0f, 6.6f, 5.4f).texOffs(96, 0).addBox(-1.5f, -4.32f, -1.0f, 0.0f, 4.92f, 5.4f).texOffs(107, 0).addBox(1.5f, -4.32f, -1.0f, 0.0f, 4.92f, 5.4f),
                PartPose.offsetAndRotation(0.0f, -3.4f, -1.4f, -0.12f, 0.0f, 0.0f));
        p0.addOrReplaceChild("fire2", CubeListBuilder.create().texOffs(118, 0).addBox(0.0f, -5.0f, -1.0f, 0.0f, 5.6f, 5.0f).texOffs(165, 0).addBox(-1.5f, -3.6f, -1.0f, 0.0f, 4.2f, 5.0f).texOffs(175, 0).addBox(1.5f, -3.6f, -1.0f, 0.0f, 4.2f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, 2.6f, -0.12f, 0.0f, 0.0f));
        p1.addOrReplaceChild("firen", CubeListBuilder.create().texOffs(39, 15).addBox(0.0f, -3.4f, -1.2f, 0.0f, 3.9f, 3.4f).texOffs(67, 15).addBox(-1.2f, -2.38f, -1.2f, 0.0f, 2.88f, 3.4f).texOffs(74, 15).addBox(1.2f, -2.38f, -1.2f, 0.0f, 2.88f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -2.2f, -1.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition p38 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(81, 15).addBox(-0.75f, -0.75f, -0.2f, 1.5f, 1.5f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 6.2f, -0.15f, 0.0f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(92, 15).addBox(-0.65f, -0.65f, -0.2f, 1.3f, 1.3f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, 0.12f, 0.0f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(192, 15).addBox(-0.55f, -0.55f, -0.2f, 1.1f, 1.1f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, 0.12f, 0.0f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(202, 15).addBox(-0.475f, -0.475f, -0.2f, 0.95f, 0.95f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, 0.12f, 0.0f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(212, 15).addBox(-0.4f, -0.4f, -0.2f, 0.8f, 0.8f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, 0.12f, 0.0f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(240, 15).addBox(-0.35f, -0.35f, -0.2f, 0.7f, 0.7f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, 0.12f, 0.0f, 0.0f));
        p43.addOrReplaceChild("tflame", CubeListBuilder.create().texOffs(8, 23).addBox(-0.9f, -1.6f, -0.9f, 1.8f, 2.0f, 1.8f).texOffs(59, 15).addBox(-1.9f, -5.6f, 0.0f, 3.8f, 6.4f, 0.0f).texOffs(128, 0).addBox(0.0f, -5.6f, -1.9f, 0.0f, 6.4f, 3.8f).texOffs(103, 15).addBox(-1.4f, -4.0f, -0.7f, 2.8f, 4.4f, 1.4f),
                PartPose.offset(0.0f, 0.0f, 3.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
