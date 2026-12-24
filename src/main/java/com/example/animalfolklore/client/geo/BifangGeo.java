package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 필방 (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class BifangGeo {
    private BifangGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;tail=body/tail;fan0=body/tail/fan0;fan1=body/tail/fan1;fan2=body/tail/fan2;fan3=body/tail/fan3;fan4=body/tail/fan4;fan5=body/tail/fan5;fan6=body/tail/fan6;flame=body/tail/flame;flame1=body/tail/flame1;neck0=body/neck0;ruf0=body/neck0/ruf0;neck1=body/neck0/neck1;ruf1=body/neck0/neck1/ruf1;neck2=body/neck0/neck1/neck2;ruf2=body/neck0/neck1/neck2/ruf2;neck3=body/neck0/neck1/neck2/neck3;ruf3=body/neck0/neck1/neck2/neck3/ruf3;head=body/neck0/neck1/neck2/neck3/head;jaw=body/neck0/neck1/neck2/neck3/head/jaw;crest0=body/neck0/neck1/neck2/neck3/head/crest0;crest1=body/neck0/neck1/neck2/neck3/head/crest1;crest2=body/neck0/neck1/neck2/neck3/head/crest2;eye_r=body/neck0/neck1/neck2/neck3/head/eye_r;eye_l=body/neck0/neck1/neck2/neck3/head/eye_l;wing_r=body/wing_r;outer_r=body/wing_r/outer_r;prim0_r=body/wing_r/outer_r/prim0_r;prim1_r=body/wing_r/outer_r/prim1_r;prim2_r=body/wing_r/outer_r/prim2_r;prim3_r=body/wing_r/outer_r/prim3_r;prim4_r=body/wing_r/outer_r/prim4_r;prim5_r=body/wing_r/outer_r/prim5_r;wing_l=body/wing_l;outer_l=body/wing_l/outer_l;prim0_l=body/wing_l/outer_l/prim0_l;prim1_l=body/wing_l/outer_l/prim1_l;prim2_l=body/wing_l/outer_l/prim2_l;prim3_l=body/wing_l/outer_l/prim3_l;prim4_l=body/wing_l/outer_l/prim4_l;prim5_l=body/wing_l/outer_l/prim5_l;leg0=leg0;low0=leg0/low0;foot0=leg0/low0/foot0";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(22, 0).addBox(-3.6f, -3.7f, -6.0f, 7.2f, 7.4f, 6.0f).texOffs(103, 0).addBox(-3.2f, -3.3f, -0.4f, 6.4f, 6.6f, 4.0f).texOffs(41, 27).addBox(-2.4f, -2.8f, 3.2f, 4.8f, 5.0f, 3.4f).texOffs(133, 0).addBox(-2.6f, 2.6f, -5.0f, 5.2f, 1.6f, 8.0f),
                PartPose.offset(0.0f, 9.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(54, 49).addBox(-1.4f, -0.8f, -0.8f, 2.8f, 1.6f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -1.5f, 5.5f, 0.35f, 0.0f, 0.0f));
        p1.addOrReplaceChild("fan0", CubeListBuilder.create().texOffs(21, 36).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 7.2f),
                PartPose.offsetAndRotation(-1.53f, 0.0f, 0.4f, 0.0f, -0.51f, -0.72f));
        p1.addOrReplaceChild("fan1", CubeListBuilder.create().texOffs(41, 36).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 7.6f),
                PartPose.offsetAndRotation(-1.02f, 0.04f, 0.4f, 0.0f, -0.34f, -0.48f));
        p1.addOrReplaceChild("fan2", CubeListBuilder.create().texOffs(145, 27).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(-0.51f, 0.08f, 0.4f, 0.0f, -0.17f, -0.24f));
        p1.addOrReplaceChild("fan3", CubeListBuilder.create().texOffs(0, 27).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 8.4f),
                PartPose.offset(0.0f, 0.12f, 0.4f));
        p1.addOrReplaceChild("fan4", CubeListBuilder.create().texOffs(166, 27).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(0.51f, 0.08f, 0.4f, 0.0f, 0.17f, 0.24f));
        p1.addOrReplaceChild("fan5", CubeListBuilder.create().texOffs(61, 36).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 7.6f),
                PartPose.offsetAndRotation(1.02f, 0.04f, 0.4f, 0.0f, 0.34f, 0.48f));
        p1.addOrReplaceChild("fan6", CubeListBuilder.create().texOffs(81, 36).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 0.0f, 7.2f),
                PartPose.offsetAndRotation(1.53f, 0.0f, 0.4f, 0.0f, 0.51f, 0.72f));
        p1.addOrReplaceChild("flame", CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, -3.4f, 0.0f, 0.0f, 6.8f, 11.0f).texOffs(67, 0).addBox(-3.4f, 0.0f, 0.0f, 6.8f, 0.0f, 11.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.2f, -0.2f, 0.0f, 0.0f));
        p1.addOrReplaceChild("flame1", CubeListBuilder.create().texOffs(49, 0).addBox(0.0f, -2.4f, 0.0f, 0.0f, 4.8f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 1.0f, 0.15f, 0.0f, 0.0f));
        PartDefinition p11 = p0.addOrReplaceChild("neck0", CubeListBuilder.create().texOffs(58, 27).addBox(-1.7f, -4.6f, -1.7f, 3.4f, 5.2f, 3.4f),
                PartPose.offset(0.0f, -2.0f, -5.0f));
        p11.addOrReplaceChild("ruf0", CubeListBuilder.create().texOffs(79, 49).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 3.6f, 0.0f).texOffs(180, 36).addBox(0.0f, 0.0f, -0.6f, 0.0f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 1.53f, 0.5f, 0.0f, 0.0f));
        PartDefinition p13 = p11.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(101, 36).addBox(-1.45f, -4.2f, -1.45f, 2.9f, 4.8f, 2.9f),
                PartPose.offset(0.0f, -4.25f, 0.0f));
        p13.addOrReplaceChild("ruf1", CubeListBuilder.create().texOffs(84, 49).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 3.6f, 0.0f).texOffs(186, 36).addBox(0.0f, 0.0f, -0.6f, 0.0f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -2.1f, 1.305f, 0.5f, 0.0f, 0.0f));
        PartDefinition p15 = p13.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(113, 36).addBox(-1.25f, -4.0f, -1.25f, 2.5f, 4.6f, 2.5f),
                PartPose.offset(0.0f, -3.85f, 0.0f));
        p15.addOrReplaceChild("ruf2", CubeListBuilder.create().texOffs(89, 49).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 3.6f, 0.0f).texOffs(192, 36).addBox(0.0f, 0.0f, -0.6f, 0.0f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 1.125f, 0.5f, 0.0f, 0.0f));
        PartDefinition p17 = p15.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(123, 36).addBox(-1.1f, -3.8f, -1.1f, 2.2f, 4.4f, 2.2f),
                PartPose.offset(0.0f, -3.65f, 0.0f));
        p17.addOrReplaceChild("ruf3", CubeListBuilder.create().texOffs(94, 49).addBox(-1.2f, 0.0f, 0.0f, 2.4f, 3.6f, 0.0f).texOffs(198, 36).addBox(0.0f, 0.0f, -0.6f, 0.0f, 3.4f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -1.9f, 0.99f, 0.5f, 0.0f, 0.0f));
        PartDefinition p19 = p17.addOrReplaceChild("head", CubeListBuilder.create().texOffs(22, 27).addBox(-2.0f, -3.2f, -3.2f, 4.0f, 3.6f, 5.2f).texOffs(36, 44).addBox(-1.5f, -3.7f, -2.6f, 3.0f, 0.8f, 4.0f).texOffs(132, 36).addBox(-0.85f, -2.3f, -7.0f, 1.7f, 1.7f, 4.0f).texOffs(144, 36).addBox(-0.55f, -2.0f, -11.4f, 1.1f, 1.3f, 4.6f).texOffs(178, 53).addBox(-0.3f, -1.7f, -13.2f, 0.6f, 0.9f, 2.0f),
                PartPose.offset(0.0f, -3.6f, 0.0f));
        p19.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(156, 36).addBox(-0.7f, 0.0f, -4.0f, 1.4f, 0.8f, 4.4f).texOffs(168, 36).addBox(-0.4f, 0.05f, -8.8f, 0.8f, 0.6f, 5.0f),
                PartPose.offset(0.0f, -0.6f, -3.0f));
        p19.addOrReplaceChild("crest0", CubeListBuilder.create().texOffs(124, 0).addBox(0.0f, -6.0f, -1.6f, 0.0f, 6.4f, 4.2f).texOffs(204, 36).addBox(-1.4f, -5.0f, 0.0f, 2.8f, 5.4f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -3.4f, -1.6f, -0.35f, 0.0f, 0.0f));
        p19.addOrReplaceChild("crest1", CubeListBuilder.create().texOffs(160, 0).addBox(0.0f, -5.2f, -1.6f, 0.0f, 5.6f, 4.2f).texOffs(100, 44).addBox(-1.4f, -4.2f, 0.0f, 2.8f, 4.6f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.65f, 0.0f, 0.0f));
        p19.addOrReplaceChild("crest2", CubeListBuilder.create().texOffs(86, 27).addBox(0.0f, -4.4f, -1.6f, 0.0f, 4.8f, 4.2f).texOffs(73, 49).addBox(-1.4f, -3.4f, 0.0f, 2.8f, 3.8f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -2.8f, 1.6f, -0.95f, 0.0f, 0.0f));
        p19.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(208, 53).addBox(-0.2f, -0.65f, -0.85f, 0.4f, 1.3f, 1.7f),
                PartPose.offset(-2.0f, -1.9f, -1.6f));
        p19.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(213, 53).addBox(-0.2f, -0.65f, -0.85f, 0.4f, 1.3f, 1.7f),
                PartPose.offset(2.0f, -1.9f, -1.6f));
        PartDefinition p26 = p0.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(174, 44).addBox(-13.2f, -0.9f, -0.8f, 13.2f, 1.8f, 2.2f).texOffs(210, 36).addBox(-13.2f, -0.22f, 1.0f, 13.0f, 0.0f, 4.6f).texOffs(106, 44).addBox(-13.2f, 0.5f, 0.9f, 13.0f, 0.0f, 3.6f).texOffs(187, 27).addBox(-3.1f, 0.12f, 2.0f, 2.8f, 0.0f, 7.4f).texOffs(208, 27).addBox(-5.2f, 0.16f, 2.0f, 2.8f, 0.0f, 7.7f).texOffs(101, 27).addBox(-7.3f, 0.12f, 2.0f, 2.8f, 0.0f, 8.0f).texOffs(217, 0).addBox(-9.4f, 0.16f, 2.0f, 2.8f, 0.0f, 8.3f).texOffs(0, 18).addBox(-11.5f, 0.12f, 2.0f, 2.8f, 0.0f, 8.6f).texOffs(169, 0).addBox(-13.6f, 0.16f, 2.0f, 2.8f, 0.0f, 8.9f),
                PartPose.offset(-3.3f, -2.5f, -4.0f));
        PartDefinition p27 = p26.addOrReplaceChild("outer_r", CubeListBuilder.create().texOffs(0, 53).addBox(-9.0f, -0.65f, -0.7f, 9.4f, 1.3f, 1.7f).texOffs(0, 49).addBox(-9.2f, -0.18f, 0.7f, 9.2f, 0.0f, 4.0f).texOffs(23, 18).addBox(-2.9f, 0.14f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(46, 18).addBox(-5.0f, 0.18f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(69, 18).addBox(-7.1f, 0.14f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(92, 18).addBox(-9.2f, 0.18f, 1.4f, 2.8f, 0.0f, 8.4f),
                PartPose.offset(-12.8f, 0.0f, 0.4f));
        p27.addOrReplaceChild("prim0_r", CubeListBuilder.create().texOffs(99, 49).addBox(-10.4f, 0.0f, -1.05f, 10.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-8.8f, 0.02f, 0.1f, 0.0f, 0.05f, 0.0f));
        p27.addOrReplaceChild("prim1_r", CubeListBuilder.create().texOffs(151, 49).addBox(-9.9f, 0.0f, -1.05f, 9.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-8.5f, 0.07f, 0.7f, 0.0f, 0.25f, 0.0f));
        p27.addOrReplaceChild("prim2_r", CubeListBuilder.create().texOffs(201, 49).addBox(-9.4f, 0.0f, -1.05f, 9.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-8.2f, 0.12f, 1.3f, 0.0f, 0.45f, 0.0f));
        p27.addOrReplaceChild("prim3_r", CubeListBuilder.create().texOffs(23, 53).addBox(-8.9f, 0.0f, -1.05f, 8.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-7.9f, 0.17f, 1.9f, 0.0f, 0.65f, 0.0f));
        p27.addOrReplaceChild("prim4_r", CubeListBuilder.create().texOffs(92, 53).addBox(-8.4f, 0.0f, -1.05f, 8.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-7.6f, 0.22f, 2.5f, 0.0f, 0.85f, 0.0f));
        p27.addOrReplaceChild("prim5_r", CubeListBuilder.create().texOffs(136, 53).addBox(-7.9f, 0.0f, -1.05f, 7.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-7.3f, 0.27f, 3.1f, 0.0f, 1.05f, 0.0f));
        PartDefinition p34 = p0.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(205, 44).addBox(0.0f, -0.9f, -0.8f, 13.2f, 1.8f, 2.2f).texOffs(0, 44).addBox(0.2f, -0.22f, 1.0f, 13.0f, 0.0f, 4.6f).texOffs(140, 44).addBox(0.2f, 0.5f, 0.9f, 13.0f, 0.0f, 3.6f).texOffs(229, 27).addBox(0.3f, 0.12f, 2.0f, 2.8f, 0.0f, 7.4f).texOffs(0, 36).addBox(2.4f, 0.16f, 2.0f, 2.8f, 0.0f, 7.7f).texOffs(123, 27).addBox(4.5f, 0.12f, 2.0f, 2.8f, 0.0f, 8.0f).texOffs(115, 18).addBox(6.6f, 0.16f, 2.0f, 2.8f, 0.0f, 8.3f).texOffs(138, 18).addBox(8.7f, 0.12f, 2.0f, 2.8f, 0.0f, 8.6f).texOffs(193, 0).addBox(10.8f, 0.16f, 2.0f, 2.8f, 0.0f, 8.9f),
                PartPose.offset(3.3f, -2.5f, -4.0f));
        PartDefinition p35 = p34.addOrReplaceChild("outer_l", CubeListBuilder.create().texOffs(46, 53).addBox(-0.4f, -0.65f, -0.7f, 9.4f, 1.3f, 1.7f).texOffs(27, 49).addBox(0.0f, -0.18f, 0.7f, 9.2f, 0.0f, 4.0f).texOffs(161, 18).addBox(0.1f, 0.14f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(184, 18).addBox(2.2f, 0.18f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(207, 18).addBox(4.3f, 0.14f, 1.4f, 2.8f, 0.0f, 8.4f).texOffs(230, 18).addBox(6.4f, 0.18f, 1.4f, 2.8f, 0.0f, 8.4f),
                PartPose.offset(12.8f, 0.0f, 0.4f));
        p35.addOrReplaceChild("prim0_l", CubeListBuilder.create().texOffs(125, 49).addBox(0.0f, 0.0f, -1.05f, 10.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(8.8f, 0.02f, 0.1f, 0.0f, -0.05f, 0.0f));
        p35.addOrReplaceChild("prim1_l", CubeListBuilder.create().texOffs(176, 49).addBox(0.0f, 0.0f, -1.05f, 9.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(8.5f, 0.07f, 0.7f, 0.0f, -0.25f, 0.0f));
        p35.addOrReplaceChild("prim2_l", CubeListBuilder.create().texOffs(225, 49).addBox(0.0f, 0.0f, -1.05f, 9.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(8.2f, 0.12f, 1.3f, 0.0f, -0.45f, 0.0f));
        p35.addOrReplaceChild("prim3_l", CubeListBuilder.create().texOffs(69, 53).addBox(0.0f, 0.0f, -1.05f, 8.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(7.9f, 0.17f, 1.9f, 0.0f, -0.65f, 0.0f));
        p35.addOrReplaceChild("prim4_l", CubeListBuilder.create().texOffs(114, 53).addBox(0.0f, 0.0f, -1.05f, 8.4f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(7.6f, 0.22f, 2.5f, 0.0f, -0.85f, 0.0f));
        p35.addOrReplaceChild("prim5_l", CubeListBuilder.create().texOffs(157, 53).addBox(0.0f, 0.0f, -1.05f, 7.9f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(7.3f, 0.27f, 3.1f, 0.0f, -1.05f, 0.0f));
        PartDefinition p42 = root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(72, 27).addBox(-1.7f, -1.4f, -1.8f, 3.4f, 5.0f, 3.6f).texOffs(50, 44).addBox(-1.1f, 3.0f, -1.2f, 2.2f, 2.0f, 2.4f),
                PartPose.offset(0.0f, 12.0f, 1.0f));
        PartDefinition p43 = p42.addOrReplaceChild("low0", CubeListBuilder.create().texOffs(95, 27).addBox(-0.65f, -0.5f, -0.7f, 1.3f, 7.0f, 1.4f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(65, 49).addBox(-0.9f, -0.4f, -1.0f, 1.8f, 1.4f, 2.0f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        p44.addOrReplaceChild("c_0", CubeListBuilder.create().texOffs(60, 44).addBox(-0.5f, -0.2f, -3.6f, 1.0f, 1.0f, 3.6f).texOffs(184, 53).addBox(-0.35f, 0.0f, -5.2f, 0.7f, 1.0f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 0.0f, 0.0f, -0.55f, 0.0f));
        p44.addOrReplaceChild("c_1", CubeListBuilder.create().texOffs(70, 44).addBox(-0.5f, -0.2f, -3.6f, 1.0f, 1.0f, 3.6f).texOffs(190, 53).addBox(-0.35f, 0.0f, -5.2f, 0.7f, 1.0f, 1.9f),
                PartPose.offset(0.0f, 0.4f, 0.0f));
        p44.addOrReplaceChild("c_2", CubeListBuilder.create().texOffs(80, 44).addBox(-0.5f, -0.2f, -3.6f, 1.0f, 1.0f, 3.6f).texOffs(196, 53).addBox(-0.35f, 0.0f, -5.2f, 0.7f, 1.0f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 0.0f, 0.0f, 0.55f, 0.0f));
        p44.addOrReplaceChild("c_3", CubeListBuilder.create().texOffs(90, 44).addBox(-0.5f, -0.2f, -3.6f, 1.0f, 1.0f, 3.6f).texOffs(202, 53).addBox(-0.35f, 0.0f, -5.2f, 0.7f, 1.0f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 0.4f, 0.0f, 0.0f, 3.1416f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
