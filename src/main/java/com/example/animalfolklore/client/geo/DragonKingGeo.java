package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** dragon_king (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class DragonKingGeo {
    private DragonKingGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;head=hips/waist/chest/head;right_arm=hips/waist/chest/right_arm;right_fore=hips/waist/chest/right_arm/right_fore;right_hand=hips/waist/chest/right_arm/right_fore/right_hand;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_foot=hips/right_leg/right_shin/right_foot;left_arm=hips/waist/chest/left_arm;left_fore=hips/waist/chest/left_arm/left_fore;left_hand=hips/waist/chest/left_arm/left_fore/left_hand;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_foot=hips/left_leg/left_shin/left_foot;skirt0=hips/skirt0;skirt1=hips/skirt0/skirt1;skirt2=hips/skirt0/skirt1/skirt2;apron=hips/apron;right_sleeve=hips/waist/chest/right_arm/right_fore/right_sleeve;left_sleeve=hips/waist/chest/left_arm/left_fore/left_sleeve;sash=hips/waist/sash;lapel=hips/waist/chest/lapel;badge=hips/waist/chest/badge;badgeb=hips/waist/chest/badgeb;skull=hips/waist/chest/head/skull;jaw=hips/waist/chest/head/skull/jaw;eye_r=hips/waist/chest/head/skull/eye_r;wiskr0=hips/waist/chest/head/skull/wiskr0;wiskr1=hips/waist/chest/head/skull/wiskr0/wiskr1;wiskr2=hips/waist/chest/head/skull/wiskr0/wiskr1/wiskr2;cheek_r=hips/waist/chest/head/skull/cheek_r;ear_r=hips/waist/chest/head/skull/ear_r;eye_l=hips/waist/chest/head/skull/eye_l;wiskl0=hips/waist/chest/head/skull/wiskl0;wiskl1=hips/waist/chest/head/skull/wiskl0/wiskl1;wiskl2=hips/waist/chest/head/skull/wiskl0/wiskl1/wiskl2;cheek_l=hips/waist/chest/head/skull/cheek_l;ear_l=hips/waist/chest/head/skull/ear_l;beard0=hips/waist/chest/head/skull/jaw/beard0;hairb=hips/waist/chest/head/skull/hairb;crown=hips/waist/chest/head/skull/crown;bead0_0=hips/waist/chest/head/skull/crown/bead0_0;bead1_0=hips/waist/chest/head/skull/crown/bead1_0;bead0_1=hips/waist/chest/head/skull/crown/bead0_1;bead1_1=hips/waist/chest/head/skull/crown/bead1_1;bead0_2=hips/waist/chest/head/skull/crown/bead0_2;bead1_2=hips/waist/chest/head/skull/crown/bead1_2;bead0_3=hips/waist/chest/head/skull/crown/bead0_3;bead1_3=hips/waist/chest/head/skull/crown/bead1_3;bead0_4=hips/waist/chest/head/skull/crown/bead0_4;bead1_4=hips/waist/chest/head/skull/crown/bead1_4;bead0_5=hips/waist/chest/head/skull/crown/bead0_5;bead1_5=hips/waist/chest/head/skull/crown/bead1_5;cape0=hips/waist/chest/cape0;cape1=hips/waist/chest/cape0/cape1;cape2=hips/waist/chest/cape0/cape1/cape2;cape3=hips/waist/chest/cape0/cape1/cape2/cape3;scepter=hips/waist/chest/right_arm/right_fore/right_hand/scepter;pearl=hips/waist/chest/left_arm/left_fore/left_hand/pearl";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 38).addBox(-4.3f, -1.4f, -2.6f, 8.6f, 3.0f, 5.2f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(156, 26).addBox(-4.1f, -4.4f, -2.5f, 8.2f, 4.8f, 5.0f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(130, 0).addBox(-4.9f, -7.2f, -2.9f, 9.8f, 7.8f, 5.8f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(95, 54).addBox(-1.7f, -0.8f, -1.6f, 3.4f, 1.6f, 3.2f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        PartDefinition p4 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(46, 26).addBox(-2.0f, -1.6f, -2.0f, 4.0f, 7.4f, 4.0f),
                PartPose.offset(-6.5f, -5.6f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(60, 38).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(19, 54).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(69, 60).addBox(1.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(88, 26).addBox(-2.0f, -0.6f, -2.0f, 4.0f, 6.2f, 4.0f),
                PartPose.offset(-2.15f, 1.0f, 0.0f));
        PartDefinition p8 = p7.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(75, 38).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p8.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(198, 38).addBox(-2.1f, -0.6f, -3.4f, 4.2f, 1.8f, 5.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p10 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(62, 26).addBox(-2.0f, -1.6f, -2.0f, 4.0f, 7.4f, 4.0f),
                PartPose.offset(6.5f, -5.6f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(90, 38).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(32, 54).addBox(-1.5f, 0.0f, -1.6f, 3.0f, 2.6f, 3.2f).texOffs(74, 60).addBox(-2.4f, 0.3f, -1.2f, 1.0f, 1.6f, 1.2f),
                PartPose.offset(0.0f, 4.8f, 0.0f));
        PartDefinition p13 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(104, 26).addBox(-2.0f, -0.6f, -2.0f, 4.0f, 6.2f, 4.0f),
                PartPose.offset(2.15f, 1.0f, 0.0f));
        PartDefinition p14 = p13.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(105, 38).addBox(-1.8f, -0.3f, -1.8f, 3.6f, 5.4f, 3.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p14.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(218, 38).addBox(-2.1f, -0.6f, -3.4f, 4.2f, 1.8f, 5.8f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p16 = p0.addOrReplaceChild("skirt0", CubeListBuilder.create().texOffs(220, 0).addBox(-4.9f, 0.0f, -3.1f, 9.8f, 5.0f, 6.2f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        PartDefinition p17 = p16.addOrReplaceChild("skirt1", CubeListBuilder.create().texOffs(182, 0).addBox(-5.6f, 0.0f, -3.8f, 11.2f, 4.2f, 7.6f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p17.addOrReplaceChild("skirt2", CubeListBuilder.create().texOffs(86, 0).addBox(-6.3f, 0.0f, -4.5f, 12.6f, 4.2f, 9.0f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        p0.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(78, 26).addBox(-2.0f, 0.0f, -0.4f, 4.0f, 10.6f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -0.2f, -3.2f, -0.06f, 0.0f, 0.0f));
        p5.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(0, 26).addBox(-2.8f, 0.0f, -2.6f, 5.6f, 5.8f, 5.6f).texOffs(28, 38).addBox(-2.4f, 5.4f, 0.4f, 4.8f, 5.6f, 3.0f),
                PartPose.offset(0.0f, -1.0f, 0.2f));
        p11.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(23, 26).addBox(-2.8f, 0.0f, -2.6f, 5.6f, 5.8f, 5.6f).texOffs(44, 38).addBox(-2.4f, 5.4f, 0.4f, 4.8f, 5.6f, 3.0f),
                PartPose.offset(0.0f, -1.0f, 0.2f));
        p1.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(144, 38).addBox(-4.8f, -1.0f, -2.9f, 9.6f, 2.2f, 5.8f).texOffs(232, 54).addBox(-1.3f, -1.2f, -3.5f, 2.6f, 2.6f, 1.0f),
                PartPose.offset(0.0f, -0.4f, 0.0f));
        p2.addOrReplaceChild("lapel", CubeListBuilder.create().texOffs(120, 38).addBox(-3.2f, 0.0f, -0.35f, 6.4f, 7.8f, 0.7f),
                PartPose.offset(0.0f, -7.0f, -2.6f));
        p2.addOrReplaceChild("badge", CubeListBuilder.create().texOffs(56, 47).addBox(-2.7f, -2.7f, -0.35f, 5.4f, 5.4f, 0.7f),
                PartPose.offset(0.0f, -3.2f, -3.0f));
        p2.addOrReplaceChild("badgeb", CubeListBuilder.create().texOffs(69, 47).addBox(-2.7f, -2.7f, -0.35f, 5.4f, 5.4f, 0.7f),
                PartPose.offset(0.0f, -3.2f, 3.0f));
        PartDefinition p26 = p3.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(5, 0).addBox(-4.2f, -8.0f, -3.8f, 8.4f, 7.6f, 8.0f).texOffs(210, 26).addBox(-3.0f, -4.8f, -9.0f, 6.0f, 3.4f, 6.0f).texOffs(23, 47).addBox(-1.8f, -5.7f, -8.4f, 3.6f, 1.2f, 5.6f).texOffs(202, 54).addBox(-3.2f, -5.6f, -10.0f, 6.4f, 1.9f, 2.0f).texOffs(0, 47).addBox(-2.6f, -1.6f, -8.6f, 5.2f, 0.5f, 6.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition p27 = p26.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(175, 38).addBox(-2.5f, 0.0f, -5.4f, 5.0f, 1.6f, 6.4f).texOffs(0, 54).addBox(-1.9f, -0.25f, -5.0f, 3.8f, 0.5f, 5.4f),
                PartPose.offsetAndRotation(0.0f, -1.2f, -3.0f, 0.05f, 0.0f, 0.0f));
        p26.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(55, 60).addBox(-1.2f, -0.7f, -0.35f, 2.4f, 1.4f, 0.9f),
                PartPose.offsetAndRotation(-3.0f, -5.4f, -3.8f, 0.0f, 0.4f, 0.16f));
        p26.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(31, 60).addBox(-1.9f, -0.55f, -0.7f, 3.8f, 1.2f, 1.8f),
                PartPose.offsetAndRotation(-3.0f, -6.7f, -3.8f, 0.1f, 0.35f, 0.3f));
        PartDefinition p30 = p26.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(81, 54).addBox(-0.8f, -3.4f, -0.8f, 1.6f, 3.6f, 1.6f),
                PartPose.offsetAndRotation(-2.6f, -8.0f, 0.6f, -0.75f, 0.0f, -0.3f));
        PartDefinition p31 = p30.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(156, 54).addBox(-0.6f, -3.6f, -0.6f, 1.2f, 3.8f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.35f, 0.0f, 0.2f));
        p31.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(15, 60).addBox(-0.4f, -2.8f, -0.4f, 0.8f, 3.0f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.2f, 0.0f, 0.4f, 0.0f, 0.0f));
        p30.addOrReplaceChild("tine_r", CubeListBuilder.create().texOffs(19, 60).addBox(-0.42f, -2.6f, -0.42f, 0.84f, 2.8f, 0.84f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 0.0f, 0.9f, 0.0f, -0.3f));
        PartDefinition p34 = p26.addOrReplaceChild("wiskr0", CubeListBuilder.create().texOffs(120, 54).addBox(-0.32f, -0.32f, 0.0f, 0.64f, 0.64f, 3.6f),
                PartPose.offsetAndRotation(-2.7f, -3.2f, -9.0f, -0.1f, -0.75f, 0.0f));
        PartDefinition p35 = p34.addOrReplaceChild("wiskr1", CubeListBuilder.create().texOffs(129, 54).addBox(-0.25f, -0.25f, 0.0f, 0.5f, 0.5f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.2f, 0.12f, 0.0f));
        p35.addOrReplaceChild("wiskr2", CubeListBuilder.create().texOffs(240, 54).addBox(-0.18f, -0.18f, 0.0f, 0.36f, 0.36f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.2f, 0.12f, 0.0f));
        p26.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(79, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.7f, 0.6f),
                PartPose.offset(-2.4f, -1.6f, -8.2f));
        p26.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(85, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 0.8f, 0.6f),
                PartPose.offset(-2.4f, -1.6f, -6.6f));
        p26.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(88, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.0f, 0.6f),
                PartPose.offset(-2.4f, -1.6f, -5.2f));
        p26.addOrReplaceChild("cheek_r", CubeListBuilder.create().texOffs(45, 54).addBox(-4.4f, -3.0f, 0.0f, 4.4f, 6.0f, 0.0f),
                PartPose.offsetAndRotation(-4.1f, -3.4f, -0.4f, 0.0f, 0.5f, -0.15f));
        p26.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(54, 54).addBox(-0.35f, -1.1f, 0.0f, 0.7f, 2.2f, 3.8f),
                PartPose.offsetAndRotation(-4.0f, -6.4f, 0.4f, 0.2f, -0.9f, 0.0f));
        p26.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(62, 60).addBox(-1.2f, -0.7f, -0.35f, 2.4f, 1.4f, 0.9f),
                PartPose.offsetAndRotation(3.0f, -5.4f, -3.8f, 0.0f, -0.4f, -0.16f));
        p26.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(43, 60).addBox(-1.9f, -0.55f, -0.7f, 3.8f, 1.2f, 1.8f),
                PartPose.offsetAndRotation(3.0f, -6.7f, -3.8f, 0.1f, -0.35f, -0.3f));
        PartDefinition p44 = p26.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(88, 54).addBox(-0.8f, -3.4f, -0.8f, 1.6f, 3.6f, 1.6f),
                PartPose.offsetAndRotation(2.6f, -8.0f, 0.6f, -0.75f, 0.0f, 0.3f));
        PartDefinition p45 = p44.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(161, 54).addBox(-0.6f, -3.6f, -0.6f, 1.2f, 3.8f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.35f, 0.0f, -0.2f));
        p45.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(23, 60).addBox(-0.4f, -2.8f, -0.4f, 0.8f, 3.0f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.2f, 0.0f, 0.4f, 0.0f, 0.0f));
        p44.addOrReplaceChild("tine_l", CubeListBuilder.create().texOffs(27, 60).addBox(-0.42f, -2.6f, -0.42f, 0.84f, 2.8f, 0.84f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 0.0f, 0.9f, 0.0f, 0.3f));
        PartDefinition p48 = p26.addOrReplaceChild("wiskl0", CubeListBuilder.create().texOffs(138, 54).addBox(-0.32f, -0.32f, 0.0f, 0.64f, 0.64f, 3.6f),
                PartPose.offsetAndRotation(2.7f, -3.2f, -9.0f, -0.1f, 0.75f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("wiskl1", CubeListBuilder.create().texOffs(147, 54).addBox(-0.25f, -0.25f, 0.0f, 0.5f, 0.5f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.2f, -0.12f, 0.0f));
        p49.addOrReplaceChild("wiskl2", CubeListBuilder.create().texOffs(248, 54).addBox(-0.18f, -0.18f, 0.0f, 0.36f, 0.36f, 3.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.4f, -0.2f, -0.12f, 0.0f));
        p26.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(82, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.7f, 0.6f),
                PartPose.offset(2.4f, -1.6f, -8.2f));
        p26.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(91, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 0.8f, 0.6f),
                PartPose.offset(2.4f, -1.6f, -6.6f));
        p26.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(94, 60).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 1.0f, 0.6f),
                PartPose.offset(2.4f, -1.6f, -5.2f));
        p26.addOrReplaceChild("cheek_l", CubeListBuilder.create().texOffs(63, 54).addBox(0.0f, -3.0f, 0.0f, 4.4f, 6.0f, 0.0f),
                PartPose.offsetAndRotation(4.1f, -3.4f, -0.4f, 0.0f, -0.5f, 0.15f));
        p26.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(72, 54).addBox(-0.35f, -1.1f, 0.0f, 0.7f, 2.2f, 3.8f),
                PartPose.offsetAndRotation(4.0f, -6.4f, 0.4f, 0.2f, 0.9f, 0.0f));
        p27.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(135, 38).addBox(-1.9f, 0.0f, -0.3f, 3.8f, 8.0f, 0.6f).texOffs(116, 47).addBox(-1.4f, 0.0f, -0.9f, 2.8f, 6.2f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.3f, -3.6f, 0.3f, 0.0f, 0.0f));
        p26.addOrReplaceChild("hairb", CubeListBuilder.create().texOffs(162, 0).addBox(-4.4f, 0.0f, 0.0f, 8.8f, 11.0f, 1.2f).texOffs(234, 26).addBox(-3.6f, 0.4f, 0.8f, 7.2f, 9.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -7.0f, 4.0f, 0.12f, 0.0f, 0.0f));
        PartDefinition p58 = p26.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(183, 26).addBox(-3.4f, -2.8f, -3.2f, 6.8f, 3.0f, 6.4f).texOffs(120, 26).addBox(-4.5f, -0.6f, -4.3f, 9.0f, 1.3f, 8.6f).texOffs(8, 60).addBox(-1.2f, -3.2f, -3.9f, 2.4f, 2.6f, 1.0f).texOffs(38, 0).addBox(-5.4f, -3.8f, -6.6f, 10.8f, 1.1f, 13.2f),
                PartPose.offset(0.0f, -8.0f, -0.2f));
        p58.addOrReplaceChild("bead0_0", CubeListBuilder.create().texOffs(166, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-4.5f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_0", CubeListBuilder.create().texOffs(169, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-4.5f, -2.8f, 6.1f));
        p58.addOrReplaceChild("bead0_1", CubeListBuilder.create().texOffs(172, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-2.7f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_1", CubeListBuilder.create().texOffs(175, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-2.7f, -2.8f, 6.1f));
        p58.addOrReplaceChild("bead0_2", CubeListBuilder.create().texOffs(178, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-0.9f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_2", CubeListBuilder.create().texOffs(181, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(-0.9f, -2.8f, 6.1f));
        p58.addOrReplaceChild("bead0_3", CubeListBuilder.create().texOffs(184, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(0.9f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_3", CubeListBuilder.create().texOffs(187, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(0.9f, -2.8f, 6.1f));
        p58.addOrReplaceChild("bead0_4", CubeListBuilder.create().texOffs(190, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(2.7f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_4", CubeListBuilder.create().texOffs(193, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(2.7f, -2.8f, 6.1f));
        p58.addOrReplaceChild("bead0_5", CubeListBuilder.create().texOffs(196, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(4.5f, -2.8f, -6.1f));
        p58.addOrReplaceChild("bead1_5", CubeListBuilder.create().texOffs(199, 54).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.8f, 0.6f),
                PartPose.offset(4.5f, -2.8f, 6.1f));
        PartDefinition p71 = p2.addOrReplaceChild("cape0", CubeListBuilder.create().texOffs(219, 47).addBox(-5.2f, 0.0f, -0.25f, 10.4f, 5.5f, 0.5f),
                PartPose.offsetAndRotation(0.0f, -6.4f, 3.0f, 0.1f, 0.0f, 0.0f));
        PartDefinition p72 = p71.addOrReplaceChild("cape1", CubeListBuilder.create().texOffs(194, 47).addBox(-5.9667f, 0.0f, -0.25f, 11.9333f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p73 = p72.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(166, 47).addBox(-6.7333f, 0.0f, -0.25f, 13.4667f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p73.addOrReplaceChild("cape3", CubeListBuilder.create().texOffs(135, 47).addBox(-7.5f, 0.0f, -0.25f, 15.0f, 5.5f, 0.5f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        PartDefinition p75 = p6.addOrReplaceChild("scepter", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, -13.0f, -0.6f, 1.2f, 24.0f, 1.2f).texOffs(109, 54).addBox(-1.3f, -14.4f, -1.3f, 2.6f, 1.8f, 2.6f).texOffs(82, 47).addBox(-1.6f, -18.0f, -1.6f, 3.2f, 3.2f, 3.2f).texOffs(0, 60).addBox(-0.9f, 10.6f, -0.9f, 1.8f, 1.4f, 1.8f),
                PartPose.offset(0.0f, 1.4f, 0.0f));
        p75.addOrReplaceChild("c_s0", CubeListBuilder.create().texOffs(123, 47).addBox(-0.35f, -5.6f, -0.35f, 0.7f, 5.8f, 0.7f),
                PartPose.offsetAndRotation(1.2086f, -14.0f, 1.1956f, -0.0f, -0.78f, 0.28f));
        p75.addOrReplaceChild("c_s1", CubeListBuilder.create().texOffs(126, 47).addBox(-0.35f, -5.6f, -0.35f, 0.7f, 5.8f, 0.7f),
                PartPose.offsetAndRotation(-1.1956f, -14.0f, 1.2086f, -0.0f, -2.3508f, 0.28f));
        p75.addOrReplaceChild("c_s2", CubeListBuilder.create().texOffs(129, 47).addBox(-0.35f, -5.6f, -0.35f, 0.7f, 5.8f, 0.7f),
                PartPose.offsetAndRotation(-1.2086f, -14.0f, -1.1956f, -0.0f, -3.9216f, 0.28f));
        p75.addOrReplaceChild("c_s3", CubeListBuilder.create().texOffs(132, 47).addBox(-0.35f, -5.6f, -0.35f, 0.7f, 5.8f, 0.7f),
                PartPose.offsetAndRotation(1.1956f, -14.0f, -1.2086f, -0.0f, -5.4924f, 0.28f));
        p12.addOrReplaceChild("pearl", CubeListBuilder.create().texOffs(42, 47).addBox(-1.7f, -1.7f, -1.7f, 3.4f, 3.4f, 3.4f).texOffs(219, 54).addBox(-2.1f, -1.0f, -1.0f, 4.2f, 2.0f, 2.0f).texOffs(108, 47).addBox(-1.0f, -2.1f, -1.0f, 2.0f, 4.2f, 2.0f).texOffs(95, 47).addBox(-1.0f, -1.0f, -2.1f, 2.0f, 2.0f, 4.2f),
                PartPose.offset(0.0f, 3.8f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
