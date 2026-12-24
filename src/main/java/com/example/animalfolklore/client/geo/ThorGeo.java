package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** thor (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class ThorGeo {
    private ThorGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;chestp=hips/waist/chest/chestp;belt=hips/waist/belt;kilt=hips/kilt;furcol=hips/waist/chest/furcol;helm=hips/waist/chest/head/helm;braid_r=hips/waist/chest/head/braid_r;bracer_r=hips/waist/chest/right_arm/right_fore/bracer_r;braid_l=hips/waist/chest/head/braid_l;bracer_l=hips/waist/chest/left_arm/left_fore/bracer_l;hairb=hips/waist/chest/head/hairb;beard0=hips/waist/chest/head/beard0;mous=hips/waist/chest/head/mous;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;plate_sh_right=hips/waist/chest/right_arm/plate_sh_right;plate_fa_right=hips/waist/chest/right_arm/right_fore/plate_fa_right;plate_sn_right=hips/right_leg/right_shin/plate_sn_right;plate_sh_left=hips/waist/chest/left_arm/plate_sh_left;plate_fa_left=hips/waist/chest/left_arm/left_fore/plate_fa_left;plate_sn_left=hips/left_leg/left_shin/plate_sn_left;plate_ch=hips/waist/chest/plate_ch;hammer=hips/waist/chest/right_arm/right_fore/right_hand/hammer";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(30, 37).addBox(-4.4f, -1.4f, -2.5f, 8.8f, 3.0f, 5.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(105, 16).addBox(-4.2f, -4.4f, -2.4f, 8.4f, 4.8f, 4.8f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(32, 0).addBox(-5.0f, -7.2f, -2.8f, 10.0f, 7.8f, 5.6f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(155, 45).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f).texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(159, 0).addBox(-2.1f, -1.6f, -2.1f, 4.2f, 7.4f, 4.2f),
                PartPose.offset(-6.9f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(40, 27).addBox(-1.9f, -0.3f, -1.9f, 3.8f, 5.4f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(129, 45).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(43, 52).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(31, 16).addBox(-2.2f, -0.6f, -2.2f, 4.4f, 6.2f, 4.4f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(56, 27).addBox(-2.0f, -0.3f, -2.0f, 4.0f, 5.4f, 4.0f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(58, 37).addBox(-2.3f, -0.6f, -3.6f, 4.6f, 1.8f, 6.2f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(176, 0).addBox(-2.1f, -1.6f, -2.1f, 4.2f, 7.4f, 4.2f),
                PartPose.offset(6.9f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(72, 27).addBox(-1.9f, -0.3f, -1.9f, 3.8f, 5.4f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(142, 45).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(48, 52).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(49, 16).addBox(-2.2f, -0.6f, -2.2f, 4.4f, 6.2f, 4.4f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(88, 27).addBox(-2.0f, -0.3f, -2.0f, 4.0f, 5.4f, 4.0f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(80, 37).addBox(-2.3f, -0.6f, -3.6f, 4.6f, 1.8f, 6.2f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p2.addOrReplaceChild("chestp", CubeListBuilder.create().texOffs(188, 37).addBox(-4.4f, -3.4f, -0.4f, 8.8f, 5.6f, 1.0f).texOffs(233, 45).addBox(-1.5f, -1.7f, -0.9f, 3.0f, 3.0f, 0.8f),
                PartPose.offset(0.0f, -3.4f, -2.9f));
        p1.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(200, 27).addBox(-4.9f, -0.9f, -2.9f, 9.8f, 2.2f, 5.8f).texOffs(195, 45).addBox(-1.7f, -1.4f, -3.6f, 3.4f, 3.2f, 1.2f),
                PartPose.offset(0.0f, -0.6f, 0.0f));
        p0.addOrReplaceChild("kilt", CubeListBuilder.create().texOffs(0, 16).addBox(-4.8f, 0.0f, -2.9f, 9.6f, 4.8f, 5.8f).texOffs(0, 45).addBox(-2.0f, 0.4f, -3.3f, 4.0f, 6.4f, 0.5f),
                PartPose.offset(0.0f, 0.2f, 0.0f));
        p2.addOrReplaceChild("furcol", CubeListBuilder.create().texOffs(67, 16).addBox(-6.2f, -1.2f, -3.2f, 12.4f, 2.8f, 6.6f),
                PartPose.offset(0.0f, -6.6f, 0.2f));
        PartDefinition p20 = p3.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(64, 0).addBox(-4.4f, -3.0f, -4.4f, 8.8f, 3.6f, 8.8f).texOffs(109, 27).addBox(-3.4f, -4.2f, -3.4f, 6.8f, 1.6f, 6.8f).texOffs(241, 45).addBox(-0.7f, -0.4f, -4.9f, 1.4f, 3.0f, 0.9f).texOffs(193, 0).addBox(-4.6f, 0.2f, -4.6f, 9.2f, 1.0f, 9.2f),
                PartPose.offset(0.0f, -5.4f, 0.0f));
        p20.addOrReplaceChild("hornw0_r", CubeListBuilder.create().texOffs(190, 27).addBox(-0.25f, -6.0f, -0.8f, 0.5f, 6.4f, 1.8f),
                PartPose.offsetAndRotation(-4.4f, -1.0f, 0.6f, -0.35f, 0.0f, -0.18f));
        p20.addOrReplaceChild("hornw1_r", CubeListBuilder.create().texOffs(178, 37).addBox(-0.25f, -5.3f, -0.8f, 0.5f, 5.7f, 1.8f),
                PartPose.offsetAndRotation(-4.4f, -1.3f, 1.1f, -0.57f, 0.0f, -0.28f));
        p20.addOrReplaceChild("hornw2_r", CubeListBuilder.create().texOffs(9, 45).addBox(-0.25f, -4.6f, -0.8f, 0.5f, 5.0f, 1.8f),
                PartPose.offsetAndRotation(-4.4f, -1.6f, 1.6f, -0.79f, 0.0f, -0.38f));
        p20.addOrReplaceChild("hornw3_r", CubeListBuilder.create().texOffs(14, 45).addBox(-0.25f, -3.9f, -0.8f, 0.5f, 4.3f, 1.8f),
                PartPose.offsetAndRotation(-4.4f, -1.9f, 2.1f, -1.01f, 0.0f, -0.48f));
        p3.addOrReplaceChild("braid_r", CubeListBuilder.create().texOffs(164, 37).addBox(-0.9f, 0.0f, -0.7f, 1.8f, 6.0f, 1.5f).texOffs(12, 52).addBox(-1.0f, 5.2f, -0.8f, 2.0f, 1.0f, 1.7f).texOffs(53, 52).addBox(-0.7f, 6.0f, -0.5f, 1.4f, 1.8f, 1.1f),
                PartPose.offsetAndRotation(-3.4f, -2.0f, -3.6f, 0.1f, 0.0f, 0.06f));
        p5.addOrReplaceChild("bracer_r", CubeListBuilder.create().texOffs(137, 27).addBox(-2.3f, 0.0f, -2.3f, 4.6f, 3.8f, 4.6f),
                PartPose.offset(0.0f, 1.0f, 0.0f));
        p20.addOrReplaceChild("hornw0_l", CubeListBuilder.create().texOffs(195, 27).addBox(-0.25f, -6.0f, -0.8f, 0.5f, 6.4f, 1.8f),
                PartPose.offsetAndRotation(4.4f, -1.0f, 0.6f, -0.35f, 0.0f, 0.18f));
        p20.addOrReplaceChild("hornw1_l", CubeListBuilder.create().texOffs(183, 37).addBox(-0.25f, -5.3f, -0.8f, 0.5f, 5.7f, 1.8f),
                PartPose.offsetAndRotation(4.4f, -1.3f, 1.1f, -0.57f, 0.0f, 0.28f));
        p20.addOrReplaceChild("hornw2_l", CubeListBuilder.create().texOffs(19, 45).addBox(-0.25f, -4.6f, -0.8f, 0.5f, 5.0f, 1.8f),
                PartPose.offsetAndRotation(4.4f, -1.6f, 1.6f, -0.79f, 0.0f, 0.38f));
        p20.addOrReplaceChild("hornw3_l", CubeListBuilder.create().texOffs(24, 45).addBox(-0.25f, -3.9f, -0.8f, 0.5f, 4.3f, 1.8f),
                PartPose.offsetAndRotation(4.4f, -1.9f, 2.1f, -1.01f, 0.0f, 0.48f));
        p3.addOrReplaceChild("braid_l", CubeListBuilder.create().texOffs(171, 37).addBox(-0.9f, 0.0f, -0.7f, 1.8f, 6.0f, 1.5f).texOffs(20, 52).addBox(-1.0f, 5.2f, -0.8f, 2.0f, 1.0f, 1.7f).texOffs(58, 52).addBox(-0.7f, 6.0f, -0.5f, 1.4f, 1.8f, 1.1f),
                PartPose.offsetAndRotation(3.4f, -2.0f, -3.6f, 0.1f, 0.0f, -0.06f));
        p11.addOrReplaceChild("bracer_l", CubeListBuilder.create().texOffs(156, 27).addBox(-2.3f, 0.0f, -2.3f, 4.6f, 3.8f, 4.6f),
                PartPose.offset(0.0f, 1.0f, 0.0f));
        p3.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(180, 16).addBox(-4.4f, 0.0f, 0.0f, 8.8f, 8.6f, 1.4f).texOffs(146, 37).addBox(-3.8f, 0.4f, 0.9f, 7.6f, 7.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 3.4f, 0.1f, 0.0f, 0.0f));
        p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(175, 27).addBox(-3.3f, 0.0f, -0.4f, 6.6f, 7.4f, 0.8f).texOffs(236, 37).addBox(-2.7f, 0.0f, -1.1f, 5.4f, 5.92f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -2.4f, -4.1f, 0.05f, 0.0f, 0.0f));
        p3.addOrReplaceChild("mous", CubeListBuilder.create().texOffs(0, 52).addBox(-2.6f, 0.0f, -0.3f, 5.2f, 1.4f, 0.8f),
                PartPose.offset(0.0f, -3.0f, -4.6f));
        PartDefinition p36 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(108, 45).addBox(-5.0f, 0.0f, -0.25f, 10.0f, 5.5f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -6.4f, 3.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(84, 45).addBox(-5.6f, 0.0f, -0.25f, 11.2f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(58, 45).addBox(-6.2f, 0.0f, -0.25f, 12.4f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p38.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(29, 45).addBox(-6.8f, 0.0f, -0.25f, 13.6f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p4.addOrReplaceChild("plate_sh_right", CubeListBuilder.create().texOffs(132, 16).addBox(-3.0f, -1.6f, -3.0f, 6.0f, 3.4f, 6.0f).texOffs(102, 37).addBox(-2.6f, 1.6f, -2.7f, 5.2f, 2.0f, 5.4f).texOffs(169, 45).addBox(-1.6f, -3.0f, -1.6f, 3.2f, 1.6f, 3.2f),
                PartPose.offsetAndRotation(-0.4f, -1.4f, 0.0f, 0.0f, 0.0f, -0.1f));
        p5.addOrReplaceChild("plate_fa_right", CubeListBuilder.create().texOffs(201, 16).addBox(-2.55f, 0.0f, -2.55f, 5.1f, 4.8f, 5.1f),
                PartPose.offset(0.0f, 0.4f, 0.0f));
        p8.addOrReplaceChild("plate_sn_right", CubeListBuilder.create().texOffs(0, 27).addBox(-2.5f, -0.8f, -2.7f, 5.0f, 5.0f, 5.0f).texOffs(215, 45).addBox(-1.4f, -2.0f, -3.2f, 2.8f, 2.6f, 1.4f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p10.addOrReplaceChild("plate_sh_left", CubeListBuilder.create().texOffs(156, 16).addBox(-3.0f, -1.6f, -3.0f, 6.0f, 3.4f, 6.0f).texOffs(124, 37).addBox(-2.6f, 1.6f, -2.7f, 5.2f, 2.0f, 5.4f).texOffs(182, 45).addBox(-1.6f, -3.0f, -1.6f, 3.2f, 1.6f, 3.2f),
                PartPose.offsetAndRotation(0.4f, -1.4f, 0.0f, 0.0f, 0.0f, 0.1f));
        p11.addOrReplaceChild("plate_fa_left", CubeListBuilder.create().texOffs(222, 16).addBox(-2.55f, 0.0f, -2.55f, 5.1f, 4.8f, 5.1f),
                PartPose.offset(0.0f, 0.4f, 0.0f));
        p14.addOrReplaceChild("plate_sn_left", CubeListBuilder.create().texOffs(20, 27).addBox(-2.5f, -0.8f, -2.7f, 5.0f, 5.0f, 5.0f).texOffs(224, 45).addBox(-1.4f, -2.0f, -3.2f, 2.8f, 2.6f, 1.4f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p2.addOrReplaceChild("plate_ch", CubeListBuilder.create().texOffs(100, 0).addBox(-5.3f, -7.0f, -3.2f, 10.6f, 6.6f, 6.4f).texOffs(0, 37).addBox(-4.4f, -0.8f, -3.0f, 8.8f, 1.8f, 6.0f).texOffs(205, 45).addBox(-2.0f, -5.6f, -3.9f, 4.0f, 4.0f, 1.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p6.addOrReplaceChild("hammer", CubeListBuilder.create().texOffs(104, 27).addBox(-0.55f, -6.0f, -0.55f, 1.1f, 8.4f, 1.1f).texOffs(36, 52).addBox(-0.8f, 2.0f, -0.8f, 1.6f, 1.0f, 1.6f).texOffs(134, 0).addBox(-2.3f, -10.0f, -3.9f, 4.6f, 4.6f, 7.8f).texOffs(208, 37).addBox(-2.6f, -10.3f, -4.6f, 5.2f, 5.2f, 1.4f).texOffs(222, 37).addBox(-2.6f, -10.3f, 3.2f, 5.2f, 5.2f, 1.4f).texOffs(28, 52).addBox(-1.0f, -5.7f, -1.0f, 2.0f, 1.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 1.4f, 0.0f, 1.5f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
