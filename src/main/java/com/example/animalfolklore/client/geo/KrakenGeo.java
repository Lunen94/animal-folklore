package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 크라켄 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class KrakenGeo {
    private KrakenGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "mantle=mantle;eye_r=mantle/eye_r;fin_r=mantle/fin_r;eye_l=mantle/eye_l;fin_l=mantle/fin_l;barn0=mantle/barn0;barn1=mantle/barn1;barn2=mantle/barn2;barn3=mantle/barn3;barn4=mantle/barn4;barn5=mantle/barn5;scar0=mantle/scar0;scar1=mantle/scar1;scar2=mantle/scar2;jaw=jaw;jaw2=jaw/jaw2;arm0_0=arm0_0;arm0_1=arm0_0/arm0_1;arm0_2=arm0_0/arm0_1/arm0_2;arm0_3=arm0_0/arm0_1/arm0_2/arm0_3;arm0_4=arm0_0/arm0_1/arm0_2/arm0_3/arm0_4;arm0_5=arm0_0/arm0_1/arm0_2/arm0_3/arm0_4/arm0_5;arm0_6=arm0_0/arm0_1/arm0_2/arm0_3/arm0_4/arm0_5/arm0_6;arm0_7=arm0_0/arm0_1/arm0_2/arm0_3/arm0_4/arm0_5/arm0_6/arm0_7;arm1_0=arm1_0;arm1_1=arm1_0/arm1_1;arm1_2=arm1_0/arm1_1/arm1_2;arm1_3=arm1_0/arm1_1/arm1_2/arm1_3;arm1_4=arm1_0/arm1_1/arm1_2/arm1_3/arm1_4;arm1_5=arm1_0/arm1_1/arm1_2/arm1_3/arm1_4/arm1_5;arm1_6=arm1_0/arm1_1/arm1_2/arm1_3/arm1_4/arm1_5/arm1_6;arm1_7=arm1_0/arm1_1/arm1_2/arm1_3/arm1_4/arm1_5/arm1_6/arm1_7;arm2_0=arm2_0;arm2_1=arm2_0/arm2_1;arm2_2=arm2_0/arm2_1/arm2_2;arm2_3=arm2_0/arm2_1/arm2_2/arm2_3;arm2_4=arm2_0/arm2_1/arm2_2/arm2_3/arm2_4;arm2_5=arm2_0/arm2_1/arm2_2/arm2_3/arm2_4/arm2_5;arm2_6=arm2_0/arm2_1/arm2_2/arm2_3/arm2_4/arm2_5/arm2_6;arm2_7=arm2_0/arm2_1/arm2_2/arm2_3/arm2_4/arm2_5/arm2_6/arm2_7;arm3_0=arm3_0;arm3_1=arm3_0/arm3_1;arm3_2=arm3_0/arm3_1/arm3_2;arm3_3=arm3_0/arm3_1/arm3_2/arm3_3;arm3_4=arm3_0/arm3_1/arm3_2/arm3_3/arm3_4;arm3_5=arm3_0/arm3_1/arm3_2/arm3_3/arm3_4/arm3_5;arm3_6=arm3_0/arm3_1/arm3_2/arm3_3/arm3_4/arm3_5/arm3_6;arm3_7=arm3_0/arm3_1/arm3_2/arm3_3/arm3_4/arm3_5/arm3_6/arm3_7;arm4_0=arm4_0;arm4_1=arm4_0/arm4_1;arm4_2=arm4_0/arm4_1/arm4_2;arm4_3=arm4_0/arm4_1/arm4_2/arm4_3;arm4_4=arm4_0/arm4_1/arm4_2/arm4_3/arm4_4;arm4_5=arm4_0/arm4_1/arm4_2/arm4_3/arm4_4/arm4_5;arm4_6=arm4_0/arm4_1/arm4_2/arm4_3/arm4_4/arm4_5/arm4_6;arm4_7=arm4_0/arm4_1/arm4_2/arm4_3/arm4_4/arm4_5/arm4_6/arm4_7;arm5_0=arm5_0;arm5_1=arm5_0/arm5_1;arm5_2=arm5_0/arm5_1/arm5_2;arm5_3=arm5_0/arm5_1/arm5_2/arm5_3;arm5_4=arm5_0/arm5_1/arm5_2/arm5_3/arm5_4;arm5_5=arm5_0/arm5_1/arm5_2/arm5_3/arm5_4/arm5_5;arm5_6=arm5_0/arm5_1/arm5_2/arm5_3/arm5_4/arm5_5/arm5_6;arm5_7=arm5_0/arm5_1/arm5_2/arm5_3/arm5_4/arm5_5/arm5_6/arm5_7;arm6_0=arm6_0;arm6_1=arm6_0/arm6_1;arm6_2=arm6_0/arm6_1/arm6_2;arm6_3=arm6_0/arm6_1/arm6_2/arm6_3;arm6_4=arm6_0/arm6_1/arm6_2/arm6_3/arm6_4;arm6_5=arm6_0/arm6_1/arm6_2/arm6_3/arm6_4/arm6_5;arm6_6=arm6_0/arm6_1/arm6_2/arm6_3/arm6_4/arm6_5/arm6_6;arm6_7=arm6_0/arm6_1/arm6_2/arm6_3/arm6_4/arm6_5/arm6_6/arm6_7;arm7_0=arm7_0;arm7_1=arm7_0/arm7_1;arm7_2=arm7_0/arm7_1/arm7_2;arm7_3=arm7_0/arm7_1/arm7_2/arm7_3;arm7_4=arm7_0/arm7_1/arm7_2/arm7_3/arm7_4;arm7_5=arm7_0/arm7_1/arm7_2/arm7_3/arm7_4/arm7_5;arm7_6=arm7_0/arm7_1/arm7_2/arm7_3/arm7_4/arm7_5/arm7_6;arm7_7=arm7_0/arm7_1/arm7_2/arm7_3/arm7_4/arm7_5/arm7_6/arm7_7";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(71, 0).addBox(-8.0f, -8.0f, -8.0f, 16.0f, 9.0f, 16.0f).texOffs(0, 0).addBox(-9.0f, -17.0f, -8.6f, 18.0f, 10.0f, 17.2f).texOffs(135, 0).addBox(-7.6f, -23.4f, -7.0f, 15.2f, 7.0f, 14.0f).texOffs(194, 0).addBox(-5.0f, -28.4f, -4.6f, 10.0f, 5.6f, 9.2f).texOffs(88, 28).addBox(-2.6f, -32.0f, -2.4f, 5.2f, 4.0f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 16.0f, 2.0f, -0.35f, 0.0f, 0.0f));
        p0.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(108, 28).addBox(-3.0f, -2.8f, -1.6f, 6.0f, 5.6f, 3.0f).texOffs(105, 41).addBox(-2.2f, -2.0f, -2.1f, 4.4f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(-6.6f, -3.6f, -7.0f, 0.0f, 0.55f, 0.0f));
        p0.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(5, 41).addBox(-3.6f, -1.1f, -2.0f, 7.2f, 2.2f, 3.6f),
                PartPose.offsetAndRotation(-6.4f, -6.6f, -7.6f, 0.15f, 0.5f, 0.3f));
        p0.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(233, 0).addBox(-10.0f, -7.0f, 0.0f, 10.0f, 13.0f, 0.0f),
                PartPose.offsetAndRotation(-6.4f, -21.0f, 1.0f, 0.0f, 0.25f, -0.2f));
        p0.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(224, 28).addBox(-1.3f, -4.0f, -1.3f, 2.6f, 4.4f, 2.6f),
                PartPose.offsetAndRotation(-6.6f, -16.0f, -6.6f, -0.4f, 0.0f, -0.8f));
        p0.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(126, 28).addBox(-3.0f, -2.8f, -1.6f, 6.0f, 5.6f, 3.0f).texOffs(116, 41).addBox(-2.2f, -2.0f, -2.1f, 4.4f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(6.6f, -3.6f, -7.0f, 0.0f, -0.55f, 0.0f));
        p0.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(27, 41).addBox(-3.6f, -1.1f, -2.0f, 7.2f, 2.2f, 3.6f),
                PartPose.offsetAndRotation(6.4f, -6.6f, -7.6f, 0.15f, -0.5f, -0.3f));
        p0.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(0, 28).addBox(0.0f, -7.0f, 0.0f, 10.0f, 13.0f, 0.0f),
                PartPose.offsetAndRotation(6.4f, -21.0f, 1.0f, 0.0f, -0.25f, 0.2f));
        p0.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(235, 28).addBox(-1.3f, -4.0f, -1.3f, 2.6f, 4.4f, 2.6f),
                PartPose.offsetAndRotation(6.6f, -16.0f, -6.6f, -0.4f, 0.0f, 0.8f));
        p0.addOrReplaceChild("barn0", CubeListBuilder.create().texOffs(127, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(201, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(-9.0f, -12.0f, -2.0f, 0.0f, 0.0f, 0.4f));
        p0.addOrReplaceChild("barn1", CubeListBuilder.create().texOffs(137, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(207, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(9.0f, -14.0f, 2.0f, 0.3f, 1.0f, 0.4f));
        p0.addOrReplaceChild("barn2", CubeListBuilder.create().texOffs(147, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(213, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(-5.0f, -20.0f, -7.2f, 0.6f, 2.0f, 0.4f));
        p0.addOrReplaceChild("barn3", CubeListBuilder.create().texOffs(157, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(219, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(6.0f, -10.0f, 8.4f, 0.9f, 3.0f, 0.4f));
        p0.addOrReplaceChild("barn4", CubeListBuilder.create().texOffs(167, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(225, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(-8.4f, -9.0f, 5.0f, 1.2f, 4.0f, 0.4f));
        p0.addOrReplaceChild("barn5", CubeListBuilder.create().texOffs(177, 41).addBox(-1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f).texOffs(231, 41).addBox(-0.7f, -1.9f, -0.7f, 1.4f, 1.0f, 1.4f),
                PartPose.offsetAndRotation(3.0f, -22.0f, -7.2f, 1.5f, 5.0f, 0.4f));
        p0.addOrReplaceChild("scar0", CubeListBuilder.create().texOffs(82, 28).addBox(-0.35f, -4.6f, -0.1f, 0.7f, 9.2f, 0.3f),
                PartPose.offsetAndRotation(-4.0f, -14.0f, -8.75f, 0.0f, 0.0f, 0.35f));
        p0.addOrReplaceChild("scar1", CubeListBuilder.create().texOffs(84, 28).addBox(-0.35f, -4.6f, -0.1f, 0.7f, 9.2f, 0.3f),
                PartPose.offsetAndRotation(-1.8f, -14.0f, -8.75f, 0.0f, 0.0f, 0.35f));
        p0.addOrReplaceChild("scar2", CubeListBuilder.create().texOffs(86, 28).addBox(-0.35f, -4.6f, -0.1f, 0.7f, 9.2f, 0.3f),
                PartPose.offsetAndRotation(0.4f, -14.0f, -8.75f, 0.0f, 0.0f, 0.35f));
        PartDefinition p18 = root.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(20, 28).addBox(-3.4f, -0.6f, -3.4f, 6.8f, 3.0f, 6.8f).texOffs(171, 28).addBox(-2.2f, 1.6f, -2.6f, 4.4f, 3.0f, 5.0f).texOffs(187, 41).addBox(-1.2f, 3.6f, -2.0f, 2.4f, 2.4f, 2.6f),
                PartPose.offset(0.0f, 16.0f, -1.0f));
        p18.addOrReplaceChild("jaw2", CubeListBuilder.create().texOffs(210, 28).addBox(-1.8f, 0.0f, -3.0f, 3.6f, 3.4f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 1.4f, 2.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition p20 = root.addOrReplaceChild("arm0_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 18.0f, -6.0f));
        PartDefinition p21 = p20.addOrReplaceChild("arm0_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("arm0_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p23 = p22.addOrReplaceChild("arm0_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("arm0_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("arm0_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("arm0_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p26.addOrReplaceChild("arm0_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p28 = root.addOrReplaceChild("arm1_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(4.2426f, 18.0f, -4.2426f, 0.0f, -0.7854f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("arm1_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("arm1_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("arm1_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("arm1_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("arm1_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("arm1_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p34.addOrReplaceChild("arm1_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p36 = root.addOrReplaceChild("arm2_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(6.0f, 18.0f, -0.0f, 0.0f, -1.5708f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("arm2_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("arm2_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("arm2_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("arm2_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("arm2_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("arm2_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p42.addOrReplaceChild("arm2_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p44 = root.addOrReplaceChild("arm3_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(4.2426f, 18.0f, 4.2426f, 0.0f, -2.3562f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("arm3_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p46 = p45.addOrReplaceChild("arm3_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("arm3_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p48 = p47.addOrReplaceChild("arm3_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("arm3_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p50 = p49.addOrReplaceChild("arm3_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p50.addOrReplaceChild("arm3_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p52 = root.addOrReplaceChild("arm4_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 18.0f, 6.0f, 0.0f, -3.1416f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("arm4_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p54 = p53.addOrReplaceChild("arm4_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("arm4_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("arm4_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("arm4_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p58 = p57.addOrReplaceChild("arm4_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p58.addOrReplaceChild("arm4_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p60 = root.addOrReplaceChild("arm5_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(-4.2426f, 18.0f, 4.2426f, 0.0f, -3.927f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("arm5_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p62 = p61.addOrReplaceChild("arm5_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("arm5_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p64 = p63.addOrReplaceChild("arm5_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("arm5_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("arm5_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p66.addOrReplaceChild("arm5_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p68 = root.addOrReplaceChild("arm6_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(-6.0f, 18.0f, 0.0f, 0.0f, -4.7124f, 0.0f));
        PartDefinition p69 = p68.addOrReplaceChild("arm6_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p70 = p69.addOrReplaceChild("arm6_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("arm6_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p72 = p71.addOrReplaceChild("arm6_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p73 = p72.addOrReplaceChild("arm6_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p74 = p73.addOrReplaceChild("arm6_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p74.addOrReplaceChild("arm6_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p76 = root.addOrReplaceChild("arm7_0", CubeListBuilder.create().texOffs(48, 28).addBox(-2.2f, -0.3f, -2.2f, 4.4f, 5.1f, 4.4f).texOffs(49, 41).addBox(-2.024f, -0.1f, 1.9f, 4.048f, 4.8f, 0.7f),
                PartPose.offsetAndRotation(-4.2426f, 18.0f, -4.2426f, 0.0f, -5.4978f, 0.0f));
        PartDefinition p77 = p76.addOrReplaceChild("arm7_1", CubeListBuilder.create().texOffs(66, 28).addBox(-1.97f, -0.3f, -1.97f, 3.94f, 5.1f, 3.94f).texOffs(59, 41).addBox(-1.8124f, -0.1f, 1.67f, 3.6248f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p78 = p77.addOrReplaceChild("arm7_2", CubeListBuilder.create().texOffs(144, 28).addBox(-1.74f, -0.3f, -1.74f, 3.48f, 5.1f, 3.48f).texOffs(68, 41).addBox(-1.6008f, -0.1f, 1.44f, 3.2016f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p79 = p78.addOrReplaceChild("arm7_3", CubeListBuilder.create().texOffs(158, 28).addBox(-1.51f, -0.3f, -1.51f, 3.02f, 5.1f, 3.02f).texOffs(76, 41).addBox(-1.3892f, -0.1f, 1.21f, 2.7784f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p80 = p79.addOrReplaceChild("arm7_4", CubeListBuilder.create().texOffs(190, 28).addBox(-1.28f, -0.3f, -1.28f, 2.56f, 5.1f, 2.56f).texOffs(83, 41).addBox(-1.1776f, -0.1f, 0.98f, 2.3552f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p81 = p80.addOrReplaceChild("arm7_5", CubeListBuilder.create().texOffs(201, 28).addBox(-1.05f, -0.3f, -1.05f, 2.1f, 5.1f, 2.1f).texOffs(90, 41).addBox(-0.966f, -0.1f, 0.75f, 1.932f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p82 = p81.addOrReplaceChild("arm7_6", CubeListBuilder.create().texOffs(246, 28).addBox(-0.82f, -0.3f, -0.82f, 1.64f, 5.1f, 1.64f).texOffs(96, 41).addBox(-0.7544f, -0.1f, 0.52f, 1.5088f, 4.8f, 0.7f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p82.addOrReplaceChild("arm7_7", CubeListBuilder.create().texOffs(0, 41).addBox(-0.59f, -0.3f, -0.59f, 1.18f, 5.1f, 1.18f).texOffs(101, 41).addBox(-0.5428f, -0.1f, 0.29f, 1.0856f, 4.8f, 0.7f).texOffs(197, 41).addBox(-0.45f, 4.4f, -0.45f, 0.9f, 2.6f, 0.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
