package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** fenrir (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class FenrirGeo {
    private FenrirGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;ruff=body/ruff;neck=body/neck;head=body/neck/head;jaw=body/neck/head/jaw;ear_r=body/neck/head/ear_r;eye_r=body/neck/head/eye_r;cheek_r=body/neck/head/cheek_r;ear_l=body/neck/head/ear_l;eye_l=body/neck/head/eye_l;cheek_l=body/neck/head/cheek_l;collar=body/neck/collar;chain0=body/neck/collar/chain0;chain1=body/neck/collar/chain0/chain1;chain2=body/neck/collar/chain0/chain1/chain2;chain3=body/neck/collar/chain0/chain1/chain2/chain3;chain4=body/neck/collar/chain0/chain1/chain2/chain3/chain4;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;cuff0=leg0/low0/cuff0;cuffb0=leg0/low0/cuff0/cuffb0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;cuff1=leg1/low1/cuff1;cuffb1=leg1/low1/cuff1/cuffb1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.2f, -0.4f, 4.4f, 1.5f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -5.0f, -9.6f, 8.0f, 10.2f, 8.6f).texOffs(64, 0).addBox(-3.1f, -4.4f, -1.6f, 6.2f, 7.6f, 7.2f).texOffs(209, 0).addBox(-3.5f, -4.6f, 4.4f, 7.0f, 7.6f, 5.4f).texOffs(14, 19).addBox(-3.0f, -6.4f, -9.0f, 6.0f, 2.0f, 8.4f),
                PartPose.offset(0.0f, 9.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(84, 40).addBox(-1.8f, -3.89f, 0.0f, 3.6f, 3.89f, 0.0f).texOffs(163, 32).addBox(0.0f, -3.89f, -0.8f, 0.0f, 3.89f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -5.6f, -9.2f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(62, 40).addBox(-1.8f, -4.23f, 0.0f, 3.6f, 4.23f, 0.0f).texOffs(169, 32).addBox(0.0f, -4.23f, -0.8f, 0.0f, 4.23f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -5.6f, -7.1f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(70, 40).addBox(-1.8f, -4.23f, 0.0f, 3.6f, 4.23f, 0.0f).texOffs(175, 32).addBox(0.0f, -4.23f, -0.8f, 0.0f, 4.23f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -5.6f, -5.0f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(92, 40).addBox(-1.8f, -3.89f, 0.0f, 3.6f, 3.89f, 0.0f).texOffs(181, 32).addBox(0.0f, -3.89f, -0.8f, 0.0f, 3.89f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -5.6f, -2.9f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(100, 40).addBox(-1.8f, -3.55f, 0.0f, 3.6f, 3.55f, 0.0f).texOffs(187, 32).addBox(0.0f, -3.55f, -0.8f, 0.0f, 3.55f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -4.0f, -0.8f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(108, 40).addBox(-1.8f, -3.21f, 0.0f, 3.6f, 3.21f, 0.0f).texOffs(32, 40).addBox(0.0f, -3.21f, -0.8f, 0.0f, 3.21f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 1.3f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(148, 40).addBox(-1.8f, -2.87f, 0.0f, 3.6f, 2.87f, 0.0f).texOffs(38, 40).addBox(0.0f, -2.87f, -0.8f, 0.0f, 2.87f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 3.4f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(156, 40).addBox(-1.8f, -2.53f, 0.0f, 3.6f, 2.53f, 0.0f).texOffs(44, 40).addBox(0.0f, -2.53f, -0.8f, 0.0f, 2.53f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 5.5f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(164, 40).addBox(-1.8f, -2.19f, 0.0f, 3.6f, 2.19f, 0.0f).texOffs(78, 40).addBox(0.0f, -2.19f, -0.8f, 0.0f, 2.19f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 7.6f, -0.9f, 0.0f, 0.0f));
        p0.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(34, 0).addBox(-4.9f, -5.8f, -2.0f, 9.8f, 11.0f, 4.8f).texOffs(145, 0).addBox(-4.3f, -5.2f, -3.6f, 8.6f, 10.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -1.2f, -8.8f, 0.1f, 0.0f, 0.0f));
        PartDefinition p11 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(91, 0).addBox(-3.2f, -3.4f, -5.6f, 6.4f, 7.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, -1.8f, -10.0f, 0.35f, 0.0f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("head", CubeListBuilder.create().texOffs(118, 0).addBox(-3.6f, -3.8f, -5.6f, 7.2f, 7.0f, 6.2f).texOffs(205, 32).addBox(-2.8f, -4.4f, -4.6f, 5.6f, 1.0f, 5.0f).texOffs(137, 19).addBox(-1.9f, -1.6f, -11.0f, 3.8f, 2.9f, 6.0f).texOffs(121, 32).addBox(-1.3f, -2.3f, -10.4f, 2.6f, 1.1f, 5.4f).texOffs(172, 40).addBox(-1.0f, -2.0f, -11.7f, 2.0f, 1.5f, 1.2f).texOffs(30, 32).addBox(-1.7f, 1.1f, -10.6f, 3.4f, 0.5f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -5.0f, -0.3f, 0.0f, 0.0f));
        PartDefinition p13 = p12.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(191, 19).addBox(-1.6f, 0.0f, -5.4f, 3.2f, 1.5f, 6.4f).texOffs(227, 32).addBox(-1.1f, -0.3f, -5.0f, 2.2f, 0.5f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -5.0f, 0.05f, 0.0f, 0.0f));
        p12.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(116, 40).addBox(-1.2f, -2.6f, -0.5f, 2.4f, 2.8f, 1.1f).texOffs(251, 40).addBox(-0.8f, -4.4f, -0.35f, 1.6f, 2.0f, 0.8f).texOffs(65, 46).addBox(-0.7f, -2.2f, -0.7f, 1.4f, 2.2f, 0.3f),
                PartPose.offsetAndRotation(-2.3f, -3.6f, -1.4f, -0.15f, 0.2f, -0.16f));
        p12.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(92, 46).addBox(-0.95f, -0.5f, -0.3f, 1.9f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(-2.1f, -1.5f, -5.6f, 0.0f, 0.35f, 0.3f));
        p12.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(130, 40).addBox(-1.4f, -0.5f, -0.4f, 2.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(-2.1f, -2.3f, -5.6f, 0.1f, 0.2f, 0.38f));
        p12.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(77, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.2f, 0.6f),
                PartPose.offset(-1.45f, 1.2f, -10.2f));
        p12.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(104, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.1f, 0.6f),
                PartPose.offset(-1.45f, 1.2f, -8.4f));
        p12.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(107, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.3f, 0.6f),
                PartPose.offset(-1.45f, 1.2f, -7.2f));
        p12.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(110, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 0.9f, 0.6f),
                PartPose.offset(-1.45f, 1.2f, -6.0f));
        p13.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(80, 46).addBox(-0.28f, -1.9f, -0.28f, 0.56f, 1.9f, 0.56f),
                PartPose.offset(-1.25f, 0.2f, -4.6f));
        p13.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(113, 46).addBox(-0.28f, -0.9f, -0.28f, 0.56f, 0.9f, 0.56f),
                PartPose.offset(-1.25f, 0.2f, -3.2f));
        p13.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(116, 46).addBox(-0.28f, -1.0f, -0.28f, 0.56f, 1.0f, 0.56f),
                PartPose.offset(-1.25f, 0.2f, -2.0f));
        p12.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(193, 32).addBox(-3.0f, -2.6f, 0.0f, 3.0f, 6.4f, 0.0f).texOffs(50, 40).addBox(-2.6f, -2.0f, 1.8f, 2.6f, 6.0f, 0.0f),
                PartPose.offsetAndRotation(-3.4f, -0.6f, -2.4f, 0.0f, 0.6f, -0.15f));
        p12.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(123, 40).addBox(-1.2f, -2.6f, -0.5f, 2.4f, 2.8f, 1.1f).texOffs(0, 46).addBox(-0.8f, -4.4f, -0.35f, 1.6f, 2.0f, 0.8f).texOffs(69, 46).addBox(-0.7f, -2.2f, -0.7f, 1.4f, 2.2f, 0.3f),
                PartPose.offsetAndRotation(2.3f, -3.6f, -1.4f, -0.15f, -0.2f, 0.16f));
        p12.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(98, 46).addBox(-0.95f, -0.5f, -0.3f, 1.9f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(2.1f, -1.5f, -5.6f, 0.0f, -0.35f, -0.3f));
        p12.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(139, 40).addBox(-1.4f, -0.5f, -0.4f, 2.8f, 1.0f, 1.6f),
                PartPose.offsetAndRotation(2.1f, -2.3f, -5.6f, 0.1f, -0.2f, -0.38f));
        p12.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(83, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.2f, 0.6f),
                PartPose.offset(1.45f, 1.2f, -10.2f));
        p12.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(119, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.1f, 0.6f),
                PartPose.offset(1.45f, 1.2f, -8.4f));
        p12.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(122, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.3f, 0.6f),
                PartPose.offset(1.45f, 1.2f, -7.2f));
        p12.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(125, 46).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 0.9f, 0.6f),
                PartPose.offset(1.45f, 1.2f, -6.0f));
        p13.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(86, 46).addBox(-0.28f, -1.9f, -0.28f, 0.56f, 1.9f, 0.56f),
                PartPose.offset(1.25f, 0.2f, -4.6f));
        p13.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(128, 46).addBox(-0.28f, -0.9f, -0.28f, 0.56f, 0.9f, 0.56f),
                PartPose.offset(1.25f, 0.2f, -3.2f));
        p13.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(131, 46).addBox(-0.28f, -1.0f, -0.28f, 0.56f, 1.0f, 0.56f),
                PartPose.offset(1.25f, 0.2f, -2.0f));
        p12.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(199, 32).addBox(0.0f, -2.6f, 0.0f, 3.0f, 6.4f, 0.0f).texOffs(56, 40).addBox(0.0f, -2.0f, 1.8f, 2.6f, 6.0f, 0.0f),
                PartPose.offsetAndRotation(3.4f, -0.6f, -2.4f, 0.0f, -0.6f, 0.15f));
        PartDefinition p36 = p11.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(43, 19).addBox(-3.7f, -3.9f, -0.7f, 7.4f, 8.0f, 1.4f),
                PartPose.offset(0.0f, 0.2f, -0.6f));
        PartDefinition p37 = p36.addOrReplaceChild("chain0", CubeListBuilder.create().texOffs(73, 46).addBox(-0.7f, 0.0f, -0.25f, 1.4f, 2.1f, 0.5f),
                PartPose.offsetAndRotation(1.6f, 3.8f, 0.0f, 0.1f, 0.0f, 0.12f));
        PartDefinition p38 = p37.addOrReplaceChild("chain1", CubeListBuilder.create().texOffs(73, 46).addBox(-0.7f, 0.0f, -0.25f, 1.4f, 2.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 1.57f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("chain2", CubeListBuilder.create().texOffs(73, 46).addBox(-0.7f, 0.0f, -0.25f, 1.4f, 2.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 1.57f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("chain3", CubeListBuilder.create().texOffs(73, 46).addBox(-0.7f, 0.0f, -0.25f, 1.4f, 2.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 1.57f, 0.0f));
        p40.addOrReplaceChild("chain4", CubeListBuilder.create().texOffs(73, 46).addBox(-0.7f, 0.0f, -0.25f, 1.4f, 2.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 0.0f, 1.57f, 0.0f));
        PartDefinition p42 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(234, 0).addBox(-1.6f, -3.0f, -1.9f, 3.2f, 9.2f, 3.8f).texOffs(61, 19).addBox(-1.9f, -3.6f, -2.4f, 3.8f, 5.0f, 4.8f),
                PartPose.offset(-2.7f, 10.4f, -6.2f));
        PartDefinition p43 = p42.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(97, 19).addBox(-1.2f, -1.0f, -1.3f, 2.4f, 7.4f, 2.6f).texOffs(14, 32).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.6f, 1.6f).texOffs(242, 32).addBox(-1.7f, 4.0f, -1.8f, 3.4f, 1.5f, 3.6f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(49, 32).addBox(-1.8f, 0.2f, -3.1f, 3.6f, 2.0f, 5.0f).texOffs(179, 40).addBox(-1.836f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(185, 40).addBox(-0.72f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(191, 40).addBox(0.396f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p44.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(5, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.116f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        p44.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(10, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        p44.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(15, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.116f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p48 = p43.addOrReplaceChild("cuff0", CubeListBuilder.create().texOffs(89, 46).addBox(-0.5f, 0.0f, -0.25f, 1.0f, 2.0f, 0.5f),
                PartPose.offsetAndRotation(-1.6f, 4.8f, 0.0f, 0.0f, 0.0f, 0.2f));
        p48.addOrReplaceChild("cuffb0", CubeListBuilder.create().texOffs(89, 46).addBox(-0.5f, 0.0f, -0.25f, 1.0f, 2.0f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 1.57f, 0.0f));
        PartDefinition p50 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 19).addBox(-1.6f, -3.0f, -1.9f, 3.2f, 9.2f, 3.8f).texOffs(79, 19).addBox(-1.9f, -3.6f, -2.4f, 3.8f, 5.0f, 4.8f),
                PartPose.offset(2.7f, 10.4f, -6.2f));
        PartDefinition p51 = p50.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(107, 19).addBox(-1.2f, -1.0f, -1.3f, 2.4f, 7.4f, 2.6f).texOffs(18, 32).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.6f, 1.6f).texOffs(0, 40).addBox(-1.7f, 4.0f, -1.8f, 3.4f, 1.5f, 3.6f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p52 = p51.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(67, 32).addBox(-1.8f, 0.2f, -3.1f, 3.6f, 2.0f, 5.0f).texOffs(197, 40).addBox(-1.836f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(203, 40).addBox(-0.72f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(209, 40).addBox(0.396f, 0.5f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p52.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(20, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.116f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        p52.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(25, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        p52.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(30, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.116f, 1.3f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p56 = p51.addOrReplaceChild("cuff1", CubeListBuilder.create().texOffs(89, 46).addBox(-0.5f, 0.0f, -0.25f, 1.0f, 2.0f, 0.5f),
                PartPose.offsetAndRotation(1.6f, 4.8f, 0.0f, 0.0f, 0.0f, -0.2f));
        p56.addOrReplaceChild("cuffb1", CubeListBuilder.create().texOffs(89, 46).addBox(-0.5f, 0.0f, -0.25f, 1.0f, 2.0f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 1.57f, 0.0f));
        PartDefinition p58 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(169, 0).addBox(-1.9f, -3.4f, -3.1f, 3.8f, 7.8f, 6.2f).texOffs(241, 19).addBox(-1.5f, 3.8f, -1.9f, 3.0f, 3.4f, 3.8f),
                PartPose.offset(-2.7f, 9.4f, 6.8f));
        PartDefinition p59 = p58.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(117, 19).addBox(-1.2f, -1.0f, -1.3f, 2.4f, 7.4f, 2.6f).texOffs(22, 32).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.6f, 1.6f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(14, 40).addBox(-1.1f, -1.0f, -1.1f, 2.2f, 3.8f, 2.0f).texOffs(85, 32).addBox(-1.8f, 2.4f, -3.1f, 3.6f, 2.0f, 5.0f).texOffs(215, 40).addBox(-1.836f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(221, 40).addBox(-0.72f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(227, 40).addBox(0.396f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p60.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(35, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.116f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        p60.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(40, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        p60.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(45, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.116f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p64 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(189, 0).addBox(-1.9f, -3.4f, -3.1f, 3.8f, 7.8f, 6.2f).texOffs(0, 32).addBox(-1.5f, 3.8f, -1.9f, 3.0f, 3.4f, 3.8f),
                PartPose.offset(2.7f, 9.4f, 6.8f));
        PartDefinition p65 = p64.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(127, 19).addBox(-1.2f, -1.0f, -1.3f, 2.4f, 7.4f, 2.6f).texOffs(26, 32).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.6f, 1.6f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(23, 40).addBox(-1.1f, -1.0f, -1.1f, 2.2f, 3.8f, 2.0f).texOffs(103, 32).addBox(-1.8f, 2.4f, -3.1f, 3.6f, 2.0f, 5.0f).texOffs(233, 40).addBox(-1.836f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(239, 40).addBox(-0.72f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f).texOffs(245, 40).addBox(0.396f, 2.7f, -3.7f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p66.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(50, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.116f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        p66.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(55, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        p66.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(60, 46).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.116f, 3.5f, -3.6f, 0.35f, 0.0f, 0.0f));
        PartDefinition p70 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(137, 32).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 3.9f),
                PartPose.offsetAndRotation(0.0f, -3.2f, 9.0f, -0.55f, 0.0f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(211, 19).addBox(-1.7f, -1.7f, -0.3f, 3.4f, 3.4f, 3.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.3f, 0.02f, 0.0f, 0.0f));
        PartDefinition p72 = p71.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(157, 19).addBox(-2.1f, -2.1f, -0.3f, 4.2f, 4.2f, 3.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.3f, 0.02f, 0.0f, 0.0f));
        PartDefinition p73 = p72.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(174, 19).addBox(-2.2f, -2.2f, -0.3f, 4.4f, 4.4f, 3.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.3f, 0.02f, 0.0f, 0.0f));
        PartDefinition p74 = p73.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(226, 19).addBox(-1.8f, -1.8f, -0.3f, 3.6f, 3.6f, 3.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.3f, 0.02f, 0.0f, 0.0f));
        p74.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(150, 32).addBox(-1.1f, -1.1f, -0.3f, 2.2f, 2.2f, 3.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.3f, 0.02f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
