package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_scorpion (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantScorpionGeo {
    private GiantScorpionGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "body=body;ab0=body/ab0;ab1=body/ab0/ab1;ab2=body/ab0/ab1/ab2;ab3=body/ab0/ab1/ab2/ab3;ab4=body/ab0/ab1/ab2/ab3/ab4;tl0=body/ab0/ab1/ab2/ab3/ab4/tl0;tl1=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1;tl2=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1/tl2;tl3=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1/tl2/tl3;tl4=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1/tl2/tl3/tl4;telson=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1/tl2/tl3/tl4/telson;sting=body/ab0/ab1/ab2/ab3/ab4/tl0/tl1/tl2/tl3/tl4/telson/sting;chel_r=body/chel_r;arm_r=body/arm_r;fore_r=body/arm_r/fore_r;claw_r=body/arm_r/fore_r/claw_r;nip_r=body/arm_r/fore_r/claw_r/nip_r;lg0_r=body/lg0_r;lg0_rb=body/lg0_r/lg0_rb;lg0_rc=body/lg0_r/lg0_rb/lg0_rc;lg1_r=body/lg1_r;lg1_rb=body/lg1_r/lg1_rb;lg1_rc=body/lg1_r/lg1_rb/lg1_rc;lg2_r=body/ab0/lg2_r;lg2_rb=body/ab0/lg2_r/lg2_rb;lg2_rc=body/ab0/lg2_r/lg2_rb/lg2_rc;lg3_r=body/ab0/ab1/lg3_r;lg3_rb=body/ab0/ab1/lg3_r/lg3_rb;lg3_rc=body/ab0/ab1/lg3_r/lg3_rb/lg3_rc;chel_l=body/chel_l;arm_l=body/arm_l;fore_l=body/arm_l/fore_l;claw_l=body/arm_l/fore_l/claw_l;nip_l=body/arm_l/fore_l/claw_l/nip_l;lg0_l=body/lg0_l;lg0_lb=body/lg0_l/lg0_lb;lg0_lc=body/lg0_l/lg0_lb/lg0_lc;lg1_l=body/lg1_l;lg1_lb=body/lg1_l/lg1_lb;lg1_lc=body/lg1_l/lg1_lb/lg1_lc;lg2_l=body/ab0/lg2_l;lg2_lb=body/ab0/lg2_l/lg2_lb;lg2_lc=body/ab0/lg2_l/lg2_lb/lg2_lc;lg3_l=body/ab0/ab1/lg3_l;lg3_lb=body/ab0/ab1/lg3_l/lg3_lb;lg3_lc=body/ab0/ab1/lg3_l/lg3_lb/lg3_lc";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.2f, -2.2f, -5.6f, 8.4f, 4.0f, 6.0f).texOffs(45, 10).addBox(-3.2f, -2.7f, -4.8f, 6.4f, 0.8f, 4.8f).texOffs(128, 0).addBox(-3.4f, 1.4f, -5.0f, 6.8f, 0.8f, 5.4f).texOffs(206, 21).addBox(-1.0f, -3.2f, -3.4f, 0.9f, 0.9f, 0.9f).texOffs(210, 21).addBox(0.1f, -3.2f, -3.4f, 0.9f, 0.9f, 0.9f).texOffs(214, 21).addBox(-3.3f, -2.1f, -5.9f, 1.0f, 0.7f, 0.6f).texOffs(218, 21).addBox(2.3f, -2.1f, -5.9f, 1.0f, 0.7f, 0.6f),
                PartPose.offset(0.0f, 19.0f, -2.0f));
        PartDefinition p1 = p0.addOrReplaceChild("ab0", CubeListBuilder.create().texOffs(177, 0).addBox(-4.5f, -2.1f, 0.0f, 9.0f, 3.8f, 2.5f).texOffs(188, 10).addBox(-4.7f, -2.6f, 0.5f, 9.4f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 0.0f, 0.2f));
        PartDefinition p2 = p1.addOrReplaceChild("ab1", CubeListBuilder.create().texOffs(153, 0).addBox(-4.6f, -2.1f, 0.0f, 9.2f, 3.8f, 2.5f).texOffs(211, 10).addBox(-4.8f, -2.6f, 0.5f, 9.6f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 0.0f, 2.3f));
        PartDefinition p3 = p2.addOrReplaceChild("ab2", CubeListBuilder.create().texOffs(200, 0).addBox(-4.3f, -2.1f, 0.0f, 8.6f, 3.8f, 2.5f).texOffs(234, 10).addBox(-4.5f, -2.6f, 0.5f, 9.0f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 0.0f, 2.3f));
        PartDefinition p4 = p3.addOrReplaceChild("ab3", CubeListBuilder.create().texOffs(223, 0).addBox(-3.7f, -2.1f, 0.0f, 7.4f, 3.8f, 2.5f).texOffs(0, 17).addBox(-3.9f, -2.6f, 0.5f, 7.8f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 0.0f, 2.3f));
        PartDefinition p5 = p4.addOrReplaceChild("ab4", CubeListBuilder.create().texOffs(0, 10).addBox(-2.8f, -2.1f, 0.0f, 5.6f, 3.8f, 2.5f).texOffs(20, 17).addBox(-3.0f, -2.6f, 0.5f, 6.0f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 0.0f, 2.3f));
        PartDefinition p6 = p5.addOrReplaceChild("tl0", CubeListBuilder.create().texOffs(82, 0).addBox(-1.8f, -1.8f, 0.0f, 3.6f, 3.6f, 4.0f).texOffs(98, 10).addBox(-1.95f, -2.15f, 0.3f, 0.8f, 0.8f, 3.4f).texOffs(107, 10).addBox(1.15f, -2.15f, 0.3f, 0.8f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -0.6f, 2.2f, 0.55f, 0.0f, 0.0f));
        PartDefinition p7 = p6.addOrReplaceChild("tl1", CubeListBuilder.create().texOffs(98, 0).addBox(-1.69f, -1.69f, 0.0f, 3.38f, 3.38f, 4.0f).texOffs(116, 10).addBox(-1.84f, -2.04f, 0.3f, 0.8f, 0.8f, 3.4f).texOffs(125, 10).addBox(1.04f, -2.04f, 0.3f, 0.8f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.5f, 0.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("tl2", CubeListBuilder.create().texOffs(113, 0).addBox(-1.58f, -1.58f, 0.0f, 3.16f, 3.16f, 4.0f).texOffs(134, 10).addBox(-1.73f, -1.93f, 0.3f, 0.8f, 0.8f, 3.4f).texOffs(143, 10).addBox(0.93f, -1.93f, 0.3f, 0.8f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.55f, 0.0f, 0.0f));
        PartDefinition p9 = p8.addOrReplaceChild("tl3", CubeListBuilder.create().texOffs(17, 10).addBox(-1.47f, -1.47f, 0.0f, 2.94f, 2.94f, 4.0f).texOffs(152, 10).addBox(-1.62f, -1.82f, 0.3f, 0.8f, 0.8f, 3.4f).texOffs(161, 10).addBox(0.82f, -1.82f, 0.3f, 0.8f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.6f, 0.0f, 0.0f));
        PartDefinition p10 = p9.addOrReplaceChild("tl4", CubeListBuilder.create().texOffs(31, 10).addBox(-1.36f, -1.36f, 0.0f, 2.72f, 2.72f, 4.0f).texOffs(170, 10).addBox(-1.51f, -1.71f, 0.3f, 0.8f, 0.8f, 3.4f).texOffs(179, 10).addBox(0.71f, -1.71f, 0.3f, 0.8f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.62f, 0.0f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("telson", CubeListBuilder.create().texOffs(65, 0).addBox(-2.0f, -2.2f, 0.0f, 4.0f, 4.2f, 4.4f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.7f, 0.55f, 0.0f, 0.0f));
        p11.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(120, 17).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 2.6f).texOffs(144, 17).addBox(-0.36f, -0.5f, 2.4f, 0.72f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, -0.6f, 4.0f, 0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("chel_r", CubeListBuilder.create().texOffs(128, 17).addBox(-0.9f, -0.9f, -1.8f, 1.8f, 1.8f, 2.0f).texOffs(142, 21).addBox(-0.5f, 0.6f, -2.4f, 0.9f, 1.2f, 0.9f),
                PartPose.offsetAndRotation(-1.3f, 0.4f, -5.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p14 = p0.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(66, 17).addBox(-5.0f, -1.0f, -1.0f, 5.0f, 2.0f, 2.0f),
                PartPose.offsetAndRotation(-3.6f, 0.0f, -4.6f, 0.0f, -0.95f, 0.12f));
        PartDefinition p15 = p14.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(68, 10).addBox(-4.6f, -1.3f, -1.3f, 4.6f, 2.6f, 2.6f),
                PartPose.offsetAndRotation(-4.7f, 0.0f, 0.0f, 0.0f, -1.05f, 0.0f));
        PartDefinition p16 = p15.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(29, 0).addBox(-4.6f, -1.9f, -2.2f, 4.6f, 3.8f, 4.4f).texOffs(36, 17).addBox(-9.6f, -1.0f, -2.1f, 5.4f, 2.0f, 1.7f).texOffs(118, 21).addBox(-10.8f, -0.7f, -1.7f, 1.6f, 1.4f, 1.3f),
                PartPose.offsetAndRotation(-4.4f, 0.0f, 0.0f, 0.0f, 0.55f, 0.0f));
        p16.addOrReplaceChild("nip_r", CubeListBuilder.create().texOffs(94, 17).addBox(-5.0f, -0.9f, -0.7f, 5.0f, 1.8f, 1.5f).texOffs(124, 21).addBox(-6.2f, -0.6f, -0.6f, 1.5f, 1.2f, 1.1f),
                PartPose.offsetAndRotation(-4.2f, 0.0f, 1.4f, 0.0f, 0.12f, 0.0f));
        PartDefinition p18 = p0.addOrReplaceChild("lg0_r", CubeListBuilder.create().texOffs(14, 21).addBox(-5.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(-3.8f, 0.8f, -2.8f, 0.0f, -0.55f, 0.55f));
        PartDefinition p19 = p18.addOrReplaceChild("lg0_rb", CubeListBuilder.create().texOffs(151, 17).addBox(-5.6f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(-4.8f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p19.addOrReplaceChild("lg0_rc", CubeListBuilder.create().texOffs(150, 21).addBox(-2.4f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(-5.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.15f));
        PartDefinition p21 = p0.addOrReplaceChild("lg1_r", CubeListBuilder.create().texOffs(27, 21).addBox(-5.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(-3.8f, 0.8f, -0.4f, 0.0f, -0.15f, 0.55f));
        PartDefinition p22 = p21.addOrReplaceChild("lg1_rb", CubeListBuilder.create().texOffs(165, 17).addBox(-5.6f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(-4.8f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p22.addOrReplaceChild("lg1_rc", CubeListBuilder.create().texOffs(157, 21).addBox(-2.4f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(-5.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.15f));
        PartDefinition p24 = p1.addOrReplaceChild("lg2_r", CubeListBuilder.create().texOffs(40, 21).addBox(-5.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(-3.8f, 0.8f, 0.8f, 0.0f, 0.2f, 0.55f));
        PartDefinition p25 = p24.addOrReplaceChild("lg2_rb", CubeListBuilder.create().texOffs(179, 17).addBox(-5.6f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(-4.8f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p25.addOrReplaceChild("lg2_rc", CubeListBuilder.create().texOffs(164, 21).addBox(-2.4f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(-5.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.15f));
        PartDefinition p27 = p2.addOrReplaceChild("lg3_r", CubeListBuilder.create().texOffs(53, 21).addBox(-5.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(-3.8f, 0.8f, 0.8f, 0.0f, 0.55f, 0.55f));
        PartDefinition p28 = p27.addOrReplaceChild("lg3_rb", CubeListBuilder.create().texOffs(193, 17).addBox(-5.6f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(-4.8f, 0.0f, 0.0f, 0.0f, 0.0f, -1.35f));
        p28.addOrReplaceChild("lg3_rc", CubeListBuilder.create().texOffs(171, 21).addBox(-2.4f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(-5.4f, 0.0f, 0.0f, 0.0f, 0.0f, -0.15f));
        p0.addOrReplaceChild("chel_l", CubeListBuilder.create().texOffs(136, 17).addBox(-0.9f, -0.9f, -1.8f, 1.8f, 1.8f, 2.0f).texOffs(146, 21).addBox(-0.5f, 0.6f, -2.4f, 0.9f, 1.2f, 0.9f),
                PartPose.offsetAndRotation(1.3f, 0.4f, -5.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p31 = p0.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(80, 17).addBox(0.0f, -1.0f, -1.0f, 5.0f, 2.0f, 2.0f),
                PartPose.offsetAndRotation(3.6f, 0.0f, -4.6f, 0.0f, 0.95f, -0.12f));
        PartDefinition p32 = p31.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(83, 10).addBox(0.0f, -1.3f, -1.3f, 4.6f, 2.6f, 2.6f),
                PartPose.offsetAndRotation(4.7f, 0.0f, 0.0f, 0.0f, 1.05f, 0.0f));
        PartDefinition p33 = p32.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(47, 0).addBox(0.0f, -1.9f, -2.2f, 4.6f, 3.8f, 4.4f).texOffs(51, 17).addBox(4.2f, -1.0f, -2.1f, 5.4f, 2.0f, 1.7f).texOffs(130, 21).addBox(9.2f, -0.7f, -1.7f, 1.6f, 1.4f, 1.3f),
                PartPose.offsetAndRotation(4.4f, 0.0f, 0.0f, 0.0f, -0.55f, 0.0f));
        p33.addOrReplaceChild("nip_l", CubeListBuilder.create().texOffs(107, 17).addBox(0.0f, -0.9f, -0.7f, 5.0f, 1.8f, 1.5f).texOffs(136, 21).addBox(4.7f, -0.6f, -0.6f, 1.5f, 1.2f, 1.1f),
                PartPose.offsetAndRotation(4.2f, 0.0f, 1.4f, 0.0f, -0.12f, 0.0f));
        PartDefinition p35 = p0.addOrReplaceChild("lg0_l", CubeListBuilder.create().texOffs(66, 21).addBox(0.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(3.8f, 0.8f, -2.8f, 0.0f, 0.55f, -0.55f));
        PartDefinition p36 = p35.addOrReplaceChild("lg0_lb", CubeListBuilder.create().texOffs(207, 17).addBox(0.0f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(4.8f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p36.addOrReplaceChild("lg0_lc", CubeListBuilder.create().texOffs(178, 21).addBox(0.0f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(5.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.15f));
        PartDefinition p38 = p0.addOrReplaceChild("lg1_l", CubeListBuilder.create().texOffs(79, 21).addBox(0.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(3.8f, 0.8f, -0.4f, 0.0f, 0.15f, -0.55f));
        PartDefinition p39 = p38.addOrReplaceChild("lg1_lb", CubeListBuilder.create().texOffs(221, 17).addBox(0.0f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(4.8f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p39.addOrReplaceChild("lg1_lc", CubeListBuilder.create().texOffs(185, 21).addBox(0.0f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(5.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.15f));
        PartDefinition p41 = p1.addOrReplaceChild("lg2_l", CubeListBuilder.create().texOffs(92, 21).addBox(0.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(3.8f, 0.8f, 0.8f, 0.0f, -0.2f, -0.55f));
        PartDefinition p42 = p41.addOrReplaceChild("lg2_lb", CubeListBuilder.create().texOffs(235, 17).addBox(0.0f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(4.8f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p42.addOrReplaceChild("lg2_lc", CubeListBuilder.create().texOffs(192, 21).addBox(0.0f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(5.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.15f));
        PartDefinition p44 = p2.addOrReplaceChild("lg3_l", CubeListBuilder.create().texOffs(105, 21).addBox(0.0f, -0.65f, -0.65f, 5.0f, 1.3f, 1.3f),
                PartPose.offsetAndRotation(3.8f, 0.8f, 0.8f, 0.0f, -0.55f, -0.55f));
        PartDefinition p45 = p44.addOrReplaceChild("lg3_lb", CubeListBuilder.create().texOffs(0, 21).addBox(0.0f, -0.507f, -0.507f, 5.6f, 1.014f, 1.014f),
                PartPose.offsetAndRotation(4.8f, 0.0f, 0.0f, 0.0f, 0.0f, 1.35f));
        p45.addOrReplaceChild("lg3_lc", CubeListBuilder.create().texOffs(199, 21).addBox(0.0f, -0.3575f, -0.3575f, 2.4f, 0.715f, 0.715f),
                PartPose.offsetAndRotation(5.4f, 0.0f, 0.0f, 0.0f, 0.0f, 0.15f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
