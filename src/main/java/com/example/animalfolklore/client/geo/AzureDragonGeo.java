package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 청룡·신룡 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class AzureDragonGeo {
    private AzureDragonGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "seg0=seg0;fin0=seg0/fin0;seg1=seg1;fin1=seg1/fin1;seg2=seg2;fin2=seg2/fin2;seg3=seg3;fin3=seg3/fin3;seg4=seg4;fin4=seg4/fin4;seg5=seg5;fin5=seg5/fin5;seg6=seg6;fin6=seg6/fin6;seg7=seg7;fin7=seg7/fin7;seg8=seg8;fin8=seg8/fin8;seg9=seg9;fin9=seg9/fin9;seg10=seg10;fin10=seg10/fin10;seg11=seg11;fin11=seg11/fin11;seg12=seg12;fin12=seg12/fin12;seg13=seg13;fin13=seg13/fin13;seg14=seg14;fin14=seg14/fin14;seg15=seg15;fin15=seg15/fin15;seg16=seg16;fin16=seg16/fin16;seg17=seg17;fin17=seg17/fin17;leg0=seg3/leg0;low0=seg3/leg0/low0;foot0=seg3/leg0/low0/foot0;toe0_0=seg3/leg0/low0/foot0/toe0_0;toe0_1=seg3/leg0/low0/foot0/toe0_1;toe0_2=seg3/leg0/low0/foot0/toe0_2;toe0_3=seg3/leg0/low0/foot0/toe0_3;leg1=seg3/leg1;low1=seg3/leg1/low1;foot1=seg3/leg1/low1/foot1;toe1_0=seg3/leg1/low1/foot1/toe1_0;toe1_1=seg3/leg1/low1/foot1/toe1_1;toe1_2=seg3/leg1/low1/foot1/toe1_2;toe1_3=seg3/leg1/low1/foot1/toe1_3;leg2=seg11/leg2;low2=seg11/leg2/low2;foot2=seg11/leg2/low2/foot2;toe2_0=seg11/leg2/low2/foot2/toe2_0;toe2_1=seg11/leg2/low2/foot2/toe2_1;toe2_2=seg11/leg2/low2/foot2/toe2_2;toe2_3=seg11/leg2/low2/foot2/toe2_3;leg3=seg11/leg3;low3=seg11/leg3/low3;foot3=seg11/leg3/low3/foot3;toe3_0=seg11/leg3/low3/foot3/toe3_0;toe3_1=seg11/leg3/low3/foot3/toe3_1;toe3_2=seg11/leg3/low3/foot3/toe3_2;toe3_3=seg11/leg3/low3/foot3/toe3_3;pearl=seg3/leg0/low0/foot0/pearl;head=head;jaw=head/jaw;beard0=head/jaw/beard0;ear_r=head/ear_r;eye_r=head/eye_r;nose_r=head/nose_r;wiskr0=head/wiskr0;wiskr1=head/wiskr0/wiskr1;wiskr2=head/wiskr0/wiskr1/wiskr2;wiskr3=head/wiskr0/wiskr1/wiskr2/wiskr3;cheek_r=head/cheek_r;cheekb_r=head/cheekb_r;ear_l=head/ear_l;eye_l=head/eye_l;nose_l=head/nose_l;wiskl0=head/wiskl0;wiskl1=head/wiskl0/wiskl1;wiskl2=head/wiskl0/wiskl1/wiskl2;wiskl3=head/wiskl0/wiskl1/wiskl2/wiskl3;cheek_l=head/cheek_l;cheekb_l=head/cheekb_l;mane0=head/mane0;mane1=head/mane1;mane2=head/mane2;tuft=tuft";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(31, 21).addBox(-4.075f, -4.075f, -0.3f, 8.15f, 7.498f, 6.8f).texOffs(104, 81).addBox(-2.771f, -4.89f, -0.2f, 5.542f, 1.2f, 6.5f).texOffs(129, 81).addBox(-2.934f, 2.934f, -0.2f, 5.868f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -54.0f));
        p0.addOrReplaceChild("fin0", CubeListBuilder.create().texOffs(234, 21).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.6f, 7.6f),
                PartPose.offset(0.0f, -4.564f, 0.6f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(135, 113).addBox(-0.5f, -2.6f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.075f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p3 = root.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(191, 0).addBox(-4.2f, -4.2f, -0.3f, 8.4f, 7.728f, 6.8f).texOffs(154, 81).addBox(-2.856f, -5.04f, -0.2f, 5.712f, 1.2f, 6.5f).texOffs(179, 81).addBox(-3.024f, 3.024f, -0.2f, 6.048f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -48.0f));
        p3.addOrReplaceChild("fin1", CubeListBuilder.create().texOffs(0, 36).addBox(0.0f, -5.04f, 0.0f, 0.0f, 5.44f, 7.6f),
                PartPose.offset(0.0f, -4.704f, 0.6f));
        p3.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(140, 113).addBox(-0.5f, -2.54f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.2f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p6 = root.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(222, 0).addBox(-4.325f, -4.325f, -0.3f, 8.65f, 7.958f, 6.8f).texOffs(204, 81).addBox(-2.941f, -5.19f, -0.2f, 5.882f, 1.2f, 6.5f).texOffs(132, 72).addBox(-3.114f, 3.114f, -0.2f, 6.228f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -42.0f));
        p6.addOrReplaceChild("fin2", CubeListBuilder.create().texOffs(41, 36).addBox(0.0f, -4.88f, 0.0f, 0.0f, 5.28f, 7.6f),
                PartPose.offset(0.0f, -4.844f, 0.6f));
        p6.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(145, 113).addBox(-0.5f, -2.48f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.325f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p9 = root.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(127, 0).addBox(-4.45f, -4.45f, -0.3f, 8.9f, 8.188f, 6.8f).texOffs(158, 72).addBox(-3.026f, -5.34f, -0.2f, 6.052f, 1.2f, 6.5f).texOffs(184, 72).addBox(-3.204f, 3.204f, -0.2f, 6.408f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -36.0f));
        p9.addOrReplaceChild("fin3", CubeListBuilder.create().texOffs(57, 36).addBox(0.0f, -4.72f, 0.0f, 0.0f, 5.12f, 7.6f),
                PartPose.offset(0.0f, -4.984f, 0.6f));
        p9.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(150, 113).addBox(-0.5f, -2.42f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.45f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p12 = root.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(95, 0).addBox(-4.575f, -4.575f, -0.3f, 9.15f, 8.418f, 6.8f).texOffs(210, 72).addBox(-3.111f, -5.49f, -0.2f, 6.222f, 1.2f, 6.5f).texOffs(0, 81).addBox(-3.294f, 3.294f, -0.2f, 6.588f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -30.0f));
        p12.addOrReplaceChild("fin4", CubeListBuilder.create().texOffs(73, 36).addBox(0.0f, -4.56f, 0.0f, 0.0f, 4.96f, 7.6f),
                PartPose.offset(0.0f, -5.124f, 0.6f));
        p12.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(155, 113).addBox(-0.5f, -2.36f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.575f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p15 = root.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(62, 0).addBox(-4.7f, -4.7f, -0.3f, 9.4f, 8.648f, 6.8f).texOffs(26, 81).addBox(-3.196f, -5.64f, -0.2f, 6.392f, 1.2f, 6.5f).texOffs(105, 72).addBox(-3.384f, 3.384f, -0.2f, 6.768f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -24.0f));
        p15.addOrReplaceChild("fin5", CubeListBuilder.create().texOffs(89, 36).addBox(0.0f, -4.4f, 0.0f, 0.0f, 4.8f, 7.6f),
                PartPose.offset(0.0f, -5.264f, 0.6f));
        p15.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(160, 113).addBox(-0.5f, -2.3f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.7f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p18 = root.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(159, 0).addBox(-4.45f, -4.45f, -0.3f, 8.9f, 8.188f, 6.8f).texOffs(52, 81).addBox(-3.026f, -5.34f, -0.2f, 6.052f, 1.2f, 6.5f).texOffs(78, 81).addBox(-3.204f, 3.204f, -0.2f, 6.408f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -18.0f));
        p18.addOrReplaceChild("fin6", CubeListBuilder.create().texOffs(105, 36).addBox(0.0f, -4.24f, 0.0f, 0.0f, 4.64f, 7.6f),
                PartPose.offset(0.0f, -4.984f, 0.6f));
        p18.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(165, 113).addBox(-0.5f, -2.24f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.45f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p21 = root.addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(0, 21).addBox(-4.2f, -4.2f, -0.3f, 8.4f, 7.728f, 6.8f).texOffs(229, 81).addBox(-2.856f, -5.04f, -0.2f, 5.712f, 1.2f, 6.5f).texOffs(0, 89).addBox(-3.024f, 3.024f, -0.2f, 6.048f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -12.0f));
        p21.addOrReplaceChild("fin7", CubeListBuilder.create().texOffs(121, 36).addBox(0.0f, -4.08f, 0.0f, 0.0f, 4.48f, 7.6f),
                PartPose.offset(0.0f, -4.704f, 0.6f));
        p21.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(170, 113).addBox(-0.5f, -2.18f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -4.2f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p24 = root.addOrReplaceChild("seg8", CubeListBuilder.create().texOffs(61, 21).addBox(-3.95f, -3.95f, -0.3f, 7.9f, 7.268f, 6.8f).texOffs(50, 89).addBox(-2.686f, -4.74f, -0.2f, 5.372f, 1.2f, 6.5f).texOffs(25, 89).addBox(-2.844f, 2.844f, -0.2f, 5.688f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, -6.0f));
        p24.addOrReplaceChild("fin8", CubeListBuilder.create().texOffs(205, 36).addBox(0.0f, -3.92f, 0.0f, 0.0f, 4.32f, 7.6f),
                PartPose.offset(0.0f, -4.424f, 0.6f));
        p24.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(175, 113).addBox(-0.5f, -2.12f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.95f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p27 = root.addOrReplaceChild("seg9", CubeListBuilder.create().texOffs(123, 21).addBox(-3.7f, -3.7f, -0.3f, 7.4f, 6.808f, 6.8f).texOffs(74, 89).addBox(-2.516f, -4.44f, -0.2f, 5.032f, 1.2f, 6.5f).texOffs(98, 89).addBox(-2.664f, 2.664f, -0.2f, 5.328f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 0.0f));
        p27.addOrReplaceChild("fin9", CubeListBuilder.create().texOffs(221, 36).addBox(0.0f, -3.76f, 0.0f, 0.0f, 4.16f, 7.6f),
                PartPose.offset(0.0f, -4.144f, 0.6f));
        p27.addOrReplaceChild("spine9", CubeListBuilder.create().texOffs(180, 113).addBox(-0.5f, -2.06f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.7f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p30 = root.addOrReplaceChild("seg10", CubeListBuilder.create().texOffs(152, 21).addBox(-3.45f, -3.45f, -0.3f, 6.9f, 6.348f, 6.8f).texOffs(122, 89).addBox(-2.346f, -4.14f, -0.2f, 4.692f, 1.2f, 6.5f).texOffs(145, 89).addBox(-2.484f, 2.484f, -0.2f, 4.968f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 6.0f));
        p30.addOrReplaceChild("fin10", CubeListBuilder.create().texOffs(237, 36).addBox(0.0f, -3.6f, 0.0f, 0.0f, 4.0f, 7.6f),
                PartPose.offset(0.0f, -3.864f, 0.6f));
        p30.addOrReplaceChild("spine10", CubeListBuilder.create().texOffs(185, 113).addBox(-0.5f, -2.0f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.45f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p33 = root.addOrReplaceChild("seg11", CubeListBuilder.create().texOffs(16, 36).addBox(-2.84f, -2.84f, -0.3f, 5.68f, 5.2256f, 6.8f).texOffs(168, 89).addBox(-1.9312f, -3.408f, -0.2f, 3.8624f, 1.2f, 6.5f).texOffs(189, 89).addBox(-2.0448f, 2.0448f, -0.2f, 4.0896f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 12.0f));
        p33.addOrReplaceChild("fin11", CubeListBuilder.create().texOffs(0, 50).addBox(0.0f, -3.44f, 0.0f, 0.0f, 3.84f, 7.6f),
                PartPose.offset(0.0f, -3.1808f, 0.6f));
        p33.addOrReplaceChild("spine11", CubeListBuilder.create().texOffs(190, 113).addBox(-0.5f, -1.94f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -2.84f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p36 = root.addOrReplaceChild("seg12", CubeListBuilder.create().texOffs(181, 36).addBox(-2.48f, -2.48f, -0.3f, 4.96f, 4.5632f, 6.8f).texOffs(210, 89).addBox(-1.6864f, -2.976f, -0.2f, 3.3728f, 1.2f, 6.5f).texOffs(230, 89).addBox(-1.7856f, 1.7856f, -0.2f, 3.5712f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 18.0f));
        p36.addOrReplaceChild("fin12", CubeListBuilder.create().texOffs(16, 50).addBox(0.0f, -3.28f, 0.0f, 0.0f, 3.68f, 7.6f),
                PartPose.offset(0.0f, -2.7776f, 0.6f));
        p36.addOrReplaceChild("spine12", CubeListBuilder.create().texOffs(195, 113).addBox(-0.5f, -1.88f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -2.48f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p39 = root.addOrReplaceChild("seg13", CubeListBuilder.create().texOffs(104, 50).addBox(-2.12f, -2.12f, -0.3f, 4.24f, 3.9008f, 6.8f).texOffs(0, 97).addBox(-1.4416f, -2.544f, -0.2f, 2.8832f, 1.2f, 6.5f).texOffs(19, 97).addBox(-1.5264f, 1.5264f, -0.2f, 3.0528f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 24.0f));
        p39.addOrReplaceChild("fin13", CubeListBuilder.create().texOffs(32, 50).addBox(0.0f, -3.12f, 0.0f, 0.0f, 3.52f, 7.6f),
                PartPose.offset(0.0f, -2.3744f, 0.6f));
        p39.addOrReplaceChild("spine13", CubeListBuilder.create().texOffs(200, 113).addBox(-0.5f, -1.82f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -2.12f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p42 = root.addOrReplaceChild("seg14", CubeListBuilder.create().texOffs(127, 50).addBox(-1.76f, -1.76f, -0.3f, 3.52f, 3.2384f, 6.8f).texOffs(38, 97).addBox(-1.1968f, -2.112f, -0.2f, 2.3936f, 1.2f, 6.5f).texOffs(56, 97).addBox(-1.2672f, 1.2672f, -0.2f, 2.5344f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 30.0f));
        p42.addOrReplaceChild("fin14", CubeListBuilder.create().texOffs(148, 50).addBox(0.0f, -2.96f, 0.0f, 0.0f, 3.36f, 7.6f),
                PartPose.offset(0.0f, -1.9712f, 0.6f));
        p42.addOrReplaceChild("spine14", CubeListBuilder.create().texOffs(205, 113).addBox(-0.5f, -1.76f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -1.76f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p45 = root.addOrReplaceChild("seg15", CubeListBuilder.create().texOffs(0, 62).addBox(-1.4f, -1.4f, -0.3f, 2.8f, 2.576f, 6.8f).texOffs(74, 97).addBox(-0.952f, -1.68f, -0.2f, 1.904f, 1.2f, 6.5f).texOffs(91, 97).addBox(-1.008f, 1.008f, -0.2f, 2.016f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 36.0f));
        p45.addOrReplaceChild("fin15", CubeListBuilder.create().texOffs(164, 50).addBox(0.0f, -2.8f, 0.0f, 0.0f, 3.2f, 7.6f),
                PartPose.offset(0.0f, -1.568f, 0.6f));
        p45.addOrReplaceChild("spine15", CubeListBuilder.create().texOffs(210, 113).addBox(-0.5f, -1.7f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p48 = root.addOrReplaceChild("seg16", CubeListBuilder.create().texOffs(140, 62).addBox(-1.04f, -1.04f, -0.3f, 2.08f, 1.9136f, 6.8f).texOffs(108, 97).addBox(-0.7072f, -1.248f, -0.2f, 1.4144f, 1.2f, 6.5f).texOffs(124, 97).addBox(-0.7488f, 0.7488f, -0.2f, 1.4976f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 42.0f));
        p48.addOrReplaceChild("fin16", CubeListBuilder.create().texOffs(180, 50).addBox(0.0f, -2.64f, 0.0f, 0.0f, 3.04f, 7.6f),
                PartPose.offset(0.0f, -1.1648f, 0.6f));
        p48.addOrReplaceChild("spine16", CubeListBuilder.create().texOffs(215, 113).addBox(-0.5f, -1.64f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -1.04f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p51 = root.addOrReplaceChild("seg17", CubeListBuilder.create().texOffs(158, 62).addBox(-0.9f, -0.9f, -0.3f, 1.8f, 1.656f, 6.8f).texOffs(140, 97).addBox(-0.612f, -1.08f, -0.2f, 1.224f, 1.2f, 6.5f).texOffs(156, 97).addBox(-0.648f, 0.648f, -0.2f, 1.296f, 1.2f, 6.4f),
                PartPose.offset(0.0f, 18.0f, 48.0f));
        p51.addOrReplaceChild("fin17", CubeListBuilder.create().texOffs(196, 50).addBox(0.0f, -2.48f, 0.0f, 0.0f, 2.88f, 7.6f),
                PartPose.offset(0.0f, -1.008f, 0.6f));
        p51.addOrReplaceChild("spine17", CubeListBuilder.create().texOffs(220, 113).addBox(-0.5f, -1.58f, -0.7f, 1.0f, 2.8f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -0.9f, 1.6f, -0.75f, 0.0f, 0.0f));
        PartDefinition p54 = p9.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(20, 62).addBox(-1.9f, -1.4f, -2.0f, 3.8f, 6.0f, 4.0f).texOffs(220, 62).addBox(0.0f, 1.0f, 1.4f, 0.0f, 4.0f, 4.4f),
                PartPose.offset(-3.738f, 2.492f, 3.0f));
        PartDefinition p55 = p54.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(176, 62).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 5.6f, 2.8f).texOffs(32, 105).addBox(0.0f, 0.6f, 1.0f, 0.0f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(170, 105).addBox(-1.8f, -0.3f, -1.9f, 3.6f, 1.6f, 3.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p56.addOrReplaceChild("toe0_0", CubeListBuilder.create().texOffs(32, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(168, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(0.6712f, 0.5f, -1.3164f, 0.25f, -0.5f, 0.0f));
        p56.addOrReplaceChild("toe0_1", CubeListBuilder.create().texOffs(39, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(174, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, -1.5f, 0.25f, 0.0f, 0.0f));
        p56.addOrReplaceChild("toe0_2", CubeListBuilder.create().texOffs(46, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(180, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.6712f, 0.5f, -1.3164f, 0.25f, 0.5f, 0.0f));
        p56.addOrReplaceChild("toe0_3", CubeListBuilder.create().texOffs(53, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(186, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, 1.5f, 0.25f, 3.1416f, 0.0f));
        PartDefinition p61 = p9.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(36, 62).addBox(-1.9f, -1.4f, -2.0f, 3.8f, 6.0f, 4.0f).texOffs(229, 62).addBox(0.0f, 1.0f, 1.4f, 0.0f, 4.0f, 4.4f),
                PartPose.offset(3.738f, 2.492f, 3.0f));
        PartDefinition p62 = p61.addOrReplaceChild("low1", CubeListBuilder.create().texOffs(187, 62).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 5.6f, 2.8f).texOffs(40, 105).addBox(0.0f, 0.6f, 1.0f, 0.0f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(185, 105).addBox(-1.8f, -0.3f, -1.9f, 3.6f, 1.6f, 3.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p63.addOrReplaceChild("toe1_0", CubeListBuilder.create().texOffs(60, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(192, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(0.6712f, 0.5f, -1.3164f, 0.25f, -0.5f, 0.0f));
        p63.addOrReplaceChild("toe1_1", CubeListBuilder.create().texOffs(67, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(198, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, -1.5f, 0.25f, 0.0f, 0.0f));
        p63.addOrReplaceChild("toe1_2", CubeListBuilder.create().texOffs(74, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(204, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.6712f, 0.5f, -1.3164f, 0.25f, 0.5f, 0.0f));
        p63.addOrReplaceChild("toe1_3", CubeListBuilder.create().texOffs(81, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(210, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, 1.5f, 0.25f, 3.1416f, 0.0f));
        PartDefinition p68 = p33.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(52, 62).addBox(-1.9f, -1.4f, -2.0f, 3.8f, 6.0f, 4.0f).texOffs(238, 62).addBox(0.0f, 1.0f, 1.4f, 0.0f, 4.0f, 4.4f),
                PartPose.offset(-2.3856f, 1.5904f, 3.0f));
        PartDefinition p69 = p68.addOrReplaceChild("low2", CubeListBuilder.create().texOffs(198, 62).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 5.6f, 2.8f).texOffs(48, 105).addBox(0.0f, 0.6f, 1.0f, 0.0f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p70 = p69.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(200, 105).addBox(-1.8f, -0.3f, -1.9f, 3.6f, 1.6f, 3.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p70.addOrReplaceChild("toe2_0", CubeListBuilder.create().texOffs(88, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(216, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(0.6712f, 0.5f, -1.3164f, 0.25f, -0.5f, 0.0f));
        p70.addOrReplaceChild("toe2_1", CubeListBuilder.create().texOffs(95, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(222, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, -1.5f, 0.25f, 0.0f, 0.0f));
        p70.addOrReplaceChild("toe2_2", CubeListBuilder.create().texOffs(102, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(228, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.6712f, 0.5f, -1.3164f, 0.25f, 0.5f, 0.0f));
        p70.addOrReplaceChild("toe2_3", CubeListBuilder.create().texOffs(109, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(234, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, 1.5f, 0.25f, 3.1416f, 0.0f));
        PartDefinition p75 = p33.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(68, 62).addBox(-1.9f, -1.4f, -2.0f, 3.8f, 6.0f, 4.0f).texOffs(247, 62).addBox(0.0f, 1.0f, 1.4f, 0.0f, 4.0f, 4.4f),
                PartPose.offset(2.3856f, 1.5904f, 3.0f));
        PartDefinition p76 = p75.addOrReplaceChild("low3", CubeListBuilder.create().texOffs(209, 62).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 5.6f, 2.8f).texOffs(56, 105).addBox(0.0f, 0.6f, 1.0f, 0.0f, 3.6f, 4.0f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        PartDefinition p77 = p76.addOrReplaceChild("foot3", CubeListBuilder.create().texOffs(215, 105).addBox(-1.8f, -0.3f, -1.9f, 3.6f, 1.6f, 3.6f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        p77.addOrReplaceChild("toe3_0", CubeListBuilder.create().texOffs(116, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(240, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(0.6712f, 0.5f, -1.3164f, 0.25f, -0.5f, 0.0f));
        p77.addOrReplaceChild("toe3_1", CubeListBuilder.create().texOffs(123, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(246, 119).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, -1.5f, 0.25f, 0.0f, 0.0f));
        p77.addOrReplaceChild("toe3_2", CubeListBuilder.create().texOffs(130, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(0, 123).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.6712f, 0.5f, -1.3164f, 0.25f, 0.5f, 0.0f));
        p77.addOrReplaceChild("toe3_3", CubeListBuilder.create().texOffs(137, 119).addBox(-0.5f, -0.45f, -2.2f, 1.0f, 1.0f, 2.4f).texOffs(6, 123).addBox(-0.32f, -0.3f, -3.9f, 0.64f, 0.8f, 2.0f),
                PartPose.offsetAndRotation(-0.0f, 0.5f, 1.5f, 0.25f, 3.1416f, 0.0f));
        p56.addOrReplaceChild("pearl", CubeListBuilder.create().texOffs(172, 97).addBox(-2.0f, -2.0f, -2.0f, 4.0f, 4.0f, 4.0f).texOffs(100, 113).addBox(-2.4f, -1.2f, -1.2f, 4.8f, 2.4f, 2.4f).texOffs(22, 105).addBox(-1.2f, -2.4f, -1.2f, 2.4f, 4.8f, 2.4f).texOffs(188, 97).addBox(-1.2f, -1.2f, -2.4f, 2.4f, 2.4f, 4.8f),
                PartPose.offset(0.0f, 3.1f, -0.6f));
        PartDefinition p83 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-4.4f, -4.6f, -9.0f, 8.8f, 8.4f, 10.0f).texOffs(91, 21).addBox(-3.3f, -2.4f, -17.6f, 6.6f, 4.6f, 9.4f).texOffs(78, 50).addBox(-2.0f, -3.6f, -16.4f, 4.0f, 1.6f, 9.0f).texOffs(149, 105).addBox(-3.6f, -3.6f, -19.0f, 7.2f, 2.6f, 3.0f).texOffs(212, 50).addBox(-2.8f, 1.9f, -17.0f, 5.6f, 0.6f, 9.0f).texOffs(84, 62).addBox(-3.8f, -5.4f, -7.4f, 7.6f, 1.2f, 7.6f),
                PartPose.offset(0.0f, 18.0f, -54.0f));
        PartDefinition p84 = p83.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(48, 50).addBox(-2.8f, 0.0f, -8.0f, 5.6f, 2.0f, 9.0f).texOffs(115, 62).addBox(-2.2f, -0.3f, -7.4f, 4.4f, 0.6f, 8.0f).texOffs(64, 105).addBox(-2.4f, 1.6f, -7.6f, 4.8f, 1.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 2.5f, -8.4f, 0.05f, 0.0f, 0.0f));
        p84.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(140, 105).addBox(-2.2f, 0.0f, 0.0f, 4.4f, 6.4f, 0.0f).texOffs(0, 72).addBox(0.0f, 0.0f, -1.0f, 0.0f, 5.4f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 1.9f, -6.6f, 0.25f, 0.0f, 0.0f));
        PartDefinition p86 = p83.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(86, 105).addBox(-0.95f, -0.95f, 0.0f, 1.9f, 1.9f, 5.0f),
                PartPose.offsetAndRotation(-2.6f, -4.8f, -3.0f, 0.45f, -0.3f, 0.0f));
        PartDefinition p87 = p86.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(114, 105).addBox(-0.75f, -0.75f, 0.0f, 1.5f, 1.5f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.7f, 0.35f, -0.12f, 0.0f));
        p87.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(12, 113).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.7f, -0.45f, 0.2f, 0.0f));
        p86.addOrReplaceChild("tine_r", CubeListBuilder.create().texOffs(115, 113).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 1.0f, -0.5f, 0.0f));
        p87.addOrReplaceChild("tine1_r", CubeListBuilder.create().texOffs(0, 119).addBox(-0.45f, -0.45f, 0.0f, 0.9f, 0.9f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 0.9f, 0.5f, 0.0f));
        p83.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 105).addBox(-0.4f, -1.3f, 0.0f, 0.8f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(-4.2f, -3.0f, -0.8f, 0.2f, -0.9f, 0.0f));
        p83.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(152, 119).addBox(-1.45f, -0.9f, -0.4f, 2.9f, 1.8f, 1.0f),
                PartPose.offsetAndRotation(-3.5f, -2.9f, -8.8f, 0.0f, 0.45f, 0.2f));
        p83.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(225, 113).addBox(-2.1f, -0.6f, -0.7f, 4.2f, 1.3f, 2.0f),
                PartPose.offsetAndRotation(-3.4f, -4.2f, -8.8f, 0.1f, 0.4f, 0.36f));
        p83.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(8, 119).addBox(-1.2f, -1.0f, -0.6f, 2.4f, 2.0f, 1.2f),
                PartPose.offset(-1.8f, -3.0f, -18.9f));
        p83.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(144, 119).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.6f, 0.8f),
                PartPose.offset(-2.7f, 2.0f, -16.4f));
        p83.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(26, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(-2.7f, 2.0f, -14.0f));
        p83.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(12, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.5f, 0.8f),
                PartPose.offset(-2.7f, 2.0f, -12.0f));
        p83.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(30, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.0f, 0.8f),
                PartPose.offset(-2.7f, 2.0f, -10.0f));
        p84.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(20, 123).addBox(-0.35f, -1.9f, -0.35f, 0.7f, 1.9f, 0.7f),
                PartPose.offset(-2.3f, 0.2f, -7.2f));
        p84.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(42, 123).addBox(-0.35f, -0.9f, -0.35f, 0.7f, 0.9f, 0.7f),
                PartPose.offset(-2.3f, 0.2f, -5.0f));
        p84.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(45, 123).addBox(-0.35f, -1.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offset(-2.3f, 0.2f, -3.0f));
        PartDefinition p102 = p83.addOrReplaceChild("wiskr0", CubeListBuilder.create().texOffs(230, 105).addBox(-0.42f, -0.42f, 0.0f, 0.84f, 0.84f, 4.8f),
                PartPose.offsetAndRotation(-3.0f, -1.0f, -17.4f, 0.1f, -0.6f, 0.0f));
        PartDefinition p103 = p102.addOrReplaceChild("wiskr1", CubeListBuilder.create().texOffs(23, 113).addBox(-0.34f, -0.34f, 0.0f, 0.68f, 0.68f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, 0.12f, 0.0f));
        PartDefinition p104 = p103.addOrReplaceChild("wiskr2", CubeListBuilder.create().texOffs(34, 113).addBox(-0.26f, -0.26f, 0.0f, 0.52f, 0.52f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, 0.12f, 0.0f));
        p104.addOrReplaceChild("wiskr3", CubeListBuilder.create().texOffs(45, 113).addBox(-0.18f, -0.18f, 0.0f, 0.36f, 0.36f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, 0.12f, 0.0f));
        p83.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(203, 97).addBox(-6.4f, -4.0f, 0.0f, 6.4f, 8.0f, 0.0f),
                PartPose.offsetAndRotation(-4.4f, -0.4f, -2.0f, 0.0f, 0.6f, -0.15f));
        p83.addOrReplaceChild("cheekb_r", CubeListBuilder.create().texOffs(229, 97).addBox(-6.0f, -4.4f, 0.0f, 6.0f, 8.0f, 0.0f),
                PartPose.offsetAndRotation(-4.0f, 0.0f, 0.6f, 0.0f, 0.8f, -0.1f));
        PartDefinition p108 = p83.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(100, 105).addBox(-0.95f, -0.95f, 0.0f, 1.9f, 1.9f, 5.0f),
                PartPose.offsetAndRotation(2.6f, -4.8f, -3.0f, 0.45f, 0.3f, 0.0f));
        PartDefinition p109 = p108.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(127, 105).addBox(-0.75f, -0.75f, 0.0f, 1.5f, 1.5f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.7f, 0.35f, 0.12f, 0.0f));
        p109.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(56, 113).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.7f, -0.45f, -0.2f, 0.0f));
        p108.addOrReplaceChild("tine_l", CubeListBuilder.create().texOffs(125, 113).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 1.0f, 0.5f, 0.0f));
        p109.addOrReplaceChild("tine1_l", CubeListBuilder.create().texOffs(16, 119).addBox(-0.45f, -0.45f, 0.0f, 0.9f, 0.9f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 0.9f, -0.5f, 0.0f));
        p83.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(11, 105).addBox(-0.4f, -1.3f, 0.0f, 0.8f, 2.6f, 4.6f),
                PartPose.offsetAndRotation(4.2f, -3.0f, -0.8f, 0.2f, 0.9f, 0.0f));
        p83.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(160, 119).addBox(-1.45f, -0.9f, -0.4f, 2.9f, 1.8f, 1.0f),
                PartPose.offsetAndRotation(3.5f, -2.9f, -8.8f, 0.0f, -0.45f, -0.2f));
        p83.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(238, 113).addBox(-2.1f, -0.6f, -0.7f, 4.2f, 1.3f, 2.0f),
                PartPose.offsetAndRotation(3.4f, -4.2f, -8.8f, 0.1f, -0.4f, -0.36f));
        p83.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(24, 119).addBox(-1.2f, -1.0f, -0.6f, 2.4f, 2.0f, 1.2f),
                PartPose.offset(1.8f, -3.0f, -18.9f));
        p83.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(148, 119).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.6f, 0.8f),
                PartPose.offset(2.7f, 2.0f, -16.4f));
        p83.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(34, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.2f, 0.8f),
                PartPose.offset(2.7f, 2.0f, -14.0f));
        p83.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(16, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.5f, 0.8f),
                PartPose.offset(2.7f, 2.0f, -12.0f));
        p83.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(38, 123).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.0f, 0.8f),
                PartPose.offset(2.7f, 2.0f, -10.0f));
        p84.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(23, 123).addBox(-0.35f, -1.9f, -0.35f, 0.7f, 1.9f, 0.7f),
                PartPose.offset(2.3f, 0.2f, -7.2f));
        p84.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(48, 123).addBox(-0.35f, -0.9f, -0.35f, 0.7f, 0.9f, 0.7f),
                PartPose.offset(2.3f, 0.2f, -5.0f));
        p84.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(51, 123).addBox(-0.35f, -1.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offset(2.3f, 0.2f, -3.0f));
        PartDefinition p124 = p83.addOrReplaceChild("wiskl0", CubeListBuilder.create().texOffs(242, 105).addBox(-0.42f, -0.42f, 0.0f, 0.84f, 0.84f, 4.8f),
                PartPose.offsetAndRotation(3.0f, -1.0f, -17.4f, 0.1f, 0.6f, 0.0f));
        PartDefinition p125 = p124.addOrReplaceChild("wiskl1", CubeListBuilder.create().texOffs(67, 113).addBox(-0.34f, -0.34f, 0.0f, 0.68f, 0.68f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, -0.12f, 0.0f));
        PartDefinition p126 = p125.addOrReplaceChild("wiskl2", CubeListBuilder.create().texOffs(78, 113).addBox(-0.26f, -0.26f, 0.0f, 0.52f, 0.52f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, -0.12f, 0.0f));
        p126.addOrReplaceChild("wiskl3", CubeListBuilder.create().texOffs(89, 113).addBox(-0.18f, -0.18f, 0.0f, 0.36f, 0.36f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 4.6f, 0.0f, -0.12f, 0.0f));
        p83.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(216, 97).addBox(0.0f, -4.0f, 0.0f, 6.4f, 8.0f, 0.0f),
                PartPose.offsetAndRotation(4.4f, -0.4f, -2.0f, 0.0f, -0.6f, 0.15f));
        p83.addOrReplaceChild("cheekb_l", CubeListBuilder.create().texOffs(241, 97).addBox(0.0f, -4.4f, 0.0f, 6.0f, 8.0f, 0.0f),
                PartPose.offsetAndRotation(4.0f, 0.0f, 0.6f, 0.0f, -0.8f, 0.1f));
        p83.addOrReplaceChild("mane0", CubeListBuilder.create().texOffs(8, 72).addBox(-4.4f, 0.0f, 0.0f, 8.8f, 0.0f, 8.0f).texOffs(180, 21).addBox(0.0f, -2.4f, 0.0f, 0.0f, 4.4f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -4.6f, -1.0f, 0.5f, 0.0f, 0.0f));
        p83.addOrReplaceChild("mane1", CubeListBuilder.create().texOffs(42, 72).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 0.0f, 8.0f).texOffs(198, 21).addBox(0.0f, -2.4f, 0.0f, 0.0f, 4.4f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -4.0f, 0.2f, 0.34f, 0.0f, 0.0f));
        p83.addOrReplaceChild("mane2", CubeListBuilder.create().texOffs(74, 72).addBox(-3.6f, 0.0f, 0.0f, 7.2f, 0.0f, 8.0f).texOffs(216, 21).addBox(0.0f, -2.4f, 0.0f, 0.0f, 4.4f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, 1.4f, 0.18f, 0.0f, 0.0f));
        root.addOrReplaceChild("tuft", CubeListBuilder.create().texOffs(0, 113).addBox(-0.8f, -0.8f, -0.4f, 1.6f, 1.6f, 4.0f).texOffs(137, 36).addBox(-5.0f, 0.0f, 1.0f, 10.0f, 0.0f, 12.0f).texOffs(0, 0).addBox(0.0f, -4.4f, 1.0f, 0.0f, 8.8f, 12.0f),
                PartPose.offset(0.0f, 18.0f, 54.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
