package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 이무기 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class ImugiGeo {
    private ImugiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "seg0=seg0;seg1=seg1;seg2=seg2;weed2=seg2/weed2;seg3=seg3;seg4=seg4;seg5=seg5;weed5=seg5/weed5;seg6=seg6;seg7=seg7;seg8=seg8;seg9=seg9;weed9=seg9/weed9;seg10=seg10;seg11=seg11;seg12=seg12;seg13=seg13;seg14=seg14;weed14=seg14/weed14;seg15=seg15;seg16=seg16;seg17=seg17;seg18=seg18;seg19=seg19;seg20=seg20;seg21=seg21;head=head;jaw=head/jaw;tongue=head/jaw/tongue;nub_r=head/nub_r;eye_r=head/eye_r;nose_r=head/nose_r;frill0_r=head/frill0_r;frill1_r=head/frill1_r;frill2_r=head/frill2_r;frill3_r=head/frill3_r;nub_l=head/nub_l;eye_l=head/eye_l;nose_l=head/nose_l;frill0_l=head/frill0_l;frill1_l=head/frill1_l;frill2_l=head/frill2_l;frill3_l=head/frill3_l;tail=tail";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(58, 18).addBox(-3.9f, -3.9f, -0.3f, 7.8f, 7.332f, 5.8f).texOffs(110, 68).addBox(-2.496f, -4.68f, -0.2f, 4.992f, 1.2f, 5.5f).texOffs(120, 54).addBox(-2.808f, 2.964f, -0.2f, 5.616f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 0.0f));
        p0.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(160, 75).addBox(-0.55f, -4.4f, -0.9f, 1.1f, 4.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.056f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p2 = root.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(86, 18).addBox(-3.96f, -3.96f, -0.3f, 7.92f, 7.4448f, 5.8f).texOffs(184, 61).addBox(-2.5344f, -4.752f, -0.2f, 5.0688f, 1.2f, 5.5f).texOffs(143, 54).addBox(-2.8512f, 3.0096f, -0.2f, 5.7024f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 5.0f));
        p2.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(166, 75).addBox(-0.55f, -4.34f, -0.9f, 1.1f, 4.74f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.1184f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p4 = root.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(114, 18).addBox(-4.02f, -4.02f, -0.3f, 8.04f, 7.5576f, 5.8f).texOffs(206, 61).addBox(-2.5728f, -4.824f, -0.2f, 5.1456f, 1.2f, 5.5f).texOffs(166, 54).addBox(-2.8944f, 3.0552f, -0.2f, 5.7888f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 10.0f));
        p4.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(172, 75).addBox(-0.55f, -4.28f, -0.9f, 1.1f, 4.68f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.1808f, 1.6f, -0.85f, 0.0f, 0.0f));
        p4.addOrReplaceChild("weed2", CubeListBuilder.create().texOffs(25, 82).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 6.0f, 0.0f).texOffs(104, 45).addBox(0.0f, 0.0f, -1.4f, 0.0f, 5.0f, 3.6f),
                PartPose.offset(3.216f, 2.412f, 1.0f));
        PartDefinition p7 = root.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(142, 18).addBox(-4.08f, -4.08f, -0.3f, 8.16f, 7.6704f, 5.8f).texOffs(228, 61).addBox(-2.6112f, -4.896f, -0.2f, 5.2224f, 1.2f, 5.5f).texOffs(189, 54).addBox(-2.9376f, 3.1008f, -0.2f, 5.8752f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 15.0f));
        p7.addOrReplaceChild("spine3", CubeListBuilder.create().texOffs(178, 75).addBox(-0.55f, -4.22f, -0.9f, 1.1f, 4.62f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.2432f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p9 = root.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(190, 0).addBox(-4.14f, -4.14f, -0.3f, 8.28f, 7.7832f, 5.8f).texOffs(0, 68).addBox(-2.6496f, -4.968f, -0.2f, 5.2992f, 1.2f, 5.5f).texOffs(212, 54).addBox(-2.9808f, 3.1464f, -0.2f, 5.9616f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 20.0f));
        p9.addOrReplaceChild("spine4", CubeListBuilder.create().texOffs(184, 75).addBox(-0.55f, -4.16f, -0.9f, 1.1f, 4.56f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.3056f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p11 = root.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(219, 0).addBox(-4.2f, -4.2f, -0.3f, 8.4f, 7.896f, 5.8f).texOffs(22, 68).addBox(-2.688f, -5.04f, -0.2f, 5.376f, 1.2f, 5.5f).texOffs(0, 61).addBox(-3.024f, 3.192f, -0.2f, 6.048f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 25.0f));
        p11.addOrReplaceChild("spine5", CubeListBuilder.create().texOffs(190, 75).addBox(-0.55f, -4.1f, -0.9f, 1.1f, 4.5f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.368f, 1.6f, -0.85f, 0.0f, 0.0f));
        p11.addOrReplaceChild("weed5", CubeListBuilder.create().texOffs(33, 82).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 6.0f, 0.0f).texOffs(112, 45).addBox(0.0f, 0.0f, -1.4f, 0.0f, 5.0f, 3.6f),
                PartPose.offset(-3.36f, 2.52f, 1.0f));
        PartDefinition p14 = root.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(0, 18).addBox(-4.26f, -4.26f, -0.3f, 8.52f, 8.0088f, 5.8f).texOffs(44, 68).addBox(-2.7264f, -5.112f, -0.2f, 5.4528f, 1.2f, 5.5f).texOffs(199, 45).addBox(-3.0672f, 3.2376f, -0.2f, 6.1344f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 30.0f));
        p14.addOrReplaceChild("spine6", CubeListBuilder.create().texOffs(196, 75).addBox(-0.55f, -4.04f, -0.9f, 1.1f, 4.44f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.4304f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p16 = root.addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(29, 18).addBox(-4.32f, -4.32f, -0.3f, 8.64f, 8.1216f, 5.8f).texOffs(23, 61).addBox(-2.7648f, -5.184f, -0.2f, 5.5296f, 1.2f, 5.5f).texOffs(223, 45).addBox(-3.1104f, 3.2832f, -0.2f, 6.2208f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 35.0f));
        p16.addOrReplaceChild("spine7", CubeListBuilder.create().texOffs(202, 75).addBox(-0.55f, -3.98f, -0.9f, 1.1f, 4.38f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.4928f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p18 = root.addOrReplaceChild("seg8", CubeListBuilder.create().texOffs(40, 0).addBox(-4.38f, -4.38f, -0.3f, 8.76f, 8.2344f, 5.8f).texOffs(46, 61).addBox(-2.8032f, -5.256f, -0.2f, 5.6064f, 1.2f, 5.5f).texOffs(0, 54).addBox(-3.1536f, 3.3288f, -0.2f, 6.3072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 40.0f));
        p18.addOrReplaceChild("spine8", CubeListBuilder.create().texOffs(208, 75).addBox(-0.55f, -3.92f, -0.9f, 1.1f, 4.32f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.5552f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p20 = root.addOrReplaceChild("seg9", CubeListBuilder.create().texOffs(70, 0).addBox(-4.38f, -4.38f, -0.3f, 8.76f, 8.2344f, 5.8f).texOffs(69, 61).addBox(-2.8032f, -5.256f, -0.2f, 5.6064f, 1.2f, 5.5f).texOffs(24, 54).addBox(-3.1536f, 3.3288f, -0.2f, 6.3072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 45.0f));
        p20.addOrReplaceChild("spine9", CubeListBuilder.create().texOffs(129, 82).addBox(-0.55f, -2.46f, -0.9f, 1.1f, 2.86f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.5552f, 1.6f, -0.85f, 0.0f, 0.0f));
        p20.addOrReplaceChild("weed9", CubeListBuilder.create().texOffs(41, 82).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 6.0f, 0.0f).texOffs(120, 45).addBox(0.0f, 0.0f, -1.4f, 0.0f, 5.0f, 3.6f),
                PartPose.offset(-3.504f, 2.628f, 1.0f));
        PartDefinition p23 = root.addOrReplaceChild("seg10", CubeListBuilder.create().texOffs(100, 0).addBox(-4.38f, -4.38f, -0.3f, 8.76f, 8.2344f, 5.8f).texOffs(92, 61).addBox(-2.8032f, -5.256f, -0.2f, 5.6064f, 1.2f, 5.5f).texOffs(48, 54).addBox(-3.1536f, 3.3288f, -0.2f, 6.3072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 50.0f));
        p23.addOrReplaceChild("spine10", CubeListBuilder.create().texOffs(135, 82).addBox(-0.55f, -2.4f, -0.9f, 1.1f, 2.8f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.5552f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p25 = root.addOrReplaceChild("seg11", CubeListBuilder.create().texOffs(130, 0).addBox(-4.38f, -4.38f, -0.3f, 8.76f, 8.2344f, 5.8f).texOffs(115, 61).addBox(-2.8032f, -5.256f, -0.2f, 5.6064f, 1.2f, 5.5f).texOffs(72, 54).addBox(-3.1536f, 3.3288f, -0.2f, 6.3072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 55.0f));
        p25.addOrReplaceChild("spine11", CubeListBuilder.create().texOffs(141, 82).addBox(-0.55f, -2.34f, -0.9f, 1.1f, 2.74f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.5552f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p27 = root.addOrReplaceChild("seg12", CubeListBuilder.create().texOffs(160, 0).addBox(-4.38f, -4.38f, -0.3f, 8.76f, 8.2344f, 5.8f).texOffs(138, 61).addBox(-2.8032f, -5.256f, -0.2f, 5.6064f, 1.2f, 5.5f).texOffs(96, 54).addBox(-3.1536f, 3.3288f, -0.2f, 6.3072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 60.0f));
        p27.addOrReplaceChild("spine12", CubeListBuilder.create().texOffs(147, 82).addBox(-0.55f, -2.28f, -0.9f, 1.1f, 2.68f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.5552f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p29 = root.addOrReplaceChild("seg13", CubeListBuilder.create().texOffs(170, 18).addBox(-4.04f, -4.04f, -0.3f, 8.08f, 7.5952f, 5.8f).texOffs(66, 68).addBox(-2.5856f, -4.848f, -0.2f, 5.1712f, 1.2f, 5.5f).texOffs(161, 61).addBox(-2.9088f, 3.0704f, -0.2f, 5.8176f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 65.0f));
        p29.addOrReplaceChild("spine13", CubeListBuilder.create().texOffs(153, 82).addBox(-0.55f, -2.22f, -0.9f, 1.1f, 2.62f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -4.2016f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p31 = root.addOrReplaceChild("seg14", CubeListBuilder.create().texOffs(0, 32).addBox(-3.68f, -3.68f, -0.3f, 7.36f, 6.9184f, 5.8f).texOffs(131, 68).addBox(-2.3552f, -4.416f, -0.2f, 4.7104f, 1.2f, 5.5f).texOffs(88, 68).addBox(-2.6496f, 2.7968f, -0.2f, 5.2992f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 70.0f));
        p31.addOrReplaceChild("spine14", CubeListBuilder.create().texOffs(159, 82).addBox(-0.55f, -2.16f, -0.9f, 1.1f, 2.56f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -3.8272f, 1.6f, -0.85f, 0.0f, 0.0f));
        p31.addOrReplaceChild("weed14", CubeListBuilder.create().texOffs(49, 82).addBox(-1.8f, 0.0f, 0.0f, 3.6f, 6.0f, 0.0f).texOffs(128, 45).addBox(0.0f, 0.0f, -1.4f, 0.0f, 5.0f, 3.6f),
                PartPose.offset(2.944f, 2.208f, 1.0f));
        PartDefinition p34 = root.addOrReplaceChild("seg15", CubeListBuilder.create().texOffs(27, 32).addBox(-3.32f, -3.32f, -0.3f, 6.64f, 6.2416f, 5.8f).texOffs(173, 68).addBox(-2.1248f, -3.984f, -0.2f, 4.2496f, 1.2f, 5.5f).texOffs(152, 68).addBox(-2.3904f, 2.5232f, -0.2f, 4.7808f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 75.0f));
        p34.addOrReplaceChild("spine15", CubeListBuilder.create().texOffs(165, 82).addBox(-0.55f, -2.1f, -0.9f, 1.1f, 2.5f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -3.4528f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p36 = root.addOrReplaceChild("seg16", CubeListBuilder.create().texOffs(85, 32).addBox(-2.96f, -2.96f, -0.3f, 5.92f, 5.5648f, 5.8f).texOffs(213, 68).addBox(-1.8944f, -3.552f, -0.2f, 3.7888f, 1.2f, 5.5f).texOffs(193, 68).addBox(-2.1312f, 2.2496f, -0.2f, 4.2624f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 80.0f));
        p36.addOrReplaceChild("spine16", CubeListBuilder.create().texOffs(171, 82).addBox(-0.55f, -2.04f, -0.9f, 1.1f, 2.44f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -3.0784f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p38 = root.addOrReplaceChild("seg17", CubeListBuilder.create().texOffs(109, 32).addBox(-2.6f, -2.6f, -0.3f, 5.2f, 4.888f, 5.8f).texOffs(0, 75).addBox(-1.664f, -3.12f, -0.2f, 3.328f, 1.2f, 5.5f).texOffs(232, 68).addBox(-1.872f, 1.976f, -0.2f, 3.744f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 85.0f));
        p38.addOrReplaceChild("spine17", CubeListBuilder.create().texOffs(177, 82).addBox(-0.55f, -1.98f, -0.9f, 1.1f, 2.38f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -2.704f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p40 = root.addOrReplaceChild("seg18", CubeListBuilder.create().texOffs(131, 32).addBox(-2.24f, -2.24f, -0.3f, 4.48f, 4.2112f, 5.8f).texOffs(36, 75).addBox(-1.4336f, -2.688f, -0.2f, 2.8672f, 1.2f, 5.5f).texOffs(18, 75).addBox(-1.6128f, 1.7024f, -0.2f, 3.2256f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 90.0f));
        p40.addOrReplaceChild("spine18", CubeListBuilder.create().texOffs(183, 82).addBox(-0.55f, -1.92f, -0.9f, 1.1f, 2.32f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -2.3296f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p42 = root.addOrReplaceChild("seg19", CubeListBuilder.create().texOffs(207, 32).addBox(-1.88f, -1.88f, -0.3f, 3.76f, 3.5344f, 5.8f).texOffs(70, 75).addBox(-1.2032f, -2.256f, -0.2f, 2.4064f, 1.2f, 5.5f).texOffs(53, 75).addBox(-1.3536f, 1.4288f, -0.2f, 2.7072f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 95.0f));
        p42.addOrReplaceChild("spine19", CubeListBuilder.create().texOffs(189, 82).addBox(-0.55f, -1.86f, -0.9f, 1.1f, 2.26f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -1.9552f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p44 = root.addOrReplaceChild("seg20", CubeListBuilder.create().texOffs(86, 45).addBox(-1.52f, -1.52f, -0.3f, 3.04f, 2.8576f, 5.8f).texOffs(102, 75).addBox(-0.9728f, -1.824f, -0.2f, 1.9456f, 1.2f, 5.5f).texOffs(86, 75).addBox(-1.0944f, 1.1552f, -0.2f, 2.1888f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 100.0f));
        p44.addOrReplaceChild("spine20", CubeListBuilder.create().texOffs(195, 82).addBox(-0.55f, -1.8f, -0.9f, 1.1f, 2.2f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -1.5808f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p46 = root.addOrReplaceChild("seg21", CubeListBuilder.create().texOffs(146, 45).addBox(-1.16f, -1.16f, -0.3f, 2.32f, 2.1808f, 5.8f).texOffs(132, 75).addBox(-0.7424f, -1.392f, -0.2f, 1.4848f, 1.2f, 5.5f).texOffs(117, 75).addBox(-0.8352f, 0.8816f, -0.2f, 1.6704f, 1.2f, 5.4f),
                PartPose.offset(0.0f, 22.0f, 105.0f));
        p46.addOrReplaceChild("spine21", CubeListBuilder.create().texOffs(201, 82).addBox(-0.55f, -1.74f, -0.9f, 1.1f, 2.14f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -1.2064f, 1.6f, -0.85f, 0.0f, 0.0f));
        PartDefinition p48 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.9f, -4.0f, -9.4f, 9.8f, 7.8f, 10.0f).texOffs(214, 18).addBox(-3.7f, -2.4f, -17.4f, 7.4f, 4.6f, 8.4f).texOffs(182, 32).addBox(-2.2f, -3.4f, -16.0f, 4.4f, 1.4f, 8.0f).texOffs(0, 45).addBox(-3.1f, 2.0f, -16.6f, 6.2f, 0.6f, 8.4f).texOffs(152, 32).addBox(-3.4f, -4.8f, -8.0f, 6.8f, 1.2f, 8.0f),
                PartPose.offset(0.0f, 22.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(52, 32).addBox(-3.3f, 0.0f, -8.6f, 6.6f, 1.9f, 9.6f).texOffs(30, 45).addBox(-2.6f, -0.3f, -8.0f, 5.2f, 0.6f, 8.4f).texOffs(58, 45).addBox(-2.8f, 1.5f, -8.0f, 5.6f, 1.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 2.4f, -8.0f, 0.05f, 0.0f, 0.0f));
        p49.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(0, 82).addBox(-0.5f, -0.15f, -5.0f, 1.0f, 0.3f, 5.4f).texOffs(223, 82).addBox(-1.1f, -0.15f, -7.4f, 0.7f, 0.3f, 2.6f).texOffs(230, 82).addBox(0.4f, -0.15f, -7.4f, 0.7f, 0.3f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -0.5f, -7.0f, -0.1f, 0.0f, 0.0f));
        p48.addOrReplaceChild("nub_r", CubeListBuilder.create().texOffs(95, 82).addBox(-1.2f, -1.8f, -1.2f, 2.4f, 2.2f, 2.4f).texOffs(237, 82).addBox(-0.7f, -2.6f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(-2.6f, -4.4f, -4.4f, -0.4f, 0.0f, -0.3f));
        p48.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(207, 82).addBox(-1.5f, -0.85f, -0.4f, 3.0f, 1.7f, 1.0f),
                PartPose.offsetAndRotation(-4.0f, -2.2f, -9.2f, 0.0f, 0.5f, 0.24f));
        p48.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(214, 75).addBox(-2.2f, -0.7f, -0.8f, 4.4f, 1.4f, 4.4f),
                PartPose.offsetAndRotation(-3.9f, -3.5f, -9.2f, 0.1f, 0.45f, 0.42f));
        p48.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(243, 82).addBox(-0.9f, -0.7f, -0.4f, 1.8f, 1.4f, 0.8f),
                PartPose.offset(-1.7f, -2.0f, -17.4f));
        p48.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(85, 82).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 4.2f, 1.1f),
                PartPose.offsetAndRotation(-2.9f, 2.0f, -16.2f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(18, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.2f, 0.7f),
                PartPose.offsetAndRotation(-2.9f, 2.0f, -13.6f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(6, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.5f, 0.7f),
                PartPose.offsetAndRotation(-2.9f, 2.0f, -11.6f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(21, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(-2.9f, 2.0f, -9.8f, -0.08f, 0.0f, 0.0f));
        p49.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(9, 88).addBox(-0.35f, -2.0f, -0.35f, 0.7f, 2.0f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -7.8f));
        p49.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(24, 88).addBox(-0.35f, -0.9f, -0.35f, 0.7f, 0.9f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -5.6f));
        p49.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(27, 88).addBox(-0.35f, -1.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -3.4f));
        p48.addOrReplaceChild("frill0_r", CubeListBuilder.create().texOffs(227, 32).addBox(-0.5f, -7.6f, -0.6f, 1.0f, 8.0f, 1.2f).texOffs(146, 75).addBox(-3.2f, -6.4f, 0.1f, 3.2f, 6.4f, 0.0f),
                PartPose.offsetAndRotation(-2.0483f, -3.9596f, 0.2f, -0.65f, 0.0f, -0.15f));
        p48.addOrReplaceChild("frill1_r", CubeListBuilder.create().texOffs(136, 45).addBox(-0.5f, -6.9f, -0.6f, 1.0f, 7.3f, 1.2f).texOffs(57, 82).addBox(-3.2f, -5.8f, 0.1f, 3.2f, 5.8f, 0.0f),
                PartPose.offsetAndRotation(-3.3431f, -3.33f, 0.2f, -0.55f, 0.0f, -0.62f));
        p48.addOrReplaceChild("frill2_r", CubeListBuilder.create().texOffs(179, 45).addBox(-0.5f, -6.2f, -0.6f, 1.0f, 6.6f, 1.2f).texOffs(64, 82).addBox(-3.2f, -5.2f, 0.1f, 3.2f, 5.2f, 0.0f),
                PartPose.offsetAndRotation(-4.2736f, -2.0329f, 0.2f, -0.45f, 0.0f, -1.1f));
        p48.addOrReplaceChild("frill3_r", CubeListBuilder.create().texOffs(184, 45).addBox(-0.5f, -5.5f, -0.6f, 1.0f, 5.9f, 1.2f).texOffs(115, 82).addBox(-3.2f, -4.6f, 0.1f, 3.2f, 4.6f, 0.0f),
                PartPose.offsetAndRotation(-4.5987f, -0.2949f, 0.2f, -0.35f, 0.0f, -1.6f));
        p48.addOrReplaceChild("nub_l", CubeListBuilder.create().texOffs(105, 82).addBox(-1.2f, -1.8f, -1.2f, 2.4f, 2.2f, 2.4f).texOffs(249, 82).addBox(-0.7f, -2.6f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(2.6f, -4.4f, -4.4f, -0.4f, 0.0f, 0.3f));
        p48.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(215, 82).addBox(-1.5f, -0.85f, -0.4f, 3.0f, 1.7f, 1.0f),
                PartPose.offsetAndRotation(4.0f, -2.2f, -9.2f, 0.0f, -0.5f, -0.24f));
        p48.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(232, 75).addBox(-2.2f, -0.7f, -0.8f, 4.4f, 1.4f, 4.4f),
                PartPose.offsetAndRotation(3.9f, -3.5f, -9.2f, 0.1f, -0.45f, -0.42f));
        p48.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(0, 88).addBox(-0.9f, -0.7f, -0.4f, 1.8f, 1.4f, 0.8f),
                PartPose.offset(1.7f, -2.0f, -17.4f));
        p48.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(90, 82).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 4.2f, 1.1f),
                PartPose.offsetAndRotation(2.9f, 2.0f, -16.2f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(30, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.2f, 0.7f),
                PartPose.offsetAndRotation(2.9f, 2.0f, -13.6f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(12, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.5f, 0.7f),
                PartPose.offsetAndRotation(2.9f, 2.0f, -11.6f, -0.08f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(33, 88).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offsetAndRotation(2.9f, 2.0f, -9.8f, -0.08f, 0.0f, 0.0f));
        p49.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(15, 88).addBox(-0.35f, -2.0f, -0.35f, 0.7f, 2.0f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -7.8f));
        p49.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(36, 88).addBox(-0.35f, -0.9f, -0.35f, 0.7f, 0.9f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -5.6f));
        p49.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(39, 88).addBox(-0.35f, -1.0f, -0.35f, 0.7f, 1.0f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -3.4f));
        p48.addOrReplaceChild("frill0_l", CubeListBuilder.create().texOffs(232, 32).addBox(-0.5f, -7.6f, -0.6f, 1.0f, 8.0f, 1.2f).texOffs(153, 75).addBox(0.0f, -6.4f, 0.1f, 3.2f, 6.4f, 0.0f),
                PartPose.offsetAndRotation(2.0483f, -3.9596f, 0.2f, -0.65f, 0.0f, 0.15f));
        p48.addOrReplaceChild("frill1_l", CubeListBuilder.create().texOffs(141, 45).addBox(-0.5f, -6.9f, -0.6f, 1.0f, 7.3f, 1.2f).texOffs(71, 82).addBox(0.0f, -5.8f, 0.1f, 3.2f, 5.8f, 0.0f),
                PartPose.offsetAndRotation(3.3431f, -3.33f, 0.2f, -0.55f, 0.0f, 0.62f));
        p48.addOrReplaceChild("frill2_l", CubeListBuilder.create().texOffs(189, 45).addBox(-0.5f, -6.2f, -0.6f, 1.0f, 6.6f, 1.2f).texOffs(78, 82).addBox(0.0f, -5.2f, 0.1f, 3.2f, 5.2f, 0.0f),
                PartPose.offsetAndRotation(4.2736f, -2.0329f, 0.2f, -0.45f, 0.0f, 1.1f));
        p48.addOrReplaceChild("frill3_l", CubeListBuilder.create().texOffs(194, 45).addBox(-0.5f, -5.5f, -0.6f, 1.0f, 5.9f, 1.2f).texOffs(122, 82).addBox(0.0f, -4.6f, 0.1f, 3.2f, 4.6f, 0.0f),
                PartPose.offsetAndRotation(4.5987f, -0.2949f, 0.2f, -0.35f, 0.0f, 1.6f));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(163, 45).addBox(-0.9f, -0.9f, -0.3f, 1.8f, 1.8f, 6.0f).texOffs(13, 82).addBox(-0.5f, -0.5f, 5.4f, 1.0f, 1.0f, 5.0f).texOffs(198, 18).addBox(0.0f, -3.0f, 0.6f, 0.0f, 6.0f, 8.0f),
                PartPose.offset(0.0f, 22.0f, 110.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
