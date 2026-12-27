package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** gumiho (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GumihoGeo {
    private GumihoGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "human=human;fox=fox;hips=human/hips;waist=human/hips/waist;chest=human/hips/waist/chest;git_r=human/hips/waist/chest/git_r;git_l=human/hips/waist/chest/git_l;rib0=human/hips/waist/chest/rib0;rib1=human/hips/waist/chest/rib0/rib1;head=human/hips/waist/chest/head;scalp=human/hips/waist/chest/head/scalp;lockr0=human/hips/waist/chest/head/lockr0;lockr1=human/hips/waist/chest/head/lockr0/lockr1;sider0=human/hips/waist/chest/head/sider0;sider1=human/hips/waist/chest/head/sider0/sider1;lockl0=human/hips/waist/chest/head/lockl0;lockl1=human/hips/waist/chest/head/lockl0/lockl1;sidel0=human/hips/waist/chest/head/sidel0;sidel1=human/hips/waist/chest/head/sidel0/sidel1;hairb0=human/hips/waist/chest/head/hairb0;hairb1=human/hips/waist/chest/head/hairb0/hairb1;hairb2=human/hips/waist/chest/head/hairb0/hairb1/hairb2;crown=human/hips/waist/chest/head/crown;drop_r=human/hips/waist/chest/head/crown/drop_r;drop_l=human/hips/waist/chest/head/crown/drop_l;braid0=human/hips/waist/chest/head/braid0;braid1=human/hips/waist/chest/head/braid0/braid1;braid2=human/hips/waist/chest/head/braid0/braid1/braid2;braid3=human/hips/waist/chest/head/braid0/braid1/braid2/braid3;braid4=human/hips/waist/chest/head/braid0/braid1/braid2/braid3/braid4;skirtf0=human/hips/skirtf0;skirtf1=human/hips/skirtf0/skirtf1;skirtb0=human/hips/skirtb0;skirtb1=human/hips/skirtb0/skirtb1;skirtr0=human/hips/skirtr0;skirtr1=human/hips/skirtr0/skirtr1;skirtl0=human/hips/skirtl0;skirtl1=human/hips/skirtl0/skirtl1;right_leg=human/hips/right_leg;right_shin=human/hips/right_leg/right_shin;left_leg=human/hips/left_leg;left_shin=human/hips/left_leg/left_shin;right_foot=human/hips/right_leg/right_shin/right_foot;left_foot=human/hips/left_leg/left_shin/left_foot;right_arm=human/hips/waist/chest/right_arm;right_fore=human/hips/waist/chest/right_arm/right_fore;sleeve_r=human/hips/waist/chest/right_arm/right_fore/sleeve_r;right_hand=human/hips/waist/chest/right_arm/right_fore/right_hand;left_arm=human/hips/waist/chest/left_arm;left_fore=human/hips/waist/chest/left_arm/left_fore;sleeve_l=human/hips/waist/chest/left_arm/left_fore/sleeve_l;left_hand=human/hips/waist/chest/left_arm/left_fore/left_hand;f_body=fox/f_body;f_ruff=fox/f_body/f_ruff;f_neck=fox/f_body/f_neck;f_head=fox/f_body/f_neck/f_head;f_jaw=fox/f_body/f_neck/f_head/f_jaw;f_ear_r=fox/f_body/f_neck/f_head/f_ear_r;f_eye_r=fox/f_body/f_neck/f_head/f_eye_r;f_cheek_r=fox/f_body/f_neck/f_head/f_cheek_r;f_fang_r=fox/f_body/f_neck/f_head/f_fang_r;f_ear_l=fox/f_body/f_neck/f_head/f_ear_l;f_eye_l=fox/f_body/f_neck/f_head/f_eye_l;f_cheek_l=fox/f_body/f_neck/f_head/f_cheek_l;f_fang_l=fox/f_body/f_neck/f_head/f_fang_l;f_leg0=fox/f_leg0;f_low0=fox/f_leg0/f_low0;f_foot0=fox/f_leg0/f_low0/f_foot0;f_leg1=fox/f_leg1;f_low1=fox/f_leg1/f_low1;f_foot1=fox/f_leg1/f_low1/f_foot1;f_leg2=fox/f_leg2;f_low2=fox/f_leg2/f_low2;f_foot2=fox/f_leg2/f_low2/f_foot2;f_leg3=fox/f_leg3;f_low3=fox/f_leg3/f_low3;f_foot3=fox/f_leg3/f_low3/f_foot3;nt0_0=fox/f_body/nt0_0;nt0_1=fox/f_body/nt0_0/nt0_1;nt0_2=fox/f_body/nt0_0/nt0_1/nt0_2;nt0_3=fox/f_body/nt0_0/nt0_1/nt0_2/nt0_3;nf0=fox/f_body/nt0_0/nt0_1/nt0_2/nt0_3/nf0;nt1_0=fox/f_body/nt1_0;nt1_1=fox/f_body/nt1_0/nt1_1;nt1_2=fox/f_body/nt1_0/nt1_1/nt1_2;nt1_3=fox/f_body/nt1_0/nt1_1/nt1_2/nt1_3;nf1=fox/f_body/nt1_0/nt1_1/nt1_2/nt1_3/nf1;nt2_0=fox/f_body/nt2_0;nt2_1=fox/f_body/nt2_0/nt2_1;nt2_2=fox/f_body/nt2_0/nt2_1/nt2_2;nt2_3=fox/f_body/nt2_0/nt2_1/nt2_2/nt2_3;nf2=fox/f_body/nt2_0/nt2_1/nt2_2/nt2_3/nf2;nt3_0=fox/f_body/nt3_0;nt3_1=fox/f_body/nt3_0/nt3_1;nt3_2=fox/f_body/nt3_0/nt3_1/nt3_2;nt3_3=fox/f_body/nt3_0/nt3_1/nt3_2/nt3_3;nf3=fox/f_body/nt3_0/nt3_1/nt3_2/nt3_3/nf3;nt4_0=fox/f_body/nt4_0;nt4_1=fox/f_body/nt4_0/nt4_1;nt4_2=fox/f_body/nt4_0/nt4_1/nt4_2;nt4_3=fox/f_body/nt4_0/nt4_1/nt4_2/nt4_3;nf4=fox/f_body/nt4_0/nt4_1/nt4_2/nt4_3/nf4;nt5_0=fox/f_body/nt5_0;nt5_1=fox/f_body/nt5_0/nt5_1;nt5_2=fox/f_body/nt5_0/nt5_1/nt5_2;nt5_3=fox/f_body/nt5_0/nt5_1/nt5_2/nt5_3;nf5=fox/f_body/nt5_0/nt5_1/nt5_2/nt5_3/nf5;nt6_0=fox/f_body/nt6_0;nt6_1=fox/f_body/nt6_0/nt6_1;nt6_2=fox/f_body/nt6_0/nt6_1/nt6_2;nt6_3=fox/f_body/nt6_0/nt6_1/nt6_2/nt6_3;nf6=fox/f_body/nt6_0/nt6_1/nt6_2/nt6_3/nf6;nt7_0=fox/f_body/nt7_0;nt7_1=fox/f_body/nt7_0/nt7_1;nt7_2=fox/f_body/nt7_0/nt7_1/nt7_2;nt7_3=fox/f_body/nt7_0/nt7_1/nt7_2/nt7_3;nf7=fox/f_body/nt7_0/nt7_1/nt7_2/nt7_3/nf7;nt8_0=fox/f_body/nt8_0;nt8_1=fox/f_body/nt8_0/nt8_1;nt8_2=fox/f_body/nt8_0/nt8_1/nt8_2;nt8_3=fox/f_body/nt8_0/nt8_1/nt8_2/nt8_3;nf8=fox/f_body/nt8_0/nt8_1/nt8_2/nt8_3/nf8";

    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}. */
    public static final float[] RIG = {1.7f, -0.3f, 2.6f, 1.0f};

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("human", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p1 = root.addOrReplaceChild("fox", CubeListBuilder.create(),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p2 = p0.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(227, 15).addBox(-3.2f, -1.6f, -2.1f, 6.4f, 3.0f, 4.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(152, 15).addBox(-3.1f, -4.2f, -1.95f, 6.2f, 4.8f, 3.9f).texOffs(183, 33).addBox(-3.7f, -4.4f, -2.3f, 7.4f, 2.2f, 4.6f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p4 = p3.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(166, 0).addBox(-3.6f, -6.0f, -2.15f, 7.2f, 6.4f, 4.3f),
                PartPose.offset(0.0f, -3.8f, 0.0f));
        p4.addOrReplaceChild("git_r", CubeListBuilder.create().texOffs(188, 41).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(-1.4f, -4.0f, -2.35f, 0.0f, 0.0f, -0.42f));
        p4.addOrReplaceChild("git_l", CubeListBuilder.create().texOffs(192, 41).addBox(-0.6f, -2.6f, -0.2f, 1.2f, 6.0f, 0.5f),
                PartPose.offsetAndRotation(1.4f, -4.0f, -2.35f, 0.0f, 0.0f, 0.42f));
        PartDefinition p7 = p4.addOrReplaceChild("rib0", CubeListBuilder.create().texOffs(48, 48).addBox(-0.55f, 0.0f, -0.15f, 1.1f, 5.0f, 0.3f),
                PartPose.offsetAndRotation(0.9f, -1.4f, -2.6f, -0.05f, 0.0f, 0.1f));
        p7.addOrReplaceChild("rib1", CubeListBuilder.create().texOffs(51, 48).addBox(-0.55f, 0.0f, -0.13f, 1.1f, 5.2f, 0.26f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p9 = p4.addOrReplaceChild("head", CubeListBuilder.create().texOffs(121, 48).addBox(-1.3f, -0.8f, -1.2f, 2.6f, 2.0f, 2.4f).texOffs(0, 0).addBox(-3.5f, -8.0f, -3.3f, 7.0f, 8.0f, 6.6f),
                PartPose.offset(0.0f, -5.8f, -0.4f));
        p9.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(0, 15).addBox(-3.85f, -0.6f, -3.5f, 7.7f, 1.8f, 7.3f).texOffs(189, 0).addBox(-3.8f, 1.0f, 0.3f, 7.6f, 7.2f, 3.5f),
                PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition p11 = p9.addOrReplaceChild("lockr0", CubeListBuilder.create().texOffs(133, 41).addBox(-3.8f, 0.0f, -0.45f, 1.5f, 5.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.45f, -0.04f, 0.0f, 0.0f));
        p11.addOrReplaceChild("lockr1", CubeListBuilder.create().texOffs(230, 48).addBox(-3.65f, 0.0f, -0.4f, 1.2f, 3.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p13 = p9.addOrReplaceChild("sider0", CubeListBuilder.create().texOffs(28, 0).addBox(-0.45f, 0.0f, -2.5f, 0.9f, 8.4f, 5.4f),
                PartPose.offsetAndRotation(-3.6f, -7.4f, -0.6f, 0.0f, 0.0f, 0.05f));
        p13.addOrReplaceChild("sider1", CubeListBuilder.create().texOffs(132, 15).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 5.4f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, 0.03f));
        PartDefinition p15 = p9.addOrReplaceChild("lockl0", CubeListBuilder.create().texOffs(138, 41).addBox(2.3f, 0.0f, -0.45f, 1.5f, 5.2f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -7.8f, -3.45f, -0.04f, 0.0f, 0.0f));
        p15.addOrReplaceChild("lockl1", CubeListBuilder.create().texOffs(234, 48).addBox(2.45f, 0.0f, -0.4f, 1.2f, 3.4f, 0.8f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.05f, 0.0f, 0.0f));
        PartDefinition p17 = p9.addOrReplaceChild("sidel0", CubeListBuilder.create().texOffs(41, 0).addBox(-0.45f, 0.0f, -2.5f, 0.9f, 8.4f, 5.4f),
                PartPose.offsetAndRotation(3.6f, -7.4f, -0.6f, 0.0f, 0.0f, -0.05f));
        p17.addOrReplaceChild("sidel1", CubeListBuilder.create().texOffs(142, 15).addBox(-0.4f, 0.0f, -1.9f, 0.8f, 5.4f, 4.2f),
                PartPose.offsetAndRotation(0.0f, 8.2f, 0.2f, 0.0f, 0.0f, -0.03f));
        PartDefinition p19 = p9.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(68, 15).addBox(-3.8f, 0.0f, -0.6f, 7.6f, 8.2f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -7.6f, 3.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p20 = p19.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(0, 41).addBox(-3.55f, 0.0f, -0.6f, 7.1f, 5.2f, 1.2f),
                PartPose.offset(0.0f, 8.0f, 0.0f));
        p20.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(17, 41).addBox(-3.3f, 0.0f, -0.6f, 6.6f, 5.2f, 1.2f),
                PartPose.offset(0.0f, 5.0f, 0.0f));
        PartDefinition p22 = p9.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(240, 41).addBox(-1.6f, -2.2f, -1.4f, 3.2f, 2.4f, 3.0f).texOffs(176, 54).addBox(-3.2f, -1.4f, 0.1f, 6.4f, 0.5f, 0.5f),
                PartPose.offset(0.0f, -8.2f, 0.6f));
        p22.addOrReplaceChild("drop_r", CubeListBuilder.create().texOffs(144, 54).addBox(-0.35f, -0.5f, -0.35f, 0.7f, 0.9f, 0.7f).texOffs(77, 54).addBox(-0.14f, 0.4f, -0.14f, 0.28f, 2.6f, 0.28f).texOffs(147, 54).addBox(-0.3f, 2.8f, -0.3f, 0.6f, 0.7f, 0.6f),
                PartPose.offset(-3.1f, -1.1f, 0.3f));
        p22.addOrReplaceChild("drop_l", CubeListBuilder.create().texOffs(150, 54).addBox(-0.35f, -0.5f, -0.35f, 0.7f, 0.9f, 0.7f).texOffs(79, 54).addBox(-0.14f, 0.4f, -0.14f, 0.28f, 2.6f, 0.28f).texOffs(153, 54).addBox(-0.3f, 2.8f, -0.3f, 0.6f, 0.7f, 0.6f),
                PartPose.offset(3.1f, -1.1f, 0.3f));
        PartDefinition p25 = p9.addOrReplaceChild("braid0", CubeListBuilder.create().texOffs(13, 48).addBox(-0.95f, 0.0f, -0.75f, 1.9f, 3.6f, 1.5f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 4.3f, 0.14f, 0.0f, 0.0f));
        PartDefinition p26 = p25.addOrReplaceChild("braid1", CubeListBuilder.create().texOffs(20, 48).addBox(-0.89f, 0.0f, -0.75f, 1.78f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("braid2", CubeListBuilder.create().texOffs(27, 48).addBox(-0.83f, 0.0f, -0.75f, 1.66f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("braid3", CubeListBuilder.create().texOffs(34, 48).addBox(-0.77f, 0.0f, -0.75f, 1.54f, 3.6f, 1.5f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        p28.addOrReplaceChild("braid4", CubeListBuilder.create().texOffs(12, 54).addBox(-0.9f, -1.0f, -0.9f, 1.8f, 1.1f, 1.8f).texOffs(41, 48).addBox(-1.4f, 0.0f, -0.3f, 2.8f, 5.4f, 0.6f),
                PartPose.offset(0.0f, 3.4f, 0.0f));
        PartDefinition p30 = p2.addOrReplaceChild("skirtf0", CubeListBuilder.create().texOffs(0, 25).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 6.6f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.6f, -2.4f, -0.096f, 0.0f, 0.0f));
        p30.addOrReplaceChild("skirtf1", CubeListBuilder.create().texOffs(207, 33).addBox(-4.4f, 0.0f, -0.4f, 8.8f, 5.4f, 0.9f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p32 = p2.addOrReplaceChild("skirtb0", CubeListBuilder.create().texOffs(18, 25).addBox(-3.9f, 0.0f, -0.4f, 7.8f, 6.6f, 0.9f),
                PartPose.offsetAndRotation(0.0f, -1.6f, 2.4f, 0.16f, 0.0f, 0.0f));
        p32.addOrReplaceChild("skirtb1", CubeListBuilder.create().texOffs(227, 33).addBox(-4.4f, 0.0f, -0.4f, 8.8f, 5.4f, 0.9f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p34 = p2.addOrReplaceChild("skirtr0", CubeListBuilder.create().texOffs(78, 0).addBox(-0.45f, 0.0f, -2.8f, 0.9f, 6.6f, 5.6f),
                PartPose.offsetAndRotation(-3.5f, -1.6f, 0.0f, 0.0f, 0.0f, 0.16f));
        p34.addOrReplaceChild("skirtr1", CubeListBuilder.create().texOffs(136, 0).addBox(-0.4f, 0.0f, -3.2f, 0.8f, 5.4f, 6.4f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p36 = p2.addOrReplaceChild("skirtl0", CubeListBuilder.create().texOffs(91, 0).addBox(-0.45f, 0.0f, -2.8f, 0.9f, 6.6f, 5.6f),
                PartPose.offsetAndRotation(3.5f, -1.6f, 0.0f, 0.0f, 0.0f, -0.16f));
        p36.addOrReplaceChild("skirtl1", CubeListBuilder.create().texOffs(151, 0).addBox(-0.4f, 0.0f, -3.2f, 0.8f, 5.4f, 6.4f),
                PartPose.offset(0.0f, 6.4f, 0.0f));
        PartDefinition p38 = p2.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(209, 15).addBox(-1.0f, -0.6f, -1.1f, 2.0f, 6.4f, 2.2f),
                PartPose.offset(-1.5f, 0.4f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(125, 33).addBox(-0.85f, -0.4f, -0.95f, 1.7f, 5.3f, 1.9f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p40 = p2.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(218, 15).addBox(-1.0f, -0.6f, -1.1f, 2.0f, 6.4f, 2.2f),
                PartPose.offset(1.5f, 0.4f, 0.0f));
        PartDefinition p41 = p40.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(133, 33).addBox(-0.85f, -0.4f, -0.95f, 1.7f, 5.3f, 1.9f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p39.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(141, 48).addBox(-0.95f, -0.4f, -1.0f, 1.9f, 2.0f, 2.1f).texOffs(238, 48).addBox(-1.0f, 0.5f, -3.0f, 2.0f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p41.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(149, 48).addBox(-0.95f, -0.4f, -1.0f, 1.9f, 2.0f, 2.1f).texOffs(247, 48).addBox(-1.0f, 0.5f, -3.0f, 2.0f, 1.1f, 2.2f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p44 = p4.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(86, 15).addBox(-1.425f, -1.3f, -1.525f, 2.85f, 6.6f, 3.05f),
                PartPose.offset(-4.3f, -4.8f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(141, 33).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(36, 25).addBox(-1.675f, -0.5f, -1.725f, 3.35f, 4.4f, 3.45f).texOffs(196, 41).addBox(-1.825f, 3.1f, -1.875f, 3.65f, 1.4f, 3.75f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p45.addOrReplaceChild("sleeve_r", CubeListBuilder.create().texOffs(64, 25).addBox(-1.625f, 0.0f, -0.9f, 3.25f, 4.4f, 2.755f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p47 = p45.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(157, 48).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p48 = p47.addOrReplaceChild("fing0r", CubeListBuilder.create().texOffs(50, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, -0.06f));
        p48.addOrReplaceChild("c_h0r", CubeListBuilder.create().texOffs(156, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p50 = p47.addOrReplaceChild("fing1r", CubeListBuilder.create().texOffs(53, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, -0.06f));
        p50.addOrReplaceChild("c_h1r", CubeListBuilder.create().texOffs(158, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p52 = p47.addOrReplaceChild("fing2r", CubeListBuilder.create().texOffs(56, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, -0.06f));
        p52.addOrReplaceChild("c_h2r", CubeListBuilder.create().texOffs(160, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p54 = p47.addOrReplaceChild("fing3r", CubeListBuilder.create().texOffs(59, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, -0.06f));
        p54.addOrReplaceChild("c_h3r", CubeListBuilder.create().texOffs(162, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, -0.12f));
        PartDefinition p56 = p4.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(98, 15).addBox(-1.425f, -1.3f, -1.525f, 2.85f, 6.6f, 3.05f),
                PartPose.offset(4.3f, -4.8f, 0.0f));
        PartDefinition p57 = p56.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(148, 33).addBox(-0.8f, 0.0f, -0.85f, 1.6f, 6.0f, 1.7f).texOffs(50, 25).addBox(-1.675f, -0.5f, -1.725f, 3.35f, 4.4f, 3.45f).texOffs(211, 41).addBox(-1.825f, 3.1f, -1.875f, 3.65f, 1.4f, 3.75f),
                PartPose.offset(0.0f, 4.9f, 0.0f));
        p57.addOrReplaceChild("sleeve_l", CubeListBuilder.create().texOffs(77, 25).addBox(-1.625f, 0.0f, -0.9f, 3.25f, 4.4f, 2.755f),
                PartPose.offset(0.0f, 2.7f, 0.5f));
        PartDefinition p59 = p57.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(164, 48).addBox(-0.6f, 0.0f, -1.1f, 1.2f, 1.9f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p60 = p59.addOrReplaceChild("fing0l", CubeListBuilder.create().texOffs(62, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.87f, -0.135f, 0.0f, 0.06f));
        p60.addOrReplaceChild("c_h0l", CubeListBuilder.create().texOffs(164, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p62 = p59.addOrReplaceChild("fing1l", CubeListBuilder.create().texOffs(65, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, -0.29f, -0.045f, 0.0f, 0.06f));
        p62.addOrReplaceChild("c_h1l", CubeListBuilder.create().texOffs(166, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p64 = p59.addOrReplaceChild("fing2l", CubeListBuilder.create().texOffs(68, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.29f, 0.045f, 0.0f, 0.06f));
        p64.addOrReplaceChild("c_h2l", CubeListBuilder.create().texOffs(168, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p66 = p59.addOrReplaceChild("fing3l", CubeListBuilder.create().texOffs(71, 54).addBox(-0.27f, 0.0f, -0.26f, 0.54f, 1.7f, 0.52f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.87f, 0.135f, 0.0f, 0.06f));
        p66.addOrReplaceChild("c_h3l", CubeListBuilder.create().texOffs(170, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.0f, 0.4f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 0.0f, 0.0f, 0.0f, 0.12f));
        PartDefinition p68 = p1.addOrReplaceChild("f_body", CubeListBuilder.create().texOffs(54, 0).addBox(-3.0f, -3.8f, -6.2f, 6.0f, 7.0f, 5.6f).texOffs(212, 0).addBox(-2.6f, -3.2f, -1.0f, 5.2f, 5.6f, 4.6f).texOffs(30, 15).addBox(-2.8f, -3.4f, 3.0f, 5.6f, 6.0f, 3.8f),
                PartPose.offset(0.0f, 12.6f, 1.0f));
        p68.addOrReplaceChild("f_ruff", CubeListBuilder.create().texOffs(49, 15).addBox(-3.4f, -3.4f, -1.4f, 6.8f, 7.2f, 2.4f).texOffs(0, 48).addBox(-2.2f, 2.0f, -1.9f, 4.4f, 4.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -5.4f, 0.1f, 0.0f, 0.0f));
        PartDefinition p70 = p68.addOrReplaceChild("f_neck", CubeListBuilder.create().texOffs(192, 15).addBox(-2.0f, -2.4f, -3.2f, 4.0f, 4.8f, 4.2f).texOffs(33, 41).addBox(-2.6f, -1.8f, -2.0f, 5.2f, 5.0f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -1.8f, -5.6f, -0.25f, 0.0f, 0.0f));
        PartDefinition p71 = p70.addOrReplaceChild("f_head", CubeListBuilder.create().texOffs(173, 15).addBox(-2.6f, -2.8f, -3.6f, 5.2f, 4.6f, 4.2f).texOffs(54, 48).addBox(-1.6f, -0.9f, -5.6f, 3.2f, 2.4f, 2.6f).texOffs(131, 48).addBox(-1.0f, -0.6f, -7.8f, 2.0f, 1.8f, 2.6f).texOffs(81, 54).addBox(-0.65f, -0.8f, -8.2f, 1.3f, 1.0f, 0.8f).texOffs(74, 54).addBox(-0.35f, -2.95f, -3.75f, 0.7f, 1.8f, 0.4f),
                PartPose.offsetAndRotation(0.0f, -1.2f, -2.8f, 0.3f, 0.0f, 0.0f));
        p71.addOrReplaceChild("f_jaw", CubeListBuilder.create().texOffs(226, 41).addBox(-0.95f, 0.0f, -4.5f, 1.9f, 0.9f, 5.0f).texOffs(66, 48).addBox(-0.7f, -0.1f, -4.2f, 1.4f, 0.2f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -3.0f, 0.04f, 0.0f, 0.0f));
        p71.addOrReplaceChild("f_ear_r", CubeListBuilder.create().texOffs(171, 48).addBox(-1.15f, -3.0f, -0.4f, 2.3f, 3.4f, 0.9f).texOffs(32, 54).addBox(-0.75f, -4.3f, -0.35f, 1.5f, 1.6f, 0.8f).texOffs(42, 54).addBox(-0.65f, -2.7f, -0.6f, 1.3f, 2.7f, 0.3f),
                PartPose.offsetAndRotation(-1.8f, -2.6f, -0.9f, -0.1f, 0.25f, -0.28f));
        p71.addOrReplaceChild("f_eye_r", CubeListBuilder.create().texOffs(86, 54).addBox(-0.95f, -0.45f, -0.2f, 1.9f, 0.9f, 0.5f).texOffs(190, 54).addBox(-1.2f, -0.8f, -0.25f, 2.6f, 0.4f, 0.5f),
                PartPose.offsetAndRotation(-1.5f, -1.2f, -3.65f, 0.0f, 0.2f, 0.35f));
        p71.addOrReplaceChild("f_cheek_r", CubeListBuilder.create().texOffs(119, 41).addBox(-0.3f, -1.6f, -0.4f, 0.6f, 3.8f, 2.8f),
                PartPose.offsetAndRotation(-2.4f, -0.2f, -1.4f, 0.0f, 0.7f, -0.1f));
        p71.addOrReplaceChild("f_fang_r", CubeListBuilder.create().texOffs(172, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.1f, 0.4f),
                PartPose.offset(-0.75f, 1.1f, -7.3f));
        p71.addOrReplaceChild("f_ear_l", CubeListBuilder.create().texOffs(178, 48).addBox(-1.15f, -3.0f, -0.4f, 2.3f, 3.4f, 0.9f).texOffs(37, 54).addBox(-0.75f, -4.3f, -0.35f, 1.5f, 1.6f, 0.8f).texOffs(46, 54).addBox(-0.65f, -2.7f, -0.6f, 1.3f, 2.7f, 0.3f),
                PartPose.offsetAndRotation(1.8f, -2.6f, -0.9f, -0.1f, -0.25f, 0.28f));
        p71.addOrReplaceChild("f_eye_l", CubeListBuilder.create().texOffs(91, 54).addBox(-0.95f, -0.45f, -0.2f, 1.9f, 0.9f, 0.5f).texOffs(197, 54).addBox(-1.2f, -0.8f, -0.25f, 2.6f, 0.4f, 0.5f),
                PartPose.offsetAndRotation(1.5f, -1.2f, -3.65f, 0.0f, -0.2f, -0.35f));
        p71.addOrReplaceChild("f_cheek_l", CubeListBuilder.create().texOffs(126, 41).addBox(-0.3f, -1.6f, -0.4f, 0.6f, 3.8f, 2.8f),
                PartPose.offsetAndRotation(2.4f, -0.2f, -1.4f, 0.0f, -0.7f, 0.1f));
        p71.addOrReplaceChild("f_fang_l", CubeListBuilder.create().texOffs(174, 54).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 1.1f, 0.4f),
                PartPose.offset(0.75f, 1.1f, -7.3f));
        PartDefinition p81 = p1.addOrReplaceChild("f_leg0", CubeListBuilder.create().texOffs(110, 15).addBox(-1.2f, -2.2f, -1.5f, 2.4f, 7.0f, 3.0f),
                PartPose.offset(-2.1f, 13.2f, -4.4f));
        PartDefinition p82 = p81.addOrReplaceChild("f_low0", CubeListBuilder.create().texOffs(155, 33).addBox(-0.8f, -0.7f, -0.9f, 1.6f, 5.6f, 1.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p83 = p82.addOrReplaceChild("f_foot0", CubeListBuilder.create().texOffs(20, 54).addBox(-0.7f, -0.5f, -0.8f, 1.4f, 1.3f, 1.6f).texOffs(77, 48).addBox(-1.05f, 0.3f, -2.1f, 2.1f, 1.4f, 3.1f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p83.addOrReplaceChild("c_0_0", CubeListBuilder.create().texOffs(96, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(-0.65f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        p83.addOrReplaceChild("c_0_1", CubeListBuilder.create().texOffs(100, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        p83.addOrReplaceChild("c_0_2", CubeListBuilder.create().texOffs(104, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.65f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p87 = p1.addOrReplaceChild("f_leg1", CubeListBuilder.create().texOffs(121, 15).addBox(-1.2f, -2.2f, -1.5f, 2.4f, 7.0f, 3.0f),
                PartPose.offset(2.1f, 13.2f, -4.4f));
        PartDefinition p88 = p87.addOrReplaceChild("f_low1", CubeListBuilder.create().texOffs(162, 33).addBox(-0.8f, -0.7f, -0.9f, 1.6f, 5.6f, 1.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p89 = p88.addOrReplaceChild("f_foot1", CubeListBuilder.create().texOffs(26, 54).addBox(-0.7f, -0.5f, -0.8f, 1.4f, 1.3f, 1.6f).texOffs(88, 48).addBox(-1.05f, 0.3f, -2.1f, 2.1f, 1.4f, 3.1f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p89.addOrReplaceChild("c_1_0", CubeListBuilder.create().texOffs(108, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(-0.65f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        p89.addOrReplaceChild("c_1_1", CubeListBuilder.create().texOffs(112, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        p89.addOrReplaceChild("c_1_2", CubeListBuilder.create().texOffs(116, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.65f, 1.1f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p93 = p1.addOrReplaceChild("f_leg2", CubeListBuilder.create().texOffs(104, 0).addBox(-1.5f, -2.6f, -2.4f, 3.0f, 6.6f, 5.0f),
                PartPose.offset(-2.2f, 13.0f, 5.4f));
        PartDefinition p94 = p93.addOrReplaceChild("f_low2", CubeListBuilder.create().texOffs(169, 33).addBox(-0.8f, -0.7f, -0.9f, 1.6f, 5.6f, 1.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p95 = p94.addOrReplaceChild("f_foot2", CubeListBuilder.create().texOffs(0, 54).addBox(-0.7f, -0.5f, -0.8f, 1.4f, 2.2f, 1.6f).texOffs(99, 48).addBox(-1.05f, 1.2f, -2.1f, 2.1f, 1.4f, 3.1f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p95.addOrReplaceChild("c_2_0", CubeListBuilder.create().texOffs(120, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(-0.65f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        p95.addOrReplaceChild("c_2_1", CubeListBuilder.create().texOffs(124, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        p95.addOrReplaceChild("c_2_2", CubeListBuilder.create().texOffs(128, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.65f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p99 = p1.addOrReplaceChild("f_leg3", CubeListBuilder.create().texOffs(120, 0).addBox(-1.5f, -2.6f, -2.4f, 3.0f, 6.6f, 5.0f),
                PartPose.offset(2.2f, 13.0f, 5.4f));
        PartDefinition p100 = p99.addOrReplaceChild("f_low3", CubeListBuilder.create().texOffs(176, 33).addBox(-0.8f, -0.7f, -0.9f, 1.6f, 5.6f, 1.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p101 = p100.addOrReplaceChild("f_foot3", CubeListBuilder.create().texOffs(6, 54).addBox(-0.7f, -0.5f, -0.8f, 1.4f, 2.2f, 1.6f).texOffs(110, 48).addBox(-1.05f, 1.2f, -2.1f, 2.1f, 1.4f, 3.1f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        p101.addOrReplaceChild("c_3_0", CubeListBuilder.create().texOffs(132, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(-0.65f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        p101.addOrReplaceChild("c_3_1", CubeListBuilder.create().texOffs(136, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        p101.addOrReplaceChild("c_3_2", CubeListBuilder.create().texOffs(140, 54).addBox(-0.2f, -0.2f, -1.1f, 0.4f, 0.5f, 1.3f),
                PartPose.offsetAndRotation(0.65f, 2.0f, -2.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p105 = p68.addOrReplaceChild("nt0_0", CubeListBuilder.create().texOffs(47, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(-1.28f, -2.0f, 6.2f, -0.75f, 0.0f, -1.08f));
        PartDefinition p106 = p105.addOrReplaceChild("nt0_1", CubeListBuilder.create().texOffs(198, 25).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p107 = p106.addOrReplaceChild("nt0_2", CubeListBuilder.create().texOffs(90, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p108 = p107.addOrReplaceChild("nt0_3", CubeListBuilder.create().texOffs(44, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p108.addOrReplaceChild("nf0", CubeListBuilder.create().texOffs(185, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(143, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p110 = p68.addOrReplaceChild("nt1_0", CubeListBuilder.create().texOffs(55, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(-0.96f, -2.0f, 6.2f, -0.7f, 0.0f, -0.81f));
        PartDefinition p111 = p110.addOrReplaceChild("nt1_1", CubeListBuilder.create().texOffs(209, 25).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p112 = p111.addOrReplaceChild("nt1_2", CubeListBuilder.create().texOffs(102, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p113 = p112.addOrReplaceChild("nt1_3", CubeListBuilder.create().texOffs(53, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p113.addOrReplaceChild("nf1", CubeListBuilder.create().texOffs(190, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(148, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p115 = p68.addOrReplaceChild("nt2_0", CubeListBuilder.create().texOffs(63, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(-0.64f, -2.0f, 6.2f, -0.65f, 0.0f, -0.54f));
        PartDefinition p116 = p115.addOrReplaceChild("nt2_1", CubeListBuilder.create().texOffs(220, 25).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p117 = p116.addOrReplaceChild("nt2_2", CubeListBuilder.create().texOffs(114, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p118 = p117.addOrReplaceChild("nt2_3", CubeListBuilder.create().texOffs(62, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p118.addOrReplaceChild("nf2", CubeListBuilder.create().texOffs(195, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(153, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p120 = p68.addOrReplaceChild("nt3_0", CubeListBuilder.create().texOffs(71, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(-0.32f, -2.0f, 6.2f, -0.6f, 0.0f, -0.27f));
        PartDefinition p121 = p120.addOrReplaceChild("nt3_1", CubeListBuilder.create().texOffs(231, 25).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p122 = p121.addOrReplaceChild("nt3_2", CubeListBuilder.create().texOffs(126, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p123 = p122.addOrReplaceChild("nt3_3", CubeListBuilder.create().texOffs(71, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p123.addOrReplaceChild("nf3", CubeListBuilder.create().texOffs(200, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(158, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p125 = p68.addOrReplaceChild("nt4_0", CubeListBuilder.create().texOffs(79, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 6.2f, -0.55f, 0.0f, 0.0f));
        PartDefinition p126 = p125.addOrReplaceChild("nt4_1", CubeListBuilder.create().texOffs(242, 25).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p127 = p126.addOrReplaceChild("nt4_2", CubeListBuilder.create().texOffs(138, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p128 = p127.addOrReplaceChild("nt4_3", CubeListBuilder.create().texOffs(80, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p128.addOrReplaceChild("nf4", CubeListBuilder.create().texOffs(205, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(163, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p130 = p68.addOrReplaceChild("nt5_0", CubeListBuilder.create().texOffs(87, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(0.32f, -2.0f, 6.2f, -0.6f, 0.0f, 0.27f));
        PartDefinition p131 = p130.addOrReplaceChild("nt5_1", CubeListBuilder.create().texOffs(0, 33).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p132 = p131.addOrReplaceChild("nt5_2", CubeListBuilder.create().texOffs(150, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p133 = p132.addOrReplaceChild("nt5_3", CubeListBuilder.create().texOffs(89, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p133.addOrReplaceChild("nf5", CubeListBuilder.create().texOffs(210, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(168, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p135 = p68.addOrReplaceChild("nt6_0", CubeListBuilder.create().texOffs(95, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(0.64f, -2.0f, 6.2f, -0.65f, 0.0f, 0.54f));
        PartDefinition p136 = p135.addOrReplaceChild("nt6_1", CubeListBuilder.create().texOffs(11, 33).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p137 = p136.addOrReplaceChild("nt6_2", CubeListBuilder.create().texOffs(162, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p138 = p137.addOrReplaceChild("nt6_3", CubeListBuilder.create().texOffs(98, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p138.addOrReplaceChild("nf6", CubeListBuilder.create().texOffs(215, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(173, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p140 = p68.addOrReplaceChild("nt7_0", CubeListBuilder.create().texOffs(103, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(0.96f, -2.0f, 6.2f, -0.7f, 0.0f, 0.81f));
        PartDefinition p141 = p140.addOrReplaceChild("nt7_1", CubeListBuilder.create().texOffs(22, 33).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p142 = p141.addOrReplaceChild("nt7_2", CubeListBuilder.create().texOffs(174, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p143 = p142.addOrReplaceChild("nt7_3", CubeListBuilder.create().texOffs(107, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p143.addOrReplaceChild("nf7", CubeListBuilder.create().texOffs(220, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(178, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p145 = p68.addOrReplaceChild("nt8_0", CubeListBuilder.create().texOffs(111, 41).addBox(-0.95f, -4.4f, -0.95f, 1.9f, 4.8f, 1.9f),
                PartPose.offsetAndRotation(1.28f, -2.0f, 6.2f, -0.75f, 0.0f, 1.08f));
        PartDefinition p146 = p145.addOrReplaceChild("nt8_1", CubeListBuilder.create().texOffs(33, 33).addBox(-1.35f, -4.4f, -1.35f, 2.7f, 4.8f, 2.7f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p147 = p146.addOrReplaceChild("nt8_2", CubeListBuilder.create().texOffs(186, 25).addBox(-1.5f, -4.4f, -1.5f, 3.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        PartDefinition p148 = p147.addOrReplaceChild("nt8_3", CubeListBuilder.create().texOffs(116, 33).addBox(-1.1f, -4.4f, -1.1f, 2.2f, 4.8f, 2.2f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        p148.addOrReplaceChild("nf8", CubeListBuilder.create().texOffs(225, 48).addBox(-1.2f, -3.6f, 0.0f, 2.4f, 4.4f, 0.0f).texOffs(183, 41).addBox(0.0f, -3.6f, -1.2f, 0.0f, 4.4f, 2.4f),
                PartPose.offset(0.0f, -4.3f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
