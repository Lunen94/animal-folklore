package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** salamander (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class SalamanderGeo {
    private SalamanderGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;rump=body/rump;head=body/head;teeth=body/head/teeth;jaw=body/head/jaw;tongue=body/head/jaw/tongue;eye_r=body/head/eye_r;gill0_r=body/head/gill0_r;gill1_r=body/head/gill1_r;gill2_r=body/head/gill2_r;eye_l=body/head/eye_l;gill0_l=body/head/gill0_l;gill1_l=body/head/gill1_l;gill2_l=body/head/gill2_l;leg0=body/leg0;low0=body/leg0/low0;foot0=body/leg0/low0/foot0;leg1=body/leg1;low1=body/leg1/low1;foot1=body/leg1/low1/foot1;leg2=body/rump/leg2;low2=body/rump/leg2/low2;foot2=body/rump/leg2/low2/foot2;leg3=body/rump/leg3;low3=body/rump/leg3/low3;foot3=body/rump/leg3/low3/foot3;fire0=body/fire0;fire1=body/fire1;fire2=body/rump/fire2;tail0=body/rump/tail0;tail1=body/rump/tail0/tail1;tail2=body/rump/tail0/tail1/tail2;tail3=body/rump/tail0/tail1/tail2/tail3;tail4=body/rump/tail0/tail1/tail2/tail3/tail4;tflame=body/rump/tail0/tail1/tail2/tail3/tail4/tflame";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(60, 0).addBox(-4.2f, -3.0f, -7.6f, 8.4f, 6.2f, 5.0f).texOffs(0, 0).addBox(-4.7f, -3.4f, -3.0f, 9.4f, 6.8f, 5.2f),
                PartPose.offset(0.0f, 18.6f, -1.0f));
        PartDefinition p1 = p0.addOrReplaceChild("rump", CubeListBuilder.create().texOffs(30, 0).addBox(-4.6f, -3.2f, -0.4f, 9.2f, 6.4f, 5.4f).texOffs(141, 0).addBox(-3.7f, -2.7f, 4.6f, 7.4f, 5.6f, 3.6f),
                PartPose.offset(0.0f, 0.0f, 1.6f));
        PartDefinition p2 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(137, 12).addBox(-3.4f, -2.4f, -2.2f, 6.8f, 4.8f, 3.0f).texOffs(0, 12).addBox(-4.4f, -2.7f, -6.6f, 8.8f, 3.4f, 5.0f).texOffs(25, 21).addBox(-3.5f, -2.3f, -9.6f, 7.0f, 2.9f, 3.4f).texOffs(10, 28).addBox(-2.4f, -1.9f, -10.6f, 4.8f, 2.3f, 1.4f).texOffs(86, 12).addBox(-3.0f, 0.4f, -9.4f, 6.0f, 0.5f, 7.0f),
                PartPose.offset(0.0f, -0.6f, -7.0f));
        p2.addOrReplaceChild("teeth", CubeListBuilder.create().texOffs(0, 21).addBox(-3.1f, 0.0f, -9.3f, 6.2f, 1.0f, 6.0f),
                PartPose.offset(0.0f, 0.5f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(223, 12).addBox(-3.9f, 0.0f, -4.8f, 7.8f, 1.9f, 5.0f).texOffs(160, 21).addBox(-3.0f, 0.0f, -7.6f, 6.0f, 1.6f, 3.2f).texOffs(112, 12).addBox(-2.6f, -0.25f, -7.2f, 5.2f, 0.5f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -1.6f, 0.02f, 0.0f, 0.0f));
        p4.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(231, 21).addBox(-0.8f, -0.3f, -3.4f, 1.6f, 0.5f, 4.0f),
                PartPose.offset(0.0f, -0.2f, -5.0f));
        p2.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(243, 21).addBox(-1.2f, -1.4f, -1.3f, 2.4f, 2.4f, 2.6f).texOffs(23, 28).addBox(-1.35f, -1.8f, -1.45f, 2.7f, 0.9f, 2.9f),
                PartPose.offsetAndRotation(-3.3f, -2.5f, -5.2f, 0.0f, 0.35f, 0.0f));
        p2.addOrReplaceChild("gill0_r", CubeListBuilder.create().texOffs(167, 28).addBox(-5.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(-3.2f, -1.0f, -0.8f, 0.0f, -0.9f, 0.35f));
        p2.addOrReplaceChild("gill1_r", CubeListBuilder.create().texOffs(177, 28).addBox(-5.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(-3.2f, 0.2f, -0.8f, 0.0f, -0.75f, 0.05f));
        p2.addOrReplaceChild("gill2_r", CubeListBuilder.create().texOffs(187, 28).addBox(-5.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(-3.2f, 1.4f, -0.8f, 0.0f, -0.6f, -0.25f));
        p2.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(0, 28).addBox(-1.2f, -1.4f, -1.3f, 2.4f, 2.4f, 2.6f).texOffs(35, 28).addBox(-1.35f, -1.8f, -1.45f, 2.7f, 0.9f, 2.9f),
                PartPose.offsetAndRotation(3.3f, -2.5f, -5.2f, 0.0f, -0.35f, 0.0f));
        p2.addOrReplaceChild("gill0_l", CubeListBuilder.create().texOffs(197, 28).addBox(0.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(3.2f, -1.0f, -0.8f, 0.0f, 0.9f, -0.35f));
        p2.addOrReplaceChild("gill1_l", CubeListBuilder.create().texOffs(207, 28).addBox(0.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(3.2f, 0.2f, -0.8f, 0.0f, 0.75f, -0.05f));
        p2.addOrReplaceChild("gill2_l", CubeListBuilder.create().texOffs(217, 28).addBox(0.0f, -1.1f, 0.0f, 5.0f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(3.2f, 1.4f, -0.8f, 0.0f, 0.6f, 0.25f));
        PartDefinition p14 = p0.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(82, 21).addBox(-5.0f, -1.2f, -1.3f, 5.8f, 2.5f, 2.7f),
                PartPose.offset(-3.8f, 1.0f, -5.6f));
        PartDefinition p15 = p14.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(46, 21).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 4.0f, 2.2f),
                PartPose.offset(-4.4f, 0.2f, 0.0f));
        PartDefinition p16 = p15.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(179, 21).addBox(-1.4f, 0.0f, -2.0f, 2.8f, 1.0f, 3.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        p16.addOrReplaceChild("fing0_0", CubeListBuilder.create().texOffs(55, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(227, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -1.6f, 0.05f, 0.63f, 0.0f));
        p16.addOrReplaceChild("fing0_1", CubeListBuilder.create().texOffs(62, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(231, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -1.6f, 0.05f, 0.21f, 0.0f));
        p16.addOrReplaceChild("fing0_2", CubeListBuilder.create().texOffs(69, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(235, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -1.6f, 0.05f, -0.21f, 0.0f));
        p16.addOrReplaceChild("fing0_3", CubeListBuilder.create().texOffs(76, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(239, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -1.6f, 0.05f, -0.63f, 0.0f));
        PartDefinition p21 = p0.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(99, 21).addBox(-0.8f, -1.2f, -1.3f, 5.8f, 2.5f, 2.7f),
                PartPose.offset(3.8f, 1.0f, -5.6f));
        PartDefinition p22 = p21.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(55, 21).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 4.0f, 2.2f),
                PartPose.offset(4.4f, 0.2f, 0.0f));
        PartDefinition p23 = p22.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(192, 21).addBox(-1.4f, 0.0f, -2.0f, 2.8f, 1.0f, 3.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        p23.addOrReplaceChild("fing1_0", CubeListBuilder.create().texOffs(83, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(243, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -1.6f, 0.05f, 0.63f, 0.0f));
        p23.addOrReplaceChild("fing1_1", CubeListBuilder.create().texOffs(90, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(247, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -1.6f, 0.05f, 0.21f, 0.0f));
        p23.addOrReplaceChild("fing1_2", CubeListBuilder.create().texOffs(97, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(251, 28).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -1.6f, 0.05f, -0.21f, 0.0f));
        p23.addOrReplaceChild("fing1_3", CubeListBuilder.create().texOffs(104, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(0, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -1.6f, 0.05f, -0.63f, 0.0f));
        PartDefinition p28 = p1.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(116, 21).addBox(-5.0f, -1.2f, -1.3f, 5.8f, 2.5f, 2.7f),
                PartPose.offset(-3.8f, 1.0f, 4.4f));
        PartDefinition p29 = p28.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(64, 21).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 4.0f, 2.2f),
                PartPose.offset(-4.4f, 0.2f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(205, 21).addBox(-1.4f, 0.0f, -2.0f, 2.8f, 1.0f, 3.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        p30.addOrReplaceChild("fing2_0", CubeListBuilder.create().texOffs(111, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(4, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -1.6f, 0.05f, 0.63f, 0.0f));
        p30.addOrReplaceChild("fing2_1", CubeListBuilder.create().texOffs(118, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(8, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -1.6f, 0.05f, 0.21f, 0.0f));
        p30.addOrReplaceChild("fing2_2", CubeListBuilder.create().texOffs(125, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(12, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -1.6f, 0.05f, -0.21f, 0.0f));
        p30.addOrReplaceChild("fing2_3", CubeListBuilder.create().texOffs(132, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(16, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -1.6f, 0.05f, -0.63f, 0.0f));
        PartDefinition p35 = p1.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(133, 21).addBox(-0.8f, -1.2f, -1.3f, 5.8f, 2.5f, 2.7f),
                PartPose.offset(3.8f, 1.0f, 4.4f));
        PartDefinition p36 = p35.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(73, 21).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 4.0f, 2.2f),
                PartPose.offset(4.4f, 0.2f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(218, 21).addBox(-1.4f, 0.0f, -2.0f, 2.8f, 1.0f, 3.4f),
                PartPose.offset(0.0f, 3.2f, 0.0f));
        p37.addOrReplaceChild("fing3_0", CubeListBuilder.create().texOffs(139, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(20, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-1.2f, 0.5f, -1.6f, 0.05f, 0.63f, 0.0f));
        p37.addOrReplaceChild("fing3_1", CubeListBuilder.create().texOffs(146, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(24, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(-0.4f, 0.5f, -1.6f, 0.05f, 0.21f, 0.0f));
        p37.addOrReplaceChild("fing3_2", CubeListBuilder.create().texOffs(153, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(28, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(0.4f, 0.5f, -1.6f, 0.05f, -0.21f, 0.0f));
        p37.addOrReplaceChild("fing3_3", CubeListBuilder.create().texOffs(160, 28).addBox(-0.35f, -0.4f, -2.2f, 0.7f, 0.85f, 2.4f).texOffs(32, 33).addBox(-0.25f, -0.25f, -3.2f, 0.5f, 0.6f, 1.2f),
                PartPose.offsetAndRotation(1.2f, 0.5f, -1.6f, 0.05f, -0.63f, 0.0f));
        p0.addOrReplaceChild("fire0", CubeListBuilder.create().texOffs(205, 0).addBox(0.0f, -4.0f, -1.0f, 0.0f, 4.5f, 5.0f).texOffs(46, 12).addBox(-1.4f, -2.6f, -1.0f, 0.0f, 3.1f, 5.0f).texOffs(56, 12).addBox(1.4f, -2.6f, -1.0f, 0.0f, 3.1f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -2.9f, -6.6f, -0.1f, 0.0f, 0.0f));
        p0.addOrReplaceChild("fire1", CubeListBuilder.create().texOffs(87, 0).addBox(0.0f, -5.6f, -1.0f, 0.0f, 6.1f, 5.0f).texOffs(215, 0).addBox(-1.4f, -3.64f, -1.0f, 0.0f, 4.14f, 5.0f).texOffs(225, 0).addBox(1.4f, -3.64f, -1.0f, 0.0f, 4.14f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -2.9f, -2.4f, -0.1f, 0.0f, 0.0f));
        p1.addOrReplaceChild("fire2", CubeListBuilder.create().texOffs(121, 0).addBox(0.0f, -5.0f, -1.0f, 0.0f, 5.5f, 5.0f).texOffs(66, 12).addBox(-1.4f, -3.25f, -1.0f, 0.0f, 3.75f, 5.0f).texOffs(76, 12).addBox(1.4f, -3.25f, -1.0f, 0.0f, 3.75f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -2.9f, 1.2f, -0.1f, 0.0f, 0.0f));
        PartDefinition p45 = p1.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(97, 0).addBox(-3.1f, -2.5f, -0.6f, 6.2f, 5.0f, 5.8f).texOffs(173, 12).addBox(0.0f, -5.1f, 0.0f, 0.0f, 3.0f, 5.0f),
                PartPose.offset(0.0f, 0.2f, 7.6f));
        PartDefinition p46 = p45.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(163, 0).addBox(-2.5f, -2.1f, -0.6f, 5.0f, 4.2f, 5.8f).texOffs(183, 12).addBox(0.0f, -4.45f, 0.0f, 0.0f, 2.8f, 5.0f),
                PartPose.offset(0.0f, 0.15f, 5.0f));
        PartDefinition p47 = p46.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(185, 0).addBox(-2.0f, -1.7f, -0.6f, 4.0f, 3.4f, 5.8f).texOffs(193, 12).addBox(0.0f, -3.8f, 0.0f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, 0.15f, 5.0f));
        PartDefinition p48 = p47.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(28, 12).addBox(-1.5f, -1.3f, -0.6f, 3.0f, 2.6f, 5.8f).texOffs(203, 12).addBox(0.0f, -3.15f, 0.0f, 0.0f, 2.4f, 5.0f),
                PartPose.offset(0.0f, 0.15f, 5.0f));
        PartDefinition p49 = p48.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(157, 12).addBox(-1.0f, -0.9f, -0.6f, 2.0f, 1.8f, 5.8f).texOffs(213, 12).addBox(0.0f, -2.5f, 0.0f, 0.0f, 2.2f, 5.0f),
                PartPose.offset(0.0f, 0.15f, 5.0f));
        p49.addOrReplaceChild("tflame", CubeListBuilder.create().texOffs(47, 28).addBox(-1.1f, -1.1f, -0.8f, 2.2f, 2.2f, 1.8f).texOffs(150, 21).addBox(-2.4f, -4.6f, 0.4f, 4.8f, 6.0f, 0.0f).texOffs(131, 0).addBox(0.0f, -4.6f, -1.8f, 0.0f, 6.0f, 4.6f),
                PartPose.offset(0.0f, 0.0f, 5.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
