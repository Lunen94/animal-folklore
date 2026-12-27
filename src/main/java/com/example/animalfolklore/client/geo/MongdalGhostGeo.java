package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** mongdal_ghost (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class MongdalGhostGeo {
    private MongdalGhostGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;git_r=hips/waist/chest/git_r;git_l=hips/waist/chest/git_l;rib0=hips/waist/chest/rib0;rib1=hips/waist/chest/rib0/rib1;head=hips/waist/chest/head;scalp=hips/waist/chest/head/scalp;lockr0=hips/waist/chest/head/lockr0;lockl0=hips/waist/chest/head/lockl0;braid0=hips/waist/chest/head/braid0;braid1=hips/waist/chest/head/braid0/braid1;braid2=hips/waist/chest/head/braid0/braid1/braid2;braid3=hips/waist/chest/head/braid0/braid1/braid2/braid3;braid4=hips/waist/chest/head/braid0/braid1/braid2/braid3/braid4;braid5=hips/waist/chest/head/braid0/braid1/braid2/braid3/braid4/braid5;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;left_foot=hips/left_leg/left_shin/left_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;sleeve_r=hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;sleeve_l=hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;soul=hips/waist/chest/soul";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(26, 15).addBox(-3.7f, -1.6f, -2.1f, 7.4f, 3.0f, 4.2f).texOffs(0, 15).addBox(-4.0f, 1.0f, -2.4f, 8.0f, 3.2f, 4.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(163, 0).addBox(-3.6f, -4.2f, -1.95f, 7.2f, 4.8f, 3.9f).texOffs(118, 15).addBox(-3.9f, -4.7f, -2.25f, 7.8f, 1.3f, 4.5f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(28, 0).addBox(-4.1f, -6.0f, -2.15f, 8.2f, 6.4f, 4.3f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(110, 15).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.35f, 0.0f, 0.0f, -0.42f));
        p2.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(114, 15).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.35f, 0.0f, 0.0f, 0.42f));
        PartDefinition p5 = p2.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(192, 15).addBox(-0.55f, 0.0f, -0.15f, 1.1f, 5.0f, 0.3f),
                PartPose.offsetAndRotation(0.9f, -1.4f, -2.6f, -0.05f, 0.0f, 0.1f));
        p5.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(195, 15).addBox(-0.55f, 0.0f, -0.13f, 1.1f, 5.2f, 0.26f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 23).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(0, 0).addBox(-3.5f, -8.0f, -3.3f, 7.0f, 8.0f, 6.6f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p7.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(83, 0).addBox(-3.8f, -0.6f, -3.5f, 7.6f, 2.0f, 7.2f).texOffs(113, 0).addBox(-3.75f, 1.2f, 0.4f, 7.5f, 5.8f, 3.4f).texOffs(50, 15).addBox(-0.2f, -0.8f, -3.6f, 0.4f, 0.4f, 7.0f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        p7.addOrReplaceChild("lockr0", CubeListBuilder.create().texOffs(79, 15).addBox(-3.7f, 0.0f, -0.3f, 0.8f, 6.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -6.6f, -3.5f, 0.0f, 0.0f, -0.08f));
        p7.addOrReplaceChild("lockl0", CubeListBuilder.create().texOffs(198, 15).addBox(2.9f, 0.0f, -0.3f, 0.8f, 4.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -6.6f, -3.5f, 0.0f, 0.0f, 0.08f));
        PartDefinition p11 = p7.addOrReplaceChild("braid0", CubeListBuilder.create().texOffs(151, 15).addBox(-0.95f, 0.0f, -0.75f, 1.9f, 3.6f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 3.7f, 0.14f, 0.0f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("braid1", CubeListBuilder.create().texOffs(158, 15).addBox(-0.89f, 0.0f, -0.75f, 1.78f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p13 = p12.addOrReplaceChild("braid2", CubeListBuilder.create().texOffs(165, 15).addBox(-0.83f, 0.0f, -0.75f, 1.66f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("braid3", CubeListBuilder.create().texOffs(172, 15).addBox(-0.77f, 0.0f, -0.75f, 1.54f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p15 = p14.addOrReplaceChild("braid4", CubeListBuilder.create().texOffs(186, 15).addBox(-0.71f, 0.0f, -0.75f, 1.42f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        p15.addOrReplaceChild("braid5", CubeListBuilder.create().texOffs(52, 23).addBox(-0.9f, -1.0f, -0.9f, 1.8f, 1.1f, 1.8f).texOffs(143, 15).addBox(-1.6f, 0.0f, -0.3f, 3.2f, 5.4f, 0.6f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p17 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(53, 0).addBox(-1.75f, -0.6f, -1.85f, 3.5f, 6.4f, 3.7f),
                PartPose.offset(-2.0f, 0.4f, 0.0f));
        PartDefinition p18 = p17.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(216, 0).addBox(-1.6f, -0.4f, -1.7f, 3.2f, 5.3f, 3.4f).texOffs(201, 15).addBox(-1.8f, 2.8f, -1.9f, 3.6f, 1.1f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p19 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(68, 0).addBox(-1.75f, -0.6f, -1.85f, 3.5f, 6.4f, 3.7f),
                PartPose.offset(2.0f, 0.4f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(230, 0).addBox(-1.6f, -0.4f, -1.7f, 3.2f, 5.3f, 3.4f).texOffs(216, 15).addBox(-1.8f, 2.8f, -1.9f, 3.6f, 1.1f, 3.8f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p18.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(231, 15).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 2.0f, 2.9f).texOffs(24, 23).addBox(-1.4f, 0.5f, -3.0f, 2.8f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p20.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(243, 15).addBox(-1.35f, -0.4f, -1.4f, 2.7f, 2.0f, 2.9f).texOffs(34, 23).addBox(-1.4f, 0.5f, -3.0f, 2.8f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p23 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(135, 0).addBox(-1.575f, -1.3f, -1.675f, 3.15f, 6.6f, 3.35f),
                PartPose.offset(-4.9f, -4.8f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(65, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(186, 0).addBox(-1.825f, -0.5f, -1.875f, 3.65f, 4.4f, 3.75f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p24.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(82, 15).addBox(-1.775f, 0.0f, -0.9f, 3.55f, 3.4f, 3.045f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p26 = p24.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(10, 23).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(60, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, -0.06f));
        p27.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(84, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p29 = p26.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(63, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, -0.06f));
        p29.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(86, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p31 = p26.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(66, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, -0.06f));
        p31.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(88, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p33 = p26.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(69, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, -0.06f));
        p33.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(90, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p35 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(149, 0).addBox(-1.575f, -1.3f, -1.675f, 3.15f, 6.6f, 3.35f),
                PartPose.offset(4.9f, -4.8f, 0.0f));
        PartDefinition p36 = p35.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(72, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(201, 0).addBox(-1.825f, -0.5f, -1.875f, 3.65f, 4.4f, 3.75f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p36.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(96, 15).addBox(-1.775f, 0.0f, -0.9f, 3.55f, 3.4f, 3.045f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p38 = p36.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(17, 23).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(72, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, 0.06f));
        p39.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(92, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p41 = p38.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(75, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, 0.06f));
        p41.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(94, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p43 = p38.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(78, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, 0.06f));
        p43.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(96, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p45 = p38.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(81, 23).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, 0.06f));
        p45.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(98, 23).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.3f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        p2.addOrReplaceChild("soul", CubeListBuilder.create().texOffs(44, 23).addBox(-0.9f, -0.9f, -0.9f, 1.8f, 1.8f, 1.8f).texOffs(179, 15).addBox(-1.6f, -4.2f, 0.0f, 3.2f, 5.2f, 0.0f).texOffs(244, 0).addBox(0.0f, -4.2f, -1.6f, 0.0f, 5.2f, 3.2f),
                PartPose.offset(0.0f, -2.4f, -3.6f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
