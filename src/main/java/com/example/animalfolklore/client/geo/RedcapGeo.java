package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** redcap (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class RedcapGeo {
    private RedcapGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;nose=hips/waist/chest/head/nose;nosetip=hips/waist/chest/head/nose/nosetip;beard0=hips/waist/chest/head/beard0;beard1=hips/waist/chest/head/beard0/beard1;ear_r=hips/waist/chest/head/ear_r;hairs_r=hips/waist/chest/head/hairs_r;ear_l=hips/waist/chest/head/ear_l;hairs_l=hips/waist/chest/head/hairs_l;hairb=hips/waist/chest/head/hairb;cap=hips/waist/chest/head/cap;tip0=hips/waist/chest/head/cap/tip0;tip1=hips/waist/chest/head/cap/tip0/tip1;tip2=hips/waist/chest/head/cap/tip0/tip1/tip2;drop=hips/waist/chest/head/cap/tip0/tip1/tip2/drop;skirtf=hips/skirtf;skirtb=hips/skirtb;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;pike=hips/waist/chest/right_arm/right_fore/right_hand/pike;rag=hips/waist/chest/right_arm/right_fore/right_hand/pike/rag";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(102, 29).addBox(-3.2f, -1.4f, -2.2f, 6.4f, 2.8f, 4.4f),
                PartPose.offset(0.0f, 13.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(12, 29).addBox(-3.3f, -3.6f, -2.2f, 6.6f, 4.2f, 4.4f).texOffs(159, 29).addBox(-3.6f, -1.1f, -2.5f, 7.2f, 1.4f, 5.0f).texOffs(65, 46).addBox(-1.2f, -1.5f, -2.9f, 2.4f, 2.2f, 0.7f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(135, 0).addBox(-4.0f, -5.4f, -2.5f, 8.0f, 6.0f, 5.0f).texOffs(184, 29).addBox(-3.4f, -4.6f, 1.8f, 6.8f, 5.0f, 1.8f).texOffs(71, 29).addBox(-4.9f, -5.9f, -2.8f, 9.8f, 2.4f, 5.6f),
                PartPose.offset(0.0f, -3.2f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(5, 0).addBox(-4.2f, -7.4f, -4.0f, 8.4f, 7.6f, 7.6f).texOffs(91, 39).addBox(-3.4f, -1.2f, -4.15f, 6.8f, 1.7f, 3.0f).texOffs(130, 46).addBox(-2.4f, -1.9f, -4.3f, 4.8f, 1.05f, 0.6f),
                PartPose.offset(0.0f, -4.6f, -1.8f));
        PartDefinition p4 = p3.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(20, 46).addBox(-0.8f, -0.9f, -1.6f, 1.6f, 1.8f, 2.0f).texOffs(11, 46).addBox(-1.05f, -0.2f, -3.2f, 2.1f, 2.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -4.4f, -3.9f, 0.2f, 0.0f, 0.0f));
        p4.addOrReplaceChild("nosetip", CubeListBuilder.create().texOffs(28, 46).addBox(-0.75f, -0.4f, -1.6f, 1.5f, 1.4f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 1.2f, -2.6f, 0.7f, 0.0f, 0.0f));
        p3.addOrReplaceChild("browb", CubeListBuilder.create().texOffs(39, 46).addBox(-3.6f, -0.6f, -0.8f, 3.0f, 1.1f, 1.2f).texOffs(48, 46).addBox(0.6f, -0.6f, -0.8f, 3.0f, 1.1f, 1.2f),
                PartPose.offset(0.0f, -5.6f, -4.0f));
        PartDefinition p7 = p3.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(202, 29).addBox(-3.3f, 0.0f, -0.8f, 6.6f, 4.4f, 1.7f),
                PartPose.offsetAndRotation(0.0f, -0.3f, -3.2f, -0.12f, 0.0f, 0.0f));
        p7.addOrReplaceChild("beard1", CubeListBuilder.create().texOffs(78, 39).addBox(-2.4f, 0.0f, -0.7f, 4.8f, 4.2f, 1.4f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p3.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(239, 39).addBox(-4.2f, -1.3f, -0.4f, 4.2f, 2.4f, 0.9f).texOffs(141, 46).addBox(-6.2f, -1.1f, -0.3f, 2.4f, 1.3f, 0.7f),
                PartPose.offsetAndRotation(-4.0f, -3.8f, 0.2f, 0.0f, 0.5f, 0.2f));
        p3.addOrReplaceChild("hairs_r", CubeListBuilder.create().texOffs(37, 0).addBox(-0.6f, 0.0f, -1.6f, 1.2f, 8.6f, 4.2f),
                PartPose.offsetAndRotation(-4.0f, -5.4f, 0.6f, 0.0f, 0.0f, 0.14f));
        p3.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 46).addBox(0.0f, -1.3f, -0.4f, 4.2f, 2.4f, 0.9f).texOffs(148, 46).addBox(3.8f, -1.1f, -0.3f, 2.4f, 1.3f, 0.7f),
                PartPose.offsetAndRotation(4.0f, -3.8f, 0.2f, 0.0f, -0.5f, -0.2f));
        p3.addOrReplaceChild("hairs_l", CubeListBuilder.create().texOffs(48, 0).addBox(-0.6f, 0.0f, -1.6f, 1.2f, 8.6f, 4.2f),
                PartPose.offsetAndRotation(4.0f, -5.4f, 0.6f, 0.0f, 0.0f, -0.14f));
        p3.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(217, 0).addBox(-3.8f, 0.0f, -0.6f, 7.6f, 8.6f, 1.3f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 3.4f, 0.14f, 0.0f, 0.0f));
        PartDefinition p14 = p3.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(98, 0).addBox(-4.7f, -2.4f, -4.5f, 9.4f, 2.8f, 8.8f).texOffs(59, 0).addBox(-4.95f, -0.6f, -4.75f, 9.9f, 2.4f, 9.3f).texOffs(161, 0).addBox(-4.0f, -4.3f, -3.6f, 8.0f, 2.2f, 7.2f),
                PartPose.offsetAndRotation(0.0f, -6.2f, -0.2f, -0.05f, 0.0f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("tip0", CubeListBuilder.create().texOffs(192, 0).addBox(-3.1f, -2.8f, -3.1f, 6.2f, 3.3f, 6.2f),
                PartPose.offsetAndRotation(0.0f, -4.1f, 0.4f, -0.42f, 0.0f, 0.08f));
        PartDefinition p16 = p15.addOrReplaceChild("tip1", CubeListBuilder.create().texOffs(124, 29).addBox(-2.3f, -2.8f, -2.3f, 4.6f, 3.3f, 4.6f),
                PartPose.offsetAndRotation(0.0f, -2.55f, 0.0f, -0.62f, 0.0f, 0.08f));
        PartDefinition p17 = p16.addOrReplaceChild("tip2", CubeListBuilder.create().texOffs(0, 39).addBox(-1.5f, -3.4f, -1.5f, 3.0f, 3.9f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -2.55f, 0.0f, -0.8f, 0.0f, 0.08f));
        p17.addOrReplaceChild("drop", CubeListBuilder.create().texOffs(84, 46).addBox(-0.5f, -1.4f, -0.5f, 1.0f, 1.6f, 1.0f),
                PartPose.offset(0.0f, -3.3f, 0.0f));
        p0.addOrReplaceChild("skirtf", CubeListBuilder.create().texOffs(111, 39).addBox(-3.3f, 0.0f, -0.4f, 6.6f, 4.2f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.8f, -2.1f, -0.05f, 0.0f, 0.0f));
        p0.addOrReplaceChild("skirtb", CubeListBuilder.create().texOffs(35, 39).addBox(-3.3f, 0.0f, -0.4f, 6.6f, 4.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 0.8f, 2.1f, 0.08f, 0.0f, 0.0f));
        PartDefinition p21 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(45, 29).addBox(-1.2f, -0.6f, -1.3f, 2.4f, 5.8f, 2.6f),
                PartPose.offset(-1.8f, 0.5f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(12, 39).addBox(-1.05f, -0.4f, -1.15f, 2.1f, 4.7f, 2.3f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p23 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(55, 29).addBox(-1.2f, -0.6f, -1.3f, 2.4f, 5.8f, 2.6f),
                PartPose.offset(1.8f, 0.5f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(21, 39).addBox(-1.05f, -0.4f, -1.15f, 2.1f, 4.7f, 2.3f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p25 = p22.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(126, 39).addBox(-1.7f, -1.8f, -1.8f, 3.4f, 1.2f, 3.6f).texOffs(219, 29).addBox(-1.6f, -0.8f, -1.7f, 3.2f, 2.5f, 3.6f).texOffs(154, 39).addBox(-1.75f, 0.0f, -4.2f, 3.5f, 1.7f, 2.8f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p25.addOrReplaceChild("spk_fr", CubeListBuilder.create().texOffs(72, 46).addBox(-0.5f, -0.5f, -1.7f, 1.0f, 1.0f, 1.9f),
                PartPose.offset(0.0f, 0.8f, -4.0f));
        PartDefinition p27 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(235, 0).addBox(-1.4f, -1.3f, -1.5f, 2.8f, 6.2f, 3.0f),
                PartPose.offset(-4.6f, -4.2f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(143, 29).addBox(-1.0f, -0.4f, -1.0f, 2.0f, 6.0f, 2.0f).texOffs(50, 39).addBox(-1.6f, -0.6f, -1.7f, 3.2f, 2.6f, 3.4f).texOffs(180, 39).addBox(-1.2f, 3.4f, -1.25f, 2.4f, 1.6f, 2.5f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p29 = p28.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(190, 39).addBox(-1.05f, 0.0f, -1.4f, 2.1f, 2.2f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(88, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.85f, -0.1f, 0.0f, -0.3f));
        p30.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(112, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, -0.4f));
        PartDefinition p32 = p29.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(92, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        p32.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(115, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, -0.4f));
        PartDefinition p34 = p29.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(96, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.85f, 0.1f, 0.0f, -0.3f));
        p34.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(118, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, -0.4f));
        PartDefinition p36 = p24.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(140, 39).addBox(-1.7f, -1.8f, -1.8f, 3.4f, 1.2f, 3.6f).texOffs(233, 29).addBox(-1.6f, -0.8f, -1.7f, 3.2f, 2.5f, 3.6f).texOffs(167, 39).addBox(-1.75f, 0.0f, -4.2f, 3.5f, 1.7f, 2.8f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p36.addOrReplaceChild("spk_fl", CubeListBuilder.create().texOffs(78, 46).addBox(-0.5f, -0.5f, -1.7f, 1.0f, 1.0f, 1.9f),
                PartPose.offset(0.0f, 0.8f, -4.0f));
        PartDefinition p38 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 29).addBox(-1.4f, -1.3f, -1.5f, 2.8f, 6.2f, 3.0f),
                PartPose.offset(4.6f, -4.2f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(151, 29).addBox(-1.0f, -0.4f, -1.0f, 2.0f, 6.0f, 2.0f).texOffs(64, 39).addBox(-1.6f, -0.6f, -1.7f, 3.2f, 2.6f, 3.4f).texOffs(200, 39).addBox(-1.2f, 3.4f, -1.25f, 2.4f, 1.6f, 2.5f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(210, 39).addBox(-1.05f, 0.0f, -1.4f, 2.1f, 2.2f, 2.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(100, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -0.85f, -0.1f, 0.0f, 0.3f));
        p41.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(121, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, 0.4f));
        PartDefinition p43 = p40.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(104, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        p43.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(124, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, 0.4f));
        PartDefinition p45 = p40.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(108, 46).addBox(-0.38f, 0.0f, -0.38f, 0.76f, 1.5f, 0.76f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 0.85f, 0.1f, 0.0f, 0.3f));
        p45.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(127, 46).addBox(-0.28f, 0.0f, -0.28f, 0.56f, 1.6f, 0.56f),
                PartPose.offsetAndRotation(0.0f, 1.3f, 0.0f, 0.0f, 0.0f, 0.4f));
        PartDefinition p47 = p29.addOrReplaceChild("pike", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, -17.0f, -0.6f, 1.2f, 27.0f, 1.2f).texOffs(228, 39).addBox(-0.85f, -17.4f, -0.85f, 1.7f, 2.6f, 1.7f).texOffs(65, 29).addBox(-0.45f, -24.0f, -1.0f, 0.9f, 7.0f, 2.0f).texOffs(35, 46).addBox(-0.3f, -26.4f, -0.55f, 0.6f, 2.6f, 1.1f).texOffs(34, 29).addBox(-0.35f, -18.2f, -5.0f, 0.7f, 4.4f, 4.4f).texOffs(235, 39).addBox(-0.3f, -17.4f, -6.2f, 0.6f, 2.8f, 1.4f).texOffs(220, 39).addBox(-0.4f, -16.6f, 0.7f, 0.8f, 1.0f, 3.2f),
                PartPose.offset(0.0f, 1.2f, 0.0f));
        p47.addOrReplaceChild("rag", CubeListBuilder.create().texOffs(57, 46).addBox(-0.9f, 0.0f, -0.9f, 1.8f, 1.0f, 1.8f).texOffs(30, 39).addBox(-0.1f, 0.6f, 0.5f, 0.2f, 5.0f, 2.0f),
                PartPose.offset(0.0f, -14.6f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
