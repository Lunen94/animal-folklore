package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** shun (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class ShunGeo {
    private ShunGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;skirt0=hips/skirt0;skirt1=hips/skirt0/skirt1;skirt2=hips/skirt0/skirt1/skirt2;apron=hips/apron;right_sleeve=hips/waist/chest/right_arm/right_fore/right_sleeve;left_sleeve=hips/waist/chest/left_arm/left_fore/left_sleeve;sash=hips/waist/sash;lapel=hips/waist/chest/lapel;hairt=hips/waist/chest/head/hairt;crown=hips/waist/chest/head/crown;bead0_0=hips/waist/chest/head/crown/bead0_0;bead1_0=hips/waist/chest/head/crown/bead1_0;bead0_1=hips/waist/chest/head/crown/bead0_1;bead1_1=hips/waist/chest/head/crown/bead1_1;bead0_2=hips/waist/chest/head/crown/bead0_2;bead1_2=hips/waist/chest/head/crown/bead1_2;bead0_3=hips/waist/chest/head/crown/bead0_3;bead1_3=hips/waist/chest/head/crown/bead1_3;bead0_4=hips/waist/chest/head/crown/bead0_4;bead1_4=hips/waist/chest/head/crown/bead1_4;bead0_5=hips/waist/chest/head/crown/bead0_5;bead1_5=hips/waist/chest/head/crown/bead1_5;bead0_6=hips/waist/chest/head/crown/bead0_6;bead1_6=hips/waist/chest/head/crown/bead1_6;beard0=hips/waist/chest/head/beard0;mous=hips/waist/chest/head/mous;scepter=hips/waist/chest/right_arm/right_fore/right_hand/scepter;zither=hips/waist/chest/zither;orb0=hips/waist/chest/orb0;orb1=hips/waist/chest/orb1;orb2=hips/waist/chest/orb2;orb3=hips/waist/chest/orb3;orb4=hips/waist/chest/orb4";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(187, 39).addBox(-4.1f, -1.4f, -2.4f, 8.2f, 3.0f, 4.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(208, 27).addBox(-3.9f, -4.4f, -2.3f, 7.8f, 4.8f, 4.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(184, 0).addBox(-4.7f, -7.2f, -2.7f, 9.4f, 7.8f, 5.4f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(158, 49).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f).texOffs(58, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(106, 27).addBox(-1.9f, -1.6f, -1.9f, 3.8f, 7.4f, 3.8f),
                PartPose.offset(-6.2f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(100, 39).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(90, 49).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(248, 49).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(233, 27).addBox(-1.9f, -0.6f, -1.9f, 3.8f, 6.2f, 3.8f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(114, 39).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(213, 39).addBox(-2.0f, -0.6f, -3.3f, 4.0f, 1.8f, 5.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(122, 27).addBox(-1.9f, -1.6f, -1.9f, 3.8f, 7.4f, 3.8f),
                PartPose.offset(6.2f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(128, 39).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(103, 49).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(0, 57).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 39).addBox(-1.9f, -0.6f, -1.9f, 3.8f, 6.2f, 3.8f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(142, 39).addBox(-1.7f, -0.3f, -1.7f, 3.4f, 5.4f, 3.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(233, 39).addBox(-2.0f, -0.6f, -3.3f, 4.0f, 1.8f, 5.6f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p16 = p0.addOrReplaceChild("skirt0", CubeListBuilder.create().texOffs(0, 27).addBox(-4.9f, 0.0f, -3.1f, 9.8f, 5.0f, 6.2f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("skirt1", CubeListBuilder.create().texOffs(214, 0).addBox(-5.6f, 0.0f, -3.8f, 11.2f, 4.2f, 7.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p17.addOrReplaceChild("skirt2", CubeListBuilder.create().texOffs(140, 0).addBox(-6.3f, 0.0f, -4.5f, 12.6f, 4.2f, 9.0f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        p0.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(138, 27).addBox(-2.0f, 0.0f, -0.4f, 4.0f, 10.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -0.2f, -3.2f, -0.06f, 0.0f, 0.0f));
        p5.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(60, 27).addBox(-2.8f, 0.0f, -2.6f, 5.6f, 5.8f, 5.6f).texOffs(53, 39).addBox(-2.4f, 5.4f, 0.4f, 4.8f, 5.2f, 3.0f),
                PartPose.offset(0.0f, -1.0f, 0.2f));
        p11.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(83, 27).addBox(-2.8f, 0.0f, -2.6f, 5.6f, 5.8f, 5.6f).texOffs(69, 39).addBox(-2.4f, 5.4f, 0.4f, 4.8f, 5.2f, 3.0f),
                PartPose.offset(0.0f, -1.0f, 0.2f));
        p1.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(156, 39).addBox(-4.8f, -1.0f, -2.9f, 9.6f, 2.2f, 5.8f).texOffs(172, 49).addBox(-1.3f, -1.2f, -3.5f, 2.6f, 2.6f, 1.0f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        p2.addOrReplaceChild("lapel", CubeListBuilder.create().texOffs(85, 39).addBox(-3.2f, 0.0f, -0.35f, 6.4f, 7.8f, 0.7f),
                PartPose.offset(0.0f, -7.0f, -2.6f));
        p3.addOrReplaceChild("hairt", CubeListBuilder.create().texOffs(148, 27).addBox(-4.25f, -0.4f, -4.2f, 8.5f, 2.0f, 8.5f).texOffs(32, 27).addBox(-4.3f, 1.0f, -1.0f, 8.6f, 6.4f, 5.3f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition p25 = p3.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(182, 27).addBox(-3.2f, -3.6f, -3.2f, 6.4f, 3.8f, 6.4f).texOffs(25, 39).addBox(-3.5f, -0.6f, -3.5f, 7.0f, 1.2f, 7.0f).texOffs(236, 49).addBox(-1.0f, -2.6f, -3.8f, 2.0f, 2.0f, 0.8f).texOffs(5, 57).addBox(-5.0f, -1.6f, -0.35f, 10.0f, 0.7f, 0.7f).texOffs(5, 0).addBox(-5.6f, -4.6f, -7.6f, 11.2f, 1.1f, 15.2f).texOffs(90, 0).addBox(-5.2f, -4.75f, -7.2f, 10.4f, 0.3f, 14.4f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        p25.addOrReplaceChild("bead0_0", CubeListBuilder.create().texOffs(116, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-4.8f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_0", CubeListBuilder.create().texOffs(119, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-4.8f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_1", CubeListBuilder.create().texOffs(122, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-3.2f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_1", CubeListBuilder.create().texOffs(125, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-3.2f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_2", CubeListBuilder.create().texOffs(128, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-1.6f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_2", CubeListBuilder.create().texOffs(131, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(-1.6f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_3", CubeListBuilder.create().texOffs(134, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(0.0f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_3", CubeListBuilder.create().texOffs(137, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(0.0f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_4", CubeListBuilder.create().texOffs(140, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(1.6f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_4", CubeListBuilder.create().texOffs(143, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(1.6f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_5", CubeListBuilder.create().texOffs(146, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(3.2f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_5", CubeListBuilder.create().texOffs(149, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(3.2f, -3.6f, 7.0f));
        p25.addOrReplaceChild("bead0_6", CubeListBuilder.create().texOffs(152, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(4.8f, -3.6f, -7.0f));
        p25.addOrReplaceChild("bead1_6", CubeListBuilder.create().texOffs(155, 49).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 4.6f, 0.6f),
                PartPose.offset(4.8f, -3.6f, 7.0f));
        p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(16, 39).addBox(-1.8f, 0.0f, -0.35f, 3.6f, 8.4f, 0.7f).texOffs(35, 49).addBox(-3.4f, -0.6f, -0.2f, 1.0f, 5.6f, 0.5f).texOffs(38, 49).addBox(2.4f, -0.6f, -0.2f, 1.0f, 5.6f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -4.1f, 0.06f, 0.0f, 0.0f));
        p3.addOrReplaceChild("mous", CubeListBuilder.create().texOffs(27, 57).addBox(-2.4f, 0.0f, -0.2f, 4.8f, 0.8f, 0.5f),
                PartPose.offset(0.0f, -2.6f, -4.4f));
        p6.addOrReplaceChild("scepter", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, -12.0f, -0.6f, 1.2f, 25.0f, 1.2f).texOffs(180, 49).addBox(-1.0f, -13.0f, -1.0f, 2.0f, 1.4f, 2.0f).texOffs(0, 49).addBox(-1.7f, -19.0f, -0.5f, 3.4f, 6.4f, 1.0f).texOffs(242, 49).addBox(-1.0f, -20.4f, -0.5f, 2.0f, 1.6f, 1.0f).texOffs(188, 49).addBox(-0.9f, 12.0f, -0.9f, 1.8f, 1.4f, 1.8f),
                PartPose.offset(0.0f, 1.4f, 0.0f));
        p2.addOrReplaceChild("zither", CubeListBuilder.create().texOffs(41, 49).addBox(-10.0f, -0.7f, -2.2f, 20.0f, 1.6f, 4.4f).texOffs(9, 49).addBox(-10.6f, -1.0f, -2.4f, 1.4f, 2.2f, 4.8f).texOffs(22, 49).addBox(9.2f, -1.0f, -2.4f, 1.4f, 2.2f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 4.6f, -8.0f, 0.12f, 0.0f, 0.0f));
        p2.addOrReplaceChild("orb0", CubeListBuilder.create().texOffs(196, 49).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p2.addOrReplaceChild("orb1", CubeListBuilder.create().texOffs(204, 49).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p2.addOrReplaceChild("orb2", CubeListBuilder.create().texOffs(212, 49).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p2.addOrReplaceChild("orb3", CubeListBuilder.create().texOffs(220, 49).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p2.addOrReplaceChild("orb4", CubeListBuilder.create().texOffs(228, 49).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
