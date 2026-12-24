package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 파프니르 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class FafnirGeo {
    private FafnirGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;neck=body/neck;neckb=body/neck/neckb;neckc=body/neck/neckb/neckc;torc=body/neck/torc;head=body/neck/neckb/neckc/head;jaw=body/neck/neckb/neckc/head/jaw;eye_r=body/neck/neckb/neckc/head/eye_r;nose_r=body/neck/neckb/neckc/head/nose_r;eye_l=body/neck/neckb/neckc/head/eye_l;nose_l=body/neck/neckb/neckc/head/nose_l;ring=body/neck/neckb/neckc/head/horn_l/horn1_l/ring;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5;tail6=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6;tail7=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7;tail8=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7/tail8";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.9f, -1f, 2.2f, 1.4f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(70, 0).addBox(-7.6f, -6.0f, -13.4f, 15.2f, 12.4f, 12.0f).texOffs(173, 0).addBox(-7.0f, -5.6f, -2.0f, 14.0f, 11.6f, 8.0f).texOffs(125, 0).addBox(-7.8f, -6.0f, 5.4f, 15.6f, 12.0f, 8.4f).texOffs(0, 0).addBox(-5.0f, -7.2f, -12.6f, 10.0f, 1.6f, 25.0f),
                PartPose.offset(0.0f, 11.4f, 2.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(147, 83).addBox(-0.8f, -2.7f, -1.12f, 1.6f, 3.2f, 2.24f).texOffs(72, 95).addBox(-0.48f, -4.5f, -0.64f, 0.96f, 2.25f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, -11.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb0_-1", CubeListBuilder.create().texOffs(215, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(173, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, -10.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb0_1", CubeListBuilder.create().texOffs(221, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(177, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, -10.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(155, 83).addBox(-0.8f, -2.88f, -1.12f, 1.6f, 3.38f, 2.24f).texOffs(77, 95).addBox(-0.48f, -4.8f, -0.64f, 0.96f, 2.4f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, -8.3f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb1_-1", CubeListBuilder.create().texOffs(227, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(181, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, -7.3f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb1_1", CubeListBuilder.create().texOffs(233, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(185, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, -7.3f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(163, 83).addBox(-0.8f, -3.06f, -1.12f, 1.6f, 3.56f, 2.24f).texOffs(82, 95).addBox(-0.48f, -5.1f, -0.64f, 0.96f, 2.55f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, -5.0f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb2_-1", CubeListBuilder.create().texOffs(239, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(189, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, -4.0f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb2_1", CubeListBuilder.create().texOffs(245, 90).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(193, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, -4.0f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(171, 83).addBox(-0.8f, -3.24f, -1.12f, 1.6f, 3.74f, 2.24f).texOffs(87, 95).addBox(-0.48f, -5.4f, -0.64f, 0.96f, 2.7f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, -1.7f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb3_-1", CubeListBuilder.create().texOffs(0, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(197, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, -0.7f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb3_1", CubeListBuilder.create().texOffs(6, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(201, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, -0.7f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(179, 83).addBox(-0.8f, -3.06f, -1.12f, 1.6f, 3.56f, 2.24f).texOffs(92, 95).addBox(-0.48f, -5.1f, -0.64f, 0.96f, 2.55f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, 1.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb4_-1", CubeListBuilder.create().texOffs(12, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(205, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, 2.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb4_1", CubeListBuilder.create().texOffs(18, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(209, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, 2.6f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(187, 83).addBox(-0.8f, -2.88f, -1.12f, 1.6f, 3.38f, 2.24f).texOffs(97, 95).addBox(-0.48f, -4.8f, -0.64f, 0.96f, 2.4f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, 4.9f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb5_-1", CubeListBuilder.create().texOffs(24, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(213, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, 5.9f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb5_1", CubeListBuilder.create().texOffs(30, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(217, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, 5.9f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(195, 83).addBox(-0.8f, -2.7f, -1.12f, 1.6f, 3.2f, 2.24f).texOffs(102, 95).addBox(-0.48f, -4.5f, -0.64f, 0.96f, 2.25f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, 8.2f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb6_-1", CubeListBuilder.create().texOffs(36, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(221, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, 9.2f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb6_1", CubeListBuilder.create().texOffs(42, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(225, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, 9.2f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(203, 83).addBox(-0.8f, -2.52f, -1.12f, 1.6f, 3.02f, 2.24f).texOffs(107, 95).addBox(-0.48f, -4.2f, -0.64f, 0.96f, 2.1f, 1.28f),
                PartPose.offsetAndRotation(0.0f, -6.8f, 11.5f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb7_-1", CubeListBuilder.create().texOffs(48, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(229, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(-4.6f, -5.4f, 12.5f, -0.6f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spineb7_1", CubeListBuilder.create().texOffs(54, 95).addBox(-0.55f, -1.56f, -0.77f, 1.1f, 2.06f, 1.54f).texOffs(233, 95).addBox(-0.33f, -2.6f, -0.44f, 0.66f, 1.3f, 0.88f),
                PartPose.offsetAndRotation(4.6f, -5.4f, 12.5f, -0.6f, 0.0f, 0.0f));
        PartDefinition p25 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 27).addBox(-5.6f, -5.0f, -6.8f, 11.2f, 10.4f, 8.4f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -12.0f, -0.42f, 0.0f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("neckb", CubeListBuilder.create().texOffs(135, 27).addBox(-4.8f, -4.3f, -6.6f, 9.6f, 9.0f, 7.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -6.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("neckc", CubeListBuilder.create().texOffs(111, 46).addBox(-4.2f, -3.8f, -5.0f, 8.4f, 8.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.6f, 0.2f, 0.0f, 0.0f));
        p25.addOrReplaceChild("spinen0", CubeListBuilder.create().texOffs(144, 90).addBox(-0.7f, -2.4f, -0.98f, 1.4f, 2.9f, 1.96f).texOffs(122, 95).addBox(-0.42f, -4.0f, -0.56f, 0.84f, 2.0f, 1.12f),
                PartPose.offsetAndRotation(0.0f, -4.6f, -3.0f, -0.6f, 0.0f, 0.0f));
        p26.addOrReplaceChild("spinen1", CubeListBuilder.create().texOffs(151, 90).addBox(-0.7f, -2.16f, -0.98f, 1.4f, 2.66f, 1.96f).texOffs(237, 95).addBox(-0.42f, -3.6f, -0.56f, 0.84f, 1.8f, 1.12f),
                PartPose.offsetAndRotation(0.0f, -4.1f, -3.0f, -0.6f, 0.0f, 0.0f));
        p27.addOrReplaceChild("spinen2", CubeListBuilder.create().texOffs(158, 90).addBox(-0.7f, -1.92f, -0.98f, 1.4f, 2.42f, 1.96f).texOffs(241, 95).addBox(-0.42f, -3.2f, -0.56f, 0.84f, 1.6f, 1.12f),
                PartPose.offsetAndRotation(0.0f, -3.6f, -3.0f, -0.6f, 0.0f, 0.0f));
        p25.addOrReplaceChild("torc", CubeListBuilder.create().texOffs(169, 46).addBox(-6.0f, -5.4f, -1.0f, 12.0f, 11.2f, 2.0f).texOffs(229, 83).addBox(-1.6f, 4.6f, -1.8f, 3.2f, 3.2f, 1.6f),
                PartPose.offset(0.0f, 0.2f, -3.4f));
        PartDefinition p32 = p27.addOrReplaceChild("head", CubeListBuilder.create().texOffs(170, 27).addBox(-5.0f, -4.6f, -6.4f, 10.0f, 8.2f, 7.4f).texOffs(78, 46).addBox(-3.9f, -2.6f, -14.6f, 7.8f, 4.8f, 8.6f).texOffs(54, 73).addBox(-2.4f, -3.6f, -13.6f, 4.8f, 1.4f, 8.0f).texOffs(211, 83).addBox(-3.2f, -3.2f, -16.0f, 6.4f, 2.6f, 2.4f).texOffs(123, 73).addBox(-3.4f, 1.9f, -14.0f, 6.8f, 0.6f, 8.4f),
                PartPose.offsetAndRotation(0.0f, -0.2f, -4.4f, 0.42f, 0.0f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 61).addBox(-3.4f, 0.0f, -8.8f, 6.8f, 2.2f, 9.6f).texOffs(149, 61).addBox(-2.7f, -0.35f, -8.2f, 5.4f, 0.6f, 8.6f).texOffs(0, 83).addBox(-4.4f, -0.8f, -1.4f, 8.8f, 3.0f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 2.5f, -5.4f, 0.06f, 0.0f, 0.0f));
        PartDefinition p34 = p32.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(154, 73).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 5.4f),
                PartPose.offsetAndRotation(-3.6f, -4.0f, -0.4f, 0.35f, -0.35f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(188, 73).addBox(-1.1f, -1.1f, 0.0f, 2.2f, 2.2f, 5.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.4f, 0.1f, 0.0f));
        p35.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(25, 83).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.45f, 0.2f, 0.0f));
        p32.addOrReplaceChild("hornb_r", CubeListBuilder.create().texOffs(38, 83).addBox(-0.9f, -0.9f, 0.0f, 1.8f, 1.8f, 4.6f),
                PartPose.offsetAndRotation(-4.8f, -1.0f, -0.4f, 0.1f, -0.75f, 0.0f));
        p33.addOrReplaceChild("hornc_r", CubeListBuilder.create().texOffs(125, 83).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 3.8f),
                PartPose.offsetAndRotation(-4.2f, 1.0f, 1.0f, -0.2f, -0.7f, 0.0f));
        p32.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(138, 95).addBox(-1.6f, -0.85f, -0.5f, 3.2f, 1.7f, 1.1f),
                PartPose.offsetAndRotation(-4.4f, -2.4f, -6.0f, 0.0f, 0.6f, 0.2f));
        p32.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(77, 83).addBox(-2.3f, -0.8f, -1.0f, 4.6f, 1.6f, 4.0f),
                PartPose.offsetAndRotation(-4.0f, -3.9f, -6.0f, 0.12f, 0.45f, 0.4f));
        p32.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(156, 95).addBox(-0.9f, -0.7f, -0.4f, 1.8f, 1.4f, 0.8f),
                PartPose.offset(-1.7f, -2.8f, -16.0f));
        p32.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(185, 90).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offset(-3.2f, 2.0f, -15.0f));
        p32.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(245, 95).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.5f, 0.8f),
                PartPose.offset(-3.2f, 2.0f, -12.6f));
        p32.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(249, 95).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.9f, 0.8f),
                PartPose.offset(-3.2f, 2.0f, -10.6f));
        p32.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(32, 99).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(-3.2f, 2.0f, -8.6f));
        p33.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(126, 95).addBox(-0.4f, -2.4f, -0.4f, 0.8f, 2.4f, 0.8f),
                PartPose.offset(-2.8f, 0.2f, -8.0f));
        p33.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(36, 99).addBox(-0.4f, -1.2f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(-2.8f, 0.2f, -6.0f));
        p33.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(0, 99).addBox(-0.4f, -1.4f, -0.4f, 0.8f, 1.4f, 0.8f),
                PartPose.offset(-2.8f, 0.2f, -4.0f));
        PartDefinition p49 = p32.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(171, 73).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 5.4f),
                PartPose.offsetAndRotation(3.6f, -4.0f, -0.4f, 0.35f, 0.35f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(204, 73).addBox(-1.1f, -1.1f, 0.0f, 2.2f, 2.2f, 5.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.4f, -0.1f, 0.0f));
        p50.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(51, 83).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, 0.45f, -0.2f, 0.0f));
        p32.addOrReplaceChild("hornb_l", CubeListBuilder.create().texOffs(64, 83).addBox(-0.9f, -0.9f, 0.0f, 1.8f, 1.8f, 4.6f),
                PartPose.offsetAndRotation(4.8f, -1.0f, -0.4f, 0.1f, 0.75f, 0.0f));
        p33.addOrReplaceChild("hornc_l", CubeListBuilder.create().texOffs(136, 83).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 3.8f),
                PartPose.offsetAndRotation(4.2f, 1.0f, 1.0f, -0.2f, 0.7f, 0.0f));
        p32.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(147, 95).addBox(-1.6f, -0.85f, -0.5f, 3.2f, 1.7f, 1.1f),
                PartPose.offsetAndRotation(4.4f, -2.4f, -6.0f, 0.0f, -0.6f, -0.2f));
        p32.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(95, 83).addBox(-2.3f, -0.8f, -1.0f, 4.6f, 1.6f, 4.0f),
                PartPose.offsetAndRotation(4.0f, -3.9f, -6.0f, 0.12f, -0.45f, -0.4f));
        p32.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(162, 95).addBox(-0.9f, -0.7f, -0.4f, 1.8f, 1.4f, 0.8f),
                PartPose.offset(1.7f, -2.8f, -16.0f));
        p32.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(190, 90).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offset(3.2f, 2.0f, -15.0f));
        p32.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(4, 99).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.5f, 0.8f),
                PartPose.offset(3.2f, 2.0f, -12.6f));
        p32.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(8, 99).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.9f, 0.8f),
                PartPose.offset(3.2f, 2.0f, -10.6f));
        p32.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(40, 99).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(3.2f, 2.0f, -8.6f));
        p33.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(130, 95).addBox(-0.4f, -2.4f, -0.4f, 0.8f, 2.4f, 0.8f),
                PartPose.offset(2.8f, 0.2f, -8.0f));
        p33.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(44, 99).addBox(-0.4f, -1.2f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(2.8f, 0.2f, -6.0f));
        p33.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(12, 99).addBox(-0.4f, -1.4f, -0.4f, 0.8f, 1.4f, 0.8f),
                PartPose.offset(2.8f, 0.2f, -4.0f));
        p50.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(239, 83).addBox(-1.9f, -1.9f, -0.6f, 3.8f, 3.8f, 1.2f),
                PartPose.offset(0.0f, 0.0f, 2.4f));
        PartDefinition p65 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(32, 46).addBox(-2.5f, -2.6f, -3.4f, 5.0f, 8.4f, 6.4f),
                PartPose.offset(-7.0f, 12.6f, -7.0f));
        PartDefinition p66 = p65.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(81, 61).addBox(-2.0f, -1.0f, -2.2f, 4.0f, 6.0f, 4.4f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p67 = p66.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(177, 61).addBox(-3.1f, -0.3f, -4.0f, 6.2f, 2.2f, 7.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p66.addOrReplaceChild("spk_0", CubeListBuilder.create().texOffs(195, 90).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 3.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 2.0f, -1.9f, 0.0f, 0.0f));
        p67.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(0, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-2.4f, 0.8f, -3.8f, 0.3f, 0.18f, 0.0f));
        p67.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(9, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-0.8f, 0.8f, -3.8f, 0.3f, 0.06f, 0.0f));
        p67.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(18, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(0.8f, 0.8f, -3.8f, 0.3f, -0.06f, 0.0f));
        p67.addOrReplaceChild("c_0_3", CubeListBuilder.create().texOffs(27, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(2.4f, 0.8f, -3.8f, 0.3f, -0.18f, 0.0f));
        PartDefinition p73 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(55, 46).addBox(-2.5f, -2.6f, -3.4f, 5.0f, 8.4f, 6.4f),
                PartPose.offset(7.0f, 12.6f, -7.0f));
        PartDefinition p74 = p73.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(98, 61).addBox(-2.0f, -1.0f, -2.2f, 4.0f, 6.0f, 4.4f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p75 = p74.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(204, 61).addBox(-3.1f, -0.3f, -4.0f, 6.2f, 2.2f, 7.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p74.addOrReplaceChild("spk_1", CubeListBuilder.create().texOffs(200, 90).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 3.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 2.0f, -1.9f, 0.0f, 0.0f));
        p75.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(36, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-2.4f, 0.8f, -3.8f, 0.3f, 0.18f, 0.0f));
        p75.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(45, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-0.8f, 0.8f, -3.8f, 0.3f, 0.06f, 0.0f));
        p75.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(54, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(0.8f, 0.8f, -3.8f, 0.3f, -0.06f, 0.0f));
        p75.addOrReplaceChild("c_1_3", CubeListBuilder.create().texOffs(63, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(2.4f, 0.8f, -3.8f, 0.3f, -0.18f, 0.0f));
        PartDefinition p81 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(79, 27).addBox(-2.9f, -2.6f, -4.2f, 5.8f, 9.0f, 8.2f),
                PartPose.offset(-7.4f, 11.6f, 8.4f));
        PartDefinition p82 = p81.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(115, 61).addBox(-2.0f, -1.0f, -2.2f, 4.0f, 6.6f, 4.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p83 = p82.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(0, 73).addBox(-3.1f, 0.0f, -4.0f, 6.2f, 2.2f, 7.0f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p82.addOrReplaceChild("spk_2", CubeListBuilder.create().texOffs(205, 90).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 3.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 2.0f, -1.9f, 0.0f, 0.0f));
        p83.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(72, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-2.4f, 1.1f, -3.8f, 0.3f, 0.18f, 0.0f));
        p83.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(81, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-0.8f, 1.1f, -3.8f, 0.3f, 0.06f, 0.0f));
        p83.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(90, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(0.8f, 1.1f, -3.8f, 0.3f, -0.06f, 0.0f));
        p83.addOrReplaceChild("c_2_3", CubeListBuilder.create().texOffs(99, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(2.4f, 1.1f, -3.8f, 0.3f, -0.18f, 0.0f));
        PartDefinition p89 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(107, 27).addBox(-2.9f, -2.6f, -4.2f, 5.8f, 9.0f, 8.2f),
                PartPose.offset(7.4f, 11.6f, 8.4f));
        PartDefinition p90 = p89.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(132, 61).addBox(-2.0f, -1.0f, -2.2f, 4.0f, 6.6f, 4.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p91 = p90.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(27, 73).addBox(-3.1f, 0.0f, -4.0f, 6.2f, 2.2f, 7.0f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p90.addOrReplaceChild("spk_3", CubeListBuilder.create().texOffs(210, 90).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 3.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 2.0f, -1.9f, 0.0f, 0.0f));
        p91.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(108, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-2.4f, 1.1f, -3.8f, 0.3f, 0.18f, 0.0f));
        p91.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(117, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(-0.8f, 1.1f, -3.8f, 0.3f, 0.06f, 0.0f));
        p91.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(126, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(0.8f, 1.1f, -3.8f, 0.3f, -0.06f, 0.0f));
        p91.addOrReplaceChild("c_3_3", CubeListBuilder.create().texOffs(135, 90).addBox(-0.6f, -0.6f, -2.8f, 1.2f, 1.6f, 3.0f),
                PartPose.offsetAndRotation(2.4f, 1.1f, -3.8f, 0.3f, -0.18f, 0.0f));
        PartDefinition p97 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(40, 27).addBox(-6.0f, -5.0f, -0.3f, 12.0f, 10.2f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 13.0f, -0.1f, 0.0f, 0.0f));
        PartDefinition p98 = p97.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(205, 27).addBox(-5.04f, -4.15f, -0.3f, 10.08f, 8.466f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p99 = p98.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 46).addBox(-4.2336f, -3.4445f, -0.3f, 8.4672f, 7.0268f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p100 = p99.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(140, 46).addBox(-3.5562f, -2.8589f, -0.3f, 7.1124f, 5.8322f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p101 = p100.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(197, 46).addBox(-2.9872f, -2.3729f, -0.3f, 5.9745f, 4.8407f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p102 = p101.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(33, 61).addBox(-2.5093f, -1.9695f, -0.3f, 5.0185f, 4.0178f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p103 = p102.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(58, 61).addBox(-2.1078f, -1.6347f, -0.3f, 4.2156f, 3.3348f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        PartDefinition p104 = p103.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(80, 73).addBox(-1.7705f, -1.3568f, -0.3f, 3.5411f, 2.7679f, 7.2f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        p104.addOrReplaceChild("tail8", CubeListBuilder.create().texOffs(102, 73).addBox(-1.4873f, -1.1261f, -0.3f, 2.9745f, 2.2973f, 7.2f).texOffs(220, 73).addBox(-1.6f, -1.6f, 5.8f, 3.2f, 3.2f, 4.0f).texOffs(113, 83).addBox(-0.8f, -0.8f, 9.4f, 1.6f, 1.6f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.4f, 0.02f, 0.0f, 0.0f));
        p97.addOrReplaceChild("spinet0", CubeListBuilder.create().texOffs(165, 90).addBox(-0.7f, -2.4f, -0.98f, 1.4f, 2.9f, 1.96f).texOffs(134, 95).addBox(-0.42f, -4.0f, -0.56f, 0.84f, 2.0f, 1.12f),
                PartPose.offsetAndRotation(0.0f, -4.8f, 3.0f, -0.6f, 0.0f, 0.0f));
        p98.addOrReplaceChild("spinet1", CubeListBuilder.create().texOffs(172, 90).addBox(-0.66f, -2.208f, -0.924f, 1.32f, 2.708f, 1.848f).texOffs(16, 99).addBox(-0.396f, -3.68f, -0.528f, 0.792f, 1.84f, 1.056f),
                PartPose.offsetAndRotation(0.0f, -3.984f, 3.0f, -0.6f, 0.0f, 0.0f));
        p99.addOrReplaceChild("spinet2", CubeListBuilder.create().texOffs(179, 90).addBox(-0.62f, -2.016f, -0.868f, 1.24f, 2.516f, 1.736f).texOffs(20, 99).addBox(-0.372f, -3.36f, -0.496f, 0.744f, 1.68f, 0.992f),
                PartPose.offsetAndRotation(0.0f, -3.3067f, 3.0f, -0.6f, 0.0f, 0.0f));
        p100.addOrReplaceChild("spinet3", CubeListBuilder.create().texOffs(60, 95).addBox(-0.58f, -1.824f, -0.812f, 1.16f, 2.324f, 1.624f).texOffs(24, 99).addBox(-0.348f, -3.04f, -0.464f, 0.696f, 1.52f, 0.928f),
                PartPose.offsetAndRotation(0.0f, -2.7446f, 3.0f, -0.6f, 0.0f, 0.0f));
        p101.addOrReplaceChild("spinet4", CubeListBuilder.create().texOffs(66, 95).addBox(-0.54f, -1.632f, -0.756f, 1.08f, 2.132f, 1.512f).texOffs(28, 99).addBox(-0.324f, -2.72f, -0.432f, 0.648f, 1.36f, 0.864f),
                PartPose.offsetAndRotation(0.0f, -2.278f, 3.0f, -0.6f, 0.0f, 0.0f));
        p102.addOrReplaceChild("spinet5", CubeListBuilder.create().texOffs(112, 95).addBox(-0.5f, -1.44f, -0.7f, 1.0f, 1.94f, 1.4f).texOffs(48, 99).addBox(-0.3f, -2.4f, -0.4f, 0.6f, 1.2f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -1.8907f, 3.0f, -0.6f, 0.0f, 0.0f));
        p103.addOrReplaceChild("spinet6", CubeListBuilder.create().texOffs(117, 95).addBox(-0.46f, -1.248f, -0.644f, 0.92f, 1.748f, 1.288f).texOffs(51, 99).addBox(-0.276f, -2.08f, -0.368f, 0.552f, 1.04f, 0.736f),
                PartPose.offsetAndRotation(0.0f, -1.5693f, 3.0f, -0.6f, 0.0f, 0.0f));
        p104.addOrReplaceChild("spinet7", CubeListBuilder.create().texOffs(168, 95).addBox(-0.42f, -1.056f, -0.588f, 0.84f, 1.556f, 1.176f).texOffs(54, 99).addBox(-0.252f, -1.76f, -0.336f, 0.504f, 0.88f, 0.672f),
                PartPose.offsetAndRotation(0.0f, -1.3025f, 3.0f, -0.6f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
