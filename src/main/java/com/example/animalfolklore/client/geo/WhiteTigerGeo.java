package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 백호 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class WhiteTigerGeo {
    private WhiteTigerGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;ruff=body/ruff;head=body/head;jaw=body/head/jaw;ear_r=body/head/ear_r;eye_r=body/head/eye_r;cheek_r=body/head/cheek_r;ear_l=body/head/ear_l;eye_l=body/head/eye_l;cheek_l=body/head/cheek_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;plate_r=body/plate_r;plate_l=body/plate_l;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.2f, -0.6f, 4.0f, 1.6f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.2f, -5.2f, -11.4f, 10.4f, 10.6f, 9.4f).texOffs(40, 0).addBox(-4.6f, -4.8f, -2.6f, 9.2f, 9.2f, 8.2f).texOffs(75, 0).addBox(-5.0f, -5.2f, 4.8f, 10.0f, 9.8f, 6.6f).texOffs(172, 20).addBox(-4.0f, -6.4f, -10.6f, 8.0f, 1.6f, 7.6f).texOffs(204, 20).addBox(-3.4f, 5.0f, -10.4f, 6.8f, 1.4f, 6.6f),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        p0.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(192, 0).addBox(-5.6f, -5.6f, -1.6f, 11.2f, 10.6f, 4.0f).texOffs(18, 20).addBox(-4.9f, -5.0f, -3.0f, 9.8f, 9.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -10.6f, 0.12f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(143, 42).addBox(-0.28f, -2.7f, -0.8f, 0.56f, 2.7f, 1.7f).texOffs(164, 49).addBox(-1.5f, -1.485f, -0.1f, 3.0f, 1.62f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -9.4f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(148, 42).addBox(-0.28f, -2.98f, -0.8f, 0.56f, 2.98f, 1.7f).texOffs(170, 49).addBox(-1.5f, -1.639f, -0.1f, 3.0f, 1.788f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -7.05f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(153, 42).addBox(-0.28f, -3.26f, -0.8f, 0.56f, 3.26f, 1.7f).texOffs(176, 49).addBox(-1.5f, -1.793f, -0.1f, 3.0f, 1.956f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -4.7f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(158, 42).addBox(-0.28f, -3.26f, -0.8f, 0.56f, 3.26f, 1.7f).texOffs(182, 49).addBox(-1.5f, -1.793f, -0.1f, 3.0f, 1.956f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -2.35f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(163, 42).addBox(-0.28f, -2.98f, -0.8f, 0.56f, 2.98f, 1.7f).texOffs(188, 49).addBox(-1.5f, -1.639f, -0.1f, 3.0f, 1.788f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 0.0f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(168, 42).addBox(-0.28f, -2.7f, -0.8f, 0.56f, 2.7f, 1.7f).texOffs(194, 49).addBox(-1.5f, -1.485f, -0.1f, 3.0f, 1.62f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 2.35f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(173, 42).addBox(-0.28f, -2.42f, -0.8f, 0.56f, 2.42f, 1.7f).texOffs(200, 49).addBox(-1.5f, -1.331f, -0.1f, 3.0f, 1.452f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 4.7f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(194, 42).addBox(-0.28f, -2.14f, -0.8f, 0.56f, 2.14f, 1.7f).texOffs(206, 49).addBox(-1.5f, -1.177f, -0.1f, 3.0f, 1.284f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 7.05f, -0.95f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(199, 42).addBox(-0.28f, -1.86f, -0.8f, 0.56f, 1.86f, 1.7f).texOffs(212, 49).addBox(-1.5f, -1.023f, -0.1f, 3.0f, 1.116f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -5.6f, 9.4f, -0.95f, 0.0f, 0.0f));
        PartDefinition p11 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(109, 0).addBox(-4.4f, -4.6f, -6.6f, 8.8f, 8.2f, 7.4f).texOffs(201, 34).addBox(-3.7f, -5.2f, -5.6f, 7.4f, 1.2f, 5.6f).texOffs(227, 34).addBox(-2.7f, -1.2f, -9.8f, 5.4f, 3.0f, 4.0f).texOffs(112, 42).addBox(-1.6f, -1.9f, -9.4f, 3.2f, 1.2f, 4.4f).texOffs(9, 49).addBox(-1.1f, -1.7f, -10.1f, 2.2f, 1.2f, 0.9f).texOffs(92, 42).addBox(-2.3f, 1.4f, -9.2f, 4.6f, 0.6f, 5.0f),
                PartPose.offset(0.0f, -2.2f, -11.6f));
        PartDefinition p12 = p11.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(63, 34).addBox(-2.1f, 0.0f, -4.6f, 4.2f, 1.7f, 5.6f).texOffs(128, 42).addBox(-1.5f, -0.25f, -4.2f, 3.0f, 0.5f, 4.4f).texOffs(212, 42).addBox(-1.4f, 1.3f, -4.4f, 2.8f, 0.9f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -4.6f, 0.04f, 0.0f, 0.0f));
        p11.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(178, 42).addBox(-1.4f, -2.6f, -0.5f, 2.8f, 3.0f, 1.0f).texOffs(88, 49).addBox(-0.9f, -2.0f, -0.75f, 1.8f, 2.2f, 0.4f),
                PartPose.offsetAndRotation(-3.3f, -4.6f, -2.2f, -0.1f, 0.25f, -0.32f));
        p11.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(218, 49).addBox(-1.0f, -0.6f, -0.25f, 2.0f, 1.2f, 0.6f),
                PartPose.offsetAndRotation(-2.35f, -1.75f, -6.55f, 0.0f, 0.18f, 0.22f));
        p11.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(242, 42).addBox(-1.5f, -0.5f, -0.5f, 3.0f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(-2.4f, -2.75f, -6.5f, 0.1f, 0.15f, 0.3f));
        p11.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(204, 42).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 2.3f, 0.76f),
                PartPose.offset(-1.75f, 1.5f, -8.9f));
        p12.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(158, 49).addBox(-0.3f, -1.5f, -0.3f, 0.6f, 1.6f, 0.6f),
                PartPose.offset(-1.5f, 0.2f, -4.0f));
        p11.addOrReplaceChild("quill_r", CubeListBuilder.create().texOffs(222, 42).addBox(-4.6f, -1.0f, 0.0f, 4.6f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(-2.6f, 0.3f, -8.6f, 0.0f, 0.5f, -0.08f));
        p11.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(66, 42).addBox(-3.4f, -3.0f, 0.0f, 3.4f, 7.0f, 0.0f).texOffs(80, 42).addBox(-2.8f, -2.4f, 2.0f, 2.8f, 6.4f, 0.0f),
                PartPose.offsetAndRotation(-4.2f, -1.2f, -3.0f, 0.0f, 0.5f, -0.18f));
        p11.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(186, 42).addBox(-1.4f, -2.6f, -0.5f, 2.8f, 3.0f, 1.0f).texOffs(93, 49).addBox(-0.9f, -2.0f, -0.75f, 1.8f, 2.2f, 0.4f),
                PartPose.offsetAndRotation(3.3f, -4.6f, -2.2f, -0.1f, -0.25f, 0.32f));
        p11.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(224, 49).addBox(-1.0f, -0.6f, -0.25f, 2.0f, 1.2f, 0.6f),
                PartPose.offsetAndRotation(2.35f, -1.75f, -6.55f, 0.0f, -0.18f, -0.22f));
        p11.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 49).addBox(-1.5f, -0.5f, -0.5f, 3.0f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(2.4f, -2.75f, -6.5f, 0.1f, -0.15f, -0.3f));
        p11.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(208, 42).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 2.3f, 0.76f),
                PartPose.offset(1.75f, 1.5f, -8.9f));
        p12.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(161, 49).addBox(-0.3f, -1.5f, -0.3f, 0.6f, 1.6f, 0.6f),
                PartPose.offset(1.5f, 0.2f, -4.0f));
        p11.addOrReplaceChild("quill_l", CubeListBuilder.create().texOffs(232, 42).addBox(0.0f, -1.0f, 0.0f, 4.6f, 2.2f, 0.0f),
                PartPose.offsetAndRotation(2.6f, 0.3f, -8.6f, 0.0f, -0.5f, 0.08f));
        p11.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(73, 42).addBox(0.0f, -3.0f, 0.0f, 3.4f, 7.0f, 0.0f).texOffs(86, 42).addBox(0.0f, -2.4f, 2.0f, 2.8f, 6.4f, 0.0f),
                PartPose.offsetAndRotation(4.2f, -1.2f, -3.0f, 0.0f, -0.5f, 0.18f));
        PartDefinition p27 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(223, 0).addBox(-2.2f, -3.0f, -2.3f, 4.4f, 9.2f, 4.6f).texOffs(44, 20).addBox(-2.5f, -3.6f, -2.8f, 5.0f, 5.0f, 5.6f),
                PartPose.offset(-3.6f, 11.0f, -7.0f));
        PartDefinition p28 = p27.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(88, 20).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 6.8f, 3.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(231, 20).addBox(-2.3f, 0.2f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(16, 49).addBox(-2.146f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(22, 49).addBox(-0.72f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(28, 49).addBox(0.706f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p29.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(98, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p29.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(103, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p29.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(108, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p33 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 20).addBox(-2.2f, -3.0f, -2.3f, 4.4f, 9.2f, 4.6f).texOffs(66, 20).addBox(-2.5f, -3.6f, -2.8f, 5.0f, 5.0f, 5.6f),
                PartPose.offset(3.6f, 11.0f, -7.0f));
        PartDefinition p34 = p33.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(102, 20).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 6.8f, 3.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(0, 34).addBox(-2.3f, 0.2f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(34, 49).addBox(-2.146f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(40, 49).addBox(-0.72f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(46, 49).addBox(0.706f, 0.5f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p35.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(113, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p35.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(118, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        p35.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(123, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 1.3f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p39 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(142, 0).addBox(-2.5f, -3.4f, -3.6f, 5.0f, 8.4f, 7.2f).texOffs(83, 34).addBox(-2.1f, 4.4f, -2.3f, 4.2f, 3.4f, 4.6f),
                PartPose.offset(-3.7f, 9.6f, 7.6f));
        PartDefinition p40 = p39.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(116, 20).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.0f, 3.4f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(42, 42).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 3.4f, 2.8f).texOffs(21, 34).addBox(-2.3f, 2.0f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(52, 49).addBox(-2.146f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(58, 49).addBox(-0.72f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(64, 49).addBox(0.706f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p41.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(128, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        p41.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(133, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        p41.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(138, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p45 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(167, 0).addBox(-2.5f, -3.4f, -3.6f, 5.0f, 8.4f, 7.2f).texOffs(101, 34).addBox(-2.1f, 4.4f, -2.3f, 4.2f, 3.4f, 4.6f),
                PartPose.offset(3.7f, 9.6f, 7.6f));
        PartDefinition p46 = p45.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(130, 20).addBox(-1.6f, -1.0f, -1.7f, 3.2f, 7.0f, 3.4f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(54, 42).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 3.4f, 2.8f).texOffs(42, 34).addBox(-2.3f, 2.0f, -3.472f, 4.6f, 2.0f, 5.6f).texOffs(70, 49).addBox(-2.146f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(76, 49).addBox(-0.72f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(82, 49).addBox(0.706f, 2.3f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p47.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(143, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.426f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        p47.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(148, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        p47.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(153, 49).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.426f, 3.1f, -3.972f, 0.35f, 0.0f, 0.0f));
        p0.addOrReplaceChild("plate_r", CubeListBuilder.create().texOffs(144, 20).addBox(-0.5f, -1.6f, -2.8f, 1.0f, 5.4f, 5.6f).texOffs(179, 34).addBox(-0.65f, 3.4f, -2.2f, 1.0f, 2.8f, 4.4f),
                PartPose.offsetAndRotation(-5.2f, -3.4f, -7.6f, 0.0f, 0.0f, -0.14f));
        p0.addOrReplaceChild("plate_l", CubeListBuilder.create().texOffs(158, 20).addBox(-0.5f, -1.6f, -2.8f, 1.0f, 5.4f, 5.6f).texOffs(190, 34).addBox(-0.35f, 3.4f, -2.2f, 1.0f, 2.8f, 4.4f),
                PartPose.offsetAndRotation(5.2f, -3.4f, -7.6f, 0.0f, 0.0f, 0.14f));
        PartDefinition p53 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(119, 34).addBox(-1.35f, -1.35f, -0.3f, 2.7f, 2.7f, 4.6f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 11.0f, -0.75f, 0.0f, 0.0f));
        PartDefinition p54 = p53.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(134, 34).addBox(-1.3f, -1.3f, -0.3f, 2.6f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.9f, 0.22f, 0.0f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(149, 34).addBox(-1.25f, -1.25f, -0.3f, 2.5f, 2.5f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.9f, 0.22f, 0.0f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 42).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.9f, 0.22f, 0.0f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(14, 42).addBox(-1.15f, -1.15f, -0.3f, 2.3f, 2.3f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.9f, 0.22f, 0.0f, 0.0f));
        p57.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(28, 42).addBox(-1.1f, -1.1f, -0.3f, 2.2f, 2.2f, 4.6f).texOffs(164, 34).addBox(-1.7f, -1.7f, 1.6f, 3.4f, 3.4f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.9f, 0.22f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
