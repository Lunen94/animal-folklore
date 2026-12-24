package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 기린 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class QilinGeo {
    private QilinGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;neck=body/neck;mane0=body/neck/mane0;mane1=body/neck/mane1;mane2=body/neck/mane2;mane3=body/neck/mane3;mane4=body/neck/mane4;mane5=body/neck/mane5;head=body/neck/head;jaw=body/neck/head/jaw;beard0=body/neck/head/jaw/beard0;ant_r=body/neck/head/ant_r;ant1_r=body/neck/head/ant_r/ant1_r;ear_r=body/neck/head/ear_r;eye_r=body/neck/head/eye_r;whisker_r=body/neck/head/whisker_r;cheek_r=body/neck/head/cheek_r;cloud_r=body/cloud_r;cloudb_r=body/cloudb_r;ant_l=body/neck/head/ant_l;ant1_l=body/neck/head/ant_l/ant1_l;ear_l=body/neck/head/ear_l;eye_l=body/neck/head/eye_l;whisker_l=body/neck/head/whisker_l;cheek_l=body/neck/head/cheek_l;cloud_l=body/cloud_l;cloudb_l=body/cloudb_l;collar=body/neck/collar;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0;leg1=leg1;low1=leg1/low1;foot1=leg1/low1/foot1;leg2=leg2;low2=leg2/low2;foot2=leg2/low2/foot2;leg3=leg3;low3=leg3/low3;foot3=leg3/low3/foot3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {2.6f, -0.2f, 4.2f, 1.2f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.3f, -5.8f, -14.6f, 10.6f, 10.4f, 10.0f).texOffs(42, 0).addBox(-4.5f, -5.2f, -5.0f, 9.0f, 8.6f, 11.0f).texOffs(82, 0).addBox(-5.0f, -5.6f, 5.6f, 10.0f, 9.4f, 9.0f).texOffs(49, 36).addBox(-3.4f, 4.2f, -14.0f, 6.8f, 1.0f, 9.0f),
                PartPose.offset(0.0f, 11.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(132, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(139, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -12.6f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(138, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(146, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -9.8f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(144, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(153, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -7.0f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(150, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(160, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -4.2f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(156, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(167, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, -1.4f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(162, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(174, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 1.4f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(168, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(181, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 4.2f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(174, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(188, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 7.0f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(180, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(195, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 9.8f, -0.7f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spine9", CubeListBuilder.create().texOffs(186, 62).addBox(-0.5f, -2.6f, -0.9f, 1.0f, 3.0f, 2.0f).texOffs(202, 47).addBox(0.0f, -4.6f, -0.6f, 0.0f, 4.4f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 12.6f, -0.7f, 0.0f, 0.0f));
        PartDefinition p11 = p0.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(131, 0).addBox(-3.4f, -6.0f, -3.8f, 6.8f, 9.0f, 7.6f).texOffs(118, 21).addBox(-2.8f, -12.0f, -3.2f, 5.6f, 6.6f, 6.4f).texOffs(195, 21).addBox(-2.4f, -16.4f, -2.8f, 4.8f, 5.0f, 5.6f).texOffs(120, 0).addBox(-2.0f, -15.0f, -4.0f, 4.0f, 16.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -3.0f, -12.0f, 0.45f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane0", CubeListBuilder.create().texOffs(216, 21).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(180, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -15.6f, 2.2f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane1", CubeListBuilder.create().texOffs(229, 21).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(191, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -12.8f, 2.48f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane2", CubeListBuilder.create().texOffs(242, 21).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(202, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -10.0f, 2.76f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane3", CubeListBuilder.create().texOffs(0, 36).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(213, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 3.04f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane4", CubeListBuilder.create().texOffs(13, 36).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(224, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -4.4f, 3.32f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("mane5", CubeListBuilder.create().texOffs(26, 36).addBox(0.0f, -1.6f, 0.0f, 0.0f, 4.6f, 6.4f).texOffs(235, 55).addBox(-1.6f, -1.2f, 0.4f, 3.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 3.6f, 0.55f, 0.0f, 0.0f));
        PartDefinition p18 = p11.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 21).addBox(-3.7f, -5.6f, -5.0f, 7.4f, 6.8f, 7.4f).texOffs(81, 36).addBox(-2.6f, -2.5f, -11.6f, 5.2f, 2.9f, 7.0f).texOffs(24, 47).addBox(-1.4f, -3.3f, -10.8f, 2.8f, 1.1f, 6.4f).texOffs(202, 62).addBox(-2.3f, -3.0f, -12.2f, 4.6f, 1.7f, 1.9f).texOffs(0, 47).addBox(-2.4f, 0.3f, -11.2f, 4.8f, 0.5f, 7.0f).texOffs(215, 47).addBox(-2.4f, -6.4f, -4.0f, 4.8f, 1.2f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -16.0f, 0.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(186, 36).addBox(-2.2f, 0.0f, -6.0f, 4.4f, 1.7f, 7.0f).texOffs(235, 47).addBox(-1.7f, -0.3f, -5.4f, 3.4f, 0.5f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.9f, -4.8f, 0.05f, 0.0f, 0.0f));
        p19.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(62, 62).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 5.6f, 0.0f).texOffs(209, 47).addBox(0.0f, 0.0f, -0.6f, 0.0f, 4.6f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -5.0f, 0.2f, 0.0f, 0.0f));
        PartDefinition p21 = p18.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(53, 62).addBox(-1.1f, -3.0f, -1.1f, 2.2f, 3.2f, 2.2f),
                PartPose.offsetAndRotation(0.0f, -5.6f, -3.0f, -0.5f, 0.0f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("horn1", CubeListBuilder.create().texOffs(70, 62).addBox(-0.8f, -4.2f, -0.8f, 1.6f, 4.4f, 1.6f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 0.0f, -0.12f, 0.0f, 0.0f));
        p22.addOrReplaceChild("horn2", CubeListBuilder.create().texOffs(89, 62).addBox(-0.5f, -4.2f, -0.5f, 1.0f, 4.4f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 0.0f, -0.12f, 0.0f, 0.0f));
        PartDefinition p24 = p18.addOrReplaceChild("ant_r", CubeListBuilder.create().texOffs(77, 62).addBox(-0.65f, -4.0f, -0.65f, 1.3f, 4.2f, 1.3f),
                PartPose.offsetAndRotation(-2.4f, -5.2f, -0.6f, -0.7f, 0.0f, -0.45f));
        PartDefinition p25 = p24.addOrReplaceChild("ant1_r", CubeListBuilder.create().texOffs(93, 62).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.2f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, -0.35f, 0.0f, 0.35f));
        p24.addOrReplaceChild("tine_r", CubeListBuilder.create().texOffs(215, 62).addBox(-0.4f, -3.0f, -0.4f, 0.8f, 3.2f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 0.0f, 0.9f, 0.0f, -0.3f));
        p25.addOrReplaceChild("tine1_r", CubeListBuilder.create().texOffs(223, 62).addBox(-0.35f, -2.6f, -0.35f, 0.7f, 2.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -1.8f, 0.0f, -0.9f, 0.0f, -0.2f));
        p18.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(192, 62).addBox(-0.8f, -3.4f, -0.35f, 1.6f, 3.6f, 0.7f),
                PartPose.offsetAndRotation(-3.5f, -4.0f, 0.6f, 0.0f, 0.5f, -1.1f));
        p18.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(40, 68).addBox(-1.25f, -0.75f, -0.3f, 2.5f, 1.5f, 0.9f),
                PartPose.offsetAndRotation(-2.6f, -3.7f, -5.1f, 0.0f, 0.4f, 0.2f));
        p18.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(229, 62).addBox(-1.7f, -0.5f, -0.5f, 3.4f, 1.1f, 1.6f),
                PartPose.offsetAndRotation(-2.6f, -4.9f, -5.1f, 0.1f, 0.35f, 0.36f));
        p18.addOrReplaceChild("whisker_r", CubeListBuilder.create().texOffs(70, 68).addBox(-9.0f, -0.25f, 0.0f, 9.0f, 0.5f, 0.0f),
                PartPose.offsetAndRotation(-2.4f, -2.0f, -11.4f, 0.1f, 0.5f, -0.3f));
        p18.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(54, 68).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offset(-2.0f, 0.5f, -10.6f));
        p18.addOrReplaceChild("fangb_r", CubeListBuilder.create().texOffs(66, 68).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.0f, 0.5f),
                PartPose.offset(-2.0f, 0.5f, -8.4f));
        p19.addOrReplaceChild("lfang_r", CubeListBuilder.create().texOffs(60, 68).addBox(-0.28f, -1.3f, -0.28f, 0.56f, 1.4f, 0.56f),
                PartPose.offset(-1.6f, 0.1f, -5.2f));
        p18.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(33, 62).addBox(-5.0f, -2.6f, 0.0f, 5.0f, 5.2f, 0.0f),
                PartPose.offsetAndRotation(-3.5f, -1.6f, -1.0f, 0.0f, 0.5f, -0.2f));
        p0.addOrReplaceChild("cloud_r", CubeListBuilder.create().texOffs(160, 0).addBox(-0.05f, -6.0f, 0.0f, 0.0f, 8.4f, 8.4f),
                PartPose.offsetAndRotation(-5.2f, -1.0f, -10.0f, 0.0f, -0.3f, 0.0f));
        p0.addOrReplaceChild("cloudb_r", CubeListBuilder.create().texOffs(194, 0).addBox(-0.05f, -5.4f, 0.0f, 0.0f, 7.6f, 7.6f),
                PartPose.offsetAndRotation(-4.9f, -1.0f, 9.0f, 0.0f, -0.3f, 0.0f));
        PartDefinition p38 = p18.addOrReplaceChild("ant_l", CubeListBuilder.create().texOffs(83, 62).addBox(-0.65f, -4.0f, -0.65f, 1.3f, 4.2f, 1.3f),
                PartPose.offsetAndRotation(2.4f, -5.2f, -0.6f, -0.7f, 0.0f, 0.45f));
        PartDefinition p39 = p38.addOrReplaceChild("ant1_l", CubeListBuilder.create().texOffs(97, 62).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.2f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, -0.35f, 0.0f, -0.35f));
        p38.addOrReplaceChild("tine_l", CubeListBuilder.create().texOffs(219, 62).addBox(-0.4f, -3.0f, -0.4f, 0.8f, 3.2f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 0.0f, 0.9f, 0.0f, 0.3f));
        p39.addOrReplaceChild("tine1_l", CubeListBuilder.create().texOffs(226, 62).addBox(-0.35f, -2.6f, -0.35f, 0.7f, 2.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -1.8f, 0.0f, -0.9f, 0.0f, 0.2f));
        p18.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(197, 62).addBox(-0.8f, -3.4f, -0.35f, 1.6f, 3.6f, 0.7f),
                PartPose.offsetAndRotation(3.5f, -4.0f, 0.6f, 0.0f, -0.5f, 1.1f));
        p18.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(47, 68).addBox(-1.25f, -0.75f, -0.3f, 2.5f, 1.5f, 0.9f),
                PartPose.offsetAndRotation(2.6f, -3.7f, -5.1f, 0.0f, -0.4f, -0.2f));
        p18.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(239, 62).addBox(-1.7f, -0.5f, -0.5f, 3.4f, 1.1f, 1.6f),
                PartPose.offsetAndRotation(2.6f, -4.9f, -5.1f, 0.1f, -0.35f, -0.36f));
        p18.addOrReplaceChild("whisker_l", CubeListBuilder.create().texOffs(88, 68).addBox(0.0f, -0.25f, 0.0f, 9.0f, 0.5f, 0.0f),
                PartPose.offsetAndRotation(2.4f, -2.0f, -11.4f, 0.1f, -0.5f, 0.3f));
        p18.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(57, 68).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offset(2.0f, 0.5f, -10.6f));
        p18.addOrReplaceChild("fangb_l", CubeListBuilder.create().texOffs(68, 68).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.0f, 0.5f),
                PartPose.offset(2.0f, 0.5f, -8.4f));
        p19.addOrReplaceChild("lfang_l", CubeListBuilder.create().texOffs(63, 68).addBox(-0.28f, -1.3f, -0.28f, 0.56f, 1.4f, 0.56f),
                PartPose.offset(1.6f, 0.1f, -5.2f));
        p18.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(43, 62).addBox(0.0f, -2.6f, 0.0f, 5.0f, 5.2f, 0.0f),
                PartPose.offsetAndRotation(3.5f, -1.6f, -1.0f, 0.0f, -0.5f, 0.2f));
        p0.addOrReplaceChild("cloud_l", CubeListBuilder.create().texOffs(177, 0).addBox(-0.05f, -6.0f, 0.0f, 0.0f, 8.4f, 8.4f),
                PartPose.offsetAndRotation(5.2f, -1.0f, -10.0f, 0.0f, 0.3f, 0.0f));
        p0.addOrReplaceChild("cloudb_l", CubeListBuilder.create().texOffs(210, 0).addBox(-0.05f, -5.4f, 0.0f, 0.0f, 7.6f, 7.6f),
                PartPose.offsetAndRotation(4.9f, -1.0f, 9.0f, 0.0f, 0.3f, 0.0f));
        p11.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(162, 21).addBox(-3.9f, -1.0f, -4.3f, 7.8f, 2.0f, 8.6f).texOffs(123, 62).addBox(-1.4f, 0.6f, -5.2f, 2.8f, 2.8f, 1.4f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p53 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(74, 21).addBox(-2.0f, -3.0f, -2.2f, 4.0f, 9.0f, 4.4f).texOffs(64, 55).addBox(-1.6f, 3.8f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(-3.5f, 11.6f, -10.6f));
        PartDefinition p54 = p53.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(106, 36).addBox(-1.35f, -0.8f, -1.45f, 2.7f, 6.2f, 2.9f).texOffs(154, 36).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.2f, 4.0f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p54.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(101, 62).addBox(-1.25f, -0.8f, -1.3f, 2.5f, 1.6f, 2.6f).texOffs(0, 55).addBox(-1.8f, 0.6f, -2.3f, 3.6f, 2.0f, 4.2f).texOffs(0, 68).addBox(-2.4f, -0.8f, 1.0f, 4.8f, 2.6f, 0.0f).texOffs(59, 47).addBox(-2.3f, 0.0f, -2.2f, 0.0f, 2.6f, 5.0f).texOffs(69, 47).addBox(2.3f, 0.0f, -2.2f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p56 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(91, 21).addBox(-2.0f, -3.0f, -2.2f, 4.0f, 9.0f, 4.4f).texOffs(78, 55).addBox(-1.6f, 3.8f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(3.5f, 11.6f, -10.6f));
        PartDefinition p57 = p56.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(118, 36).addBox(-1.35f, -0.8f, -1.45f, 2.7f, 6.2f, 2.9f).texOffs(162, 36).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.2f, 4.0f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p57.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(112, 62).addBox(-1.25f, -0.8f, -1.3f, 2.5f, 1.6f, 2.6f).texOffs(16, 55).addBox(-1.8f, 0.6f, -2.3f, 3.6f, 2.0f, 4.2f).texOffs(10, 68).addBox(-2.4f, -0.8f, 1.0f, 4.8f, 2.6f, 0.0f).texOffs(79, 47).addBox(-2.3f, 0.0f, -2.2f, 0.0f, 2.6f, 5.0f).texOffs(89, 47).addBox(2.3f, 0.0f, -2.2f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p59 = root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(30, 21).addBox(-2.2f, -3.0f, -3.3f, 4.4f, 8.4f, 6.6f).texOffs(92, 55).addBox(-1.6f, 4.4f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(-3.6f, 10.4f, 10.6f));
        PartDefinition p60 = p59.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(130, 36).addBox(-1.35f, -0.8f, -1.45f, 2.7f, 6.4f, 2.9f).texOffs(170, 36).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.4f, 4.0f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        p60.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(0, 62).addBox(-1.25f, -0.8f, -1.3f, 2.5f, 3.2f, 2.6f).texOffs(32, 55).addBox(-1.8f, 2.2f, -2.3f, 3.6f, 2.0f, 4.2f).texOffs(20, 68).addBox(-2.4f, 0.8f, 1.0f, 4.8f, 2.6f, 0.0f).texOffs(99, 47).addBox(-2.3f, 1.6f, -2.2f, 0.0f, 2.6f, 5.0f).texOffs(109, 47).addBox(2.3f, 1.6f, -2.2f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p62 = root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(52, 21).addBox(-2.2f, -3.0f, -3.3f, 4.4f, 8.4f, 6.6f).texOffs(106, 55).addBox(-1.6f, 4.4f, -1.7f, 3.2f, 2.6f, 3.4f),
                PartPose.offset(3.6f, 10.4f, 10.6f));
        PartDefinition p63 = p62.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(142, 36).addBox(-1.35f, -0.8f, -1.45f, 2.7f, 6.4f, 2.9f).texOffs(178, 36).addBox(0.0f, 0.5f, 1.2f, 0.0f, 5.4f, 4.0f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        p63.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(11, 62).addBox(-1.25f, -0.8f, -1.3f, 2.5f, 3.2f, 2.6f).texOffs(48, 55).addBox(-1.8f, 2.2f, -2.3f, 3.6f, 2.0f, 4.2f).texOffs(30, 68).addBox(-2.4f, 0.8f, 1.0f, 4.8f, 2.6f, 0.0f).texOffs(119, 47).addBox(-2.3f, 1.6f, -2.2f, 0.0f, 2.6f, 5.0f).texOffs(129, 47).addBox(2.3f, 1.6f, -2.2f, 0.0f, 2.6f, 5.0f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p65 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(120, 55).addBox(-1.1f, -1.1f, -0.3f, 2.2f, 2.2f, 3.8f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 14.4f, -0.55f, 0.0f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(132, 55).addBox(-1.04f, -1.04f, -0.3f, 2.08f, 2.08f, 3.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        PartDefinition p67 = p66.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(144, 55).addBox(-0.98f, -0.98f, -0.3f, 1.96f, 1.96f, 3.8f).texOffs(39, 36).addBox(0.0f, -2.8f, 0.0f, 0.0f, 5.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        PartDefinition p68 = p67.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(156, 55).addBox(-0.92f, -0.92f, -0.3f, 1.84f, 1.84f, 3.8f).texOffs(152, 21).addBox(0.0f, -3.3f, 0.0f, 0.0f, 6.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        PartDefinition p69 = p68.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(168, 55).addBox(-0.86f, -0.86f, -0.3f, 1.72f, 1.72f, 3.8f).texOffs(142, 21).addBox(0.0f, -3.8f, 0.0f, 0.0f, 7.6f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        p69.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(22, 62).addBox(-0.8f, -0.8f, -0.3f, 1.6f, 1.6f, 3.8f).texOffs(108, 21).addBox(0.0f, -4.3f, 0.0f, 0.0f, 8.6f, 4.6f).texOffs(43, 47).addBox(-1.8f, -1.8f, 1.4f, 3.6f, 3.6f, 4.4f).texOffs(226, 0).addBox(0.0f, -3.6f, 3.0f, 0.0f, 7.2f, 8.0f).texOffs(209, 36).addBox(-3.6f, 0.0f, 3.0f, 7.2f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.2f, 0.1f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
