package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** draugr (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class DraugrGeo {
    private DraugrGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;strap=hips/waist/chest/strap;pad_r=hips/waist/chest/pad_r;pad_l=hips/waist/chest/pad_l;head=hips/waist/chest/head;eyes=hips/waist/chest/head/eyes;helm=hips/waist/chest/head/helm;jaw=hips/waist/chest/head/jaw;beard0=hips/waist/chest/head/jaw/beard0;beard1=hips/waist/chest/head/jaw/beard0/beard1;mus=hips/waist/chest/head/mus;hairb=hips/waist/chest/head/hairb;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;skirtf=hips/skirtf;skirtb=hips/skirtb;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;skirts_r=hips/skirts_r;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;axe_r=hips/waist/chest/right_arm/right_fore/right_hand/axe_r;skirts_l=hips/skirts_l;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;axe_l=hips/waist/chest/left_arm/left_fore/left_hand/axe_l";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(153, 19).addBox(-4.4f, -1.8f, -2.8f, 8.8f, 3.2f, 5.6f).texOffs(167, 30).addBox(-4.7f, -2.1f, -3.1f, 9.4f, 1.6f, 6.2f).texOffs(163, 47).addBox(-1.4f, -2.5f, -3.6f, 2.8f, 2.4f, 0.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 19).addBox(-4.3f, -4.4f, -2.7f, 8.6f, 5.0f, 5.4f),
                PartPose.offset(0.0f, -1.2f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(104, 0).addBox(-5.6f, -7.0f, -3.2f, 11.2f, 7.6f, 6.4f).texOffs(25, 47).addBox(0.6f, -5.2f, -3.4f, 4.0f, 4.8f, 0.5f).texOffs(160, 0).addBox(-6.4f, -8.0f, -3.8f, 12.8f, 3.6f, 7.6f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        p2.addOrReplaceChild("strap", CubeListBuilder.create().texOffs(148, 19).addBox(-0.8f, -5.0f, -0.3f, 1.6f, 9.4f, 0.6f),
                PartPose.offsetAndRotation(-1.0f, -3.4f, -3.35f, 0.0f, 0.0f, 0.62f));
        PartDefinition p4 = p2.addOrReplaceChild("pad_r", CubeListBuilder.create().texOffs(24, 30).addBox(-2.3f, -1.6f, -3.0f, 4.6f, 3.0f, 6.0f).texOffs(210, 19).addBox(-2.6f, 0.8f, -3.3f, 5.2f, 1.8f, 6.6f),
                PartPose.offsetAndRotation(-6.0f, -6.4f, 0.0f, 0.0f, 0.0f, -0.22f));
        p4.addOrReplaceChild("spk_pr", CubeListBuilder.create().texOffs(171, 47).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 2.8f, 1.2f),
                PartPose.offsetAndRotation(-0.6f, -1.4f, 0.0f, 0.0f, 0.0f, -0.3f));
        PartDefinition p6 = p2.addOrReplaceChild("pad_l", CubeListBuilder.create().texOffs(46, 30).addBox(-2.3f, -1.6f, -3.0f, 4.6f, 3.0f, 6.0f).texOffs(0, 30).addBox(-2.6f, 0.8f, -3.3f, 5.2f, 1.8f, 6.6f),
                PartPose.offsetAndRotation(6.0f, -6.4f, 0.0f, 0.0f, 0.0f, 0.22f));
        p6.addOrReplaceChild("spk_pl", CubeListBuilder.create().texOffs(176, 47).addBox(-0.6f, -2.6f, -0.6f, 1.2f, 2.8f, 1.2f),
                PartPose.offsetAndRotation(0.6f, -1.4f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition p8 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(228, 39).addBox(-1.8f, -0.8f, -1.6f, 3.6f, 2.0f, 3.2f).texOffs(74, 0).addBox(-3.8f, -7.6f, -3.6f, 7.6f, 7.8f, 7.2f),
                PartPose.offset(0.0f, -7.0f, -1.2f));
        p8.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(243, 47).addBox(-2.3f, -0.4f, -0.12f, 1.1f, 0.8f, 0.3f).texOffs(246, 47).addBox(1.2f, -0.4f, -0.12f, 1.1f, 0.8f, 0.3f),
                PartPose.offset(0.0f, -3.95f, -3.7f));
        PartDefinition p10 = p8.addOrReplaceChild("helm", CubeListBuilder.create().texOffs(201, 0).addBox(-4.2f, -2.4f, -4.0f, 8.4f, 2.6f, 8.0f).texOffs(182, 19).addBox(-3.6f, -4.0f, -3.4f, 7.2f, 2.0f, 6.8f).texOffs(194, 39).addBox(-2.3f, -4.8f, -2.2f, 4.6f, 1.2f, 4.4f).texOffs(140, 0).addBox(-0.6f, -5.0f, -4.2f, 1.2f, 5.0f, 8.4f).texOffs(215, 47).addBox(-4.4f, -0.5f, -4.25f, 8.8f, 1.0f, 0.8f).texOffs(181, 47).addBox(-0.6f, 0.2f, -4.4f, 1.2f, 3.2f, 0.8f).texOffs(145, 30).addBox(-4.3f, 0.0f, -0.6f, 0.8f, 4.4f, 4.4f).texOffs(156, 30).addBox(3.5f, 0.0f, -0.6f, 0.8f, 4.4f, 4.4f).texOffs(52, 47).addBox(-3.8f, 0.0f, 3.4f, 7.6f, 3.6f, 0.8f),
                PartPose.offset(0.0f, -5.2f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("hornA_r", CubeListBuilder.create().texOffs(95, 47).addBox(-3.2f, -1.1f, -1.1f, 3.2f, 2.2f, 2.2f),
                PartPose.offsetAndRotation(-3.9f, -1.8f, -0.4f, 0.0f, -0.15f, 0.35f));
        PartDefinition p12 = p11.addOrReplaceChild("hornB_r", CubeListBuilder.create().texOffs(153, 47).addBox(-3.0f, -0.85f, -0.85f, 3.0f, 1.7f, 1.7f),
                PartPose.offsetAndRotation(-2.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.75f));
        p12.addOrReplaceChild("hornC_r", CubeListBuilder.create().texOffs(235, 47).addBox(-2.8f, -0.5f, -0.5f, 2.8f, 1.0f, 1.0f),
                PartPose.offsetAndRotation(-2.6f, 0.0f, 0.0f, 0.0f, 0.0f, 0.55f));
        p10.addOrReplaceChild("hornA_l", CubeListBuilder.create().texOffs(106, 47).addBox(0.0f, -1.1f, -1.1f, 3.2f, 2.2f, 2.2f),
                PartPose.offsetAndRotation(3.9f, -1.8f, -0.4f, 0.0f, 0.15f, -0.35f));
        PartDefinition p15 = p8.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(138, 47).addBox(-2.4f, 0.0f, -0.9f, 4.8f, 1.3f, 2.6f).texOffs(0, 53).addBox(-1.7f, -0.35f, -0.95f, 3.4f, 0.5f, 0.4f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -3.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p16 = p15.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(212, 39).addBox(-3.0f, 0.0f, -0.7f, 6.0f, 3.6f, 1.7f),
                PartPose.offsetAndRotation(0.0f, 0.3f, -0.7f, -0.1f, 0.0f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("beard1", CubeListBuilder.create().texOffs(13, 47).addBox(-2.3f, 0.0f, -0.6f, 4.6f, 3.8f, 1.4f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        p16.addOrReplaceChild("c_ice0", CubeListBuilder.create().texOffs(193, 47).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.8f, 0.7f),
                PartPose.offset(-1.8f, 3.2f, -0.5f));
        p17.addOrReplaceChild("c_ice1", CubeListBuilder.create().texOffs(135, 47).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 3.6f, 0.7f),
                PartPose.offset(-0.5f, 3.2f, -0.5f));
        p17.addOrReplaceChild("c_ice2", CubeListBuilder.create().texOffs(196, 47).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offset(0.9f, 3.2f, -0.5f));
        p16.addOrReplaceChild("c_ice3", CubeListBuilder.create().texOffs(212, 47).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.9f, 0.7f),
                PartPose.offset(2.0f, 3.2f, -0.5f));
        p8.addOrReplaceChild("mus", CubeListBuilder.create().texOffs(199, 47).addBox(-2.7f, -0.3f, -0.5f, 5.4f, 1.5f, 0.9f),
                PartPose.offset(0.0f, -1.7f, -3.7f));
        p8.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(68, 30).addBox(-3.6f, 0.0f, -0.6f, 7.2f, 7.0f, 1.3f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 3.4f, 0.15f, 0.0f, 0.0f));
        PartDefinition p24 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(199, 30).addBox(-5.6f, 0.0f, -0.5f, 11.2f, 6.2f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -6.0f, 3.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(224, 30).addBox(-5.4f, 0.0f, -0.5f, 10.8f, 6.2f, 1.1f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p25.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(0, 39).addBox(-5.2f, 0.0f, -0.5f, 10.4f, 6.2f, 1.1f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        p0.addOrReplaceChild("skirtf", CubeListBuilder.create().texOffs(66, 39).addBox(-4.2f, 0.0f, -0.5f, 8.4f, 5.4f, 1.0f).texOffs(57, 39).addBox(-1.9f, 0.0f, -0.8f, 3.8f, 6.8f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 0.8f, -2.7f, -0.05f, 0.0f, 0.0f));
        p0.addOrReplaceChild("skirtb", CubeListBuilder.create().texOffs(85, 39).addBox(-4.2f, 0.0f, -0.5f, 8.4f, 5.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.8f, 2.7f, 0.08f, 0.0f, 0.0f));
        PartDefinition p29 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(28, 19).addBox(-1.9f, -0.6f, -2.0f, 3.8f, 6.4f, 4.0f),
                PartPose.offset(-2.4f, 0.4f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(85, 30).addBox(-1.75f, -0.4f, -1.85f, 3.5f, 5.3f, 3.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p31 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(44, 19).addBox(-1.9f, -0.6f, -2.0f, 3.8f, 6.4f, 4.0f),
                PartPose.offset(2.4f, 0.4f, 0.0f));
        PartDefinition p32 = p31.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(100, 30).addBox(-1.75f, -0.4f, -1.85f, 3.5f, 5.3f, 3.7f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p0.addOrReplaceChild("skirts_r", CubeListBuilder.create().texOffs(92, 19).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 5.2f, 5.8f),
                PartPose.offsetAndRotation(-4.3f, 0.8f, 0.0f, 0.0f, 0.0f, 0.1f));
        p30.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(104, 39).addBox(-2.0f, -0.6f, -2.0f, 4.0f, 2.2f, 4.2f).texOffs(69, 47).addBox(-1.9f, -0.1f, -4.2f, 3.8f, 1.7f, 2.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p35 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 19).addBox(-1.8f, -1.4f, -2.0f, 3.6f, 7.0f, 4.0f),
                PartPose.offset(-6.6f, -5.4f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(120, 19).addBox(-1.6f, -0.4f, -1.8f, 3.2f, 6.0f, 3.6f).texOffs(23, 39).addBox(-2.0f, 1.2f, -2.2f, 4.0f, 3.6f, 4.4f).texOffs(156, 39).addBox(-2.2f, 0.6f, -2.4f, 4.4f, 1.0f, 4.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(242, 39).addBox(-1.4f, 0.0f, -1.7f, 2.8f, 2.6f, 3.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p37.addOrReplaceChild("axe_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, -0.6f, -13.0f, 1.2f, 1.2f, 17.0f).texOffs(117, 47).addBox(-0.75f, -0.75f, -3.0f, 1.5f, 1.5f, 3.0f).texOffs(34, 47).addBox(-0.8f, -1.4f, -12.6f, 1.6f, 3.2f, 2.6f).texOffs(138, 39).addBox(-0.4f, 1.6f, -13.0f, 0.8f, 2.6f, 3.6f).texOffs(115, 30).addBox(-0.35f, 3.6f, -14.4f, 0.7f, 2.6f, 6.4f).texOffs(185, 47).addBox(-0.3f, -3.4f, -11.8f, 0.6f, 2.2f, 1.0f),
                PartPose.offset(0.0f, 1.5f, 0.0f));
        p0.addOrReplaceChild("skirts_l", CubeListBuilder.create().texOffs(106, 19).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 5.2f, 5.8f),
                PartPose.offsetAndRotation(4.3f, 0.8f, 0.0f, 0.0f, 0.0f, -0.1f));
        p32.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(121, 39).addBox(-2.0f, -0.6f, -2.0f, 4.0f, 2.2f, 4.2f).texOffs(82, 47).addBox(-1.9f, -0.1f, -4.2f, 3.8f, 1.7f, 2.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p41 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(76, 19).addBox(-1.8f, -1.4f, -2.0f, 3.6f, 7.0f, 4.0f),
                PartPose.offset(6.6f, -5.4f, 0.0f));
        PartDefinition p42 = p41.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(134, 19).addBox(-1.6f, -0.4f, -1.8f, 3.2f, 6.0f, 3.6f).texOffs(40, 39).addBox(-2.0f, 1.2f, -2.2f, 4.0f, 3.6f, 4.4f).texOffs(175, 39).addBox(-2.2f, 0.6f, -2.4f, 4.4f, 1.0f, 4.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p43 = p42.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(0, 47).addBox(-1.4f, 0.0f, -1.7f, 2.8f, 2.6f, 3.4f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        p43.addOrReplaceChild("axe_l", CubeListBuilder.create().texOffs(37, 0).addBox(-0.6f, -0.6f, -13.0f, 1.2f, 1.2f, 17.0f).texOffs(126, 47).addBox(-0.75f, -0.75f, -3.0f, 1.5f, 1.5f, 3.0f).texOffs(43, 47).addBox(-0.8f, -1.4f, -12.6f, 1.6f, 3.2f, 2.6f).texOffs(147, 39).addBox(-0.4f, 1.6f, -13.0f, 0.8f, 2.6f, 3.6f).texOffs(130, 30).addBox(-0.35f, 3.6f, -14.4f, 0.7f, 2.6f, 6.4f).texOffs(189, 47).addBox(-0.3f, -3.4f, -11.8f, 0.6f, 2.2f, 1.0f),
                PartPose.offset(0.0f, 1.5f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
