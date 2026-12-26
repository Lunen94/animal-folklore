package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** jiangshi (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class JiangshiGeo {
    private JiangshiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;bead_r=hips/waist/chest/bead_r;bead_l=hips/waist/chest/bead_l;head=hips/waist/chest/head;jaw=hips/waist/chest/head/jaw;hat=hips/waist/chest/head/hat;tassel=hips/waist/chest/head/hat/tassel;plume=hips/waist/chest/head/hat/plume;paper=hips/waist/chest/head/hat/paper;braid0=hips/waist/chest/head/braid0;braid1=hips/waist/chest/head/braid0/braid1;braid2=hips/waist/chest/head/braid0/braid1/braid2;skirtf=hips/skirtf;skirtb=hips/skirtb;skirts_r=hips/skirts_r;skirts_l=hips/skirts_l;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 27).addBox(-3.7f, -1.4f, -2.2f, 7.4f, 2.8f, 4.4f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(30, 16).addBox(-3.9f, -4.2f, -2.3f, 7.8f, 4.8f, 4.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(105, 0).addBox(-4.4f, -6.6f, -2.5f, 8.8f, 7.2f, 5.0f).texOffs(158, 27).addBox(-2.6f, -4.6f, -2.85f, 5.2f, 5.2f, 0.5f).texOffs(170, 27).addBox(-2.6f, -4.6f, 2.35f, 5.2f, 5.2f, 0.5f).texOffs(108, 27).addBox(-2.7f, -7.2f, -2.2f, 5.4f, 1.4f, 4.4f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("bead_r", CubeListBuilder.create().texOffs(24, 27).addBox(-0.35f, 0.0f, -0.4f, 0.7f, 7.2f, 0.7f),
                PartPose.offsetAndRotation(-2.6f, -6.4f, -2.9f, -0.03f, 0.0f, -0.16f));
        p2.addOrReplaceChild("bead_l", CubeListBuilder.create().texOffs(27, 27).addBox(-0.35f, 0.0f, -0.4f, 0.7f, 7.2f, 0.7f),
                PartPose.offsetAndRotation(2.6f, -6.4f, -2.9f, -0.03f, 0.0f, 0.16f));
        PartDefinition p5 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(236, 27).addBox(-1.5f, -0.8f, -1.4f, 3.0f, 2.0f, 2.8f).texOffs(0, 0).addBox(-3.9f, -8.4f, -3.8f, 7.8f, 8.0f, 7.6f).texOffs(137, 16).addBox(-4.05f, -5.4f, 0.2f, 8.1f, 4.4f, 3.8f),
                PartPose.offset(0.0f, -6.6f, -0.3f));
        p5.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(90, 35).addBox(-1.4f, 0.0f, -0.3f, 2.8f, 1.0f, 1.4f),
                PartPose.offset(0.0f, -1.0f, -3.7f));
        PartDefinition p7 = p5.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(133, 0).addBox(-5.4f, -1.2f, -5.4f, 10.8f, 1.2f, 10.8f).texOffs(38, 35).addBox(-5.8f, -2.8f, -5.8f, 11.6f, 1.7f, 1.0f).texOffs(64, 35).addBox(-5.8f, -2.8f, 4.8f, 11.6f, 1.7f, 1.0f).texOffs(31, 0).addBox(-5.8f, -2.8f, -5.8f, 1.0f, 1.7f, 11.6f).texOffs(57, 0).addBox(4.8f, -2.8f, -5.8f, 1.0f, 1.7f, 11.6f).texOffs(211, 0).addBox(-3.9f, -4.0f, -3.9f, 7.8f, 3.0f, 7.8f),
                PartPose.offsetAndRotation(0.0f, -7.6f, 0.0f, -0.06f, 0.0f, 0.0f));
        p7.addOrReplaceChild("tassel", CubeListBuilder.create().texOffs(225, 16).addBox(-3.3f, -1.2f, -3.3f, 6.6f, 1.4f, 6.6f).texOffs(177, 0).addBox(-4.2f, -0.3f, -4.2f, 8.4f, 2.6f, 8.4f).texOffs(99, 35).addBox(-0.8f, -2.2f, -0.8f, 1.6f, 1.2f, 1.6f).texOffs(113, 35).addBox(-0.65f, -3.5f, -0.65f, 1.3f, 1.4f, 1.3f),
                PartPose.offset(0.0f, -4.2f, 0.0f));
        p7.addOrReplaceChild("plume", CubeListBuilder.create().texOffs(55, 16).addBox(-0.8f, -0.1f, 0.0f, 1.6f, 0.25f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 2.6f, 0.75f, 0.0f, 0.0f));
        p7.addOrReplaceChild("paper", CubeListBuilder.create().texOffs(219, 16).addBox(-1.4f, 0.0f, -0.1f, 2.8f, 8.4f, 0.12f),
                PartPose.offsetAndRotation(1.3f, -1.3f, -5.7f, 0.1f, 0.0f, -0.05f));
        PartDefinition p11 = p5.addOrReplaceChild("braid0", CubeListBuilder.create().texOffs(220, 27).addBox(-0.75f, 0.0f, -0.6f, 1.5f, 4.4f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 3.9f, 0.12f, 0.0f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("braid1", CubeListBuilder.create().texOffs(226, 27).addBox(-0.65f, 0.0f, -0.6f, 1.3f, 4.4f, 1.2f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p12.addOrReplaceChild("braid2", CubeListBuilder.create().texOffs(231, 27).addBox(-0.55f, 0.0f, -0.6f, 1.1f, 4.4f, 1.2f).texOffs(106, 35).addBox(-0.9f, 4.0f, -0.7f, 1.8f, 1.4f, 1.4f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p0.addOrReplaceChild("skirtf", CubeListBuilder.create().texOffs(77, 16).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 8.8f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -2.1f, -0.04f, 0.0f, 0.0f));
        p0.addOrReplaceChild("skirtb", CubeListBuilder.create().texOffs(95, 16).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 8.8f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.6f, 2.1f, 0.05f, 0.0f, 0.0f));
        p0.addOrReplaceChild("skirts_r", CubeListBuilder.create().texOffs(83, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 8.6f, 4.6f),
                PartPose.offsetAndRotation(-3.5f, 0.6f, 0.0f, 0.0f, 0.0f, 0.07f));
        p0.addOrReplaceChild("skirts_l", CubeListBuilder.create().texOffs(94, 0).addBox(-0.45f, 0.0f, -2.3f, 0.9f, 8.6f, 4.6f),
                PartPose.offsetAndRotation(3.5f, 0.6f, 0.0f, 0.0f, 0.0f, -0.07f));
        PartDefinition p18 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(113, 16).addBox(-1.45f, -0.6f, -1.55f, 2.9f, 6.4f, 3.1f),
                PartPose.offset(-1.9f, 0.4f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(197, 16).addBox(-1.3f, -0.4f, -1.4f, 2.6f, 5.3f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p20 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(125, 16).addBox(-1.45f, -0.6f, -1.55f, 2.9f, 6.4f, 3.1f),
                PartPose.offset(1.9f, 0.4f, 0.0f));
        PartDefinition p21 = p20.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(208, 16).addBox(-1.3f, -0.4f, -1.4f, 2.6f, 5.3f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p19.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(128, 27).addBox(-1.7f, -0.7f, -1.8f, 3.4f, 1.8f, 3.7f).texOffs(0, 35).addBox(-1.55f, -0.2f, -3.7f, 3.1f, 1.3f, 2.1f).texOffs(70, 27).addBox(-1.75f, 1.0f, -3.8f, 3.5f, 0.7f, 5.8f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p23 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-1.8f, -1.6f, -1.9f, 3.6f, 6.8f, 3.8f),
                PartPose.offset(-5.0f, -5.0f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(202, 27).addBox(-1.1f, 2.0f, -1.1f, 2.2f, 3.8f, 2.2f).texOffs(161, 16).addBox(-2.1f, -0.4f, -2.2f, 4.2f, 4.4f, 4.4f).texOffs(30, 27).addBox(-2.35f, 3.2f, -2.45f, 4.7f, 2.0f, 4.9f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(182, 27).addBox(-0.8f, 0.0f, -1.5f, 1.6f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(119, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.17f, -0.12f, 0.0f, -0.1f));
        p26.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(22, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p28 = p25.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(122, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.39f, -0.04f, 0.0f, -0.1f));
        p28.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(24, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p30 = p25.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(125, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.39f, 0.04f, 0.0f, -0.1f));
        p30.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(26, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p32 = p25.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(128, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.17f, 0.12f, 0.0f, -0.1f));
        p32.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(28, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, -0.12f));
        p25.addOrReplaceChild("c_tr", CubeListBuilder.create().texOffs(131, 35).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.4f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -1.5f, -0.4f, 0.0f, 0.0f));
        p21.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(143, 27).addBox(-1.7f, -0.7f, -1.8f, 3.4f, 1.8f, 3.7f).texOffs(11, 35).addBox(-1.55f, -0.2f, -3.7f, 3.1f, 1.3f, 2.1f).texOffs(89, 27).addBox(-1.75f, 1.0f, -3.8f, 3.5f, 0.7f, 5.8f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p36 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(15, 16).addBox(-1.8f, -1.6f, -1.9f, 3.6f, 6.8f, 3.8f),
                PartPose.offset(5.0f, -5.0f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(211, 27).addBox(-1.1f, 2.0f, -1.1f, 2.2f, 3.8f, 2.2f).texOffs(179, 16).addBox(-2.1f, -0.4f, -2.2f, 4.2f, 4.4f, 4.4f).texOffs(50, 27).addBox(-2.35f, 3.2f, -2.45f, 4.7f, 2.0f, 4.9f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(192, 27).addBox(-0.8f, 0.0f, -1.5f, 1.6f, 2.2f, 3.0f),
                PartPose.offset(0.0f, 5.3f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(134, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.17f, -0.12f, 0.0f, 0.1f));
        p39.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(30, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p41 = p38.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(137, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.39f, -0.04f, 0.0f, 0.1f));
        p41.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(32, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p43 = p38.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(140, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.39f, 0.04f, 0.0f, 0.1f));
        p43.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(34, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p45 = p38.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(143, 35).addBox(-0.35f, 0.0f, -0.34f, 0.7f, 2.0f, 0.68f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 1.17f, 0.12f, 0.0f, 0.1f));
        p45.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(36, 35).addBox(-0.22f, 0.0f, -0.22f, 0.44f, 2.8f, 0.44f),
                PartPose.offsetAndRotation(0.0f, 1.8f, 0.0f, 0.0f, 0.0f, 0.12f));
        p38.addOrReplaceChild("c_tl", CubeListBuilder.create().texOffs(146, 35).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.4f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 0.6f, -1.5f, -0.4f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
