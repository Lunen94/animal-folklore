package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** gaekgwi (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GaekgwiGeo {
    private GaekgwiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;git_r=hips/waist/chest/git_r;git_l=hips/waist/chest/git_l;head=hips/waist/chest/head;scalp=hips/waist/chest/head/scalp;lockr0=hips/waist/chest/head/lockr0;lockl0=hips/waist/chest/head/lockl0;hairb0=hips/waist/chest/head/hairb0;hairb1=hips/waist/chest/head/hairb0/hairb1;hat=hips/waist/chest/head/hat;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;left_foot=hips/left_leg/left_shin/left_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;sleeve_r=hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;sleeve_l=hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;gourd=hips/gourd;pack=hips/waist/chest/pack;strap=hips/waist/chest/strap;staff=hips/waist/chest/right_arm/right_fore/right_hand/staff";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(126, 25).addBox(-3.5f, -1.6f, -2.1f, 7.0f, 3.0f, 4.2f).texOffs(226, 0).addBox(-3.9f, 0.8f, -2.4f, 7.8f, 5.0f, 4.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(54, 25).addBox(-3.4f, -4.2f, -1.95f, 6.8f, 4.8f, 3.9f).texOffs(12, 35).addBox(-3.7f, -4.7f, -2.25f, 7.4f, 1.3f, 4.5f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(177, 0).addBox(-3.9f, -6.0f, -2.15f, 7.8f, 6.4f, 4.3f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(0, 35).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.35f, 0.0f, 0.0f, -0.42f));
        p2.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(4, 35).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.35f, 0.0f, 0.0f, 0.42f));
        PartDefinition p5 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(111, 35).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(64, 0).addBox(-3.5f, -8.0f, -3.3f, 7.0f, 8.0f, 6.6f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p5.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(202, 0).addBox(-3.75f, 0.6f, -0.6f, 7.5f, 6.4f, 4.3f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        p5.addOrReplaceChild("lockr0", CubeListBuilder.create().texOffs(8, 35).addBox(-3.8f, 0.0f, -0.3f, 1.4f, 6.4f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -7.0f, -3.5f, 0.0f, 0.0f, -0.06f));
        p5.addOrReplaceChild("lockl0", CubeListBuilder.create().texOffs(97, 25).addBox(2.4f, 0.0f, -0.3f, 1.4f, 8.4f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -7.0f, -3.5f, 0.0f, 0.0f, 0.06f));
        PartDefinition p9 = p5.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(68, 35).addBox(-3.2f, 0.0f, -0.5f, 6.4f, 5.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 3.6f, 0.12f, 0.0f, 0.0f));
        p9.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(83, 35).addBox(-3.2f, 0.0f, -0.5f, 6.4f, 5.0f, 1.0f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p5.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(4, 0).addBox(-7.4f, -0.05f, -7.4f, 14.8f, 1.35f, 14.8f).texOffs(92, 0).addBox(-6.0f, -1.25f, -6.0f, 12.0f, 1.35f, 12.0f).texOffs(140, 0).addBox(-4.6f, -2.45f, -4.6f, 9.2f, 1.35f, 9.2f).texOffs(101, 25).addBox(-3.1f, -3.65f, -3.1f, 6.2f, 1.35f, 6.2f).texOffs(98, 35).addBox(-1.6f, -4.75f, -1.6f, 3.2f, 1.35f, 3.2f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 0.0f, 0.1f, 0.0f, 0.05f));
        PartDefinition p12 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(26, 25).addBox(-1.4f, -0.6f, -1.5f, 2.8f, 6.4f, 3.0f),
                PartPose.offset(-1.9f, 0.4f, 0.0f));
        PartDefinition p13 = p12.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(179, 25).addBox(-1.25f, -0.4f, -1.35f, 2.5f, 5.3f, 2.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p14 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(38, 25).addBox(-1.4f, -0.6f, -1.5f, 2.8f, 6.4f, 3.0f),
                PartPose.offset(1.9f, 0.4f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(190, 25).addBox(-1.25f, -0.4f, -1.35f, 2.5f, 5.3f, 2.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p13.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(121, 35).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 2.3f, 2.3f).texOffs(169, 35).addBox(-1.1f, 0.3f, -3.0f, 2.2f, 1.0f, 2.2f).texOffs(36, 35).addBox(-1.35f, 1.2f, -3.3f, 2.7f, 0.45f, 4.9f).texOffs(234, 35).addBox(-1.25f, 0.1f, -1.9f, 2.5f, 0.4f, 1.1f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p15.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(130, 35).addBox(-1.05f, -0.8f, -1.1f, 2.1f, 2.3f, 2.3f).texOffs(178, 35).addBox(-1.1f, 0.3f, -3.0f, 2.2f, 1.0f, 2.2f).texOffs(52, 35).addBox(-1.35f, 1.2f, -3.3f, 2.7f, 0.45f, 4.9f).texOffs(242, 35).addBox(-1.25f, 0.1f, -1.9f, 2.5f, 0.4f, 1.1f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p18 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(-4.7f, -4.8f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(201, 25).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(149, 25).addBox(-1.75f, -0.5f, -1.8f, 3.5f, 4.4f, 3.6f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p19.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(215, 25).addBox(-1.7f, 0.0f, -0.9f, 3.4f, 3.6f, 2.9f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p21 = p19.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(139, 35).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(210, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, -0.06f));
        p22.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(253, 35).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p24 = p21.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(213, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, -0.06f));
        p24.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(0, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p26 = p21.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(216, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, -0.06f));
        p26.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(2, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p28 = p21.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(219, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, -0.06f));
        p28.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(4, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p30 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(13, 25).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(4.7f, -4.8f, 0.0f));
        PartDefinition p31 = p30.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(208, 25).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(164, 25).addBox(-1.75f, -0.5f, -1.8f, 3.5f, 4.4f, 3.6f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p31.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(228, 25).addBox(-1.7f, 0.0f, -0.9f, 3.4f, 3.6f, 2.9f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p33 = p31.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(146, 35).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(222, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, 0.06f));
        p34.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(6, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p36 = p33.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(225, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, 0.06f));
        p36.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(8, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p38 = p33.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(228, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, 0.06f));
        p38.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(10, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p40 = p33.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(231, 35).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, 0.06f));
        p40.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(12, 42).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        p0.addOrReplaceChild("gourd", CubeListBuilder.create().texOffs(241, 25).addBox(-1.5f, 0.8f, -1.5f, 3.0f, 3.2f, 3.0f).texOffs(187, 35).addBox(-0.9f, -0.8f, -0.9f, 1.8f, 1.8f, 1.8f).texOffs(250, 35).addBox(-0.3f, -1.6f, -0.3f, 0.6f, 0.9f, 0.6f),
                PartPose.offsetAndRotation(3.7f, 0.2f, -1.4f, 0.0f, 0.0f, -0.12f));
        p2.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(76, 25).addBox(-3.4f, -2.4f, 0.0f, 6.8f, 4.8f, 3.4f).texOffs(153, 35).addBox(-2.6f, -3.1f, 0.4f, 5.2f, 1.0f, 2.6f).texOffs(203, 35).addBox(-0.8f, -4.2f, 0.8f, 1.6f, 1.4f, 1.6f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 2.2f, 0.0f, 0.0f, 0.12f));
        p2.addOrReplaceChild("strap", CubeListBuilder.create().texOffs(50, 25).addBox(-0.6f, -4.6f, -0.2f, 1.2f, 9.0f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -3.0f, -2.45f, 0.0f, 0.0f, 0.75f));
        p21.addOrReplaceChild("staff", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -10.0f, -0.5f, 1.0f, 23.6f, 1.0f).texOffs(195, 35).addBox(-0.9f, -11.4f, -0.9f, 1.8f, 1.8f, 1.8f),
                PartPose.offset(0.0f, 1.1f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
