package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 주작 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class VermilionBirdGeo {
    private VermilionBirdGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;neck0=body/neck0;hack0_0=body/neck0/hack0_0;hack0_1=body/neck0/hack0_1;neck1=body/neck0/neck1;hack1_0=body/neck0/neck1/hack1_0;hack1_1=body/neck0/neck1/hack1_1;neck2=body/neck0/neck1/neck2;hack2_0=body/neck0/neck1/neck2/hack2_0;hack2_1=body/neck0/neck1/neck2/hack2_1;head=body/neck0/neck1/neck2/head;jaw=body/neck0/neck1/neck2/head/jaw;pearl=body/neck0/neck1/neck2/head/jaw/pearl;eye_r=body/neck0/neck1/neck2/head/eye_r;eye_l=body/neck0/neck1/neck2/head/eye_l;crest0=body/neck0/neck1/neck2/head/crest0;crestb0=body/neck0/neck1/neck2/head/crest0/crestb0;crest1=body/neck0/neck1/neck2/head/crest1;crestb1=body/neck0/neck1/neck2/head/crest1/crestb1;crest2=body/neck0/neck1/neck2/head/crest2;crestb2=body/neck0/neck1/neck2/head/crest2/crestb2;crest3=body/neck0/neck1/neck2/head/crest3;crestb3=body/neck0/neck1/neck2/head/crest3/crestb3;crest4=body/neck0/neck1/neck2/head/crest4;crestb4=body/neck0/neck1/neck2/head/crest4/crestb4;wing_r=body/wing_r;outer_r=body/wing_r/outer_r;prim0_r=body/wing_r/outer_r/prim0_r;prim1_r=body/wing_r/outer_r/prim1_r;prim2_r=body/wing_r/outer_r/prim2_r;prim3_r=body/wing_r/outer_r/prim3_r;prim4_r=body/wing_r/outer_r/prim4_r;prim5_r=body/wing_r/outer_r/prim5_r;wing_l=body/wing_l;outer_l=body/wing_l/outer_l;prim0_l=body/wing_l/outer_l/prim0_l;prim1_l=body/wing_l/outer_l/prim1_l;prim2_l=body/wing_l/outer_l/prim2_l;prim3_l=body/wing_l/outer_l/prim3_l;prim4_l=body/wing_l/outer_l/prim4_l;prim5_l=body/wing_l/outer_l/prim5_l;tail=body/tail;fan0=body/tail/fan0;fan1=body/tail/fan1;fan2=body/tail/fan2;fan3=body/tail/fan3;fan4=body/tail/fan4;fan5=body/tail/fan5;fan6=body/tail/fan6;ribbon0_0=body/tail/ribbon0_0;ribbon0_1=body/tail/ribbon0_0/ribbon0_1;ribbon0_2=body/tail/ribbon0_0/ribbon0_1/ribbon0_2;fan_eye0=body/tail/ribbon0_0/ribbon0_1/ribbon0_2/fan_eye0;ribbon1_0=body/tail/ribbon1_0;ribbon1_1=body/tail/ribbon1_0/ribbon1_1;ribbon1_2=body/tail/ribbon1_0/ribbon1_1/ribbon1_2;fan_eye1=body/tail/ribbon1_0/ribbon1_1/ribbon1_2/fan_eye1;ribbon2_0=body/tail/ribbon2_0;ribbon2_1=body/tail/ribbon2_0/ribbon2_1;ribbon2_2=body/tail/ribbon2_0/ribbon2_1/ribbon2_2;fan_eye2=body/tail/ribbon2_0/ribbon2_1/ribbon2_2/fan_eye2;ribbon3_0=body/tail/ribbon3_0;ribbon3_1=body/tail/ribbon3_0/ribbon3_1;ribbon3_2=body/tail/ribbon3_0/ribbon3_1/ribbon3_2;fan_eye3=body/tail/ribbon3_0/ribbon3_1/ribbon3_2/fan_eye3;leg_r=body/leg_r;foot_r=body/leg_r/foot_r;leg_l=body/leg_l;foot_l=body/leg_l/foot_l";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.4f, -3.4f, -6.4f, 6.8f, 7.0f, 6.4f).texOffs(110, 14).addBox(-3.0f, -3.0f, -0.4f, 6.0f, 6.2f, 4.4f).texOffs(0, 64).addBox(-2.2f, -2.4f, 3.6f, 4.4f, 4.6f, 3.4f).texOffs(216, 0).addBox(-2.6f, -4.2f, -5.6f, 5.2f, 1.2f, 9.0f),
                PartPose.offset(0.0f, 16.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("neck0", CubeListBuilder.create().texOffs(116, 55).addBox(-2.0f, -2.0f, -4.2f, 4.0f, 4.0f, 5.0f).texOffs(102, 64).addBox(-2.5f, -1.2f, -3.0f, 5.0f, 3.8f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -1.5f, -6.0f, -0.6f, 0.0f, 0.0f));
        p1.addOrReplaceChild("hack0_0", CubeListBuilder.create().texOffs(192, 72).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(112, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(124, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.8f, -0.4f, 0.5f, 0.0f, 0.0f));
        p1.addOrReplaceChild("hack0_1", CubeListBuilder.create().texOffs(208, 72).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(136, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(148, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.8f, -2.4f, 0.5f, 0.0f, 0.0f));
        PartDefinition p4 = p1.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(134, 55).addBox(-1.7f, -1.7f, -4.2f, 3.4f, 3.4f, 5.0f).texOffs(117, 77).addBox(-2.2f, -1.02f, -3.0f, 4.4f, 3.23f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, -0.3f, 0.0f, 0.0f));
        p4.addOrReplaceChild("hack1_0", CubeListBuilder.create().texOffs(224, 72).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(160, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(172, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.53f, -0.4f, 0.5f, 0.0f, 0.0f));
        p4.addOrReplaceChild("hack1_1", CubeListBuilder.create().texOffs(240, 72).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(184, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(196, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.53f, -2.4f, 0.5f, 0.0f, 0.0f));
        PartDefinition p7 = p4.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(16, 64).addBox(-1.5f, -1.5f, -4.2f, 3.0f, 3.0f, 5.0f).texOffs(153, 77).addBox(-2.0f, -0.9f, -3.0f, 4.0f, 2.85f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, 0.7f, 0.0f, 0.0f));
        p7.addOrReplaceChild("hack2_0", CubeListBuilder.create().texOffs(0, 77).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(208, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(220, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.35f, -0.4f, 0.5f, 0.0f, 0.0f));
        p7.addOrReplaceChild("hack2_1", CubeListBuilder.create().texOffs(16, 77).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 4.6f).texOffs(232, 82).addBox(-1.9f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f).texOffs(244, 82).addBox(0.1f, 0.15f, 0.2f, 1.8f, 0.0f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -1.35f, -2.4f, 0.5f, 0.0f, 0.0f));
        PartDefinition p10 = p7.addOrReplaceChild("head", CubeListBuilder.create().texOffs(164, 45).addBox(-2.1f, -2.6f, -4.6f, 4.2f, 4.2f, 5.0f).texOffs(32, 77).addBox(-1.6f, -3.0f, -4.2f, 3.2f, 0.8f, 4.0f).texOffs(115, 64).addBox(-1.1f, -1.3f, -7.8f, 2.2f, 1.5f, 3.6f).texOffs(63, 86).addBox(-0.7f, -1.1f, -9.2f, 1.4f, 1.5f, 1.6f).texOffs(211, 90).addBox(-0.45f, -0.3f, -9.2f, 0.9f, 1.5f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, 0.2f, 0.0f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(129, 77).addBox(-0.9f, 0.0f, -3.4f, 1.8f, 0.8f, 3.8f).texOffs(0, 86).addBox(-1.0f, 0.6f, -2.2f, 2.0f, 1.8f, 1.4f),
                PartPose.offset(0.0f, 0.2f, -4.4f));
        p11.addOrReplaceChild("pearl", CubeListBuilder.create().texOffs(164, 77).addBox(-1.1f, -1.1f, -1.1f, 2.2f, 2.2f, 2.2f).texOffs(191, 90).addBox(-1.4f, -0.6f, -0.6f, 2.8f, 1.2f, 1.2f).texOffs(69, 86).addBox(-0.6f, -1.4f, -0.6f, 1.2f, 2.8f, 1.2f),
                PartPose.offset(0.0f, 0.2f, -4.4f));
        p10.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(74, 86).addBox(-0.2f, -0.65f, -0.95f, 0.4f, 1.3f, 1.9f),
                PartPose.offset(-2.1f, -1.1f, -3.0f));
        p10.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(127, 64).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 0.8f, 4.4f),
                PartPose.offsetAndRotation(-2.0f, -2.0f, -3.2f, 0.2f, 0.0f, -0.1f));
        p10.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(79, 86).addBox(-0.2f, -0.65f, -0.95f, 0.4f, 1.3f, 1.9f),
                PartPose.offset(2.1f, -1.1f, -3.0f));
        p10.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(138, 64).addBox(-0.4f, -0.4f, -1.4f, 0.8f, 0.8f, 4.4f),
                PartPose.offsetAndRotation(2.0f, -2.0f, -3.2f, 0.2f, 0.0f, 0.1f));
        PartDefinition p17 = p10.addOrReplaceChild("crest0", CubeListBuilder.create().texOffs(32, 64).addBox(-0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 5.6f),
                PartPose.offsetAndRotation(-1.5f, -2.7f, -1.2f, 0.75f, 0.28f, 0.0f));
        p17.addOrReplaceChild("crestb0", CubeListBuilder.create().texOffs(47, 77).addBox(-0.95f, 0.0f, 0.0f, 1.9f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.34f, 0.0f, 0.0f));
        PartDefinition p19 = p10.addOrReplaceChild("crest1", CubeListBuilder.create().texOffs(46, 64).addBox(-0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 5.6f),
                PartPose.offsetAndRotation(-0.75f, -2.7f, -1.9f, 0.87f, 0.14f, 0.0f));
        p19.addOrReplaceChild("crestb1", CubeListBuilder.create().texOffs(61, 77).addBox(-0.95f, 0.0f, 0.0f, 1.9f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.34f, 0.0f, 0.0f));
        PartDefinition p21 = p10.addOrReplaceChild("crest2", CubeListBuilder.create().texOffs(60, 64).addBox(-0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 5.6f),
                PartPose.offsetAndRotation(0.0f, -2.7f, -2.6f, 0.75f, -0.0f, 0.0f));
        p21.addOrReplaceChild("crestb2", CubeListBuilder.create().texOffs(75, 77).addBox(-0.95f, 0.0f, 0.0f, 1.9f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.34f, 0.0f, 0.0f));
        PartDefinition p23 = p10.addOrReplaceChild("crest3", CubeListBuilder.create().texOffs(74, 64).addBox(-0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 5.6f),
                PartPose.offsetAndRotation(0.75f, -2.7f, -1.9f, 0.87f, -0.14f, 0.0f));
        p23.addOrReplaceChild("crestb3", CubeListBuilder.create().texOffs(89, 77).addBox(-0.95f, 0.0f, 0.0f, 1.9f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.34f, 0.0f, 0.0f));
        PartDefinition p25 = p10.addOrReplaceChild("crest4", CubeListBuilder.create().texOffs(88, 64).addBox(-0.5f, 0.0f, 0.0f, 1.0f, 0.0f, 5.6f),
                PartPose.offsetAndRotation(1.5f, -2.7f, -1.2f, 0.75f, -0.28f, 0.0f));
        p25.addOrReplaceChild("crestb4", CubeListBuilder.create().texOffs(103, 77).addBox(-0.95f, 0.0f, 0.0f, 1.9f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.34f, 0.0f, 0.0f));
        PartDefinition p27 = p0.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(64, 72).addBox(-12.4f, -1.0f, -0.9f, 12.4f, 2.0f, 2.4f).texOffs(169, 64).addBox(-12.2f, -0.25f, 1.0f, 12.0f, 0.0f, 5.0f).texOffs(183, 77).addBox(-12.2f, 0.55f, 0.9f, 12.0f, 0.0f, 4.0f).texOffs(24, 55).addBox(-3.0f, 0.12f, 2.2f, 2.7f, 0.0f, 8.4f).texOffs(47, 55).addBox(-4.95f, 0.16f, 2.2f, 2.7f, 0.0f, 8.68f).texOffs(183, 45).addBox(-6.9f, 0.12f, 2.2f, 2.7f, 0.0f, 8.96f).texOffs(226, 25).addBox(-8.85f, 0.16f, 2.2f, 2.7f, 0.0f, 9.24f).texOffs(26, 25).addBox(-10.8f, 0.12f, 2.2f, 2.7f, 0.0f, 9.52f).texOffs(51, 25).addBox(-12.75f, 0.16f, 2.2f, 2.7f, 0.0f, 9.8f),
                PartPose.offset(-3.0f, -2.5f, -3.0f));
        PartDefinition p28 = p27.addOrReplaceChild("outer_r", CubeListBuilder.create().texOffs(58, 82).addBox(-11.0f, -0.75f, -0.8f, 11.4f, 1.5f, 1.9f).texOffs(0, 72).addBox(-11.4f, -0.2f, 0.8f, 11.4f, 0.0f, 4.4f).texOffs(0, 82).addBox(-11.0f, 0.45f, 0.8f, 11.0f, 0.0f, 3.4f).texOffs(76, 25).addBox(-2.9f, 0.14f, 1.6f, 2.8f, 0.0f, 9.4f).texOffs(101, 25).addBox(-4.9f, 0.18f, 1.6f, 2.8f, 0.0f, 9.3f).texOffs(0, 35).addBox(-6.9f, 0.14f, 1.6f, 2.8f, 0.0f, 9.2f).texOffs(24, 35).addBox(-8.9f, 0.18f, 1.6f, 2.8f, 0.0f, 9.1f).texOffs(207, 45).addBox(-10.9f, 0.14f, 1.6f, 2.8f, 0.0f, 9.0f),
                PartPose.offset(-12.0f, 0.0f, 0.5f));
        p28.addOrReplaceChild("prim0_r", CubeListBuilder.create().texOffs(84, 86).addBox(-12.6f, 0.0f, -1.2f, 12.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-10.8f, 0.02f, 0.1f, 0.0f, 0.06f, 0.0f));
        p28.addOrReplaceChild("prim1_r", CubeListBuilder.create().texOffs(146, 86).addBox(-12.1f, 0.0f, -1.2f, 12.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-10.45f, 0.07f, 0.85f, 0.0f, 0.25f, 0.0f));
        p28.addOrReplaceChild("prim2_r", CubeListBuilder.create().texOffs(206, 86).addBox(-11.6f, 0.0f, -1.2f, 11.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-10.1f, 0.12f, 1.6f, 0.0f, 0.44f, 0.0f));
        p28.addOrReplaceChild("prim3_r", CubeListBuilder.create().texOffs(29, 90).addBox(-11.1f, 0.0f, -1.2f, 11.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-9.75f, 0.17f, 2.35f, 0.0f, 0.63f, 0.0f));
        p28.addOrReplaceChild("prim4_r", CubeListBuilder.create().texOffs(85, 90).addBox(-10.6f, 0.0f, -1.2f, 10.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-9.4f, 0.22f, 3.1f, 0.0f, 0.82f, 0.0f));
        p28.addOrReplaceChild("prim5_r", CubeListBuilder.create().texOffs(139, 90).addBox(-10.1f, 0.0f, -1.2f, 10.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(-9.05f, 0.27f, 3.85f, 0.0f, 1.01f, 0.0f));
        PartDefinition p35 = p0.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(94, 72).addBox(0.0f, -1.0f, -0.9f, 12.4f, 2.0f, 2.4f).texOffs(203, 64).addBox(0.2f, -0.25f, 1.0f, 12.0f, 0.0f, 5.0f).texOffs(215, 77).addBox(0.2f, 0.55f, 0.9f, 12.0f, 0.0f, 4.0f).texOffs(70, 55).addBox(0.3f, 0.12f, 2.2f, 2.7f, 0.0f, 8.4f).texOffs(93, 55).addBox(2.25f, 0.16f, 2.2f, 2.7f, 0.0f, 8.68f).texOffs(231, 45).addBox(4.2f, 0.12f, 2.2f, 2.7f, 0.0f, 8.96f).texOffs(48, 35).addBox(6.15f, 0.16f, 2.2f, 2.7f, 0.0f, 9.24f).texOffs(126, 25).addBox(8.1f, 0.12f, 2.2f, 2.7f, 0.0f, 9.52f).texOffs(151, 25).addBox(10.05f, 0.16f, 2.2f, 2.7f, 0.0f, 9.8f),
                PartPose.offset(3.0f, -2.5f, -3.0f));
        PartDefinition p36 = p35.addOrReplaceChild("outer_l", CubeListBuilder.create().texOffs(85, 82).addBox(-0.4f, -0.75f, -0.8f, 11.4f, 1.5f, 1.9f).texOffs(32, 72).addBox(0.0f, -0.2f, 0.8f, 11.4f, 0.0f, 4.4f).texOffs(29, 82).addBox(0.0f, 0.45f, 0.8f, 11.0f, 0.0f, 3.4f).texOffs(176, 25).addBox(0.1f, 0.14f, 1.6f, 2.8f, 0.0f, 9.4f).texOffs(201, 25).addBox(2.1f, 0.18f, 1.6f, 2.8f, 0.0f, 9.3f).texOffs(72, 35).addBox(4.1f, 0.14f, 1.6f, 2.8f, 0.0f, 9.2f).texOffs(96, 35).addBox(6.1f, 0.18f, 1.6f, 2.8f, 0.0f, 9.1f).texOffs(0, 55).addBox(8.1f, 0.14f, 1.6f, 2.8f, 0.0f, 9.0f),
                PartPose.offset(12.0f, 0.0f, 0.5f));
        p36.addOrReplaceChild("prim0_l", CubeListBuilder.create().texOffs(115, 86).addBox(0.0f, 0.0f, -1.2f, 12.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(10.8f, 0.02f, 0.1f, 0.0f, -0.06f, 0.0f));
        p36.addOrReplaceChild("prim1_l", CubeListBuilder.create().texOffs(176, 86).addBox(0.0f, 0.0f, -1.2f, 12.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(10.45f, 0.07f, 0.85f, 0.0f, -0.25f, 0.0f));
        p36.addOrReplaceChild("prim2_l", CubeListBuilder.create().texOffs(0, 90).addBox(0.0f, 0.0f, -1.2f, 11.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(10.1f, 0.12f, 1.6f, 0.0f, -0.44f, 0.0f));
        p36.addOrReplaceChild("prim3_l", CubeListBuilder.create().texOffs(57, 90).addBox(0.0f, 0.0f, -1.2f, 11.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(9.75f, 0.17f, 2.35f, 0.0f, -0.63f, 0.0f));
        p36.addOrReplaceChild("prim4_l", CubeListBuilder.create().texOffs(112, 90).addBox(0.0f, 0.0f, -1.2f, 10.6f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(9.4f, 0.22f, 3.1f, 0.0f, -0.82f, 0.0f));
        p36.addOrReplaceChild("prim5_l", CubeListBuilder.create().texOffs(165, 90).addBox(0.0f, 0.0f, -1.2f, 10.1f, 0.0f, 2.5f),
                PartPose.offsetAndRotation(9.05f, 0.27f, 3.85f, 0.0f, -1.01f, 0.0f));
        PartDefinition p43 = p0.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(141, 77).addBox(-1.6f, -0.9f, -0.6f, 3.2f, 1.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 6.0f, 0.1f, 0.0f, 0.0f));
        p43.addOrReplaceChild("fan0", CubeListBuilder.create().texOffs(211, 14).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 9.9f),
                PartPose.offsetAndRotation(-1.8f, -0.1f, 0.6f, 0.0f, -0.6f, 0.0f));
        p43.addOrReplaceChild("fan1", CubeListBuilder.create().texOffs(56, 14).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 10.4f),
                PartPose.offsetAndRotation(-1.2f, -0.06f, 0.6f, 0.0f, -0.4f, 0.0f));
        p43.addOrReplaceChild("fan2", CubeListBuilder.create().texOffs(0, 14).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 10.9f),
                PartPose.offsetAndRotation(-0.6f, -0.02f, 0.6f, 0.0f, -0.2f, 0.0f));
        p43.addOrReplaceChild("fan3", CubeListBuilder.create().texOffs(27, 0).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 11.4f),
                PartPose.offset(0.0f, 0.02f, 0.6f));
        p43.addOrReplaceChild("fan4", CubeListBuilder.create().texOffs(28, 14).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 10.9f),
                PartPose.offsetAndRotation(0.6f, -0.02f, 0.6f, 0.0f, 0.2f, 0.0f));
        p43.addOrReplaceChild("fan5", CubeListBuilder.create().texOffs(83, 14).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 10.4f),
                PartPose.offsetAndRotation(1.2f, -0.06f, 0.6f, 0.0f, 0.4f, 0.0f));
        p43.addOrReplaceChild("fan6", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 0.0f, 9.9f),
                PartPose.offsetAndRotation(1.8f, -0.1f, 0.6f, 0.0f, 0.6f, 0.0f));
        PartDefinition p51 = p43.addOrReplaceChild("ribbon0_0", CubeListBuilder.create().texOffs(72, 45).addBox(-0.7f, 0.0f, 0.0f, 1.4f, 0.0f, 10.0f).texOffs(131, 14).addBox(0.0f, -0.42f, 0.0f, 0.0f, 0.84f, 10.0f),
                PartPose.offsetAndRotation(-2.0f, -0.2f, 2.0f, 0.0f, -0.3f, 0.0f));
        PartDefinition p52 = p51.addOrReplaceChild("ribbon0_1", CubeListBuilder.create().texOffs(120, 35).addBox(-0.85f, 0.0f, 0.0f, 1.7f, 0.0f, 10.0f).texOffs(56, 0).addBox(0.0f, -0.51f, 0.0f, 0.0f, 1.02f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, -0.1f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("ribbon0_2", CubeListBuilder.create().texOffs(144, 35).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 0.0f, 10.0f).texOffs(76, 0).addBox(0.0f, -0.6f, 0.0f, 0.0f, 1.2f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, -0.1f, 0.0f));
        p53.addOrReplaceChild("fan_eye0", CubeListBuilder.create().texOffs(151, 55).addBox(-2.6f, 0.0f, 0.0f, 5.2f, 0.0f, 7.4f).texOffs(124, 72).addBox(-1.6f, 0.1f, -0.6f, 3.2f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p55 = p43.addOrReplaceChild("ribbon1_0", CubeListBuilder.create().texOffs(95, 45).addBox(-0.7f, 0.0f, 0.0f, 1.4f, 0.0f, 10.0f).texOffs(151, 14).addBox(0.0f, -0.42f, 0.0f, 0.0f, 0.84f, 10.0f),
                PartPose.offsetAndRotation(2.0f, -0.2f, 2.0f, 0.0f, 0.3f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("ribbon1_1", CubeListBuilder.create().texOffs(168, 35).addBox(-0.85f, 0.0f, 0.0f, 1.7f, 0.0f, 10.0f).texOffs(96, 0).addBox(0.0f, -0.51f, 0.0f, 0.0f, 1.02f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, 0.1f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("ribbon1_2", CubeListBuilder.create().texOffs(192, 35).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 0.0f, 10.0f).texOffs(116, 0).addBox(0.0f, -0.6f, 0.0f, 0.0f, 1.2f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, 0.1f, 0.0f));
        p57.addOrReplaceChild("fan_eye1", CubeListBuilder.create().texOffs(177, 55).addBox(-2.6f, 0.0f, 0.0f, 5.2f, 0.0f, 7.4f).texOffs(141, 72).addBox(-1.6f, 0.1f, -0.6f, 3.2f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p59 = p43.addOrReplaceChild("ribbon2_0", CubeListBuilder.create().texOffs(118, 45).addBox(-0.7f, 0.0f, 0.0f, 1.4f, 0.0f, 10.0f).texOffs(171, 14).addBox(0.0f, -0.42f, 0.0f, 0.0f, 0.84f, 10.0f),
                PartPose.offsetAndRotation(-0.8f, -0.5f, 2.0f, 0.16f, -0.08f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("ribbon2_1", CubeListBuilder.create().texOffs(216, 35).addBox(-0.85f, 0.0f, 0.0f, 1.7f, 0.0f, 10.0f).texOffs(136, 0).addBox(0.0f, -0.51f, 0.0f, 0.0f, 1.02f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, -0.0f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("ribbon2_2", CubeListBuilder.create().texOffs(0, 45).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 0.0f, 10.0f).texOffs(156, 0).addBox(0.0f, -0.6f, 0.0f, 0.0f, 1.2f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, -0.0f, 0.0f));
        p61.addOrReplaceChild("fan_eye2", CubeListBuilder.create().texOffs(203, 55).addBox(-2.6f, 0.0f, 0.0f, 5.2f, 0.0f, 7.4f).texOffs(158, 72).addBox(-1.6f, 0.1f, -0.6f, 3.2f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p63 = p43.addOrReplaceChild("ribbon3_0", CubeListBuilder.create().texOffs(141, 45).addBox(-0.7f, 0.0f, 0.0f, 1.4f, 0.0f, 10.0f).texOffs(191, 14).addBox(0.0f, -0.42f, 0.0f, 0.0f, 0.84f, 10.0f),
                PartPose.offsetAndRotation(0.8f, -0.5f, 2.0f, 0.16f, 0.08f, 0.0f));
        PartDefinition p64 = p63.addOrReplaceChild("ribbon3_1", CubeListBuilder.create().texOffs(24, 45).addBox(-0.85f, 0.0f, 0.0f, 1.7f, 0.0f, 10.0f).texOffs(176, 0).addBox(0.0f, -0.51f, 0.0f, 0.0f, 1.02f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, 0.0f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("ribbon3_2", CubeListBuilder.create().texOffs(48, 45).addBox(-1.0f, 0.0f, 0.0f, 2.0f, 0.0f, 10.0f).texOffs(196, 0).addBox(0.0f, -0.6f, 0.0f, 0.0f, 1.2f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, 0.0f, 0.0f));
        p65.addOrReplaceChild("fan_eye3", CubeListBuilder.create().texOffs(229, 55).addBox(-2.6f, 0.0f, 0.0f, 5.2f, 0.0f, 7.4f).texOffs(175, 72).addBox(-1.6f, 0.1f, -0.6f, 3.2f, 0.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 9.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p67 = p0.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(149, 64).addBox(-1.2f, -1.0f, -1.2f, 2.4f, 3.4f, 2.6f).texOffs(173, 77).addBox(-0.55f, 2.0f, -0.6f, 1.1f, 3.4f, 1.2f),
                PartPose.offsetAndRotation(-1.6f, 3.0f, 1.8f, 0.9f, 0.0f, 0.0f));
        PartDefinition p68 = p67.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(199, 90).addBox(-0.7f, -0.4f, -0.8f, 1.4f, 1.0f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p68.addOrReplaceChild("c_0r", CubeListBuilder.create().texOffs(7, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(215, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, -0.5f, 0.0f));
        p68.addOrReplaceChild("c_1r", CubeListBuilder.create().texOffs(14, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(219, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 0.0f, 0.0f));
        p68.addOrReplaceChild("c_2r", CubeListBuilder.create().texOffs(21, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(223, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 0.5f, 0.0f));
        p68.addOrReplaceChild("c_3r", CubeListBuilder.create().texOffs(28, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(227, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 3.1416f, 0.0f));
        PartDefinition p73 = p0.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(159, 64).addBox(-1.2f, -1.0f, -1.2f, 2.4f, 3.4f, 2.6f).texOffs(178, 77).addBox(-0.55f, 2.0f, -0.6f, 1.1f, 3.4f, 1.2f),
                PartPose.offsetAndRotation(1.6f, 3.0f, 1.8f, 0.9f, 0.0f, 0.0f));
        PartDefinition p74 = p73.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(205, 90).addBox(-0.7f, -0.4f, -0.8f, 1.4f, 1.0f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p74.addOrReplaceChild("c_0l", CubeListBuilder.create().texOffs(35, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(231, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, -0.5f, 0.0f));
        p74.addOrReplaceChild("c_1l", CubeListBuilder.create().texOffs(42, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(235, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 0.0f, 0.0f));
        p74.addOrReplaceChild("c_2l", CubeListBuilder.create().texOffs(49, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(239, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 0.5f, 0.0f));
        p74.addOrReplaceChild("c_3l", CubeListBuilder.create().texOffs(56, 86).addBox(-0.35f, -0.2f, -2.4f, 0.7f, 0.8f, 2.4f).texOffs(243, 90).addBox(-0.25f, 0.0f, -3.6f, 0.5f, 0.9f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1f, 3.1416f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
