package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** kappa (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class KappaGeo {
    private KappaGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;cuke=hips/cuke;waist=hips/waist;chest=hips/waist/chest;shell=hips/waist/chest/shell;head=hips/waist/chest/head;beak=hips/waist/chest/head/beak;jaw=hips/waist/chest/head/jaw;eye_r=hips/waist/chest/head/eye_r;cheek_r=hips/waist/chest/head/cheek_r;hairs_r=hips/waist/chest/head/hairs_r;eye_l=hips/waist/chest/head/eye_l;cheek_l=hips/waist/chest/head/cheek_l;hairs_l=hips/waist/chest/head/hairs_l;dish=hips/waist/chest/head/dish;mop=hips/waist/chest/head/mop;hairb=hips/waist/chest/head/hairb;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;web_r=hips/right_leg/right_shin/right_foot/web_r;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;finr_r=hips/waist/chest/right_arm/right_fore/finr_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_foot=hips/left_leg/left_shin/left_foot;web_l=hips/left_leg/left_shin/left_foot/web_l;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;finr_l=hips/waist/chest/left_arm/left_fore/finr_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(204, 0).addBox(-3.4f, -1.6f, -2.4f, 6.8f, 3.4f, 4.8f).texOffs(96, 13).addBox(-3.8f, -1.7f, -2.8f, 7.6f, 1.1f, 5.6f),
                PartPose.offset(0.0f, 13.0f, 0.0f));
        p0.addOrReplaceChild("cuke", CubeListBuilder.create().texOffs(137, 13).addBox(-0.8f, 0.0f, -0.8f, 1.6f, 4.6f, 1.6f).texOffs(251, 22).addBox(-0.3f, -0.7f, -0.3f, 0.6f, 0.9f, 0.6f),
                PartPose.offsetAndRotation(3.3f, -0.9f, -2.6f, 0.1f, 0.0f, -0.18f));
        PartDefinition p2 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(156, 0).addBox(-3.7f, -3.8f, -2.6f, 7.4f, 4.4f, 5.2f).texOffs(237, 13).addBox(-2.7f, -3.9f, -3.0f, 5.4f, 4.2f, 0.7f),
                PartPose.offset(0.0f, -1.2f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(51, 0).addBox(-4.0f, -5.4f, -2.6f, 8.0f, 5.9f, 5.2f).texOffs(123, 13).addBox(-2.9f, -5.0f, -3.05f, 5.8f, 5.4f, 0.8f),
                PartPose.offset(0.0f, -3.4f, 0.0f));
        p3.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(29, 0).addBox(-4.6f, -6.6f, -0.2f, 9.2f, 11.0f, 1.5f).texOffs(182, 0).addBox(-5.0f, -5.6f, 0.1f, 10.0f, 9.0f, 0.9f).texOffs(78, 0).addBox(-3.8f, -5.6f, 1.1f, 7.6f, 9.2f, 1.4f).texOffs(46, 13).addBox(-2.5f, -4.4f, 2.2f, 5.0f, 7.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.6f, 2.3f, -0.06f, 0.0f, 0.0f));
        PartDefinition p5 = p3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-1.7f, -0.8f, -1.4f, 3.4f, 1.8f, 2.9f).texOffs(0, 0).addBox(-3.7f, -6.4f, -3.5f, 7.4f, 6.0f, 7.0f),
                PartPose.offset(0.0f, -5.0f, -0.7f));
        p5.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(85, 22).addBox(-1.9f, -0.9f, -1.8f, 3.8f, 1.6f, 2.2f).texOffs(183, 22).addBox(-1.3f, -0.7f, -3.2f, 2.6f, 1.3f, 1.6f).texOffs(192, 22).addBox(-0.7f, -0.2f, -3.9f, 1.4f, 1.4f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.7f, -3.3f, 0.1f, 0.0f, 0.0f));
        p5.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(97, 22).addBox(-1.5f, 0.0f, -2.6f, 3.0f, 0.9f, 2.9f).texOffs(153, 22).addBox(-1.1f, -0.15f, -2.3f, 2.2f, 0.3f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -1.9f, -3.0f, 0.05f, 0.0f, 0.0f));
        p5.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(109, 22).addBox(-1.2f, -1.1f, -0.7f, 2.4f, 2.2f, 1.6f).texOffs(163, 22).addBox(-1.35f, -1.5f, -0.85f, 2.7f, 0.8f, 1.9f),
                PartPose.offsetAndRotation(-2.1f, -4.2f, -3.3f, 0.0f, 0.2f, 0.0f));
        p5.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(125, 22).addBox(-2.2f, -1.6f, 0.0f, 2.2f, 3.2f, 0.0f),
                PartPose.offsetAndRotation(-3.5f, -1.8f, 0.4f, 0.0f, 0.5f, 0.0f));
        p5.addOrReplaceChild("hairs_r", CubeListBuilder.create().texOffs(96, 0).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 4.2f, 6.0f),
                PartPose.offsetAndRotation(-3.6f, -5.6f, 0.3f, 0.0f, 0.0f, 0.24f));
        p5.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(117, 22).addBox(-1.2f, -1.1f, -0.7f, 2.4f, 2.2f, 1.6f).texOffs(173, 22).addBox(-1.35f, -1.5f, -0.85f, 2.7f, 0.8f, 1.9f),
                PartPose.offsetAndRotation(2.1f, -4.2f, -3.3f, 0.0f, -0.2f, 0.0f));
        p5.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(130, 22).addBox(0.0f, -1.6f, 0.0f, 2.2f, 3.2f, 0.0f),
                PartPose.offsetAndRotation(3.5f, -1.8f, 0.4f, 0.0f, -0.5f, 0.0f));
        p5.addOrReplaceChild("hairs_l", CubeListBuilder.create().texOffs(110, 0).addBox(-0.5f, 0.0f, -2.9f, 1.0f, 4.2f, 6.0f),
                PartPose.offsetAndRotation(3.6f, -5.6f, 0.3f, 0.0f, 0.0f, -0.24f));
        p5.addOrReplaceChild("dish", CubeListBuilder.create().texOffs(20, 13).addBox(-3.2f, -0.9f, -3.2f, 6.4f, 1.1f, 6.4f).texOffs(152, 13).addBox(-2.6f, -1.15f, -2.6f, 5.2f, 0.5f, 5.2f),
                PartPose.offset(0.0f, -6.4f, 0.0f));
        p5.addOrReplaceChild("mop", CubeListBuilder.create().texOffs(124, 0).addBox(-4.1f, -0.9f, -3.9f, 8.2f, 1.5f, 7.8f).texOffs(135, 22).addBox(-3.9f, 0.4f, -4.05f, 7.8f, 1.5f, 1.0f),
                PartPose.offset(0.0f, -5.8f, 0.0f));
        p5.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(173, 13).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 4.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.3f, 3.4f, 0.2f, 0.0f, 0.0f));
        PartDefinition p17 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(228, 0).addBox(-1.35f, -0.6f, -1.45f, 2.7f, 5.8f, 2.9f),
                PartPose.offset(-2.1f, 0.6f, 0.0f));
        PartDefinition p18 = p17.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(58, 13).addBox(-1.2f, -0.4f, -1.3f, 2.4f, 4.7f, 2.6f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p19 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(240, 0).addBox(-1.35f, -0.6f, -1.45f, 2.7f, 5.8f, 2.9f),
                PartPose.offset(2.1f, 0.6f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(68, 13).addBox(-1.2f, -0.4f, -1.3f, 2.4f, 4.7f, 2.6f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p21 = p18.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(13, 22).addBox(-1.3f, -0.6f, -1.4f, 2.6f, 2.2f, 2.8f).texOffs(207, 13).addBox(-1.7f, 0.8f, -3.4f, 3.4f, 0.75f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p21.addOrReplaceChild("web_r", CubeListBuilder.create().texOffs(53, 22).addBox(-2.3f, 0.0f, -2.2f, 4.6f, 0.15f, 3.0f),
                PartPose.offset(0.0f, 1.35f, -3.0f));
        p21.addOrReplaceChild("c_f0r", CubeListBuilder.create().texOffs(197, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(-1.35f, 1.1f, -4.4f, 0.15f, 0.2f, 0.0f));
        p21.addOrReplaceChild("c_f1r", CubeListBuilder.create().texOffs(202, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -4.4f, 0.15f, -0.0f, 0.0f));
        p21.addOrReplaceChild("c_f2r", CubeListBuilder.create().texOffs(207, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(1.35f, 1.1f, -4.4f, 0.15f, -0.2f, 0.0f));
        PartDefinition p26 = p3.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 13).addBox(-1.15f, -1.2f, -1.25f, 2.3f, 6.2f, 2.5f),
                PartPose.offset(-4.5f, -4.0f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(78, 13).addBox(-1.0f, -0.3f, -1.1f, 2.0f, 5.6f, 2.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p27.addOrReplaceChild("finr_r", CubeListBuilder.create().texOffs(144, 13).addBox(0.0f, -2.2f, 0.0f, 0.0f, 4.4f, 2.0f),
                PartPose.offset(0.0f, 2.4f, 1.0f));
        PartDefinition p29 = p27.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(35, 22).addBox(-0.8f, 0.0f, -1.4f, 1.6f, 1.8f, 2.8f).texOffs(191, 13).addBox(-0.15f, 1.4f, -1.7f, 0.3f, 2.0f, 3.4f),
                PartPose.offset(0.0f, 5.1f, 0.0f));
        PartDefinition p30 = p29.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(227, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -1.275f, -0.24f, 0.0f, -0.1f));
        p30.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(254, 22).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p32 = p29.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(230, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -0.425f, -0.08f, 0.0f, -0.1f));
        p32.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(0, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p34 = p29.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(233, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.425f, 0.08f, 0.0f, -0.1f));
        p34.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(2, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p36 = p29.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(236, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 1.275f, 0.24f, 0.0f, -0.1f));
        p36.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(4, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, -0.2f));
        PartDefinition p38 = p20.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(24, 22).addBox(-1.3f, -0.6f, -1.4f, 2.6f, 2.2f, 2.8f).texOffs(222, 13).addBox(-1.7f, 0.8f, -3.4f, 3.4f, 0.75f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p38.addOrReplaceChild("web_l", CubeListBuilder.create().texOffs(69, 22).addBox(-2.3f, 0.0f, -2.2f, 4.6f, 0.15f, 3.0f),
                PartPose.offset(0.0f, 1.35f, -3.0f));
        p38.addOrReplaceChild("c_f0l", CubeListBuilder.create().texOffs(212, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(-1.35f, 1.1f, -4.4f, 0.15f, 0.2f, 0.0f));
        p38.addOrReplaceChild("c_f1l", CubeListBuilder.create().texOffs(217, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -4.4f, 0.15f, -0.0f, 0.0f));
        p38.addOrReplaceChild("c_f2l", CubeListBuilder.create().texOffs(222, 22).addBox(-0.3f, -0.3f, -1.3f, 0.6f, 0.6f, 1.5f),
                PartPose.offsetAndRotation(1.35f, 1.1f, -4.4f, 0.15f, -0.2f, 0.0f));
        PartDefinition p43 = p3.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(10, 13).addBox(-1.15f, -1.2f, -1.25f, 2.3f, 6.2f, 2.5f),
                PartPose.offset(4.5f, -4.0f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(87, 13).addBox(-1.0f, -0.3f, -1.1f, 2.0f, 5.6f, 2.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        p44.addOrReplaceChild("finr_l", CubeListBuilder.create().texOffs(148, 13).addBox(0.0f, -2.2f, 0.0f, 0.0f, 4.4f, 2.0f),
                PartPose.offset(0.0f, 2.4f, 1.0f));
        PartDefinition p46 = p44.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(44, 22).addBox(-0.8f, 0.0f, -1.4f, 1.6f, 1.8f, 2.8f).texOffs(199, 13).addBox(-0.15f, 1.4f, -1.7f, 0.3f, 2.0f, 3.4f),
                PartPose.offset(0.0f, 5.1f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(239, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -1.275f, -0.24f, 0.0f, 0.1f));
        p47.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(6, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p49 = p46.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(242, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, -0.425f, -0.08f, 0.0f, 0.1f));
        p49.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(8, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p51 = p46.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(245, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.425f, 0.08f, 0.0f, 0.1f));
        p51.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(10, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition p53 = p46.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(248, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 1.275f, 0.24f, 0.0f, 0.1f));
        p53.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(12, 27).addBox(-0.25f, 0.0f, -0.25f, 0.5f, 1.1f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.6f, 0.0f, 0.0f, 0.0f, 0.2f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
