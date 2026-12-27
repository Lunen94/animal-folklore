package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** son_gaksi (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class SonGaksiGeo {
    private SonGaksiGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;git_r=hips/waist/chest/git_r;git_l=hips/waist/chest/git_l;rib0=hips/waist/chest/rib0;rib1=hips/waist/chest/rib0/rib1;head=hips/waist/chest/head;scalp=hips/waist/chest/head/scalp;lockr0=hips/waist/chest/head/lockr0;lockr1=hips/waist/chest/head/lockr0/lockr1;sider0=hips/waist/chest/head/sider0;sider1=hips/waist/chest/head/sider0/sider1;lockl0=hips/waist/chest/head/lockl0;lockl1=hips/waist/chest/head/lockl0/lockl1;sidel0=hips/waist/chest/head/sidel0;sidel1=hips/waist/chest/head/sidel0/sidel1;hairb0=hips/waist/chest/head/hairb0;hairb1=hips/waist/chest/head/hairb0/hairb1;hairb2=hips/waist/chest/head/hairb0/hairb1/hairb2;hairb3=hips/waist/chest/head/hairb0/hairb1/hairb2/hairb3;braid0=hips/waist/chest/head/braid0;braid1=hips/waist/chest/head/braid0/braid1;braid2=hips/waist/chest/head/braid0/braid1/braid2;braid3=hips/waist/chest/head/braid0/braid1/braid2/braid3;braid4=hips/waist/chest/head/braid0/braid1/braid2/braid3/braid4;skirtf0=hips/skirtf0;skirtf1=hips/skirtf0/skirtf1;skirtb0=hips/skirtb0;skirtb1=hips/skirtb0/skirtb1;skirtr0=hips/skirtr0;skirtr1=hips/skirtr0/skirtr1;skirtl0=hips/skirtl0;skirtl1=hips/skirtl0/skirtl1;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;right_foot=hips/right_leg/right_shin/right_foot;left_foot=hips/left_leg/left_shin/left_foot;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;sleeve_r=hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;sleeve_l=hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=hips/waist/chest/left_arm/left_fore/left_hand";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(53, 15).addBox(-3.5f, -1.6f, -2.1f, 7.0f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(5, 15).addBox(-3.4f, -4.2f, -1.95f, 6.8f, 4.8f, 3.9f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(104, 0).addBox(-3.9f, -6.0f, -2.15f, 7.8f, 6.4f, 4.3f).texOffs(72, 25).addBox(-2.0f, -4.4f, -2.45f, 4.0f, 4.4f, 0.5f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p2.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(0, 25).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.35f, 0.0f, 0.0f, -0.42f));
        p2.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(4, 25).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.35f, 0.0f, 0.0f, 0.42f));
        PartDefinition p5 = p2.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(56, 25).addBox(-0.55f, 0.0f, -0.15f, 1.1f, 5.0f, 0.3f),
                PartPose.offsetAndRotation(0.9f, -1.4f, -2.6f, -0.05f, 0.0f, 0.1f));
        p5.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(59, 25).addBox(-0.55f, 0.0f, -0.13f, 1.1f, 5.2f, 0.26f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(62, 25).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(0, 0).addBox(-3.5f, -8.0f, -3.3f, 7.0f, 8.0f, 6.6f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p7.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(152, 0).addBox(-3.85f, -0.6f, -3.5f, 7.7f, 1.8f, 7.3f).texOffs(129, 0).addBox(-3.8f, 1.0f, 0.3f, 7.6f, 7.2f, 3.5f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition p9 = p7.addOrReplaceChild("lockr0", CubeListBuilder.create().texOffs(246, 0).addBox(-3.8f, 0.0f, -0.45f, 2.0f, 8.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.45f, -0.04f, 0.0f, 0.0f));
        p9.addOrReplaceChild("lockr1", CubeListBuilder.create().texOffs(248, 15).addBox(-3.65f, 0.0f, -0.4f, 1.7f, 6.0f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p11 = p7.addOrReplaceChild("sider0", CubeListBuilder.create().texOffs(28, 0).addBox(-0.45f, 0.0f, -2.5f, 0.9f, 8.4f, 5.4f),
                PartPose.offsetAndRotation(-3.6f, -7.4f, -0.6f, 0.0f, 0.0f, 0.05f));
        p11.addOrReplaceChild("sider1", CubeListBuilder.create().texOffs(226, 0).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 5.4f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, 0.03f));
        PartDefinition p13 = p7.addOrReplaceChild("lockl0", CubeListBuilder.create().texOffs(0, 15).addBox(2.6f, 0.0f, -0.45f, 1.2f, 8.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.45f, -0.04f, 0.0f, 0.0f));
        p13.addOrReplaceChild("lockl1", CubeListBuilder.create().texOffs(189, 15).addBox(2.75f, 0.0f, -0.4f, 0.9f, 7.0f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p15 = p7.addOrReplaceChild("sidel0", CubeListBuilder.create().texOffs(41, 0).addBox(-0.45f, 0.0f, -2.5f, 0.9f, 8.4f, 5.4f),
                PartPose.offsetAndRotation(3.6f, -7.4f, -0.6f, 0.0f, 0.0f, -0.05f));
        p15.addOrReplaceChild("sidel1", CubeListBuilder.create().texOffs(236, 0).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 5.4f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, -0.03f));
        PartDefinition p17 = p7.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(182, 0).addBox(-3.8f, 0.0f, -0.6f, 7.6f, 8.2f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -7.6f, 3.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p18 = p17.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(112, 15).addBox(-3.55f, 0.0f, -0.6f, 7.1f, 6.7f, 1.2f),
                PartPose.offset(0.0f, 8.0f, 0.0f));
        PartDefinition p19 = p18.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(129, 15).addBox(-3.3f, 0.0f, -0.6f, 6.6f, 6.2f, 1.2f),
                PartPose.offset(0.0f, 6.5f, 0.0f));
        p19.addOrReplaceChild("hairb3", CubeListBuilder.create().texOffs(233, 15).addBox(-3.05f, 0.0f, -0.6f, 6.1f, 5.2f, 1.2f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition p21 = p7.addOrReplaceChild("braid0", CubeListBuilder.create().texOffs(16, 25).addBox(-0.95f, 0.0f, -0.75f, 1.9f, 4.0f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -2.4f, 4.4f, 0.14f, 0.0f, 0.0f));
        PartDefinition p22 = p21.addOrReplaceChild("braid1", CubeListBuilder.create().texOffs(23, 25).addBox(-0.89f, 0.0f, -0.75f, 1.78f, 4.0f, 1.5f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        PartDefinition p23 = p22.addOrReplaceChild("braid2", CubeListBuilder.create().texOffs(30, 25).addBox(-0.83f, 0.0f, -0.75f, 1.66f, 4.0f, 1.5f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        PartDefinition p24 = p23.addOrReplaceChild("braid3", CubeListBuilder.create().texOffs(37, 25).addBox(-0.77f, 0.0f, -0.75f, 1.54f, 4.0f, 1.5f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        p24.addOrReplaceChild("braid4", CubeListBuilder.create().texOffs(131, 25).addBox(-0.9f, -1.0f, -0.9f, 1.8f, 1.1f, 1.8f).texOffs(8, 25).addBox(-1.7f, 0.0f, -0.3f, 3.4f, 5.4f, 0.6f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        PartDefinition p26 = p0.addOrReplaceChild("skirtf0", CubeListBuilder.create().texOffs(76, 15).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 6.8f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, -0.084f, 0.0f, 0.0f));
        p26.addOrReplaceChild("skirtf1", CubeListBuilder.create().texOffs(193, 15).addBox(-4.4f, 0.0f, -0.4f, 8.8f, 6.0f, 0.9f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p28 = p0.addOrReplaceChild("skirtb0", CubeListBuilder.create().texOffs(94, 15).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 6.8f, 0.9f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.14f, 0.0f, 0.0f));
        p28.addOrReplaceChild("skirtb1", CubeListBuilder.create().texOffs(213, 15).addBox(-4.4f, 0.0f, -0.4f, 8.8f, 6.0f, 0.9f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p30 = p0.addOrReplaceChild("skirtr0", CubeListBuilder.create().texOffs(80, 0).addBox(-0.45f, 0.0f, -2.4f, 0.9f, 6.8f, 4.8f),
                PartPose.offsetAndRotation(-3.5f, 0.0f, 0.0f, 0.0f, 0.0f, 0.14f));
        p30.addOrReplaceChild("skirtr1", CubeListBuilder.create().texOffs(54, 0).addBox(-0.4f, 0.0f, -2.8f, 0.8f, 6.0f, 5.6f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p32 = p0.addOrReplaceChild("skirtl0", CubeListBuilder.create().texOffs(92, 0).addBox(-0.45f, 0.0f, -2.4f, 0.9f, 6.8f, 4.8f),
                PartPose.offsetAndRotation(3.5f, 0.0f, 0.0f, 0.0f, 0.0f, -0.14f));
        p32.addOrReplaceChild("skirtl1", CubeListBuilder.create().texOffs(67, 0).addBox(-0.4f, 0.0f, -2.8f, 0.8f, 6.0f, 5.6f),
                PartPose.offset(0.0f, 6.6f, 0.0f));
        PartDefinition p34 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(44, 25).addBox(-0.7f, -0.6f, -0.8f, 1.4f, 4.0f, 1.6f),
                PartPose.offset(-1.3f, 0.4f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(95, 25).addBox(-0.55f, -0.4f, -0.65f, 1.1f, 3.1f, 1.3f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        PartDefinition p36 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, 25).addBox(-0.7f, -0.6f, -0.8f, 1.4f, 4.0f, 1.6f),
                PartPose.offset(1.3f, 0.4f, 0.0f));
        PartDefinition p37 = p36.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(100, 25).addBox(-0.55f, -0.4f, -0.65f, 1.1f, 3.1f, 1.3f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        p35.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(119, 25).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.0f, 1.4f).texOffs(105, 25).addBox(-0.65f, 0.5f, -3.0f, 1.3f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        p37.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(125, 25).addBox(-0.6f, -0.4f, -0.65f, 1.2f, 2.0f, 1.4f).texOffs(112, 25).addBox(-0.65f, 0.5f, -3.0f, 1.3f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 2.4f, 0.0f));
        PartDefinition p40 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(200, 0).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(-4.6f, -4.8f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(175, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(145, 15).addBox(-1.75f, -0.5f, -1.8f, 3.5f, 4.4f, 3.6f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p41.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(27, 15).addBox(-1.7f, 0.0f, -0.9f, 3.4f, 5.6f, 2.9f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p43 = p41.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(81, 25).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p44 = p43.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(139, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, -0.06f));
        p44.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(163, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p46 = p43.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(142, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, -0.06f));
        p46.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(165, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p48 = p43.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(145, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, -0.06f));
        p48.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(167, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p50 = p43.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(148, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, -0.06f));
        p50.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(169, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p52 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(213, 0).addBox(-1.5f, -1.3f, -1.6f, 3.0f, 6.6f, 3.2f),
                PartPose.offset(4.6f, -4.8f, 0.0f));
        PartDefinition p53 = p52.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(182, 15).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(160, 15).addBox(-1.75f, -0.5f, -1.8f, 3.5f, 4.4f, 3.6f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p53.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(40, 15).addBox(-1.7f, 0.0f, -0.9f, 3.4f, 5.6f, 2.9f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p55 = p53.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(88, 25).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p56 = p55.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(151, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, 0.06f));
        p56.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(171, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p58 = p55.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(154, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, 0.06f));
        p58.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(173, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p60 = p55.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(157, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, 0.06f));
        p60.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(175, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p62 = p55.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(160, 25).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, 0.06f));
        p62.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(177, 25).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 2.4f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
