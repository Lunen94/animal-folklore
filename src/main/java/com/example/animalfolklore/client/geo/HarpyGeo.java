package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** harpy (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class HarpyGeo {
    private HarpyGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "hips=hips;chest=hips/chest;ruff0=hips/chest/ruff0;ruff1=hips/chest/ruff1;ruff2=hips/chest/ruff2;ruff3=hips/chest/ruff3;ruff4=hips/chest/ruff4;head=hips/chest/head;nose=hips/chest/head/nose;jaw=hips/chest/head/jaw;scalp=hips/chest/head/scalp;lock_r=hips/chest/head/lock_r;ear_r=hips/chest/head/ear_r;lock_l=hips/chest/head/lock_l;ear_l=hips/chest/head/ear_l;hairb0=hips/chest/head/hairb0;hairb1=hips/chest/head/hairb0/hairb1;hairb2=hips/chest/head/hairb0/hairb1/hairb2;wing_r=hips/chest/wing_r;outer_r=hips/chest/wing_r/outer_r;prim0_r=hips/chest/wing_r/outer_r/prim0_r;prim1_r=hips/chest/wing_r/outer_r/prim1_r;prim2_r=hips/chest/wing_r/outer_r/prim2_r;prim3_r=hips/chest/wing_r/outer_r/prim3_r;prim4_r=hips/chest/wing_r/outer_r/prim4_r;prim5_r=hips/chest/wing_r/outer_r/prim5_r;leg_r=hips/leg_r;shank_r=hips/leg_r/shank_r;foot_r=hips/leg_r/shank_r/foot_r;toe0r=hips/leg_r/shank_r/foot_r/toe0r;toe1r=hips/leg_r/shank_r/foot_r/toe1r;toe2r=hips/leg_r/shank_r/foot_r/toe2r;toe3r=hips/leg_r/shank_r/foot_r/toe3r;wing_l=hips/chest/wing_l;outer_l=hips/chest/wing_l/outer_l;prim0_l=hips/chest/wing_l/outer_l/prim0_l;prim1_l=hips/chest/wing_l/outer_l/prim1_l;prim2_l=hips/chest/wing_l/outer_l/prim2_l;prim3_l=hips/chest/wing_l/outer_l/prim3_l;prim4_l=hips/chest/wing_l/outer_l/prim4_l;prim5_l=hips/chest/wing_l/outer_l/prim5_l;leg_l=hips/leg_l;shank_l=hips/leg_l/shank_l;foot_l=hips/leg_l/shank_l/foot_l;toe0l=hips/leg_l/shank_l/foot_l/toe0l;toe1l=hips/leg_l/shank_l/foot_l/toe1l;toe2l=hips/leg_l/shank_l/foot_l/toe2l;toe3l=hips/leg_l/shank_l/foot_l/toe3l;tail=hips/tail;fan0=hips/tail/fan0;fan1=hips/tail/fan1;fan2=hips/tail/fan2;fan3=hips/tail/fan3;fan4=hips/tail/fan4";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(154, 13).addBox(-2.9f, -2.0f, -2.1f, 5.8f, 4.2f, 4.4f).texOffs(92, 0).addBox(-3.3f, -0.4f, -2.5f, 6.6f, 3.4f, 5.2f),
                PartPose.offset(0.0f, 13.4f, 0.4f));
        PartDefinition p1 = p0.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(196, 13).addBox(-2.5f, -4.2f, -1.7f, 5.0f, 4.8f, 3.4f).texOffs(162, 0).addBox(-3.3f, -8.0f, -2.0f, 6.6f, 4.4f, 4.0f).texOffs(26, 30).addBox(-2.9f, -7.6f, -2.9f, 5.8f, 3.2f, 1.4f).texOffs(44, 36).addBox(-1.4f, -9.0f, -1.3f, 2.8f, 1.4f, 2.6f),
                PartPose.offset(0.0f, -1.6f, 0.0f));
        p1.addOrReplaceChild("ruff0", CubeListBuilder.create().texOffs(55, 36).addBox(-1.8f, -0.3f, -0.5f, 3.6f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-2.6f, -8.0f, -1.2f, -0.5f, 0.0f, 0.5f));
        p1.addOrReplaceChild("ruff1", CubeListBuilder.create().texOffs(65, 36).addBox(-1.8f, -0.3f, -0.5f, 3.6f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, -1.9f, -0.75f, 0.0f, 0.0f));
        p1.addOrReplaceChild("ruff2", CubeListBuilder.create().texOffs(75, 36).addBox(-1.8f, -0.3f, -0.5f, 3.6f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(2.6f, -8.0f, -1.2f, -0.5f, 0.0f, -0.5f));
        p1.addOrReplaceChild("ruff3", CubeListBuilder.create().texOffs(85, 36).addBox(-1.8f, -0.3f, -0.5f, 3.6f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-2.4f, -8.0f, 1.6f, 0.5f, 0.0f, 0.45f));
        p1.addOrReplaceChild("ruff4", CubeListBuilder.create().texOffs(95, 36).addBox(-1.8f, -0.3f, -0.5f, 3.6f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(2.4f, -8.0f, 1.6f, 0.5f, 0.0f, -0.45f));
        PartDefinition p7 = p1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -6.4f, -3.0f, 6.0f, 6.4f, 6.0f),
                PartPose.offset(0.0f, -8.6f, -0.2f));
        p7.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(166, 43).addBox(-0.45f, -0.8f, -0.9f, 0.9f, 1.7f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.1f, -3.0f, 0.2f, 0.0f, 0.0f));
        p7.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(122, 43).addBox(-1.2f, 0.0f, -0.35f, 2.4f, 0.8f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -0.9f, -2.9f, 0.02f, 0.0f, 0.0f));
        p7.addOrReplaceChild("fang0", CubeListBuilder.create().texOffs(170, 43).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 0.9f, 0.4f),
                PartPose.offset(-0.8f, -1.35f, -3.15f));
        p7.addOrReplaceChild("fang1", CubeListBuilder.create().texOffs(172, 43).addBox(-0.2f, 0.0f, -0.2f, 0.4f, 0.9f, 0.4f),
                PartPose.offset(0.8f, -1.35f, -3.15f));
        p7.addOrReplaceChild("scalp", CubeListBuilder.create().texOffs(64, 0).addBox(-3.4f, -0.7f, -3.2f, 6.8f, 1.9f, 6.8f).texOffs(175, 13).addBox(-3.35f, 1.0f, 0.1f, 6.7f, 5.4f, 3.4f),
                PartPose.offset(0.0f, -6.4f, 0.0f));
        p7.addOrReplaceChild("lock_r", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, 0.0f, -1.2f, 1.0f, 7.4f, 2.8f),
                PartPose.offsetAndRotation(-3.0f, -6.0f, -1.9f, 0.0f, 0.0f, 0.12f));
        p7.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(130, 43).addBox(-3.2f, -0.8f, -0.3f, 3.2f, 1.6f, 0.6f),
                PartPose.offsetAndRotation(-2.9f, -3.6f, -0.2f, 0.0f, 0.5f, 0.4f));
        p7.addOrReplaceChild("quill0_r", CubeListBuilder.create().texOffs(226, 22).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 5.4f),
                PartPose.offsetAndRotation(-1.6f, -6.6f, 0.6f, 1.1f, 0.0f, -0.35f));
        p7.addOrReplaceChild("quill1_r", CubeListBuilder.create().texOffs(41, 30).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 4.8f),
                PartPose.offsetAndRotation(-2.1f, -5.5f, 1.5f, 0.95f, 0.0f, -0.55f));
        p7.addOrReplaceChild("quill2_r", CubeListBuilder.create().texOffs(67, 30).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 4.2f),
                PartPose.offsetAndRotation(-2.6f, -4.4f, 2.4f, 0.8f, 0.0f, -0.75f));
        p7.addOrReplaceChild("lock_l", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5f, 0.0f, -1.2f, 1.0f, 7.4f, 2.8f),
                PartPose.offsetAndRotation(3.0f, -6.0f, -1.9f, 0.0f, 0.0f, -0.12f));
        p7.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(138, 43).addBox(0.0f, -0.8f, -0.3f, 3.2f, 1.6f, 0.6f),
                PartPose.offsetAndRotation(2.9f, -3.6f, -0.2f, 0.0f, -0.5f, -0.4f));
        p7.addOrReplaceChild("quill0_l", CubeListBuilder.create().texOffs(240, 22).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 5.4f),
                PartPose.offsetAndRotation(1.6f, -6.6f, 0.6f, 1.1f, 0.0f, 0.35f));
        p7.addOrReplaceChild("quill1_l", CubeListBuilder.create().texOffs(54, 30).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 4.8f),
                PartPose.offsetAndRotation(2.1f, -5.5f, 1.5f, 0.95f, 0.0f, 0.55f));
        p7.addOrReplaceChild("quill2_l", CubeListBuilder.create().texOffs(79, 30).addBox(-0.8f, 0.0f, 0.0f, 1.6f, 0.0f, 4.2f),
                PartPose.offsetAndRotation(2.6f, -4.4f, 2.4f, 0.8f, 0.0f, 0.75f));
        p7.addOrReplaceChild("quillm", CubeListBuilder.create().texOffs(184, 22).addBox(-0.9f, 0.0f, 0.0f, 1.8f, 0.0f, 6.4f),
                PartPose.offsetAndRotation(0.0f, -7.0f, -1.4f, 1.25f, 0.0f, 0.0f));
        PartDefinition p24 = p7.addOrReplaceChild("hairb0", CubeListBuilder.create().texOffs(211, 22).addBox(-3.2f, 0.0f, -0.5f, 6.4f, 4.8f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -5.8f, 3.2f, 0.12f, 0.0f, 0.0f));
        PartDefinition p25 = p24.addOrReplaceChild("hairb1", CubeListBuilder.create().texOffs(0, 30).addBox(-3.0f, 0.0f, -0.5f, 6.0f, 4.8f, 1.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        p25.addOrReplaceChild("hairb2", CubeListBuilder.create().texOffs(14, 30).addBox(-2.5f, 0.0f, -0.5f, 5.0f, 4.8f, 1.0f),
                PartPose.offset(0.0f, 4.6f, 0.0f));
        PartDefinition p27 = p1.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(191, 30).addBox(-8.6f, -0.9f, -1.0f, 9.0f, 1.8f, 2.0f).texOffs(91, 30).addBox(-8.8f, -0.2f, 0.8f, 8.8f, 0.0f, 3.8f).texOffs(143, 30).addBox(-8.8f, 0.35f, 0.8f, 8.8f, 0.0f, 3.2f).texOffs(146, 22).addBox(-2.5f, 0.08f, 2.0f, 2.4f, 0.0f, 6.8f).texOffs(82, 22).addBox(-4.25f, 0.12f, 2.0f, 2.4f, 0.0f, 7.1f).texOffs(42, 22).addBox(-6.0f, 0.08f, 2.0f, 2.4f, 0.0f, 7.4f).texOffs(213, 13).addBox(-7.75f, 0.12f, 2.0f, 2.4f, 0.0f, 7.7f).texOffs(234, 13).addBox(-9.5f, 0.08f, 2.0f, 2.4f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(-3.0f, -7.0f, 0.6f, -1.35f, 0.0f, 0.0f));
        PartDefinition p28 = p27.addOrReplaceChild("outer_r", CubeListBuilder.create().texOffs(84, 43).addBox(-7.3f, -0.7f, -0.8f, 7.6f, 1.4f, 1.6f).texOffs(213, 30).addBox(-7.6f, -0.15f, 0.6f, 7.6f, 0.0f, 3.4f).texOffs(0, 43).addBox(-7.4f, 0.3f, 0.6f, 7.4f, 0.0f, 2.8f).texOffs(184, 0).addBox(-2.5f, 0.1f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(206, 0).addBox(-4.25f, 0.14f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(228, 0).addBox(-6.0f, 0.1f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(0, 13).addBox(-7.75f, 0.14f, 1.6f, 2.4f, 0.0f, 8.4f),
                PartPose.offset(-8.4f, 0.0f, 0.0f));
        p28.addOrReplaceChild("prim0_r", CubeListBuilder.create().texOffs(0, 40).addBox(-10.6f, 0.0f, -1.1f, 10.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-7.0f, 0.02f, 0.1f, 0.0f, 0.1f, 0.0f));
        p28.addOrReplaceChild("prim1_r", CubeListBuilder.create().texOffs(52, 40).addBox(-10.1f, 0.0f, -1.1f, 10.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-6.7f, 0.07f, 0.65f, 0.0f, 0.32f, 0.0f));
        p28.addOrReplaceChild("prim2_r", CubeListBuilder.create().texOffs(102, 40).addBox(-9.6f, 0.0f, -1.1f, 9.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-6.4f, 0.12f, 1.2f, 0.0f, 0.54f, 0.0f));
        p28.addOrReplaceChild("prim3_r", CubeListBuilder.create().texOffs(150, 40).addBox(-9.1f, 0.0f, -1.1f, 9.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-6.1f, 0.17f, 1.75f, 0.0f, 0.76f, 0.0f));
        p28.addOrReplaceChild("prim4_r", CubeListBuilder.create().texOffs(196, 40).addBox(-8.6f, 0.0f, -1.1f, 8.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-5.8f, 0.22f, 2.3f, 0.0f, 0.98f, 0.0f));
        p28.addOrReplaceChild("prim5_r", CubeListBuilder.create().texOffs(21, 43).addBox(-8.1f, 0.0f, -1.1f, 8.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(-5.5f, 0.27f, 2.85f, 0.0f, 1.2f, 0.0f));
        p28.addOrReplaceChild("c_w0r", CubeListBuilder.create().texOffs(146, 43).addBox(-0.25f, -0.25f, -1.8f, 0.5f, 0.5f, 2.0f),
                PartPose.offsetAndRotation(-0.2f, 0.0f, -0.8f, 0.0f, 0.3f, 0.0f));
        p28.addOrReplaceChild("c_w1r", CubeListBuilder.create().texOffs(151, 43).addBox(-0.25f, -0.25f, -1.8f, 0.5f, 0.5f, 2.0f),
                PartPose.offsetAndRotation(-1.1f, 0.0f, -0.8f, 0.0f, 0.3f, 0.0f));
        PartDefinition p37 = p0.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(120, 22).addBox(-1.45f, -1.0f, -1.6f, 2.9f, 4.6f, 3.2f),
                PartPose.offset(-1.6f, 1.4f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("shank_r", CubeListBuilder.create().texOffs(201, 22).addBox(-0.6f, -0.2f, -0.65f, 1.2f, 4.8f, 1.3f),
                PartPose.offset(0.0f, 3.0f, 0.3f));
        PartDefinition p39 = p38.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(115, 36).addBox(-0.85f, -0.5f, -0.95f, 1.7f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("toe0r", CubeListBuilder.create().texOffs(131, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, -0.5f, 0.0f));
        p40.addOrReplaceChild("c_t0r", CubeListBuilder.create().texOffs(187, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p42 = p39.addOrReplaceChild("toe1r", CubeListBuilder.create().texOffs(138, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 0.0f, 0.0f));
        p42.addOrReplaceChild("c_t1r", CubeListBuilder.create().texOffs(193, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p44 = p39.addOrReplaceChild("toe2r", CubeListBuilder.create().texOffs(145, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 0.5f, 0.0f));
        p44.addOrReplaceChild("c_t2r", CubeListBuilder.create().texOffs(199, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p46 = p39.addOrReplaceChild("toe3r", CubeListBuilder.create().texOffs(152, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 3.1416f, 0.0f));
        p46.addOrReplaceChild("c_t3r", CubeListBuilder.create().texOffs(205, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p48 = p1.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 36).addBox(-0.4f, -0.9f, -1.0f, 9.0f, 1.8f, 2.0f).texOffs(117, 30).addBox(0.0f, -0.2f, 0.8f, 8.8f, 0.0f, 3.8f).texOffs(167, 30).addBox(0.0f, 0.35f, 0.8f, 8.8f, 0.0f, 3.2f).texOffs(165, 22).addBox(0.1f, 0.08f, 2.0f, 2.4f, 0.0f, 6.8f).texOffs(101, 22).addBox(1.85f, 0.12f, 2.0f, 2.4f, 0.0f, 7.1f).texOffs(62, 22).addBox(3.6f, 0.08f, 2.0f, 2.4f, 0.0f, 7.4f).texOffs(0, 22).addBox(5.35f, 0.12f, 2.0f, 2.4f, 0.0f, 7.7f).texOffs(21, 22).addBox(7.1f, 0.08f, 2.0f, 2.4f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(3.0f, -7.0f, 0.6f, -1.35f, 0.0f, 0.0f));
        PartDefinition p49 = p48.addOrReplaceChild("outer_l", CubeListBuilder.create().texOffs(103, 43).addBox(-0.3f, -0.7f, -0.8f, 7.6f, 1.4f, 1.6f).texOffs(22, 36).addBox(0.0f, -0.15f, 0.6f, 7.6f, 0.0f, 3.4f).texOffs(42, 43).addBox(0.0f, 0.3f, 0.6f, 7.4f, 0.0f, 2.8f).texOffs(22, 13).addBox(0.1f, 0.1f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(44, 13).addBox(1.85f, 0.14f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(66, 13).addBox(3.6f, 0.1f, 1.6f, 2.4f, 0.0f, 8.4f).texOffs(88, 13).addBox(5.35f, 0.14f, 1.6f, 2.4f, 0.0f, 8.4f),
                PartPose.offset(8.4f, 0.0f, 0.0f));
        p49.addOrReplaceChild("prim0_l", CubeListBuilder.create().texOffs(26, 40).addBox(0.0f, 0.0f, -1.1f, 10.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(7.0f, 0.02f, 0.1f, 0.0f, -0.1f, 0.0f));
        p49.addOrReplaceChild("prim1_l", CubeListBuilder.create().texOffs(77, 40).addBox(0.0f, 0.0f, -1.1f, 10.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(6.7f, 0.07f, 0.65f, 0.0f, -0.32f, 0.0f));
        p49.addOrReplaceChild("prim2_l", CubeListBuilder.create().texOffs(126, 40).addBox(0.0f, 0.0f, -1.1f, 9.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(6.4f, 0.12f, 1.2f, 0.0f, -0.54f, 0.0f));
        p49.addOrReplaceChild("prim3_l", CubeListBuilder.create().texOffs(173, 40).addBox(0.0f, 0.0f, -1.1f, 9.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(6.1f, 0.17f, 1.75f, 0.0f, -0.76f, 0.0f));
        p49.addOrReplaceChild("prim4_l", CubeListBuilder.create().texOffs(218, 40).addBox(0.0f, 0.0f, -1.1f, 8.6f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(5.8f, 0.22f, 2.3f, 0.0f, -0.98f, 0.0f));
        p49.addOrReplaceChild("prim5_l", CubeListBuilder.create().texOffs(63, 43).addBox(0.0f, 0.0f, -1.1f, 8.1f, 0.0f, 2.2f),
                PartPose.offsetAndRotation(5.5f, 0.27f, 2.85f, 0.0f, -1.2f, 0.0f));
        p49.addOrReplaceChild("c_w0l", CubeListBuilder.create().texOffs(156, 43).addBox(-0.25f, -0.25f, -1.8f, 0.5f, 0.5f, 2.0f),
                PartPose.offsetAndRotation(0.2f, 0.0f, -0.8f, 0.0f, -0.3f, 0.0f));
        p49.addOrReplaceChild("c_w1l", CubeListBuilder.create().texOffs(161, 43).addBox(-0.25f, -0.25f, -1.8f, 0.5f, 0.5f, 2.0f),
                PartPose.offsetAndRotation(1.1f, 0.0f, -0.8f, 0.0f, -0.3f, 0.0f));
        PartDefinition p58 = p0.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(133, 22).addBox(-1.45f, -1.0f, -1.6f, 2.9f, 4.6f, 3.2f),
                PartPose.offset(1.6f, 1.4f, 0.0f));
        PartDefinition p59 = p58.addOrReplaceChild("shank_l", CubeListBuilder.create().texOffs(206, 22).addBox(-0.6f, -0.2f, -0.65f, 1.2f, 4.8f, 1.3f),
                PartPose.offset(0.0f, 3.0f, 0.3f));
        PartDefinition p60 = p59.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(123, 36).addBox(-0.85f, -0.5f, -0.95f, 1.7f, 1.2f, 1.9f),
                PartPose.offset(0.0f, 4.4f, 0.0f));
        PartDefinition p61 = p60.addOrReplaceChild("toe0l", CubeListBuilder.create().texOffs(159, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, -0.5f, 0.0f));
        p61.addOrReplaceChild("c_t0l", CubeListBuilder.create().texOffs(211, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p63 = p60.addOrReplaceChild("toe1l", CubeListBuilder.create().texOffs(166, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 0.0f, 0.0f));
        p63.addOrReplaceChild("c_t1l", CubeListBuilder.create().texOffs(217, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p65 = p60.addOrReplaceChild("toe2l", CubeListBuilder.create().texOffs(173, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 0.5f, 0.0f));
        p65.addOrReplaceChild("c_t2l", CubeListBuilder.create().texOffs(223, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p67 = p60.addOrReplaceChild("toe3l", CubeListBuilder.create().texOffs(180, 36).addBox(-0.42f, -0.35f, -2.7f, 0.84f, 0.8f, 2.6f),
                PartPose.offsetAndRotation(0.0f, 0.2f, 0.0f, 0.12f, 3.1416f, 0.0f));
        p67.addOrReplaceChild("c_t3l", CubeListBuilder.create().texOffs(229, 36).addBox(-0.3f, -0.3f, -2.2f, 0.6f, 0.7f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.1f, -2.5f, 0.55f, 0.0f, 0.0f));
        PartDefinition p69 = p0.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(105, 36).addBox(-1.5f, -0.8f, -0.6f, 3.0f, 1.6f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 0.8f, 2.0f, -0.75f, 0.0f, 0.0f));
        p69.addOrReplaceChild("fan0", CubeListBuilder.create().texOffs(110, 13).addBox(-1.3f, 0.0f, 0.0f, 2.6f, 0.0f, 8.2f),
                PartPose.offsetAndRotation(-1.152f, 0.1f, 0.6f, 0.0f, -0.48f, 0.0f));
        p69.addOrReplaceChild("fan1", CubeListBuilder.create().texOffs(116, 0).addBox(-1.3f, 0.0f, 0.0f, 2.6f, 0.0f, 8.8f),
                PartPose.offsetAndRotation(-0.576f, 0.05f, 0.6f, 0.0f, -0.24f, 0.0f));
        p69.addOrReplaceChild("fan2", CubeListBuilder.create().texOffs(40, 0).addBox(-1.3f, 0.0f, 0.0f, 2.6f, 0.0f, 9.4f),
                PartPose.offset(0.0f, 0.0f, 0.6f));
        p69.addOrReplaceChild("fan3", CubeListBuilder.create().texOffs(139, 0).addBox(-1.3f, 0.0f, 0.0f, 2.6f, 0.0f, 8.8f),
                PartPose.offsetAndRotation(0.576f, 0.05f, 0.6f, 0.0f, 0.24f, 0.0f));
        p69.addOrReplaceChild("fan4", CubeListBuilder.create().texOffs(132, 13).addBox(-1.3f, 0.0f, 0.0f, 2.6f, 0.0f, 8.2f),
                PartPose.offsetAndRotation(1.152f, 0.1f, 0.6f, 0.0f, 0.48f, 0.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }
}
