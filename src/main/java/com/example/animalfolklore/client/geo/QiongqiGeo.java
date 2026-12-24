package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** qiongqi (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class QiongqiGeo {
    private QiongqiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;ruff=body/ruff;head=body/head;jaw=body/head/jaw;ear_r=body/head/ear_r;eye_r=body/head/eye_r;cheek_r=body/head/cheek_r;ear_l=body/head/ear_l;eye_l=body/head/eye_l;cheek_l=body/head/cheek_l;wing_r=body/wing_r;wing1_r=body/wing_r/wing1_r;wing2_r=body/wing_r/wing1_r/wing2_r;wing_l=body/wing_l;wing1_l=body/wing_l/wing1_l;wing2_l=body/wing_l/wing1_l/wing2_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.1f, -0.4f, 3.9f, 1.4f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -4.8f, -9.6f, 9.0f, 9.2f, 8.4f).texOffs(35, 0).addBox(-3.7f, -4.2f, -1.8f, 7.4f, 7.6f, 7.2f).texOffs(137, 0).addBox(-4.1f, -4.4f, 4.4f, 8.2f, 8.2f, 5.6f).texOffs(208, 31).addBox(-3.0f, -5.6f, -9.0f, 6.0f, 1.6f, 8.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(251, 52).addBox(-0.5f, -2.75f, -0.5f, 1.0f, 2.75f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -8.0f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(185, 52).addBox(-0.5f, -3.05f, -0.5f, 1.0f, 3.05f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -5.6f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(189, 52).addBox(-0.5f, -3.05f, -0.5f, 1.0f, 3.05f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -3.2f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(0, 59).addBox(-0.5f, -2.75f, -0.5f, 1.0f, 2.75f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -0.8f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(4, 59).addBox(-0.5f, -2.45f, -0.5f, 1.0f, 2.45f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 1.6f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(8, 59).addBox(-0.5f, -2.15f, -0.5f, 1.0f, 2.15f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 4.0f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(239, 59).addBox(-0.5f, -1.85f, -0.5f, 1.0f, 1.85f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 6.4f, -0.85f, 0.0f, 0.0f));
        p0.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(165, 0).addBox(-5.0f, -5.2f, -1.6f, 10.0f, 9.8f, 3.8f).texOffs(178, 18).addBox(-4.4f, -4.8f, -2.8f, 8.8f, 9.2f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -0.8f, -9.2f, 0.1f, 0.0f, 0.0f));
        PartDefinition p9 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(65, 0).addBox(-3.96f, -4.14f, -5.94f, 7.92f, 7.38f, 6.66f).texOffs(97, 42).addBox(-3.33f, -4.68f, -5.04f, 6.66f, 1.08f, 5.04f).texOffs(211, 42).addBox(-2.43f, -1.08f, -8.82f, 4.86f, 2.7f, 3.6f).texOffs(113, 52).addBox(-1.44f, -1.71f, -8.46f, 2.88f, 1.08f, 3.96f).texOffs(61, 63).addBox(-0.99f, -1.53f, -9.09f, 1.98f, 1.08f, 0.81f).texOffs(95, 52).addBox(-2.07f, 1.26f, -8.28f, 4.14f, 0.54f, 4.5f),
                PartPose.offset(0.0f, -1.8f, -10.2f));
        PartDefinition p10 = p9.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(121, 42).addBox(-1.89f, 0.0f, -4.14f, 3.78f, 1.53f, 5.04f).texOffs(159, 52).addBox(-1.35f, -0.225f, -3.78f, 2.7f, 0.45f, 3.96f).texOffs(82, 59).addBox(-1.26f, 1.17f, -3.96f, 2.52f, 0.81f, 1.8f),
                PartPose.offsetAndRotation(0.0f, 1.71f, -4.14f, 0.04f, 0.0f, 0.0f));
        p9.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(237, 52).addBox(-1.26f, -2.34f, -0.45f, 2.52f, 2.7f, 0.9f).texOffs(243, 59).addBox(-0.81f, -1.8f, -0.675f, 1.62f, 1.98f, 0.36f),
                PartPose.offsetAndRotation(-2.97f, -4.14f, -1.98f, -0.1f, 0.25f, -0.32f));
        p9.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(67, 63).addBox(-0.9f, -0.54f, -0.225f, 1.8f, 1.08f, 0.54f),
                PartPose.offsetAndRotation(-2.115f, -1.575f, -5.895f, 0.0f, 0.18f, 0.22f));
        p9.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(91, 59).addBox(-1.35f, -0.45f, -0.45f, 2.7f, 0.9f, 1.26f),
                PartPose.offsetAndRotation(-2.16f, -2.475f, -5.85f, 0.1f, 0.15f, 0.3f));
        p9.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(251, 59).addBox(-0.342f, 0.0f, -0.342f, 0.684f, 2.07f, 0.684f),
                PartPose.offset(-1.575f, 1.35f, -8.01f));
        p10.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(77, 63).addBox(-0.27f, -1.35f, -0.27f, 0.54f, 1.44f, 0.54f),
                PartPose.offset(-1.35f, 0.18f, -3.6f));
        p9.addOrReplaceChild("quill_r", CubeListBuilder.create().texOffs(43, 63).addBox(-4.14f, -0.9f, 0.0f, 4.14f, 1.98f, 0.0f),
                PartPose.offsetAndRotation(-2.34f, 0.27f, -7.74f, 0.0f, 0.5f, -0.08f));
        p9.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(65, 52).addBox(-3.06f, -2.7f, 0.0f, 3.06f, 6.3f, 0.0f).texOffs(147, 52).addBox(-2.52f, -2.16f, 1.8f, 2.52f, 5.76f, 0.0f),
                PartPose.offsetAndRotation(-3.78f, -1.08f, -2.7f, 0.0f, 0.5f, -0.18f));
        p9.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(244, 52).addBox(-1.26f, -2.34f, -0.45f, 2.52f, 2.7f, 0.9f).texOffs(247, 59).addBox(-0.81f, -1.8f, -0.675f, 1.62f, 1.98f, 0.36f),
                PartPose.offsetAndRotation(2.97f, -4.14f, -1.98f, -0.1f, -0.25f, 0.32f));
        p9.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(72, 63).addBox(-0.9f, -0.54f, -0.225f, 1.8f, 1.08f, 0.54f),
                PartPose.offsetAndRotation(2.115f, -1.575f, -5.895f, 0.0f, -0.18f, -0.22f));
        p9.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(99, 59).addBox(-1.35f, -0.45f, -0.45f, 2.7f, 0.9f, 1.26f),
                PartPose.offsetAndRotation(2.16f, -2.475f, -5.85f, 0.1f, -0.15f, -0.3f));
        p9.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(0, 63).addBox(-0.342f, 0.0f, -0.342f, 0.684f, 2.07f, 0.684f),
                PartPose.offset(1.575f, 1.35f, -8.01f));
        p10.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(80, 63).addBox(-0.27f, -1.35f, -0.27f, 0.54f, 1.44f, 0.54f),
                PartPose.offset(1.35f, 0.18f, -3.6f));
        p9.addOrReplaceChild("quill_l", CubeListBuilder.create().texOffs(52, 63).addBox(0.0f, -0.9f, 0.0f, 4.14f, 1.98f, 0.0f),
                PartPose.offsetAndRotation(2.34f, 0.27f, -7.74f, 0.0f, -0.5f, 0.08f));
        p9.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(72, 52).addBox(0.0f, -2.7f, 0.0f, 3.06f, 6.3f, 0.0f).texOffs(153, 52).addBox(0.0f, -2.16f, 1.8f, 2.52f, 5.76f, 0.0f),
                PartPose.offsetAndRotation(3.78f, -1.08f, -2.7f, 0.0f, -0.5f, 0.18f));
        PartDefinition p25 = p9.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(173, 52).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.0f, 1.4f),
                PartPose.offsetAndRotation(-1.9f, -4.4f, -4.0f, -0.5f, 0.0f, -0.3f));
        p25.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(12, 59).addBox(-0.45f, -2.8f, -0.45f, 0.9f, 3.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -2.7f, 0.0f, -0.55f, 0.0f, 0.0f));
        PartDefinition p27 = p0.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(193, 52).addBox(-9.0f, -1.0f, -1.0f, 9.0f, 2.0f, 2.0f).texOffs(0, 31).addBox(-9.0f, 0.0f, 0.6f, 9.0f, 0.0f, 11.0f),
                PartPose.offset(-3.2f, -4.4f, -5.0f));
        PartDefinition p28 = p27.addOrReplaceChild("wing1_r", CubeListBuilder.create().texOffs(28, 59).addBox(-12.0f, -0.75f, -0.75f, 12.0f, 1.5f, 1.5f).texOffs(82, 18).addBox(-12.0f, 0.02f, 0.4f, 12.0f, 0.0f, 12.0f),
                PartPose.offset(-8.7f, 0.0f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("wing2_r", CubeListBuilder.create().texOffs(3, 63).addBox(-9.0f, -0.5f, -0.5f, 9.0f, 1.0f, 1.0f).texOffs(132, 31).addBox(-9.0f, 0.04f, 0.3f, 9.0f, 0.0f, 10.0f),
                PartPose.offset(-11.7f, 0.0f, 0.0f));
        p28.addOrReplaceChild("c_wr", CubeListBuilder.create().texOffs(16, 59).addBox(-0.4f, -2.6f, -0.4f, 0.8f, 2.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -0.6f, 0.6f, 0.0f, 0.0f));
        p27.addOrReplaceChild("fing0_r", CubeListBuilder.create().texOffs(201, 18).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 10.8f),
                PartPose.offsetAndRotation(-8.4f, 0.05f, 0.4f, 0.0f, 0.1f, 0.0f));
        p28.addOrReplaceChild("fing1_r", CubeListBuilder.create().texOffs(193, 0).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 11.8f),
                PartPose.offsetAndRotation(-6.0f, 0.05f, 0.4f, 0.0f, -0.06f, 0.0f));
        p28.addOrReplaceChild("fing2_r", CubeListBuilder.create().texOffs(218, 0).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 11.4f),
                PartPose.offsetAndRotation(-11.4f, 0.05f, 0.4f, 0.0f, 0.02f, 0.0f));
        p29.addOrReplaceChild("fing3_r", CubeListBuilder.create().texOffs(80, 31).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 9.4f),
                PartPose.offsetAndRotation(-5.0f, 0.05f, 0.4f, 0.0f, -0.14f, 0.0f));
        PartDefinition p35 = p9.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(179, 52).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.0f, 1.4f),
                PartPose.offsetAndRotation(1.9f, -4.4f, -4.0f, -0.5f, 0.0f, 0.3f));
        p35.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(20, 59).addBox(-0.45f, -2.8f, -0.45f, 0.9f, 3.0f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -2.7f, 0.0f, -0.55f, 0.0f, 0.0f));
        PartDefinition p37 = p0.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(215, 52).addBox(0.0f, -1.0f, -1.0f, 9.0f, 2.0f, 2.0f).texOffs(40, 31).addBox(0.0f, 0.0f, 0.6f, 9.0f, 0.0f, 11.0f),
                PartPose.offset(3.2f, -4.4f, -5.0f));
        PartDefinition p38 = p37.addOrReplaceChild("wing1_l", CubeListBuilder.create().texOffs(55, 59).addBox(0.0f, -0.75f, -0.75f, 12.0f, 1.5f, 1.5f).texOffs(130, 18).addBox(0.0f, 0.02f, 0.4f, 12.0f, 0.0f, 12.0f),
                PartPose.offset(8.7f, 0.0f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("wing2_l", CubeListBuilder.create().texOffs(23, 63).addBox(0.0f, -0.5f, -0.5f, 9.0f, 1.0f, 1.0f).texOffs(170, 31).addBox(0.0f, 0.04f, 0.3f, 9.0f, 0.0f, 10.0f),
                PartPose.offset(11.7f, 0.0f, 0.0f));
        p38.addOrReplaceChild("c_wl", CubeListBuilder.create().texOffs(24, 59).addBox(-0.4f, -2.6f, -0.4f, 0.8f, 2.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -0.6f, 0.6f, 0.0f, 0.0f));
        p37.addOrReplaceChild("fing0_l", CubeListBuilder.create().texOffs(224, 18).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 10.8f),
                PartPose.offsetAndRotation(8.4f, 0.05f, 0.4f, 0.0f, -0.1f, 0.0f));
        p38.addOrReplaceChild("fing1_l", CubeListBuilder.create().texOffs(0, 18).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 11.8f),
                PartPose.offsetAndRotation(6.0f, 0.05f, 0.4f, 0.0f, 0.06f, 0.0f));
        p38.addOrReplaceChild("fing2_l", CubeListBuilder.create().texOffs(25, 18).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 11.4f),
                PartPose.offsetAndRotation(11.4f, 0.05f, 0.4f, 0.0f, -0.02f, 0.0f));
        p39.addOrReplaceChild("fing3_l", CubeListBuilder.create().texOffs(101, 31).addBox(-0.35f, -0.35f, 0.0f, 0.7f, 0.7f, 9.4f),
                PartPose.offsetAndRotation(5.0f, 0.05f, 0.4f, 0.0f, 0.14f, 0.0f));
        PartDefinition p45 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(50, 18).addBox(-1.85f, -3.0f, -2.0f, 3.7f, 9.0f, 4.0f).texOffs(236, 31).addBox(-2.15f, -3.6f, -2.5f, 4.3f, 5.0f, 5.0f),
                PartPose.offset(-3.0f, 11.4f, -6.2f));
        PartDefinition p46 = p45.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(19, 42).addBox(-1.4f, -1.0f, -1.5f, 2.8f, 6.4f, 3.0f).texOffs(79, 52).addBox(0.0f, 0.5f, 1.4f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(139, 42).addBox(-2.0f, 0.1f, -3.1f, 4.0f, 2.0f, 5.0f).texOffs(107, 59).addBox(-1.96f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(113, 59).addBox(-0.72f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(119, 59).addBox(0.52f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p47.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(179, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.24f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        p47.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(184, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        p47.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(189, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.24f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p51 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(66, 18).addBox(-1.85f, -3.0f, -2.0f, 3.7f, 9.0f, 4.0f).texOffs(0, 42).addBox(-2.15f, -3.6f, -2.5f, 4.3f, 5.0f, 5.0f),
                PartPose.offset(3.0f, 11.4f, -6.2f));
        PartDefinition p52 = p51.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(31, 42).addBox(-1.4f, -1.0f, -1.5f, 2.8f, 6.4f, 3.0f).texOffs(83, 52).addBox(0.0f, 0.5f, 1.4f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(157, 42).addBox(-2.0f, 0.1f, -3.1f, 4.0f, 2.0f, 5.0f).texOffs(125, 59).addBox(-1.96f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(131, 59).addBox(-0.72f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(137, 59).addBox(0.52f, 0.4f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p53.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(194, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.24f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        p53.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(199, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        p53.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(204, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.24f, 1.2f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p57 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(95, 0).addBox(-2.1f, -3.4f, -3.1f, 4.2f, 8.0f, 6.2f).texOffs(67, 42).addBox(-1.75f, 4.0f, -2.0f, 3.5f, 3.4f, 4.0f),
                PartPose.offset(-3.1f, 10.2f, 6.6f));
        PartDefinition p58 = p57.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(43, 42).addBox(-1.4f, -1.0f, -1.5f, 2.8f, 6.8f, 3.0f).texOffs(87, 52).addBox(0.0f, 0.5f, 1.4f, 0.0f, 5.0f, 1.6f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p59 = p58.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(127, 52).addBox(-1.3f, -1.0f, -1.3f, 2.6f, 3.3f, 2.4f).texOffs(175, 42).addBox(-2.0f, 1.9f, -3.1f, 4.0f, 2.0f, 5.0f).texOffs(143, 59).addBox(-1.96f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(149, 59).addBox(-0.72f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(155, 59).addBox(0.52f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p59.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(209, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.24f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        p59.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(214, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        p59.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(219, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.24f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p63 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(116, 0).addBox(-2.1f, -3.4f, -3.1f, 4.2f, 8.0f, 6.2f).texOffs(82, 42).addBox(-1.75f, 4.0f, -2.0f, 3.5f, 3.4f, 4.0f),
                PartPose.offset(3.1f, 10.2f, 6.6f));
        PartDefinition p64 = p63.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(55, 42).addBox(-1.4f, -1.0f, -1.5f, 2.8f, 6.8f, 3.0f).texOffs(91, 52).addBox(0.0f, 0.5f, 1.4f, 0.0f, 5.0f, 1.6f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(137, 52).addBox(-1.3f, -1.0f, -1.3f, 2.6f, 3.3f, 2.4f).texOffs(193, 42).addBox(-2.0f, 1.9f, -3.1f, 4.0f, 2.0f, 5.0f).texOffs(161, 59).addBox(-1.96f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(167, 59).addBox(-0.72f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(173, 59).addBox(0.52f, 2.2f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p65.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(224, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.24f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        p65.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(229, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        p65.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(234, 59).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.24f, 3.0f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p69 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(242, 42).addBox(-1.05f, -1.05f, -0.3f, 2.1f, 2.1f, 4.4f),
                PartPose.offsetAndRotation(0.0f, -3.2f, 9.6f, -0.6f, 0.0f, 0.0f));
        PartDefinition p70 = p69.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 52).addBox(-1.01f, -1.01f, -0.3f, 2.02f, 2.02f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.8f, 0.2f, 0.0f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(13, 52).addBox(-0.97f, -0.97f, -0.3f, 1.94f, 1.94f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.8f, 0.2f, 0.0f, 0.0f));
        PartDefinition p72 = p71.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(26, 52).addBox(-0.93f, -0.93f, -0.3f, 1.86f, 1.86f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.8f, 0.2f, 0.0f, 0.0f));
        PartDefinition p73 = p72.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(39, 52).addBox(-0.89f, -0.89f, -0.3f, 1.78f, 1.78f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.8f, 0.2f, 0.0f, 0.0f));
        p73.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(52, 52).addBox(-0.85f, -0.85f, -0.3f, 1.7f, 1.7f, 4.4f).texOffs(228, 42).addBox(-1.5f, -1.5f, 1.4f, 3.0f, 3.0f, 4.0f).texOffs(122, 31).addBox(0.0f, -2.6f, 2.0f, 0.0f, 5.2f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.8f, 0.2f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
