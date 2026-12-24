package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** haetae (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class HaetaeGeo {
    private HaetaeGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;head=body/head;ruff=body/head/ruff;curl0=body/head/curl0;curl1=body/head/curl1;curl2=body/head/curl2;curl3=body/head/curl3;curl4=body/head/curl4;curl5=body/head/curl5;curl6=body/head/curl6;curl7=body/head/curl7;curl8=body/head/curl8;curl9=body/head/curl9;jaw=body/head/jaw;eye_r=body/head/eye_r;pup_r=body/head/eye_r/pup_r;ear_r=body/head/ear_r;nose_r=body/head/nose_r;flame_r=body/flame_r;eye_l=body/head/eye_l;pup_l=body/head/eye_l/pup_l;ear_l=body/head/ear_l;nose_l=body/head/nose_l;flame_l=body/flame_l;bellband=body/bellband;bell=body/bellband/bell;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.3f, -0.3f, 3.6f, 1.2f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.2f, -5.4f, -8.6f, 10.4f, 10.6f, 8.4f).texOffs(38, 0).addBox(-4.6f, -4.8f, -0.6f, 9.2f, 9.4f, 9.2f).texOffs(141, 0).addBox(-3.4f, 4.6f, -8.2f, 6.8f, 1.0f, 14.0f),
                PartPose.offset(0.0f, 10.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(196, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -7.0f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(206, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -4.6f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(216, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -2.2f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(226, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -5.2f, 0.2f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(236, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 2.6f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(246, 41).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 5.0f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(0, 48).addBox(-1.2f, -2.2f, -0.9f, 2.4f, 2.6f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 7.4f, -0.5f, 0.0f, 0.0f));
        PartDefinition p8 = p0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(109, 0).addBox(-4.5f, -5.4f, -6.4f, 9.0f, 9.2f, 7.0f).texOffs(218, 19).addBox(-3.2f, -0.6f, -9.8f, 6.4f, 3.0f, 4.4f).texOffs(167, 41).addBox(-2.2f, -1.8f, -10.2f, 4.4f, 1.8f, 3.0f).texOffs(36, 41).addBox(-2.8f, 2.0f, -9.4f, 5.6f, 0.6f, 5.0f),
                PartPose.offset(0.0f, -3.0f, -8.0f));
        p8.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(75, 0).addBox(-6.4f, -6.8f, -2.6f, 12.8f, 12.6f, 4.0f).texOffs(183, 0).addBox(-5.6f, -6.0f, 1.0f, 11.2f, 11.6f, 2.4f),
                PartPose.offset(0.0f, -0.6f, 0.4f));
        p8.addOrReplaceChild("curl0", CubeListBuilder.create().texOffs(140, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(-6.0052f, -2.1419f, -0.4f, 0.0f, 0.0f, 3.3929f));
        p8.addOrReplaceChild("curl1", CubeListBuilder.create().texOffs(154, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(-5.3033f, -3.8118f, -0.4f, 0.0f, 0.0f, 3.6861f));
        p8.addOrReplaceChild("curl2", CubeListBuilder.create().texOffs(168, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(-4.1486f, -5.2075f, -0.4f, 0.0f, 0.0f, 3.9794f));
        p8.addOrReplaceChild("curl3", CubeListBuilder.create().texOffs(182, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(-2.6398f, -6.2099f, -0.4f, 0.0f, 0.0f, 4.2726f));
        p8.addOrReplaceChild("curl4", CubeListBuilder.create().texOffs(196, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(-0.9057f, -6.7335f, -0.4f, 0.0f, 0.0f, 4.5658f));
        p8.addOrReplaceChild("curl5", CubeListBuilder.create().texOffs(210, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(0.9057f, -6.7335f, -0.4f, 0.0f, 0.0f, 4.859f));
        p8.addOrReplaceChild("curl6", CubeListBuilder.create().texOffs(224, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(2.6398f, -6.2099f, -0.4f, 0.0f, 0.0f, 5.1522f));
        p8.addOrReplaceChild("curl7", CubeListBuilder.create().texOffs(238, 33).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(4.1486f, -5.2075f, -0.4f, 0.0f, 0.0f, 5.4454f));
        p8.addOrReplaceChild("curl8", CubeListBuilder.create().texOffs(0, 41).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(5.3033f, -3.8118f, -0.4f, 0.0f, 0.0f, 5.7386f));
        p8.addOrReplaceChild("curl9", CubeListBuilder.create().texOffs(14, 41).addBox(-1.5f, -1.6f, -1.8f, 3.4f, 3.2f, 3.6f),
                PartPose.offsetAndRotation(6.0052f, -2.1419f, -0.4f, 0.0f, 0.0f, 6.0319f));
        PartDefinition p20 = p8.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 33).addBox(-2.8f, 0.0f, -4.4f, 5.6f, 1.9f, 5.4f).texOffs(150, 41).addBox(-2.0f, -0.3f, -4.0f, 4.0f, 0.6f, 4.4f).texOffs(48, 48).addBox(-2.2f, 1.5f, -4.2f, 4.4f, 1.8f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 2.5f, -5.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p21 = p8.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(10, 48).addBox(-1.2f, -2.4f, -1.2f, 2.4f, 2.6f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -5.2f, -4.0f, -0.3f, 0.0f, 0.0f));
        p21.addOrReplaceChild("horn1", CubeListBuilder.create().texOffs(20, 48).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.2f, 1.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 0.0f, -0.25f, 0.0f, 0.0f));
        PartDefinition p23 = p8.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(83, 48).addBox(-1.25f, -1.05f, -0.5f, 2.5f, 2.1f, 1.0f),
                PartPose.offsetAndRotation(-2.5f, -1.9f, -6.5f, 0.0f, 0.12f, 0.0f));
        p23.addOrReplaceChild("pup_r", CubeListBuilder.create().texOffs(14, 53).addBox(-0.4f, -0.4f, -0.05f, 0.8f, 0.8f, 0.1f),
                PartPose.offset(0.0f, 0.1f, -0.55f));
        p8.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(61, 48).addBox(-1.8f, -0.9f, -0.9f, 3.6f, 1.6f, 1.8f),
                PartPose.offsetAndRotation(-2.6f, -3.4f, -6.4f, 0.1f, 0.0f, 0.24f));
        p8.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(97, 48).addBox(-1.0f, -2.8f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-4.6f, -4.0f, -2.4f, 0.0f, 0.3f, -0.7f));
        p8.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(109, 48).addBox(-0.9f, -0.8f, -0.5f, 1.8f, 1.5f, 0.9f),
                PartPose.offset(-1.3f, -0.9f, -10.1f));
        p8.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(0, 53).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.1f, 0.8f),
                PartPose.offset(-2.3f, 2.2f, -9.0f));
        p20.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(8, 53).addBox(-0.32f, -1.3f, -0.32f, 0.64f, 1.4f, 0.64f),
                PartPose.offset(-1.9f, 0.1f, -3.8f));
        p0.addOrReplaceChild("flame_r", CubeListBuilder.create().texOffs(23, 19).addBox(-0.05f, -5.6f, 0.0f, 0.0f, 7.0f, 7.0f),
                PartPose.offsetAndRotation(-5.2f, 1.0f, -6.0f, 0.0f, -0.35f, 0.0f));
        PartDefinition p31 = p8.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(90, 48).addBox(-1.25f, -1.05f, -0.5f, 2.5f, 2.1f, 1.0f),
                PartPose.offsetAndRotation(2.5f, -1.9f, -6.5f, 0.0f, -0.12f, 0.0f));
        p31.addOrReplaceChild("pup_l", CubeListBuilder.create().texOffs(16, 53).addBox(-0.4f, -0.4f, -0.05f, 0.8f, 0.8f, 0.1f),
                PartPose.offset(0.0f, 0.1f, -0.55f));
        p8.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(72, 48).addBox(-1.8f, -0.9f, -0.9f, 3.6f, 1.6f, 1.8f),
                PartPose.offsetAndRotation(2.6f, -3.4f, -6.4f, 0.1f, 0.0f, -0.24f));
        p8.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(103, 48).addBox(-1.0f, -2.8f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(4.6f, -4.0f, -2.4f, 0.0f, -0.3f, 0.7f));
        p8.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(115, 48).addBox(-0.9f, -0.8f, -0.5f, 1.8f, 1.5f, 0.9f),
                PartPose.offset(1.3f, -0.9f, -10.1f));
        p8.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(4, 53).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.1f, 0.8f),
                PartPose.offset(2.3f, 2.2f, -9.0f));
        p20.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(11, 53).addBox(-0.32f, -1.3f, -0.32f, 0.64f, 1.4f, 0.64f),
                PartPose.offset(1.9f, 0.1f, -3.8f));
        p0.addOrReplaceChild("flame_l", CubeListBuilder.create().texOffs(37, 19).addBox(-0.05f, -5.6f, 0.0f, 0.0f, 7.0f, 7.0f),
                PartPose.offsetAndRotation(5.2f, 1.0f, -6.0f, 0.0f, 0.35f, 0.0f));
        PartDefinition p39 = p0.addOrReplaceChild("bellband", CubeListBuilder.create().texOffs(27, 48).addBox(-4.4f, -1.2f, -0.7f, 8.8f, 1.8f, 1.4f),
                PartPose.offsetAndRotation(0.0f, 2.6f, -8.4f, 0.25f, 0.0f, 0.0f));
        p39.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(58, 41).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 3.0f, 3.0f).texOffs(182, 41).addBox(-1.7f, 1.1f, -1.7f, 3.4f, 0.7f, 3.4f),
                PartPose.offset(0.0f, 0.7f, -0.8f));
        PartDefinition p41 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(51, 19).addBox(-2.1f, -3.0f, -2.2f, 4.2f, 8.6f, 4.4f).texOffs(87, 19).addBox(-2.4f, -3.6f, -2.7f, 4.8f, 5.0f, 5.4f),
                PartPose.offset(-3.5f, 11.6f, -5.6f));
        PartDefinition p42 = p41.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(162, 19).addBox(-1.65f, -1.0f, -1.75f, 3.3f, 6.2f, 3.5f).texOffs(142, 41).addBox(0.0f, 0.5f, 1.65f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(22, 33).addBox(-2.4f, 0.3f, -3.472f, 4.8f, 2.0f, 5.6f).texOffs(121, 48).addBox(-2.208f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(127, 48).addBox(-0.72f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(133, 48).addBox(0.768f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p43.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(193, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.488f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p43.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(198, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p43.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(203, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.488f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p47 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(69, 19).addBox(-2.1f, -3.0f, -2.2f, 4.2f, 8.6f, 4.4f).texOffs(108, 19).addBox(-2.4f, -3.6f, -2.7f, 4.8f, 5.0f, 5.4f),
                PartPose.offset(3.5f, 11.6f, -5.6f));
        PartDefinition p48 = p47.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(176, 19).addBox(-1.65f, -1.0f, -1.75f, 3.3f, 6.2f, 3.5f).texOffs(146, 41).addBox(0.0f, 0.5f, 1.65f, 0.0f, 4.4f, 1.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(43, 33).addBox(-2.4f, 0.3f, -3.472f, 4.8f, 2.0f, 5.6f).texOffs(139, 48).addBox(-2.208f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(145, 48).addBox(-0.72f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(151, 48).addBox(0.768f, 0.6f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p49.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(208, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.488f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p49.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(213, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        p49.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(218, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.488f, 1.4f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p53 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(211, 0).addBox(-2.4f, -3.4f, -3.2f, 4.8f, 7.4f, 6.4f).texOffs(106, 33).addBox(-2.0f, 3.4f, -2.2f, 4.0f, 3.4f, 4.4f),
                PartPose.offset(-3.6f, 10.6f, 5.2f));
        PartDefinition p54 = p53.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(190, 19).addBox(-1.65f, -1.0f, -1.75f, 3.3f, 6.4f, 3.5f).texOffs(28, 41).addBox(0.0f, 0.5f, 1.65f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(70, 41).addBox(-1.55f, -1.0f, -1.55f, 3.1f, 3.0f, 2.9f).texOffs(64, 33).addBox(-2.4f, 1.6f, -3.472f, 4.8f, 2.0f, 5.6f).texOffs(157, 48).addBox(-2.208f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(163, 48).addBox(-0.72f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(169, 48).addBox(0.768f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p55.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(223, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.488f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        p55.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(228, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        p55.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(233, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.488f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p59 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 19).addBox(-2.4f, -3.4f, -3.2f, 4.8f, 7.4f, 6.4f).texOffs(123, 33).addBox(-2.0f, 3.4f, -2.2f, 4.0f, 3.4f, 4.4f),
                PartPose.offset(3.6f, 10.6f, 5.2f));
        PartDefinition p60 = p59.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(204, 19).addBox(-1.65f, -1.0f, -1.75f, 3.3f, 6.4f, 3.5f).texOffs(32, 41).addBox(0.0f, 0.5f, 1.65f, 0.0f, 4.6f, 1.6f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(82, 41).addBox(-1.55f, -1.0f, -1.55f, 3.1f, 3.0f, 2.9f).texOffs(85, 33).addBox(-2.4f, 1.6f, -3.472f, 4.8f, 2.0f, 5.6f).texOffs(175, 48).addBox(-2.208f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(181, 48).addBox(-0.72f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f).texOffs(187, 48).addBox(0.768f, 1.9f, -4.072f, 1.44f, 1.7f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p61.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(238, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(-1.488f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        p61.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(243, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        p61.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(248, 48).addBox(-0.28f, -0.3f, -1.5f, 0.56f, 0.7f, 1.7f),
                PartPose.offsetAndRotation(1.488f, 2.7f, -3.972f, 0.35f, 0.0f, 0.0f));
        PartDefinition p65 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(94, 41).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 8.2f, 1.0f, 0.0f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(106, 41).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.45f, 0.0f, 0.0f));
        PartDefinition p67 = p66.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(118, 41).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.45f, 0.0f, 0.0f));
        p67.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(130, 41).addBox(-1.2f, -1.2f, -0.3f, 2.4f, 2.4f, 3.4f).texOffs(143, 19).addBox(-2.4f, -2.4f, 0.6f, 4.8f, 4.8f, 4.4f).texOffs(129, 19).addBox(-1.6f, -3.4f, 2.4f, 3.2f, 6.8f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.8f, 0.45f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
