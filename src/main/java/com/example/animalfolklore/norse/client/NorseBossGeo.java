package com.example.animalfolklore.norse.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** tools/boss3d/build.py 가 만든 파일. 손으로 고치지 말고 설계(tools/boss3d)를 고친 뒤 다시 만든다. 텍스처 한 칸은 4×4 점. */
final class NorseBossGeo {
    private NorseBossGeo() {}

    /** 이름으로 부위를 찾는다. */
    static net.minecraft.client.model.geom.ModelPart find(net.minecraft.client.model.geom.ModelPart root, String paths, String name) {
        for (String e : paths.split(";")) {
            if (!e.startsWith(name + "=")) continue;
            net.minecraft.client.model.geom.ModelPart p = root;
            for (String n : e.substring(name.length() + 1).split("/")) p = p.getChild(n);
            return p;
        }
        throw new IllegalArgumentException(name);
    }

    static LayerDefinition surtr() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(152, 33).addBox(-5.0f, -1.5f, -3.2f, 10.0f, 4.0f, 6.4f),
                PartPose.offset(0.0f, 9.5f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(26, 33).addBox(-4.6f, -5.0f, -2.9f, 9.2f, 5.5f, 5.8f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(13, 0).addBox(-7.5f, -8.5f, -4.0f, 15.0f, 8.8f, 8.0f).texOffs(0, 57).addBox(-5.5f, -9.6f, -3.0f, 11.0f, 1.4f, 6.4f).texOffs(195, 57).addBox(-6.4f, -7.6f, -4.7f, 6.0f, 5.0f, 1.2f).texOffs(210, 57).addBox(0.4f, -7.6f, -4.7f, 6.0f, 5.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, -4.5f, 0.0f, 0.08f, 0.0f, 0.0f));
        p2.addOrReplaceChild("core", CubeListBuilder.create().texOffs(41, 72).addBox(-1.5f, -1.5f, -0.6f, 3.0f, 3.0f, 1.4f),
                PartPose.offsetAndRotation(0.0f, -3.4f, -4.4f, 0.0f, 0.0f, 0.785f));
        p2.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(157, 65).addBox(-1.0f, -3.4f, -1.0f, 2.0f, 3.4f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 3.6f, -0.75f, 0.0f, 0.0f));
        p2.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(44, 65).addBox(-1.0f, -4.2f, -1.0f, 2.0f, 4.2f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -5.4f, 3.6f, -0.85f, 0.0f, 0.0f));
        p2.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(165, 65).addBox(-1.0f, -3.4f, -1.0f, 2.0f, 3.4f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -2.6f, 3.6f, -0.95f, 0.0f, 0.0f));
        PartDefinition p7 = p0.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(27, 46).addBox(-5.5f, 0.0f, -3.7f, 11.0f, 2.2f, 7.4f),
                PartPose.offset(0.0f, -1.8f, 0.0f));
        p7.addOrReplaceChild("buckle", CubeListBuilder.create().texOffs(11, 72).addBox(-1.8f, -1.8f, -0.6f, 3.6f, 3.8f, 1.2f),
                PartPose.offset(0.0f, 1.1f, -3.9f));
        p7.addOrReplaceChild("cloth_f", CubeListBuilder.create().texOffs(15, 46).addBox(-2.6f, 0.0f, -0.3f, 5.2f, 9.5f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -3.5f, -0.06f, 0.0f, 0.0f));
        p7.addOrReplaceChild("cloth_b", CubeListBuilder.create().texOffs(0, 46).addBox(-3.4f, 0.0f, -0.3f, 6.8f, 10.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 2.0f, 3.5f, 0.1f, 0.0f, 0.0f));
        PartDefinition p11 = p7.addOrReplaceChild("tasset_r", CubeListBuilder.create().texOffs(108, 33).addBox(-0.8f, 0.0f, -3.0f, 1.4f, 5.2f, 6.0f),
                PartPose.offsetAndRotation(-5.0f, 1.6f, 0.0f, 0.0f, 0.0f, 0.2f));
        p11.addOrReplaceChild("tasset2_r", CubeListBuilder.create().texOffs(206, 46).addBox(-0.7f, 0.0f, -2.4f, 1.2f, 3.6f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 4.4f, 0.0f, 0.0f, 0.0f, -0.08f));
        PartDefinition p13 = p7.addOrReplaceChild("tasset_l", CubeListBuilder.create().texOffs(123, 33).addBox(-0.6f, 0.0f, -3.0f, 1.4f, 5.2f, 6.0f),
                PartPose.offsetAndRotation(5.0f, 1.6f, 0.0f, 0.0f, 0.0f, -0.2f));
        p13.addOrReplaceChild("tasset2_l", CubeListBuilder.create().texOffs(218, 46).addBox(-0.5f, 0.0f, -2.4f, 1.2f, 3.6f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 4.4f, 0.0f, 0.0f, 0.0f, 0.08f));
        PartDefinition p15 = p2.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(65, 57).addBox(-2.4f, -2.4f, -2.2f, 4.8f, 3.4f, 4.6f),
                PartPose.offsetAndRotation(0.0f, -8.8f, -0.8f, 0.1f, 0.0f, 0.0f));
        PartDefinition p16 = p15.addOrReplaceChild("head", CubeListBuilder.create().texOffs(59, 0).addBox(-4.0f, -8.0f, -4.4f, 8.0f, 8.0f, 8.0f).texOffs(88, 65).addBox(-4.4f, -8.6f, -4.9f, 8.8f, 2.2f, 3.0f).texOffs(112, 65).addBox(-3.4f, -0.6f, -4.6f, 6.8f, 1.8f, 4.0f).texOffs(35, 57).addBox(-4.3f, -8.8f, -2.0f, 8.6f, 1.4f, 6.4f),
                PartPose.offset(0.0f, -1.6f, -0.8f));
        PartDefinition p17 = p16.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(0, 65).addBox(-1.5f, -3.6f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(-3.6f, -6.6f, -1.4f, 0.0f, 0.0f, -1.15f));
        PartDefinition p18 = p17.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(24, 65).addBox(-1.2f, -3.8f, -1.2f, 2.4f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, -0.18f, 0.0f, 0.55f));
        PartDefinition p19 = p18.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(173, 65).addBox(-0.9f, -3.4f, -0.9f, 1.8f, 3.6f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.22f, 0.0f, 0.5f));
        p19.addOrReplaceChild("horn3_r", CubeListBuilder.create().texOffs(104, 72).addBox(-0.55f, -3.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.25f, 0.0f, 0.3f));
        p16.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(151, 72).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.2f, 1.0f),
                PartPose.offsetAndRotation(-2.6f, -8.0f, -3.0f, -0.5f, 0.0f, -0.35f));
        p16.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(189, 65).addBox(-0.4f, -1.2f, -0.2f, 0.8f, 2.6f, 2.6f),
                PartPose.offsetAndRotation(-4.0f, -4.2f, 0.2f, 0.0f, -0.5f, 0.0f));
        PartDefinition p23 = p16.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(12, 65).addBox(-1.5f, -3.6f, -1.5f, 3.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(3.6f, -6.6f, -1.4f, 0.0f, 0.0f, 1.15f));
        PartDefinition p24 = p23.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(34, 65).addBox(-1.2f, -3.8f, -1.2f, 2.4f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, -0.18f, 0.0f, -0.55f));
        PartDefinition p25 = p24.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(181, 65).addBox(-0.9f, -3.4f, -0.9f, 1.8f, 3.6f, 1.8f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 0.0f, -0.22f, 0.0f, -0.5f));
        p25.addOrReplaceChild("horn3_l", CubeListBuilder.create().texOffs(109, 72).addBox(-0.55f, -3.0f, -0.55f, 1.1f, 3.2f, 1.1f),
                PartPose.offsetAndRotation(0.0f, -3.1f, 0.0f, -0.25f, 0.0f, -0.3f));
        p16.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(155, 72).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.2f, 1.0f),
                PartPose.offsetAndRotation(2.6f, -8.0f, -3.0f, -0.5f, 0.0f, 0.35f));
        p16.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(196, 65).addBox(-0.4f, -1.2f, -0.2f, 0.8f, 2.6f, 2.6f),
                PartPose.offsetAndRotation(4.0f, -4.2f, 0.2f, 0.0f, 0.5f, 0.0f));
        p16.addOrReplaceChild("beard0", CubeListBuilder.create().texOffs(84, 57).addBox(-1.7f, 0.0f, 0.0f, 3.4f, 8.0f, 0.0f).texOffs(230, 46).addBox(0.0f, 0.0f, -1.2f, 0.0f, 6.4f, 2.4f),
                PartPose.offsetAndRotation(0.0f, -0.9f, -4.9f, -0.16f, 0.0f, 0.0f));
        p16.addOrReplaceChild("beard1", CubeListBuilder.create().texOffs(52, 65).addBox(-1.7f, 0.0f, 0.0f, 3.4f, 6.6f, 0.0f).texOffs(97, 57).addBox(0.0f, 0.0f, -1.2f, 0.0f, 5.28f, 2.4f),
                PartPose.offsetAndRotation(-1.9f, -0.9f, -4.8f, -0.1f, 0.0f, 0.12f));
        p16.addOrReplaceChild("beard2", CubeListBuilder.create().texOffs(59, 65).addBox(-1.7f, 0.0f, 0.0f, 3.4f, 6.6f, 0.0f).texOffs(102, 57).addBox(0.0f, 0.0f, -1.2f, 0.0f, 5.28f, 2.4f),
                PartPose.offsetAndRotation(1.9f, -0.9f, -4.8f, -0.1f, 0.0f, -0.12f));
        p16.addOrReplaceChild("beard3", CubeListBuilder.create().texOffs(50, 72).addBox(-1.7f, 0.0f, 0.0f, 3.4f, 5.0f, 0.0f).texOffs(78, 65).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(-3.6f, -0.9f, -3.4f, 0.0f, 0.0f, 0.22f));
        p16.addOrReplaceChild("beard4", CubeListBuilder.create().texOffs(57, 72).addBox(-1.7f, 0.0f, 0.0f, 3.4f, 5.0f, 0.0f).texOffs(83, 65).addBox(0.0f, 0.0f, -1.2f, 0.0f, 4.0f, 2.4f),
                PartPose.offsetAndRotation(3.6f, -0.9f, -3.4f, 0.0f, 0.0f, -0.22f));
        p16.addOrReplaceChild("mane0", CubeListBuilder.create().texOffs(217, 65).addBox(-3.0f, -4.2f, 0.0f, 6.0f, 4.2f, 0.0f).texOffs(66, 65).addBox(0.0f, -3.78f, -1.4f, 0.0f, 3.78f, 2.8f),
                PartPose.offsetAndRotation(0.0f, -8.4f, -2.6f, -0.3f, 0.0f, 0.0f));
        p16.addOrReplaceChild("mane1", CubeListBuilder.create().texOffs(146, 65).addBox(-2.7f, -5.2f, 0.0f, 5.4f, 5.2f, 0.0f).texOffs(91, 57).addBox(0.0f, -4.68f, -1.4f, 0.0f, 4.68f, 2.8f),
                PartPose.offsetAndRotation(0.0f, -8.4f, 0.0f, -0.52f, 0.0f, 0.0f));
        p16.addOrReplaceChild("mane2", CubeListBuilder.create().texOffs(21, 72).addBox(-2.4f, -4.6f, 0.0f, 4.8f, 4.6f, 0.0f).texOffs(72, 65).addBox(0.0f, -4.14f, -1.4f, 0.0f, 4.14f, 2.8f),
                PartPose.offsetAndRotation(0.0f, -8.4f, 2.6f, -0.74f, 0.0f, 0.0f));
        p16.addOrReplaceChild("mane3", CubeListBuilder.create().texOffs(229, 65).addBox(-3.0f, -5.0f, 0.0f, 6.0f, 5.0f, 0.0f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 3.8f, -1.5f, 0.0f, 0.0f));
        PartDefinition p38 = p2.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(195, 0).addBox(-2.4f, -1.8f, -2.6f, 4.8f, 8.6f, 5.2f),
                PartPose.offset(-8.6f, -6.6f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("right_pad", CubeListBuilder.create().texOffs(185, 33).addBox(-3.5f, -2.0f, -3.6f, 7.0f, 3.6f, 7.2f).texOffs(107, 57).addBox(-2.7f, -3.0f, -2.8f, 5.4f, 1.2f, 5.6f),
                PartPose.offsetAndRotation(-0.3f, -1.6f, 0.0f, 0.0f, 0.0f, -0.16f));
        p39.addOrReplaceChild("right_pad2", CubeListBuilder.create().texOffs(116, 46).addBox(-3.0f, 0.0f, -3.2f, 6.0f, 2.4f, 6.4f),
                PartPose.offsetAndRotation(-0.5f, 1.4f, 0.0f, 0.0f, 0.0f, -0.1f));
        p39.addOrReplaceChild("right_spk0", CubeListBuilder.create().texOffs(64, 72).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(-1.4f, -2.4f, -2.0f, -0.12f, 0.0f, -0.5f));
        p39.addOrReplaceChild("right_spk1", CubeListBuilder.create().texOffs(203, 65).addBox(-0.8f, -4.4f, -0.8f, 1.6f, 4.4f, 1.6f),
                PartPose.offsetAndRotation(-1.4f, -2.4f, 0.2f, 0.0f, 0.0f, -0.5f));
        p39.addOrReplaceChild("right_spk2", CubeListBuilder.create().texOffs(71, 72).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(-1.4f, -2.4f, 2.2f, 0.12f, 0.0f, -0.5f));
        PartDefinition p44 = p38.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(103, 0).addBox(-2.7f, 0.0f, -2.9f, 5.4f, 8.0f, 5.8f).texOffs(56, 33).addBox(-3.1f, 1.6f, -3.3f, 6.2f, 4.6f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 6.4f, 0.2f, -0.12f, 0.0f, 0.0f));
        PartDefinition p45 = p44.addOrReplaceChild("right_fist", CubeListBuilder.create().texOffs(166, 46).addBox(-2.4f, 0.0f, -2.6f, 4.8f, 3.4f, 5.2f).texOffs(159, 72).addBox(-2.6f, 0.5f, -3.0f, 5.2f, 1.5f, 1.2f),
                PartPose.offset(0.0f, 7.8f, 0.0f));
        PartDefinition p46 = p2.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(215, 0).addBox(-2.4f, -1.8f, -2.6f, 4.8f, 8.6f, 5.2f),
                PartPose.offset(8.6f, -6.6f, 0.0f));
        PartDefinition p47 = p46.addOrReplaceChild("left_pad", CubeListBuilder.create().texOffs(214, 33).addBox(-3.5f, -2.0f, -3.6f, 7.0f, 3.6f, 7.2f).texOffs(129, 57).addBox(-2.7f, -3.0f, -2.8f, 5.4f, 1.2f, 5.6f),
                PartPose.offsetAndRotation(0.3f, -1.6f, 0.0f, 0.0f, 0.0f, 0.16f));
        p47.addOrReplaceChild("left_pad2", CubeListBuilder.create().texOffs(141, 46).addBox(-3.0f, 0.0f, -3.2f, 6.0f, 2.4f, 6.4f),
                PartPose.offsetAndRotation(0.5f, 1.4f, 0.0f, 0.0f, 0.0f, 0.1f));
        p47.addOrReplaceChild("left_spk0", CubeListBuilder.create().texOffs(78, 72).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(1.4f, -2.4f, -2.0f, -0.12f, 0.0f, 0.5f));
        p47.addOrReplaceChild("left_spk1", CubeListBuilder.create().texOffs(210, 65).addBox(-0.8f, -4.4f, -0.8f, 1.6f, 4.4f, 1.6f),
                PartPose.offsetAndRotation(1.4f, -2.4f, 0.2f, 0.0f, 0.0f, 0.5f));
        p47.addOrReplaceChild("left_spk2", CubeListBuilder.create().texOffs(85, 72).addBox(-0.8f, -3.0f, -0.8f, 1.6f, 3.0f, 1.6f),
                PartPose.offsetAndRotation(1.4f, -2.4f, 2.2f, 0.12f, 0.0f, 0.5f));
        PartDefinition p52 = p46.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(126, 0).addBox(-2.7f, 0.0f, -2.9f, 5.4f, 8.0f, 5.8f).texOffs(82, 33).addBox(-3.1f, 1.6f, -3.3f, 6.2f, 4.6f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 6.4f, 0.2f, -0.12f, 0.0f, 0.0f));
        p52.addOrReplaceChild("left_fist", CubeListBuilder.create().texOffs(186, 46).addBox(-2.4f, 0.0f, -2.6f, 4.8f, 3.4f, 5.2f).texOffs(172, 72).addBox(-2.6f, 0.5f, -3.0f, 5.2f, 1.5f, 1.2f),
                PartPose.offset(0.0f, 7.8f, 0.0f));
        PartDefinition p54 = p0.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(149, 0).addBox(-2.7f, -0.6f, -2.9f, 5.4f, 7.4f, 5.8f),
                PartPose.offset(-2.9f, 1.2f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("right_shin", CubeListBuilder.create().texOffs(235, 0).addBox(-2.4f, 0.0f, -2.5f, 4.8f, 7.2f, 5.0f).texOffs(225, 57).addBox(-2.7f, 0.8f, -3.0f, 5.4f, 4.8f, 2.0f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        p55.addOrReplaceChild("right_knee", CubeListBuilder.create().texOffs(241, 65).addBox(-1.8f, -1.8f, -1.0f, 3.6f, 3.4f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.6f, 0.2f, 0.0f, 0.0f));
        p55.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(64, 46).addBox(-2.8f, 0.0f, -4.4f, 5.6f, 1.7f, 7.4f).texOffs(151, 57).addBox(-2.5f, -0.9f, -3.2f, 5.0f, 1.0f, 5.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p58 = p0.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(172, 0).addBox(-2.7f, -0.6f, -2.9f, 5.4f, 7.4f, 5.8f),
                PartPose.offset(2.9f, 1.2f, 0.0f));
        PartDefinition p59 = p58.addOrReplaceChild("left_shin", CubeListBuilder.create().texOffs(0, 33).addBox(-2.4f, 0.0f, -2.5f, 4.8f, 7.2f, 5.0f).texOffs(240, 57).addBox(-2.7f, 0.8f, -3.0f, 5.4f, 4.8f, 2.0f),
                PartPose.offset(0.0f, 6.2f, 0.0f));
        p59.addOrReplaceChild("left_knee", CubeListBuilder.create().texOffs(0, 72).addBox(-1.8f, -1.8f, -1.0f, 3.6f, 3.4f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -2.6f, 0.2f, 0.0f, 0.0f));
        p59.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(90, 46).addBox(-2.8f, 0.0f, -4.4f, 5.6f, 1.7f, 7.4f).texOffs(173, 57).addBox(-2.5f, -0.9f, -3.2f, 5.0f, 1.0f, 5.6f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p62 = p45.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(20, 33).addBox(-0.7f, -5.5f, -0.7f, 1.4f, 11.0f, 1.4f).texOffs(136, 72).addBox(-1.1f, 5.0f, -1.1f, 2.2f, 1.8f, 2.2f),
                PartPose.offsetAndRotation(0.0f, 1.7f, 0.0f, 1.45f, 0.0f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("guard", CubeListBuilder.create().texOffs(114, 72).addBox(-4.4f, -1.4f, -1.1f, 8.8f, 1.8f, 2.2f).texOffs(134, 65).addBox(-1.6f, -2.2f, -1.4f, 3.2f, 3.0f, 2.8f),
                PartPose.offset(0.0f, -5.5f, 0.0f));
        PartDefinition p64 = p63.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(91, 0).addBox(-2.3f, -13.0f, -0.6f, 4.6f, 13.0f, 1.2f),
                PartPose.offset(0.0f, -1.6f, 0.0f));
        PartDefinition p65 = p64.addOrReplaceChild("blade1", CubeListBuilder.create().texOffs(138, 33).addBox(-2.8f, -11.0f, -0.5f, 5.6f, 11.0f, 1.0f),
                PartPose.offset(0.0f, -13.0f, 0.0f));
        PartDefinition p66 = p65.addOrReplaceChild("blade2", CubeListBuilder.create().texOffs(31, 72).addBox(-1.9f, -4.0f, -0.45f, 3.8f, 4.0f, 0.9f),
                PartPose.offset(0.0f, -11.0f, 0.0f));
        p66.addOrReplaceChild("blade3", CubeListBuilder.create().texOffs(145, 72).addBox(-1.0f, -2.6f, -0.4f, 2.0f, 2.6f, 0.8f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        p64.addOrReplaceChild("sflame", CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, -26.0f, -3.2f, 0.0f, 26.0f, 6.4f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p63.addOrReplaceChild("prong_r", CubeListBuilder.create().texOffs(92, 72).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.0f, 1.4f),
                PartPose.offsetAndRotation(-4.0f, -0.8f, 0.0f, 0.0f, 0.0f, -0.5f));
        p63.addOrReplaceChild("prong_l", CubeListBuilder.create().texOffs(98, 72).addBox(-0.7f, -2.8f, -0.7f, 1.4f, 3.0f, 1.4f),
                PartPose.offsetAndRotation(4.0f, -0.8f, 0.0f, 0.0f, 0.0f, 0.5f));
        return LayerDefinition.create(mesh, 256, 128);
    }

    /** 부위 이름 → 뿌리에서의 길. */
    static final String SURTR_PATHS = "hips=hips;waist=hips/waist;chest=hips/waist/chest;core=hips/waist/chest/core;belt=hips/belt;buckle=hips/belt/buckle;cloth_f=hips/belt/cloth_f;cloth_b=hips/belt/cloth_b;tasset_r=hips/belt/tasset_r;tasset2_r=hips/belt/tasset_r/tasset2_r;tasset_l=hips/belt/tasset_l;tasset2_l=hips/belt/tasset_l/tasset2_l;neck=hips/waist/chest/neck;head=hips/waist/chest/neck/head;ear_r=hips/waist/chest/neck/head/ear_r;ear_l=hips/waist/chest/neck/head/ear_l;beard0=hips/waist/chest/neck/head/beard0;beard1=hips/waist/chest/neck/head/beard1;beard2=hips/waist/chest/neck/head/beard2;beard3=hips/waist/chest/neck/head/beard3;beard4=hips/waist/chest/neck/head/beard4;mane0=hips/waist/chest/neck/head/mane0;mane1=hips/waist/chest/neck/head/mane1;mane2=hips/waist/chest/neck/head/mane2;mane3=hips/waist/chest/neck/head/mane3;right_arm=hips/waist/chest/right_arm;right_pad=hips/waist/chest/right_arm/right_pad;right_pad2=hips/waist/chest/right_arm/right_pad/right_pad2;right_fore=hips/waist/chest/right_arm/right_fore;right_fist=hips/waist/chest/right_arm/right_fore/right_fist;left_arm=hips/waist/chest/left_arm;left_pad=hips/waist/chest/left_arm/left_pad;left_pad2=hips/waist/chest/left_arm/left_pad/left_pad2;left_fore=hips/waist/chest/left_arm/left_fore;left_fist=hips/waist/chest/left_arm/left_fore/left_fist;right_leg=hips/right_leg;right_shin=hips/right_leg/right_shin;right_knee=hips/right_leg/right_shin/right_knee;right_foot=hips/right_leg/right_shin/right_foot;left_leg=hips/left_leg;left_shin=hips/left_leg/left_shin;left_knee=hips/left_leg/left_shin/left_knee;left_foot=hips/left_leg/left_shin/left_foot;sword=hips/waist/chest/right_arm/right_fore/right_fist/sword;guard=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard;blade=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/blade;blade1=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/blade/blade1;blade2=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/blade/blade1/blade2;blade3=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/blade/blade1/blade2/blade3;sflame=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/blade/sflame;prong_r=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/prong_r;prong_l=hips/waist/chest/right_arm/right_fore/right_fist/sword/guard/prong_l";

    static LayerDefinition hel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(223, 30).addBox(-3.6f, -1.0f, -2.4f, 7.2f, 3.4f, 4.8f),
                PartPose.offset(0.0f, 9.0f, 0.0f));
        PartDefinition p1 = p0.addOrReplaceChild("gown", CubeListBuilder.create().texOffs(0, 30).addBox(-4.4f, 0.0f, -3.1f, 8.8f, 5.0f, 6.2f).texOffs(84, 51).addBox(-1.5f, 0.0f, -3.4f, 3.0f, 4.2f, 0.4f).texOffs(65, 42).addBox(-4.7f, 0.0f, -1.6f, 0.4f, 4.2f, 3.2f).texOffs(73, 42).addBox(4.3f, 0.0f, -1.6f, 0.4f, 4.2f, 3.2f),
                PartPose.offset(0.0f, 1.6f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("gown1", CubeListBuilder.create().texOffs(209, 0).addBox(-5.3f, 0.0f, -3.9f, 10.6f, 5.2f, 7.8f).texOffs(58, 51).addBox(-1.9f, 0.0f, -4.2f, 3.8f, 4.4f, 0.4f).texOffs(47, 42).addBox(-5.6f, 0.0f, -2.0f, 0.4f, 4.4f, 4.0f).texOffs(56, 42).addBox(5.2f, 0.0f, -2.0f, 0.4f, 4.4f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p2.addOrReplaceChild("gown2", CubeListBuilder.create().texOffs(131, 0).addBox(-6.3f, 0.0f, -4.8f, 12.6f, 5.2f, 9.8f).texOffs(238, 42).addBox(-2.3f, 0.0f, -5.1f, 4.6f, 5.2f, 0.4f).texOffs(201, 30).addBox(-6.6f, 0.0f, -2.4f, 0.4f, 5.2f, 4.8f).texOffs(212, 30).addBox(6.2f, 0.0f, -2.4f, 0.4f, 5.2f, 4.8f),
                PartPose.offset(0.0f, 4.2f, 0.0f));
        p0.addOrReplaceChild("train", CubeListBuilder.create().texOffs(176, 0).addBox(-5.0f, 0.0f, 0.0f, 10.0f, 14.4f, 0.5f),
                PartPose.offsetAndRotation(0.0f, 1.5f, 2.6f, 0.42f, 0.0f, 0.0f));
        p0.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(132, 42).addBox(-3.8f, -0.8f, -2.7f, 7.6f, 1.6f, 5.4f).texOffs(150, 51).addBox(-1.1f, -1.3f, -3.1f, 2.2f, 2.6f, 0.8f),
                PartPose.offset(0.0f, -1.0f, 0.0f));
        PartDefinition p6 = p0.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 42).addBox(-3.4f, -4.0f, -2.1f, 6.8f, 4.4f, 4.2f).texOffs(161, 30).addBox(-4.0f, -8.6f, -2.5f, 8.0f, 5.0f, 5.0f).texOffs(126, 51).addBox(-3.2f, -5.2f, -3.1f, 2.9f, 2.2f, 1.0f).texOffs(134, 51).addBox(0.3f, -5.2f, -3.1f, 2.9f, 2.2f, 1.0f),
                PartPose.offset(0.0f, -1.4f, 0.0f));
        PartDefinition p7 = p6.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(123, 30).addBox(-6.2f, -0.8f, -2.9f, 12.4f, 2.8f, 6.4f).texOffs(103, 42).addBox(-5.0f, -1.9f, -1.0f, 10.0f, 2.0f, 4.4f),
                PartPose.offset(0.0f, -8.6f, 0.3f));
        p7.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(5, 0).addBox(-6.0f, 0.0f, 0.0f, 12.0f, 21.0f, 0.6f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 3.2f, 0.13f, 0.0f, 0.0f));
        p7.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(184, 42).addBox(-4.4f, -4.6f, 0.0f, 8.8f, 5.0f, 0.5f).texOffs(225, 51).addBox(-4.4f, -5.1f, -0.1f, 8.8f, 0.8f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -1.4f, 2.4f, -0.32f, 0.0f, 0.0f));
        PartDefinition p10 = p6.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(203, 42).addBox(-1.4f, -2.6f, -1.3f, 2.8f, 3.2f, 2.8f).texOffs(16, 51).addBox(-1.8f, -1.0f, -1.7f, 3.6f, 0.8f, 3.6f),
                PartPose.offset(0.0f, -8.4f, -0.2f));
        PartDefinition p11 = p10.addOrReplaceChild("head", CubeListBuilder.create().texOffs(49, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f).texOffs(77, 30).addBox(-4.4f, -8.5f, -3.6f, 8.8f, 3.0f, 8.0f).texOffs(177, 51).addBox(-4.4f, -8.5f, -4.4f, 8.8f, 1.7f, 1.0f),
                PartPose.offset(0.0f, -2.2f, -0.2f));
        p11.addOrReplaceChild("hair_b", CubeListBuilder.create().texOffs(81, 0).addBox(-4.7f, 0.0f, -0.4f, 9.4f, 14.0f, 1.6f).texOffs(31, 0).addBox(-3.8f, 1.0f, 0.8f, 7.6f, 16.5f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -6.4f, 3.8f, 0.06f, 0.0f, 0.0f));
        PartDefinition p13 = p11.addOrReplaceChild("lock_r", CubeListBuilder.create().texOffs(197, 0).addBox(-0.7f, 0.0f, -1.0f, 1.4f, 11.5f, 1.6f).texOffs(103, 0).addBox(-0.6f, 0.4f, 0.6f, 1.2f, 9.5f, 5.6f),
                PartPose.offsetAndRotation(-4.1f, -7.0f, -3.2f, 0.0f, 0.0f, 0.02f));
        p13.addOrReplaceChild("lock1_r", CubeListBuilder.create().texOffs(89, 42).addBox(-0.55f, 0.0f, -0.9f, 1.1f, 6.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 10.0f, -0.2f, -0.05f, 0.0f, -0.06f));
        PartDefinition p15 = p11.addOrReplaceChild("lock_l", CubeListBuilder.create().texOffs(203, 0).addBox(-0.7f, 0.0f, -1.0f, 1.4f, 11.5f, 1.6f).texOffs(117, 0).addBox(-0.6f, 0.4f, 0.6f, 1.2f, 9.5f, 5.6f),
                PartPose.offsetAndRotation(4.1f, -7.0f, -3.2f, 0.0f, 0.0f, -0.02f));
        p15.addOrReplaceChild("lock1_l", CubeListBuilder.create().texOffs(94, 42).addBox(-0.55f, 0.0f, -0.9f, 1.1f, 6.0f, 1.2f),
                PartPose.offsetAndRotation(0.0f, 10.0f, -0.2f, -0.05f, 0.0f, 0.06f));
        PartDefinition p17 = p11.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(40, 30).addBox(-4.6f, -0.9f, -4.4f, 9.2f, 1.5f, 9.0f).texOffs(156, 51).addBox(-0.9f, -1.6f, -4.9f, 1.8f, 2.6f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -7.4f, -0.4f, -0.06f, 0.0f, 0.0f));
        p17.addOrReplaceChild("tine0", CubeListBuilder.create().texOffs(91, 51).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.6f, 1.0f),
                PartPose.offsetAndRotation(-4.2687f, -0.6f, -0.4941f, -0.0272f, 0.0f, -0.5f));
        PartDefinition p19 = p17.addOrReplaceChild("tine1", CubeListBuilder.create().texOffs(0, 51).addBox(-0.5f, -4.6f, -0.5f, 1.0f, 4.6f, 1.0f),
                PartPose.offsetAndRotation(-3.5389f, -0.6f, -2.329f, -0.0952f, 0.0f, -0.3333f));
        p19.addOrReplaceChild("twig1a", CubeListBuilder.create().texOffs(204, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 0.0f, 0.0f, 0.0f, -0.75f));
        p19.addOrReplaceChild("twig1b", CubeListBuilder.create().texOffs(207, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 0.0f, 0.0f, 0.0f, 0.75f));
        p17.addOrReplaceChild("tine2", CubeListBuilder.create().texOffs(168, 42).addBox(-0.5f, -5.6f, -0.5f, 1.0f, 5.6f, 1.0f),
                PartPose.offsetAndRotation(-1.9984f, -0.6f, -3.6303f, -0.1429f, 0.0f, -0.1667f));
        PartDefinition p23 = p17.addOrReplaceChild("tine3", CubeListBuilder.create().texOffs(99, 42).addBox(-0.5f, -6.6f, -0.5f, 1.0f, 6.6f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -4.1f, -0.16f, 0.0f, 0.0f));
        p23.addOrReplaceChild("twig3a", CubeListBuilder.create().texOffs(210, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, 0.0f, 0.0f, -0.75f));
        p23.addOrReplaceChild("twig3b", CubeListBuilder.create().texOffs(213, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -3.3f, 0.0f, 0.0f, 0.0f, 0.75f));
        p23.addOrReplaceChild("twig3c", CubeListBuilder.create().texOffs(162, 51).addBox(-0.35f, -2.8f, -0.35f, 0.7f, 2.9f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -2.31f, 0.0f, 0.0f, 0.0f, -0.85f));
        p23.addOrReplaceChild("twig3d", CubeListBuilder.create().texOffs(165, 51).addBox(-0.35f, -2.8f, -0.35f, 0.7f, 2.9f, 0.7f),
                PartPose.offsetAndRotation(0.0f, -2.31f, 0.0f, 0.0f, 0.0f, 0.85f));
        p17.addOrReplaceChild("tine4", CubeListBuilder.create().texOffs(172, 42).addBox(-0.5f, -5.6f, -0.5f, 1.0f, 5.6f, 1.0f),
                PartPose.offsetAndRotation(1.9984f, -0.6f, -3.6303f, -0.1429f, 0.0f, 0.1667f));
        PartDefinition p29 = p17.addOrReplaceChild("tine5", CubeListBuilder.create().texOffs(4, 51).addBox(-0.5f, -4.6f, -0.5f, 1.0f, 4.6f, 1.0f),
                PartPose.offsetAndRotation(3.5389f, -0.6f, -2.329f, -0.0952f, 0.0f, 0.3333f));
        p29.addOrReplaceChild("twig5a", CubeListBuilder.create().texOffs(216, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 0.0f, 0.0f, 0.0f, -0.75f));
        p29.addOrReplaceChild("twig5b", CubeListBuilder.create().texOffs(219, 51).addBox(-0.3f, -2.0f, -0.3f, 0.6f, 2.1f, 0.6f),
                PartPose.offsetAndRotation(0.0f, -2.3f, 0.0f, 0.0f, 0.0f, 0.75f));
        p17.addOrReplaceChild("tine6", CubeListBuilder.create().texOffs(95, 51).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.6f, 1.0f),
                PartPose.offsetAndRotation(4.2687f, -0.6f, -0.4941f, -0.0272f, 0.0f, 0.5f));
        PartDefinition p33 = p6.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(187, 30).addBox(-1.6f, -0.8f, -1.7f, 3.2f, 6.2f, 3.4f),
                PartPose.offset(-5.0f, -7.4f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("right_fore", CubeListBuilder.create().texOffs(36, 42).addBox(-1.3f, 0.0f, -1.4f, 2.6f, 5.6f, 2.8f).texOffs(31, 51).addBox(-1.6f, 0.1f, -1.7f, 3.2f, 1.2f, 3.4f).texOffs(45, 51).addBox(-1.5f, 3.6f, -1.6f, 3.0f, 1.1f, 3.2f),
                PartPose.offset(0.0f, 5.2f, 0.0f));
        p33.addOrReplaceChild("right_drape", CubeListBuilder.create().texOffs(111, 30).addBox(-1.8f, 0.0f, -1.0f, 3.6f, 8.0f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 4.4f, 1.2f, 0.25f, 0.0f, 0.0f));
        PartDefinition p36 = p34.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(227, 42).addBox(-1.2f, 0.0f, -1.4f, 2.4f, 2.4f, 2.8f),
                PartPose.offset(0.0f, 5.6f, 0.0f));
        PartDefinition p37 = p6.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(22, 42).addBox(-1.6f, -0.8f, -1.7f, 3.2f, 5.4f, 3.4f).texOffs(76, 51).addBox(-0.9f, 3.0f, -0.9f, 1.8f, 3.0f, 1.8f),
                PartPose.offset(5.0f, -7.4f, 0.0f));
        PartDefinition p38 = p37.addOrReplaceChild("left_fore", CubeListBuilder.create().texOffs(176, 42).addBox(-0.9f, -0.4f, -0.5f, 0.8f, 6.0f, 1.0f).texOffs(180, 42).addBox(0.2f, -0.4f, -0.5f, 0.8f, 6.0f, 1.0f).texOffs(67, 51).addBox(-1.1f, -0.8f, -1.1f, 2.2f, 2.0f, 2.2f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        PartDefinition p39 = p38.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(107, 51).addBox(-1.1f, 0.0f, -1.2f, 2.2f, 1.6f, 2.4f),
                PartPose.offset(0.0f, 5.4f, 0.0f));
        p39.addOrReplaceChild("finger0", CubeListBuilder.create().texOffs(168, 51).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.0f, 0.6f),
                PartPose.offsetAndRotation(-0.8f, 1.3f, -0.9f, 0.0f, 0.0f, 0.25f));
        p39.addOrReplaceChild("finger1", CubeListBuilder.create().texOffs(171, 51).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.4f, 0.6f),
                PartPose.offsetAndRotation(-0.8f, 1.3f, -0.2f, 0.0f, 0.0f, 0.25f));
        p39.addOrReplaceChild("finger2", CubeListBuilder.create().texOffs(174, 51).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 3.1f, 0.6f),
                PartPose.offsetAndRotation(-0.8f, 1.3f, 0.5f, 0.0f, 0.0f, 0.25f));
        p39.addOrReplaceChild("finger3", CubeListBuilder.create().texOffs(222, 51).addBox(-0.3f, 0.0f, -0.3f, 0.6f, 2.4f, 0.6f),
                PartPose.offsetAndRotation(0.9f, 1.3f, -0.6f, 0.0f, 0.0f, -0.45f));
        p39.addOrReplaceChild("palm_fire", CubeListBuilder.create().texOffs(142, 51).addBox(-1.8f, -3.6f, 0.0f, 3.6f, 4.0f, 0.0f).texOffs(81, 42).addBox(0.0f, -3.6f, -1.8f, 0.0f, 4.0f, 3.6f),
                PartPose.offset(0.0f, 3.0f, 0.0f));
        PartDefinition p45 = p36.addOrReplaceChild("staff", CubeListBuilder.create().texOffs(0, 0).addBox(-0.6f, -15.0f, -0.6f, 1.2f, 28.0f, 1.2f).texOffs(248, 42).addBox(-0.9f, -2.0f, -0.9f, 1.8f, 4.0f, 1.8f).texOffs(197, 51).addBox(-0.8f, 12.0f, -0.8f, 1.6f, 1.4f, 1.6f),
                PartPose.offset(0.0f, 1.2f, -0.2f));
        PartDefinition p46 = p45.addOrReplaceChild("staff_top", CubeListBuilder.create().texOffs(117, 51).addBox(-1.1f, -1.4f, -1.1f, 2.2f, 1.8f, 2.2f),
                PartPose.offset(0.0f, -15.0f, 0.0f));
        p46.addOrReplaceChild("orb", CubeListBuilder.create().texOffs(215, 42).addBox(-1.4f, -1.4f, -1.4f, 2.8f, 2.8f, 2.8f),
                PartPose.offsetAndRotation(0.0f, -4.6f, 0.0f, 0.6f, 0.78f, 0.0f));
        p46.addOrReplaceChild("orb_fire", CubeListBuilder.create().texOffs(158, 42).addBox(-2.4f, -6.0f, 0.0f, 4.8f, 7.0f, 0.0f).texOffs(30, 30).addBox(0.0f, -6.0f, -2.4f, 0.0f, 7.0f, 4.8f),
                PartPose.offset(0.0f, -4.0f, 0.0f));
        PartDefinition p49 = p46.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(8, 51).addBox(-0.45f, -4.0f, -0.45f, 0.9f, 4.2f, 0.9f),
                PartPose.offsetAndRotation(-0.8f, -0.8f, 0.0f, 0.0f, 0.0f, -0.75f));
        p49.addOrReplaceChild("claw1_r", CubeListBuilder.create().texOffs(99, 51).addBox(-0.4f, -3.6f, -0.4f, 0.8f, 3.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, 0.0f, 0.0f, 1.1f));
        PartDefinition p51 = p46.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(12, 51).addBox(-0.45f, -4.0f, -0.45f, 0.9f, 4.2f, 0.9f),
                PartPose.offsetAndRotation(0.8f, -0.8f, 0.0f, 0.0f, 0.0f, 0.75f));
        p51.addOrReplaceChild("claw1_l", CubeListBuilder.create().texOffs(103, 51).addBox(-0.4f, -3.6f, -0.4f, 0.8f, 3.8f, 0.8f),
                PartPose.offsetAndRotation(0.0f, -3.8f, 0.0f, 0.0f, 0.0f, -1.1f));
        return LayerDefinition.create(mesh, 256, 128);
    }

    /** 부위 이름 → 뿌리에서의 길. */
    static final String HEL_PATHS = "hips=hips;gown=hips/gown;gown1=hips/gown/gown1;gown2=hips/gown/gown1/gown2;train=hips/train;belt=hips/belt;chest=hips/chest;mantle=hips/chest/mantle;cape=hips/chest/mantle/cape;collar=hips/chest/mantle/collar;neck=hips/chest/neck;head=hips/chest/neck/head;hair_b=hips/chest/neck/head/hair_b;lock_r=hips/chest/neck/head/lock_r;lock1_r=hips/chest/neck/head/lock_r/lock1_r;lock_l=hips/chest/neck/head/lock_l;lock1_l=hips/chest/neck/head/lock_l/lock1_l;crown=hips/chest/neck/head/crown;right_arm=hips/chest/right_arm;right_fore=hips/chest/right_arm/right_fore;right_drape=hips/chest/right_arm/right_drape;right_hand=hips/chest/right_arm/right_fore/right_hand;left_arm=hips/chest/left_arm;left_fore=hips/chest/left_arm/left_fore;left_hand=hips/chest/left_arm/left_fore/left_hand;palm_fire=hips/chest/left_arm/left_fore/left_hand/palm_fire;staff=hips/chest/right_arm/right_fore/right_hand/staff;staff_top=hips/chest/right_arm/right_fore/right_hand/staff/staff_top;orb=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/orb;orb_fire=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/orb_fire;claw_r=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/claw_r;claw1_r=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/claw_r/claw1_r;claw_l=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/claw_l;claw1_l=hips/chest/right_arm/right_fore/right_hand/staff/staff_top/claw_l/claw1_l";

    static LayerDefinition jormungandr() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p0.addOrReplaceChild("fin0", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p0.addOrReplaceChild("quill0r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p0.addOrReplaceChild("quill0l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p4 = root.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p4.addOrReplaceChild("fin1", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p6 = root.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p6.addOrReplaceChild("fin2", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p6.addOrReplaceChild("quill2r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p6.addOrReplaceChild("quill2l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p10 = root.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p10.addOrReplaceChild("fin3", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p12 = root.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p12.addOrReplaceChild("fin4", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p12.addOrReplaceChild("quill4r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p12.addOrReplaceChild("quill4l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p16 = root.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p16.addOrReplaceChild("fin5", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p18 = root.addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p18.addOrReplaceChild("fin6", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p18.addOrReplaceChild("quill6r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p18.addOrReplaceChild("quill6l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p22 = root.addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p22.addOrReplaceChild("fin7", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p24 = root.addOrReplaceChild("seg8", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p24.addOrReplaceChild("fin8", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p24.addOrReplaceChild("quill8r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p24.addOrReplaceChild("quill8l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p28 = root.addOrReplaceChild("seg9", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p28.addOrReplaceChild("fin9", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p30 = root.addOrReplaceChild("seg10", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p30.addOrReplaceChild("fin10", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p30.addOrReplaceChild("quill10r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p30.addOrReplaceChild("quill10l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p34 = root.addOrReplaceChild("seg11", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p34.addOrReplaceChild("fin11", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p36 = root.addOrReplaceChild("seg12", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p36.addOrReplaceChild("fin12", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p36.addOrReplaceChild("quill12r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p36.addOrReplaceChild("quill12l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p40 = root.addOrReplaceChild("seg13", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p40.addOrReplaceChild("fin13", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p42 = root.addOrReplaceChild("seg14", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p42.addOrReplaceChild("fin14", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p42.addOrReplaceChild("quill14r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p42.addOrReplaceChild("quill14l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p46 = root.addOrReplaceChild("seg15", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p46.addOrReplaceChild("fin15", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p48 = root.addOrReplaceChild("seg16", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p48.addOrReplaceChild("fin16", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p48.addOrReplaceChild("quill16r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p48.addOrReplaceChild("quill16l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p52 = root.addOrReplaceChild("seg17", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p52.addOrReplaceChild("fin17", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p54 = root.addOrReplaceChild("seg18", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p54.addOrReplaceChild("fin18", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p54.addOrReplaceChild("quill18r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p54.addOrReplaceChild("quill18l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p58 = root.addOrReplaceChild("seg19", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p58.addOrReplaceChild("fin19", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p60 = root.addOrReplaceChild("seg20", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p60.addOrReplaceChild("fin20", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p60.addOrReplaceChild("quill20r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p60.addOrReplaceChild("quill20l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p64 = root.addOrReplaceChild("seg21", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p64.addOrReplaceChild("fin21", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p66 = root.addOrReplaceChild("seg22", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p66.addOrReplaceChild("fin22", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p66.addOrReplaceChild("quill22r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p66.addOrReplaceChild("quill22l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p70 = root.addOrReplaceChild("seg23", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p70.addOrReplaceChild("fin23", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p72 = root.addOrReplaceChild("seg24", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p72.addOrReplaceChild("fin24", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        p72.addOrReplaceChild("quill24r", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, -4.14f, 3.0f, -0.9f, 0.0f, -0.55f));
        p72.addOrReplaceChild("quill24l", CubeListBuilder.create().texOffs(150, 72).addBox(-0.5f, -3.6f, -0.5f, 1.0f, 3.8f, 1.0f),
                PartPose.offsetAndRotation(3.0f, -4.14f, 3.0f, -0.9f, 0.0f, 0.55f));
        PartDefinition p76 = root.addOrReplaceChild("seg25", CubeListBuilder.create().texOffs(180, 0).addBox(-4.5f, -3.06f, 0.0f, 9.0f, 6.12f, 10.6f).texOffs(102, 0).addBox(-3.24f, -4.5f, 0.02f, 6.48f, 8.82f, 10.55f).texOffs(189, 48).addBox(-1.6f, -5.22f, 0.0f, 3.2f, 1.2f, 10.6f).texOffs(184, 61).addBox(-4.695f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f).texOffs(203, 61).addBox(4.395f, -0.5f, 0.4f, 0.3f, 0.8f, 9.2f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p76.addOrReplaceChild("fin25", CubeListBuilder.create().texOffs(60, 33).addBox(0.0f, -5.2f, 0.0f, 0.0f, 5.4f, 9.4f),
                PartPose.offset(0.0f, -4.95f, 1.0f));
        PartDefinition p78 = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(153, 33).addBox(-2.4f, -2.4f, 0.0f, 4.8f, 4.8f, 9.0f).texOffs(46, 61).addBox(-1.6f, -1.6f, 8.6f, 3.2f, 3.2f, 7.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p78.addOrReplaceChild("fan", CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, -9.0f, 0.0f, 0.0f, 18.0f, 15.0f).texOffs(68, 48).addBox(-7.0f, 0.0f, 1.0f, 14.0f, 0.0f, 12.0f),
                PartPose.offset(0.0f, 0.0f, 10.0f));
        PartDefinition p80 = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(137, 0).addBox(-5.6f, -8.6f, -5.0f, 11.2f, 8.0f, 10.0f).texOffs(120, 48).addBox(-6.4f, -6.2f, -1.5f, 12.8f, 5.0f, 6.5f).texOffs(35, 48).addBox(-4.6f, -8.0f, -11.5f, 9.2f, 5.6f, 7.0f).texOffs(159, 48).addBox(-3.7f, -6.9f, -18.5f, 7.4f, 4.2f, 7.6f).texOffs(117, 33).addBox(-3.0f, -7.6f, -17.5f, 6.0f, 1.2f, 12.0f).texOffs(79, 33).addBox(-2.9f, -2.9f, -18.0f, 5.8f, 0.6f, 13.0f),
                PartPose.offset(0.0f, 0.0f, 0.0f));
        p80.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(0, 61).addBox(-1.4f, -1.0f, -2.6f, 2.8f, 1.8f, 8.5f),
                PartPose.offsetAndRotation(-4.3f, -8.1f, -9.5f, 0.12f, -0.18f, -0.22f));
        p80.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(124, 72).addBox(-0.3f, -1.1f, -1.8f, 0.8f, 2.0f, 3.6f),
                PartPose.offsetAndRotation(-4.7f, -6.2f, -8.2f, 0.0f, -0.1f, 0.0f));
        p80.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(154, 72).addBox(-1.0f, -0.6f, -0.6f, 2.0f, 1.4f, 2.4f),
                PartPose.offsetAndRotation(-1.9f, -7.1f, -18.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p84 = p80.addOrReplaceChild("whisk_r", CubeListBuilder.create().texOffs(181, 33).addBox(-0.25f, -0.25f, 0.0f, 0.5f, 0.5f, 13.0f),
                PartPose.offsetAndRotation(-3.4f, -4.0f, -16.5f, 0.1f, -1.0f, 0.0f));
        p84.addOrReplaceChild("whisk1_r", CubeListBuilder.create().texOffs(67, 61).addBox(-0.2f, -0.2f, 0.0f, 0.4f, 0.4f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 12.7f, -0.35f, 0.5f, 0.0f));
        PartDefinition p86 = p80.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(88, 61).addBox(-1.3f, -1.3f, 0.0f, 2.6f, 2.6f, 7.5f),
                PartPose.offsetAndRotation(-3.9f, -7.6f, 1.5f, 0.55f, -0.38f, 0.0f));
        PartDefinition p87 = p86.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(222, 61).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 7.1f, -0.3f, 0.12f, 0.0f));
        p87.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(18, 72).addBox(-0.65f, -0.65f, 0.0f, 1.3f, 1.3f, 6.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.6f, -0.38f, 0.15f, 0.0f));
        PartDefinition p89 = p80.addOrReplaceChild("shorn_r", CubeListBuilder.create().texOffs(50, 72).addBox(-0.8f, -0.8f, 0.0f, 1.6f, 1.6f, 5.5f),
                PartPose.offsetAndRotation(-5.4f, -5.0f, 2.5f, 0.1f, -0.75f, 0.0f));
        p89.addOrReplaceChild("shorn1_r", CubeListBuilder.create().texOffs(80, 72).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.2f, 0.3f, 0.35f, 0.0f));
        p80.addOrReplaceChild("frill_r", CubeListBuilder.create().texOffs(30, 0).addBox(0.0f, -5.5f, 0.0f, 0.0f, 10.5f, 11.0f),
                PartPose.offsetAndRotation(-6.0f, -4.5f, 2.0f, 0.0f, -0.62f, 0.0f));
        p80.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(142, 72).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.6f, 1.0f),
                PartPose.offsetAndRotation(-2.9f, -3.0f, -17.4f, -0.12f, 0.0f, 0.0f));
        p80.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(178, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.2f, 0.7f),
                PartPose.offset(-3.15f, -3.0f, -14.6f));
        p80.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(181, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offset(-3.4f, -3.0f, -12.2f));
        p80.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(184, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.5f, 0.7f),
                PartPose.offset(-3.65f, -3.0f, -10.0f));
        p80.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(23, 61).addBox(-1.4f, -1.0f, -2.6f, 2.8f, 1.8f, 8.5f),
                PartPose.offsetAndRotation(4.3f, -8.1f, -9.5f, 0.12f, 0.18f, 0.22f));
        p80.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(133, 72).addBox(-0.3f, -1.1f, -1.8f, 0.8f, 2.0f, 3.6f),
                PartPose.offsetAndRotation(4.7f, -6.2f, -8.2f, 0.0f, 0.1f, 0.0f));
        p80.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(163, 72).addBox(-1.0f, -0.6f, -0.6f, 2.0f, 1.4f, 2.4f),
                PartPose.offsetAndRotation(1.9f, -7.1f, -18.2f, 0.3f, 0.0f, 0.0f));
        PartDefinition p99 = p80.addOrReplaceChild("whisk_l", CubeListBuilder.create().texOffs(208, 33).addBox(-0.25f, -0.25f, 0.0f, 0.5f, 0.5f, 13.0f),
                PartPose.offsetAndRotation(3.4f, -4.0f, -16.5f, 0.1f, 1.0f, 0.0f));
        p99.addOrReplaceChild("whisk1_l", CubeListBuilder.create().texOffs(109, 61).addBox(-0.2f, -0.2f, 0.0f, 0.4f, 0.4f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 12.7f, -0.35f, -0.5f, 0.0f));
        PartDefinition p101 = p80.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(130, 61).addBox(-1.3f, -1.3f, 0.0f, 2.6f, 2.6f, 7.5f),
                PartPose.offsetAndRotation(3.9f, -7.6f, 1.5f, 0.55f, 0.38f, 0.0f));
        PartDefinition p102 = p101.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(0, 72).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 7.1f, -0.3f, -0.12f, 0.0f));
        p102.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(34, 72).addBox(-0.65f, -0.65f, 0.0f, 1.3f, 1.3f, 6.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.6f, -0.38f, -0.15f, 0.0f));
        PartDefinition p104 = p80.addOrReplaceChild("shorn_l", CubeListBuilder.create().texOffs(65, 72).addBox(-0.8f, -0.8f, 0.0f, 1.6f, 1.6f, 5.5f),
                PartPose.offsetAndRotation(5.4f, -5.0f, 2.5f, 0.1f, 0.75f, 0.0f));
        p104.addOrReplaceChild("shorn1_l", CubeListBuilder.create().texOffs(91, 72).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 4.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.2f, 0.3f, -0.35f, 0.0f));
        p80.addOrReplaceChild("frill_l", CubeListBuilder.create().texOffs(52, 0).addBox(0.0f, -5.5f, 0.0f, 0.0f, 10.5f, 11.0f),
                PartPose.offsetAndRotation(6.0f, -4.5f, 2.0f, 0.0f, 0.62f, 0.0f));
        p80.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(146, 72).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.6f, 1.0f),
                PartPose.offsetAndRotation(2.9f, -3.0f, -17.4f, -0.12f, 0.0f, 0.0f));
        p80.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(187, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.2f, 0.7f),
                PartPose.offset(3.15f, -3.0f, -14.6f));
        p80.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(190, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.8f, 0.7f),
                PartPose.offset(3.4f, -3.0f, -12.2f));
        p80.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(193, 72).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.5f, 0.7f),
                PartPose.offset(3.65f, -3.0f, -10.0f));
        p80.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(74, 0).addBox(0.0f, -6.5f, 0.0f, 0.0f, 7.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, -8.2f, -8.0f, 0.16f, 0.0f, 0.0f));
        PartDefinition p112 = p80.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 33).addBox(-3.3f, 0.0f, -12.6f, 6.6f, 1.9f, 13.0f).texOffs(151, 61).addBox(-4.6f, -0.6f, -3.0f, 9.2f, 2.8f, 7.0f).texOffs(0, 48).addBox(-2.7f, -0.35f, -12.2f, 5.4f, 0.5f, 12.0f),
                PartPose.offset(0.0f, -2.4f, -5.0f));
        p112.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(40, 33).addBox(0.0f, 0.0f, 0.0f, 0.0f, 4.2f, 10.0f),
                PartPose.offset(0.0f, 1.7f, -11.0f));
        PartDefinition p114 = p112.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(217, 48).addBox(-0.8f, -0.2f, -10.0f, 1.6f, 0.4f, 10.0f),
                PartPose.offsetAndRotation(0.0f, -0.5f, -5.0f, -0.12f, 0.0f, 0.0f));
        p114.addOrReplaceChild("fork_r", CubeListBuilder.create().texOffs(102, 72).addBox(-0.35f, -0.18f, -4.5f, 0.7f, 0.36f, 4.7f),
                PartPose.offsetAndRotation(-0.3f, 0.0f, -9.8f, 0.15f, 0.28f, 0.0f));
        p112.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(172, 72).addBox(-0.35f, -2.6f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -11.6f));
        p112.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(196, 72).addBox(-0.35f, -1.6f, -0.35f, 0.7f, 1.6f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -9.0f));
        p112.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(199, 72).addBox(-0.35f, -1.4f, -0.35f, 0.7f, 1.4f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -6.6f));
        p114.addOrReplaceChild("fork_l", CubeListBuilder.create().texOffs(113, 72).addBox(-0.35f, -0.18f, -4.5f, 0.7f, 0.36f, 4.7f),
                PartPose.offsetAndRotation(0.3f, 0.0f, -9.8f, 0.15f, -0.28f, 0.0f));
        p112.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(175, 72).addBox(-0.35f, -2.6f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -11.6f));
        p112.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(202, 72).addBox(-0.35f, -1.6f, -0.35f, 0.7f, 1.6f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -9.0f));
        p112.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(205, 72).addBox(-0.35f, -1.4f, -0.35f, 0.7f, 1.4f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -6.6f));
        return LayerDefinition.create(mesh, 256, 128);
    }

    /** 부위 이름 → 뿌리에서의 길. */
    static final String JORMUNGANDR_PATHS = "seg0=seg0;fin0=seg0/fin0;seg1=seg1;fin1=seg1/fin1;seg2=seg2;fin2=seg2/fin2;seg3=seg3;fin3=seg3/fin3;seg4=seg4;fin4=seg4/fin4;seg5=seg5;fin5=seg5/fin5;seg6=seg6;fin6=seg6/fin6;seg7=seg7;fin7=seg7/fin7;seg8=seg8;fin8=seg8/fin8;seg9=seg9;fin9=seg9/fin9;seg10=seg10;fin10=seg10/fin10;seg11=seg11;fin11=seg11/fin11;seg12=seg12;fin12=seg12/fin12;seg13=seg13;fin13=seg13/fin13;seg14=seg14;fin14=seg14/fin14;seg15=seg15;fin15=seg15/fin15;seg16=seg16;fin16=seg16/fin16;seg17=seg17;fin17=seg17/fin17;seg18=seg18;fin18=seg18/fin18;seg19=seg19;fin19=seg19/fin19;seg20=seg20;fin20=seg20/fin20;seg21=seg21;fin21=seg21/fin21;seg22=seg22;fin22=seg22/fin22;seg23=seg23;fin23=seg23/fin23;seg24=seg24;fin24=seg24/fin24;seg25=seg25;fin25=seg25/fin25;tail=tail;fan=tail/fan;head=head;eye_r=head/eye_r;nose_r=head/nose_r;whisk_r=head/whisk_r;whisk1_r=head/whisk_r/whisk1_r;shorn_r=head/shorn_r;shorn1_r=head/shorn_r/shorn1_r;frill_r=head/frill_r;eye_l=head/eye_l;nose_l=head/nose_l;whisk_l=head/whisk_l;whisk1_l=head/whisk_l/whisk1_l;shorn_l=head/shorn_l;shorn1_l=head/shorn_l/shorn1_l;frill_l=head/frill_l;crest=head/crest;jaw=head/jaw;beard=head/jaw/beard;tongue=head/jaw/tongue;fork_r=head/jaw/tongue/fork_r;fork_l=head/jaw/tongue/fork_l";

    static LayerDefinition nidhogg() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(70, 0).addBox(-7.0f, -6.5f, -13.0f, 14.0f, 13.0f, 12.0f).texOffs(160, 73).addBox(-6.0f, -6.0f, -1.5f, 12.0f, 10.5f, 9.0f).texOffs(0, 112).addBox(-6.4f, -5.6f, 6.5f, 12.8f, 10.0f, 8.0f).texOffs(0, 0).addBox(-5.0f, -7.6f, -12.0f, 10.0f, 1.6f, 25.0f).texOffs(0, 160).addBox(-5.2f, 5.6f, -11.5f, 10.4f, 1.8f, 9.5f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        p0.addOrReplaceChild("spike0", CubeListBuilder.create().texOffs(9, 198).addBox(-0.8f, -3.9f, -0.8f, 1.6f, 3.9f, 1.6f).texOffs(81, 209).addBox(-0.512f, -5.34f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, -11.0f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(16, 198).addBox(-0.8f, -4.25f, -0.8f, 1.6f, 4.25f, 1.6f).texOffs(86, 209).addBox(-0.512f, -5.69f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, -7.3f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(208, 190).addBox(-0.8f, -4.6f, -0.8f, 1.6f, 4.6f, 1.6f).texOffs(91, 209).addBox(-0.512f, -6.04f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, -3.6f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(23, 198).addBox(-0.8f, -4.25f, -0.8f, 1.6f, 4.25f, 1.6f).texOffs(96, 209).addBox(-0.512f, -5.69f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 0.1f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike4", CubeListBuilder.create().texOffs(30, 198).addBox(-0.8f, -3.9f, -0.8f, 1.6f, 3.9f, 1.6f).texOffs(101, 209).addBox(-0.512f, -5.34f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 3.8f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike5", CubeListBuilder.create().texOffs(37, 198).addBox(-0.8f, -3.55f, -0.8f, 1.6f, 3.55f, 1.6f).texOffs(106, 209).addBox(-0.512f, -4.99f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 7.5f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("spike6", CubeListBuilder.create().texOffs(45, 204).addBox(-0.8f, -3.2f, -0.8f, 1.6f, 3.2f, 1.6f).texOffs(111, 209).addBox(-0.512f, -4.64f, -0.512f, 1.024f, 1.92f, 1.024f),
                PartPose.offsetAndRotation(0.0f, -7.2f, 11.2f, -0.5f, 0.0f, 0.0f));
        p0.addOrReplaceChild("rib0_r", CubeListBuilder.create().texOffs(198, 172).addBox(-0.6f, 0.0f, -0.6f, 0.9f, 7.4f, 1.2f),
                PartPose.offsetAndRotation(-7.0f, -3.0f, -8.5f, 0.12f, 0.0f, 0.06f));
        p0.addOrReplaceChild("rib1_r", CubeListBuilder.create().texOffs(48, 190).addBox(-0.6f, 0.0f, -0.6f, 0.9f, 6.4f, 1.2f),
                PartPose.offsetAndRotation(-7.0f, -2.6f, -5.1f, 0.12f, 0.0f, 0.06f));
        p0.addOrReplaceChild("rib2_r", CubeListBuilder.create().texOffs(215, 190).addBox(-0.6f, 0.0f, -0.6f, 0.9f, 5.4f, 1.2f),
                PartPose.offsetAndRotation(-7.0f, -2.2f, -1.7f, 0.12f, 0.0f, 0.06f));
        PartDefinition p11 = p0.addOrReplaceChild("shoulder_r", CubeListBuilder.create().texOffs(175, 146).addBox(-2.5f, -1.8f, -3.5f, 5.0f, 6.0f, 7.0f),
                PartPose.offsetAndRotation(-6.0f, -4.5f, -8.0f, 0.0f, 0.0f, -0.25f));
        p11.addOrReplaceChild("sspk_r", CubeListBuilder.create().texOffs(52, 204).addBox(-0.7f, -3.4f, -0.7f, 1.4f, 3.4f, 1.4f).texOffs(116, 209).addBox(-0.448f, -4.66f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(-1.6f, -1.4f, 1.0f, -0.5f, 0.0f, -0.7f));
        p0.addOrReplaceChild("rib0_l", CubeListBuilder.create().texOffs(203, 172).addBox(-0.3f, 0.0f, -0.6f, 0.9f, 7.4f, 1.2f),
                PartPose.offsetAndRotation(7.0f, -3.0f, -8.5f, 0.12f, 0.0f, -0.06f));
        p0.addOrReplaceChild("rib1_l", CubeListBuilder.create().texOffs(53, 190).addBox(-0.3f, 0.0f, -0.6f, 0.9f, 6.4f, 1.2f),
                PartPose.offsetAndRotation(7.0f, -2.6f, -5.1f, 0.12f, 0.0f, -0.06f));
        p0.addOrReplaceChild("rib2_l", CubeListBuilder.create().texOffs(220, 190).addBox(-0.3f, 0.0f, -0.6f, 0.9f, 5.4f, 1.2f),
                PartPose.offsetAndRotation(7.0f, -2.2f, -1.7f, 0.12f, 0.0f, -0.06f));
        PartDefinition p16 = p0.addOrReplaceChild("shoulder_l", CubeListBuilder.create().texOffs(199, 146).addBox(-2.5f, -1.8f, -3.5f, 5.0f, 6.0f, 7.0f),
                PartPose.offsetAndRotation(6.0f, -4.5f, -8.0f, 0.0f, 0.0f, 0.25f));
        p16.addOrReplaceChild("sspk_l", CubeListBuilder.create().texOffs(58, 204).addBox(-0.7f, -3.4f, -0.7f, 1.4f, 3.4f, 1.4f).texOffs(120, 209).addBox(-0.448f, -4.66f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(1.6f, -1.4f, 1.0f, -0.5f, 0.0f, 0.7f));
        PartDefinition p18 = p0.addOrReplaceChild("neck0", CubeListBuilder.create().texOffs(195, 112).addBox(-5.0f, -4.2f, -6.2f, 10.0f, 8.8f, 7.0f).texOffs(208, 172).addBox(-3.0f, -5.2f, -6.2f, 6.0f, 1.2f, 6.8f).texOffs(0, 182).addBox(-3.2f, 4.0f, -6.1f, 6.4f, 1.1f, 6.6f),
                PartPose.offsetAndRotation(0.0f, -1.6f, -12.0f, -0.62f, 0.0f, 0.0f));
        p18.addOrReplaceChild("nspk0", CubeListBuilder.create().texOffs(51, 198).addBox(-0.7f, -3.8f, -0.7f, 1.4f, 3.8f, 1.4f).texOffs(124, 209).addBox(-0.448f, -5.06f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -5.0f, -1.6f, -0.62f, 0.0f, 0.0f));
        p18.addOrReplaceChild("nspkb0", CubeListBuilder.create().texOffs(118, 204).addBox(-0.55f, -3.0f, -0.55f, 1.1f, 3.0f, 1.1f).texOffs(220, 209).addBox(-0.352f, -3.99f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -5.0f, -4.4f, -0.62f, 0.0f, 0.0f));
        PartDefinition p21 = p18.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(0, 130).addBox(-4.6f, -3.864f, -6.2f, 9.2f, 8.096f, 7.0f).texOffs(26, 182).addBox(-2.76f, -4.784f, -6.2f, 5.52f, 1.2f, 6.8f).texOffs(51, 182).addBox(-2.944f, 3.68f, -6.1f, 5.888f, 1.1f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.6f, -0.3f, 0.0f, 0.0f));
        p21.addOrReplaceChild("nspk1", CubeListBuilder.create().texOffs(64, 204).addBox(-0.7f, -3.6f, -0.7f, 1.4f, 3.6f, 1.4f).texOffs(128, 209).addBox(-0.448f, -4.86f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -4.6f, -1.6f, -0.62f, 0.0f, 0.0f));
        p21.addOrReplaceChild("nspkb1", CubeListBuilder.create().texOffs(0, 209).addBox(-0.55f, -2.8f, -0.55f, 1.1f, 2.8f, 1.1f).texOffs(223, 209).addBox(-0.352f, -3.79f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -4.6f, -4.4f, -0.62f, 0.0f, 0.0f));
        PartDefinition p24 = p21.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(101, 130).addBox(-4.2f, -3.528f, -6.2f, 8.4f, 7.392f, 7.0f).texOffs(76, 182).addBox(-2.52f, -4.368f, -6.2f, 5.04f, 1.2f, 6.8f).texOffs(100, 182).addBox(-2.688f, 3.36f, -6.1f, 5.376f, 1.1f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.6f, -0.08f, 0.0f, 0.0f));
        p24.addOrReplaceChild("nspk2", CubeListBuilder.create().texOffs(70, 204).addBox(-0.7f, -3.4f, -0.7f, 1.4f, 3.4f, 1.4f).texOffs(132, 209).addBox(-0.448f, -4.66f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -4.2f, -1.6f, -0.62f, 0.0f, 0.0f));
        p24.addOrReplaceChild("nspkb2", CubeListBuilder.create().texOffs(5, 209).addBox(-0.55f, -2.6f, -0.55f, 1.1f, 2.6f, 1.1f).texOffs(226, 209).addBox(-0.352f, -3.59f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -4.2f, -4.4f, -0.62f, 0.0f, 0.0f));
        PartDefinition p27 = p24.addOrReplaceChild("neck3", CubeListBuilder.create().texOffs(0, 146).addBox(-3.8f, -3.192f, -6.2f, 7.6f, 6.688f, 7.0f).texOffs(124, 182).addBox(-2.28f, -3.952f, -6.2f, 4.56f, 1.2f, 6.8f).texOffs(147, 182).addBox(-2.432f, 3.04f, -6.1f, 4.864f, 1.1f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.6f, 0.28f, 0.0f, 0.0f));
        p27.addOrReplaceChild("nspk3", CubeListBuilder.create().texOffs(76, 204).addBox(-0.7f, -3.2f, -0.7f, 1.4f, 3.2f, 1.4f).texOffs(136, 209).addBox(-0.448f, -4.46f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -3.8f, -1.6f, -0.62f, 0.0f, 0.0f));
        p27.addOrReplaceChild("nspkb3", CubeListBuilder.create().texOffs(10, 209).addBox(-0.55f, -2.4f, -0.55f, 1.1f, 2.4f, 1.1f).texOffs(229, 209).addBox(-0.352f, -3.39f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -3.8f, -4.4f, -0.62f, 0.0f, 0.0f));
        PartDefinition p30 = p27.addOrReplaceChild("neck4", CubeListBuilder.create().texOffs(59, 146).addBox(-3.5f, -2.94f, -6.2f, 7.0f, 6.16f, 7.0f).texOffs(193, 182).addBox(-2.1f, -3.64f, -6.2f, 4.2f, 1.2f, 6.8f).texOffs(170, 182).addBox(-2.24f, 2.8f, -6.1f, 4.48f, 1.1f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.6f, 0.36f, 0.0f, 0.0f));
        p30.addOrReplaceChild("nspk4", CubeListBuilder.create().texOffs(82, 204).addBox(-0.7f, -3.0f, -0.7f, 1.4f, 3.0f, 1.4f).texOffs(140, 209).addBox(-0.448f, -4.26f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -3.5f, -1.6f, -0.62f, 0.0f, 0.0f));
        p30.addOrReplaceChild("nspkb4", CubeListBuilder.create().texOffs(15, 209).addBox(-0.55f, -2.2f, -0.55f, 1.1f, 2.2f, 1.1f).texOffs(232, 209).addBox(-0.352f, -3.19f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -3.5f, -4.4f, -0.62f, 0.0f, 0.0f));
        PartDefinition p33 = p30.addOrReplaceChild("head", CubeListBuilder.create().texOffs(81, 112).addBox(-5.0f, -5.5f, -7.0f, 10.0f, 8.0f, 8.5f).texOffs(87, 146).addBox(-4.2f, -6.2f, -10.0f, 8.4f, 3.4f, 9.0f).texOffs(66, 130).addBox(-3.6f, -4.2f, -19.0f, 7.2f, 4.6f, 10.0f).texOffs(131, 160).addBox(-2.6f, -5.0f, -18.0f, 5.2f, 1.4f, 9.5f).texOffs(59, 172).addBox(-4.6f, -1.8f, -11.0f, 9.2f, 3.4f, 5.0f).texOffs(40, 160).addBox(-3.1f, 0.2f, -18.4f, 6.2f, 0.5f, 11.0f),
                PartPose.offsetAndRotation(0.0f, -0.4f, -5.4f, 0.5f, 0.0f, 0.0f));
        PartDefinition p34 = p33.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(197, 130).addBox(-3.2f, 0.0f, -11.0f, 6.4f, 2.0f, 12.0f).texOffs(203, 160).addBox(-4.4f, -1.0f, -2.0f, 8.8f, 3.6f, 6.0f).texOffs(100, 160).addBox(-2.6f, -0.35f, -10.6f, 5.2f, 0.5f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 1.4f, -7.0f, 0.12f, 0.0f, 0.0f));
        p34.addOrReplaceChild("chin", CubeListBuilder.create().texOffs(44, 198).addBox(-0.8f, 0.0f, -0.8f, 1.6f, 4.0f, 1.6f),
                PartPose.offsetAndRotation(0.0f, 1.8f, -9.5f, 0.55f, 0.0f, 0.0f));
        p33.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(245, 190).addBox(-0.5f, -1.0f, -1.6f, 1.0f, 1.9f, 3.2f),
                PartPose.offsetAndRotation(-4.3f, -3.7f, -7.6f, 0.0f, -0.12f, 0.0f));
        p33.addOrReplaceChild("brow_r", CubeListBuilder.create().texOffs(233, 160).addBox(-1.3f, -0.9f, 0.0f, 2.6f, 1.8f, 7.5f),
                PartPose.offsetAndRotation(-3.9f, -5.4f, -10.4f, 0.16f, -0.16f, -0.24f));
        p33.addOrReplaceChild("nose_r", CubeListBuilder.create().texOffs(169, 198).addBox(-0.9f, -0.7f, -0.5f, 1.8f, 1.8f, 2.6f),
                PartPose.offsetAndRotation(-1.8f, -4.6f, -18.7f, 0.35f, 0.0f, 0.0f));
        PartDefinition p39 = p33.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(161, 160).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.5f),
                PartPose.offsetAndRotation(-3.6f, -5.4f, -0.6f, 0.5f, -0.34f, 0.0f));
        PartDefinition p40 = p39.addOrReplaceChild("horn1_r", CubeListBuilder.create().texOffs(21, 172).addBox(-1.15f, -1.15f, 0.0f, 2.3f, 2.3f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 7.1f, -0.32f, 0.1f, 0.0f));
        p40.addOrReplaceChild("horn2_r", CubeListBuilder.create().texOffs(215, 182).addBox(-0.75f, -0.75f, 0.0f, 1.5f, 1.5f, 6.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.6f, -0.42f, 0.16f, 0.0f));
        PartDefinition p42 = p33.addOrReplaceChild("hornb_r", CubeListBuilder.create().texOffs(231, 182).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(-4.8f, -3.0f, -0.4f, 0.15f, -0.7f, 0.0f));
        p42.addOrReplaceChild("hornb1_r", CubeListBuilder.create().texOffs(152, 190).addBox(-0.65f, -0.65f, 0.0f, 1.3f, 1.3f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.6f, 0.22f, 0.35f, 0.0f));
        p34.addOrReplaceChild("hornc_r", CubeListBuilder.create().texOffs(166, 190).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 5.5f),
                PartPose.offsetAndRotation(-4.0f, 1.0f, 2.6f, -0.1f, -0.75f, 0.0f));
        p33.addOrReplaceChild("fang0_r", CubeListBuilder.create().texOffs(123, 204).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 3.6f, 1.1f),
                PartPose.offset(-3.0f, 0.2f, -18.1f));
        p33.addOrReplaceChild("fang1_r", CubeListBuilder.create().texOffs(144, 209).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offset(-3.0f, 0.2f, -15.8f));
        p33.addOrReplaceChild("fang2_r", CubeListBuilder.create().texOffs(65, 209).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.3f, 0.8f),
                PartPose.offset(-3.0f, 0.2f, -13.8f));
        p33.addOrReplaceChild("fang3_r", CubeListBuilder.create().texOffs(235, 209).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.6f, 0.7f),
                PartPose.offset(-3.0f, 0.2f, -11.9f));
        p34.addOrReplaceChild("lfang0_r", CubeListBuilder.create().texOffs(69, 209).addBox(-0.45f, -2.8f, -0.45f, 0.9f, 2.8f, 0.9f),
                PartPose.offset(-2.7f, 0.2f, -10.2f));
        p34.addOrReplaceChild("lfang1_r", CubeListBuilder.create().texOffs(238, 209).addBox(-0.35f, -1.7f, -0.35f, 0.7f, 1.7f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -8.0f));
        p34.addOrReplaceChild("lfang2_r", CubeListBuilder.create().texOffs(241, 209).addBox(-0.35f, -1.9f, -0.35f, 0.7f, 1.9f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -6.0f));
        p34.addOrReplaceChild("lfang3_r", CubeListBuilder.create().texOffs(244, 209).addBox(-0.35f, -1.4f, -0.35f, 0.7f, 1.4f, 0.7f),
                PartPose.offset(-2.7f, 0.2f, -4.2f));
        PartDefinition p53 = p0.addOrReplaceChild("r_arm", CubeListBuilder.create().texOffs(153, 112).addBox(-2.3f, -1.5f, -2.8f, 4.6f, 11.0f, 5.6f),
                PartPose.offsetAndRotation(-6.4f, 2.6f, -9.0f, 0.5f, 0.0f, 0.0f));
        PartDefinition p54 = p53.addOrReplaceChild("r_arm1", CubeListBuilder.create().texOffs(223, 146).addBox(-1.7f, 0.0f, -2.0f, 3.4f, 9.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 8.9f, 0.0f, -0.95f, 0.0f, 0.0f));
        PartDefinition p55 = p54.addOrReplaceChild("r_arm2", CubeListBuilder.create().texOffs(88, 172).addBox(-2.4f, -0.4f, -4.4f, 4.8f, 2.2f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 8.5f, 0.0f, 0.75f, 0.0f, 0.0f));
        p54.addOrReplaceChild("r_armspk", CubeListBuilder.create().texOffs(20, 209).addBox(-0.6f, -2.8f, -0.6f, 1.2f, 2.8f, 1.2f).texOffs(148, 209).addBox(-0.384f, -3.88f, -0.384f, 0.768f, 1.44f, 0.768f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 1.8f, -1.9f, 0.0f, 0.0f));
        p55.addOrReplaceChild("r_armc0", CubeListBuilder.create().texOffs(178, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(-1.7f, 0.5f, -4.0f, 0.35f, 0.18f, 0.0f));
        p55.addOrReplaceChild("r_armc1", CubeListBuilder.create().texOffs(187, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.5f, -4.0f, 0.35f, 0.0f, 0.0f));
        p55.addOrReplaceChild("r_armc2", CubeListBuilder.create().texOffs(196, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(1.7f, 0.5f, -4.0f, 0.35f, -0.18f, 0.0f));
        p55.addOrReplaceChild("r_armc3", CubeListBuilder.create().texOffs(224, 204).addBox(-0.5f, -0.4f, 0.0f, 1.0f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.5f, 1.8f, -0.35f, 0.0f, 0.0f));
        PartDefinition p61 = p0.addOrReplaceChild("r_leg", CubeListBuilder.create().texOffs(130, 50).addBox(-3.2f, -1.5f, -4.2f, 6.4f, 12.5f, 8.4f),
                PartPose.offsetAndRotation(-6.2f, 2.0f, 9.5f, 0.35f, 0.0f, 0.0f));
        PartDefinition p62 = p61.addOrReplaceChild("r_leg1", CubeListBuilder.create().texOffs(163, 130).addBox(-1.9f, 0.0f, -2.3f, 3.8f, 10.0f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 10.4f, 0.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition p63 = p62.addOrReplaceChild("r_leg2", CubeListBuilder.create().texOffs(111, 172).addBox(-2.4f, -0.4f, -4.4f, 4.8f, 2.2f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 9.5f, 0.0f, -0.55f, 0.0f, 0.0f));
        p62.addOrReplaceChild("r_legspk", CubeListBuilder.create().texOffs(25, 209).addBox(-0.6f, -2.8f, -0.6f, 1.2f, 2.8f, 1.2f).texOffs(152, 209).addBox(-0.384f, -3.88f, -0.384f, 0.768f, 1.44f, 0.768f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 2.07f, -1.9f, 0.0f, 0.0f));
        p63.addOrReplaceChild("r_legc0", CubeListBuilder.create().texOffs(205, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(-1.7f, 0.5f, -4.0f, 0.35f, 0.18f, 0.0f));
        p63.addOrReplaceChild("r_legc1", CubeListBuilder.create().texOffs(214, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.5f, -4.0f, 0.35f, 0.0f, 0.0f));
        p63.addOrReplaceChild("r_legc2", CubeListBuilder.create().texOffs(223, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(1.7f, 0.5f, -4.0f, 0.35f, -0.18f, 0.0f));
        p63.addOrReplaceChild("r_legc3", CubeListBuilder.create().texOffs(231, 204).addBox(-0.5f, -0.4f, 0.0f, 1.0f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.5f, 1.8f, -0.35f, 0.0f, 0.0f));
        PartDefinition p69 = p0.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(58, 190).addBox(-20.0f, -1.7f, -1.7f, 20.0f, 3.4f, 3.4f).texOffs(0, 73).addBox(-20.0f, 0.0f, 1.2f, 20.0f, 0.0f, 20.0f),
                PartPose.offset(-6.2f, -5.6f, -8.5f));
        PartDefinition p70 = p69.addOrReplaceChild("r_tip", CubeListBuilder.create().texOffs(63, 198).addBox(-24.0f, -1.2f, -1.2f, 24.0f, 2.4f, 2.4f).texOffs(0, 27).addBox(-24.0f, 0.02f, 0.8f, 24.0f, 0.0f, 23.0f),
                PartPose.offset(-19.4f, 0.0f, 0.0f));
        p70.addOrReplaceChild("r_thumb", CubeListBuilder.create().texOffs(88, 204).addBox(-0.7f, -3.6f, -0.7f, 1.4f, 3.6f, 1.4f).texOffs(156, 209).addBox(-0.448f, -4.86f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -0.8f, 0.7f, 0.0f, 0.0f));
        PartDefinition p72 = p70.addOrReplaceChild("r_end", CubeListBuilder.create().texOffs(148, 204).addBox(-17.0f, -0.8f, -0.8f, 17.0f, 1.6f, 1.6f).texOffs(0, 93).addBox(-17.0f, 0.04f, 0.5f, 17.0f, 0.0f, 19.0f),
                PartPose.offset(-23.6f, 0.0f, 0.0f));
        p69.addOrReplaceChild("r_fing0", CubeListBuilder.create().texOffs(46, 50).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 19.5f),
                PartPose.offsetAndRotation(-19.0f, 0.1f, 0.6f, 0.0f, 0.12f, 0.0f));
        p70.addOrReplaceChild("r_fing1", CubeListBuilder.create().texOffs(122, 0).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 22.0f),
                PartPose.offsetAndRotation(-12.0f, 0.1f, 0.6f, 0.0f, -0.1f, 0.0f));
        p70.addOrReplaceChild("r_fing2", CubeListBuilder.create().texOffs(188, 27).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 21.5f),
                PartPose.offset(-23.0f, 0.1f, 0.6f));
        p72.addOrReplaceChild("r_fing3", CubeListBuilder.create().texOffs(144, 93).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 17.5f),
                PartPose.offsetAndRotation(-9.0f, 0.1f, 0.6f, 0.0f, -0.16f, 0.0f));
        p33.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(0, 198).addBox(-0.5f, -1.0f, -1.6f, 1.0f, 1.9f, 3.2f),
                PartPose.offsetAndRotation(4.3f, -3.7f, -7.6f, 0.0f, 0.12f, 0.0f));
        p33.addOrReplaceChild("brow_l", CubeListBuilder.create().texOffs(0, 172).addBox(-1.3f, -0.9f, 0.0f, 2.6f, 1.8f, 7.5f),
                PartPose.offsetAndRotation(3.9f, -5.4f, -10.4f, 0.16f, 0.16f, 0.24f));
        p33.addOrReplaceChild("nose_l", CubeListBuilder.create().texOffs(232, 198).addBox(-0.9f, -0.7f, -0.5f, 1.8f, 1.8f, 2.6f),
                PartPose.offsetAndRotation(1.8f, -4.6f, -18.7f, 0.35f, 0.0f, 0.0f));
        PartDefinition p80 = p33.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(182, 160).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.5f),
                PartPose.offsetAndRotation(3.6f, -5.4f, -0.6f, 0.5f, 0.34f, 0.0f));
        PartDefinition p81 = p80.addOrReplaceChild("horn1_l", CubeListBuilder.create().texOffs(40, 172).addBox(-1.15f, -1.15f, 0.0f, 2.3f, 2.3f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 7.1f, -0.32f, -0.1f, 0.0f));
        p81.addOrReplaceChild("horn2_l", CubeListBuilder.create().texOffs(0, 190).addBox(-0.75f, -0.75f, 0.0f, 1.5f, 1.5f, 6.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.6f, -0.42f, -0.16f, 0.0f));
        PartDefinition p83 = p33.addOrReplaceChild("hornb_l", CubeListBuilder.create().texOffs(16, 190).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(4.8f, -3.0f, -0.4f, 0.15f, 0.7f, 0.0f));
        p83.addOrReplaceChild("hornb1_l", CubeListBuilder.create().texOffs(180, 190).addBox(-0.65f, -0.65f, 0.0f, 1.3f, 1.3f, 5.5f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.6f, 0.22f, -0.35f, 0.0f));
        p34.addOrReplaceChild("hornc_l", CubeListBuilder.create().texOffs(194, 190).addBox(-0.7f, -0.7f, 0.0f, 1.4f, 1.4f, 5.5f),
                PartPose.offsetAndRotation(4.0f, 1.0f, 2.6f, -0.1f, 0.75f, 0.0f));
        p33.addOrReplaceChild("fang0_l", CubeListBuilder.create().texOffs(128, 204).addBox(-0.55f, 0.0f, -0.55f, 1.1f, 3.6f, 1.1f),
                PartPose.offset(3.0f, 0.2f, -18.1f));
        p33.addOrReplaceChild("fang1_l", CubeListBuilder.create().texOffs(160, 209).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 1.8f, 0.8f),
                PartPose.offset(3.0f, 0.2f, -15.8f));
        p33.addOrReplaceChild("fang2_l", CubeListBuilder.create().texOffs(73, 209).addBox(-0.4f, 0.0f, -0.4f, 0.8f, 2.3f, 0.8f),
                PartPose.offset(3.0f, 0.2f, -13.8f));
        p33.addOrReplaceChild("fang3_l", CubeListBuilder.create().texOffs(247, 209).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 1.6f, 0.7f),
                PartPose.offset(3.0f, 0.2f, -11.9f));
        p34.addOrReplaceChild("lfang0_l", CubeListBuilder.create().texOffs(77, 209).addBox(-0.45f, -2.8f, -0.45f, 0.9f, 2.8f, 0.9f),
                PartPose.offset(2.7f, 0.2f, -10.2f));
        p34.addOrReplaceChild("lfang1_l", CubeListBuilder.create().texOffs(250, 209).addBox(-0.35f, -1.7f, -0.35f, 0.7f, 1.7f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -8.0f));
        p34.addOrReplaceChild("lfang2_l", CubeListBuilder.create().texOffs(253, 209).addBox(-0.35f, -1.9f, -0.35f, 0.7f, 1.9f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -6.0f));
        p34.addOrReplaceChild("lfang3_l", CubeListBuilder.create().texOffs(0, 213).addBox(-0.35f, -1.4f, -0.35f, 0.7f, 1.4f, 0.7f),
                PartPose.offset(2.7f, 0.2f, -4.2f));
        PartDefinition p94 = p0.addOrReplaceChild("l_arm", CubeListBuilder.create().texOffs(174, 112).addBox(-2.3f, -1.5f, -2.8f, 4.6f, 11.0f, 5.6f),
                PartPose.offsetAndRotation(6.4f, 2.6f, -9.0f, 0.5f, 0.0f, 0.0f));
        PartDefinition p95 = p94.addOrReplaceChild("l_arm1", CubeListBuilder.create().texOffs(238, 146).addBox(-1.7f, 0.0f, -2.0f, 3.4f, 9.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 8.9f, 0.0f, -0.95f, 0.0f, 0.0f));
        PartDefinition p96 = p95.addOrReplaceChild("l_arm2", CubeListBuilder.create().texOffs(134, 172).addBox(-2.4f, -0.4f, -4.4f, 4.8f, 2.2f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 8.5f, 0.0f, 0.75f, 0.0f, 0.0f));
        p95.addOrReplaceChild("l_armspk", CubeListBuilder.create().texOffs(30, 209).addBox(-0.6f, -2.8f, -0.6f, 1.2f, 2.8f, 1.2f).texOffs(164, 209).addBox(-0.384f, -3.88f, -0.384f, 0.768f, 1.44f, 0.768f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 1.8f, -1.9f, 0.0f, 0.0f));
        p96.addOrReplaceChild("l_armc0", CubeListBuilder.create().texOffs(241, 198).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(-1.7f, 0.5f, -4.0f, 0.35f, 0.18f, 0.0f));
        p96.addOrReplaceChild("l_armc1", CubeListBuilder.create().texOffs(0, 204).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.5f, -4.0f, 0.35f, 0.0f, 0.0f));
        p96.addOrReplaceChild("l_armc2", CubeListBuilder.create().texOffs(9, 204).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(1.7f, 0.5f, -4.0f, 0.35f, -0.18f, 0.0f));
        p96.addOrReplaceChild("l_armc3", CubeListBuilder.create().texOffs(238, 204).addBox(-0.5f, -0.4f, 0.0f, 1.0f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.5f, 1.8f, -0.35f, 0.0f, 0.0f));
        PartDefinition p102 = p0.addOrReplaceChild("l_leg", CubeListBuilder.create().texOffs(160, 50).addBox(-3.2f, -1.5f, -4.2f, 6.4f, 12.5f, 8.4f),
                PartPose.offsetAndRotation(6.2f, 2.0f, 9.5f, 0.35f, 0.0f, 0.0f));
        PartDefinition p103 = p102.addOrReplaceChild("l_leg1", CubeListBuilder.create().texOffs(180, 130).addBox(-1.9f, 0.0f, -2.3f, 3.8f, 10.0f, 4.6f),
                PartPose.offsetAndRotation(0.0f, 10.4f, 0.0f, 0.75f, 0.0f, 0.0f));
        PartDefinition p104 = p103.addOrReplaceChild("l_leg2", CubeListBuilder.create().texOffs(157, 172).addBox(-2.4f, -0.4f, -4.4f, 4.8f, 2.2f, 6.6f),
                PartPose.offsetAndRotation(0.0f, 9.5f, 0.0f, -0.55f, 0.0f, 0.0f));
        p103.addOrReplaceChild("l_legspk", CubeListBuilder.create().texOffs(35, 209).addBox(-0.6f, -2.8f, -0.6f, 1.2f, 2.8f, 1.2f).texOffs(168, 209).addBox(-0.384f, -3.88f, -0.384f, 0.768f, 1.44f, 0.768f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 2.07f, -1.9f, 0.0f, 0.0f));
        p104.addOrReplaceChild("l_legc0", CubeListBuilder.create().texOffs(18, 204).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(-1.7f, 0.5f, -4.0f, 0.35f, 0.18f, 0.0f));
        p104.addOrReplaceChild("l_legc1", CubeListBuilder.create().texOffs(27, 204).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(0.0f, 0.5f, -4.0f, 0.35f, 0.0f, 0.0f));
        p104.addOrReplaceChild("l_legc2", CubeListBuilder.create().texOffs(36, 204).addBox(-0.6f, -0.5f, -3.0f, 1.2f, 1.4f, 3.2f),
                PartPose.offsetAndRotation(1.7f, 0.5f, -4.0f, 0.35f, -0.18f, 0.0f));
        p104.addOrReplaceChild("l_legc3", CubeListBuilder.create().texOffs(245, 204).addBox(-0.5f, -0.4f, 0.0f, 1.0f, 1.2f, 2.4f),
                PartPose.offsetAndRotation(0.0f, 0.5f, 1.8f, -0.35f, 0.0f, 0.0f));
        PartDefinition p110 = p0.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(105, 190).addBox(0.0f, -1.7f, -1.7f, 20.0f, 3.4f, 3.4f).texOffs(80, 73).addBox(0.0f, 0.0f, 1.2f, 20.0f, 0.0f, 20.0f),
                PartPose.offset(6.2f, -5.6f, -8.5f));
        PartDefinition p111 = p110.addOrReplaceChild("l_tip", CubeListBuilder.create().texOffs(116, 198).addBox(0.0f, -1.2f, -1.2f, 24.0f, 2.4f, 2.4f).texOffs(94, 27).addBox(0.0f, 0.02f, 0.8f, 24.0f, 0.0f, 23.0f),
                PartPose.offset(19.4f, 0.0f, 0.0f));
        p111.addOrReplaceChild("l_thumb", CubeListBuilder.create().texOffs(94, 204).addBox(-0.7f, -3.6f, -0.7f, 1.4f, 3.6f, 1.4f).texOffs(172, 209).addBox(-0.448f, -4.86f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -0.6f, -0.8f, 0.7f, 0.0f, 0.0f));
        PartDefinition p113 = p111.addOrReplaceChild("l_end", CubeListBuilder.create().texOffs(186, 204).addBox(0.0f, -0.8f, -0.8f, 17.0f, 1.6f, 1.6f).texOffs(72, 93).addBox(0.0f, 0.04f, 0.5f, 17.0f, 0.0f, 19.0f),
                PartPose.offset(23.6f, 0.0f, 0.0f));
        p110.addOrReplaceChild("l_fing0", CubeListBuilder.create().texOffs(88, 50).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 19.5f),
                PartPose.offsetAndRotation(19.0f, 0.1f, 0.6f, 0.0f, -0.12f, 0.0f));
        p111.addOrReplaceChild("l_fing1", CubeListBuilder.create().texOffs(169, 0).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 22.0f),
                PartPose.offsetAndRotation(12.0f, 0.1f, 0.6f, 0.0f, 0.1f, 0.0f));
        p111.addOrReplaceChild("l_fing2", CubeListBuilder.create().texOffs(0, 50).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 21.5f),
                PartPose.offset(23.0f, 0.1f, 0.6f));
        p113.addOrReplaceChild("l_fing3", CubeListBuilder.create().texOffs(182, 93).addBox(-0.55f, -0.55f, 0.0f, 1.1f, 1.1f, 17.5f),
                PartPose.offsetAndRotation(9.0f, 0.1f, 0.6f, 0.0f, 0.16f, 0.0f));
        PartDefinition p118 = p0.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(42, 112).addBox(-5.0f, -4.3f, 0.0f, 10.0f, 8.6f, 9.1f),
                PartPose.offsetAndRotation(0.0f, -0.8f, 13.6f, -0.05f, 0.0f, 0.0f));
        p118.addOrReplaceChild("tspk0", CubeListBuilder.create().texOffs(57, 198).addBox(-0.7f, -3.8f, -0.7f, 1.4f, 3.8f, 1.4f).texOffs(176, 209).addBox(-0.448f, -5.06f, -0.448f, 0.896f, 1.68f, 0.896f),
                PartPose.offsetAndRotation(0.0f, -4.3f, 2.4f, -0.7f, 0.0f, 0.0f));
        p118.addOrReplaceChild("tspkb0", CubeListBuilder.create().texOffs(100, 204).addBox(-0.65f, -3.4f, -0.65f, 1.3f, 3.4f, 1.3f).texOffs(180, 209).addBox(-0.416f, -4.57f, -0.416f, 0.832f, 1.56f, 0.832f),
                PartPose.offsetAndRotation(0.0f, -4.3f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p121 = p118.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(118, 112).addBox(-4.2f, -3.612f, 0.0f, 8.4f, 7.224f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.1f, 0.0f, 0.0f));
        p121.addOrReplaceChild("tspk1", CubeListBuilder.create().texOffs(106, 204).addBox(-0.67f, -3.52f, -0.67f, 1.34f, 3.52f, 1.34f).texOffs(184, 209).addBox(-0.4288f, -4.726f, -0.4288f, 0.8576f, 1.608f, 0.8576f),
                PartPose.offsetAndRotation(0.0f, -3.612f, 2.4f, -0.7f, 0.0f, 0.0f));
        p121.addOrReplaceChild("tspkb1", CubeListBuilder.create().texOffs(133, 204).addBox(-0.62f, -3.12f, -0.62f, 1.24f, 3.12f, 1.24f).texOffs(188, 209).addBox(-0.3968f, -4.236f, -0.3968f, 0.7936f, 1.488f, 0.7936f),
                PartPose.offsetAndRotation(0.0f, -3.612f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p124 = p121.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(33, 130).addBox(-3.528f, -3.0341f, 0.0f, 7.056f, 6.0682f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.1f, 0.0f, 0.0f));
        p124.addOrReplaceChild("tspk2", CubeListBuilder.create().texOffs(112, 204).addBox(-0.64f, -3.24f, -0.64f, 1.28f, 3.24f, 1.28f).texOffs(192, 209).addBox(-0.4096f, -4.392f, -0.4096f, 0.8192f, 1.536f, 0.8192f),
                PartPose.offsetAndRotation(0.0f, -3.0341f, 2.4f, -0.7f, 0.0f, 0.0f));
        p124.addOrReplaceChild("tspkb2", CubeListBuilder.create().texOffs(138, 204).addBox(-0.59f, -2.84f, -0.59f, 1.18f, 2.84f, 1.18f).texOffs(196, 209).addBox(-0.3776f, -3.902f, -0.3776f, 0.7552f, 1.416f, 0.7552f),
                PartPose.offsetAndRotation(0.0f, -3.0341f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p127 = p124.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(132, 130).addBox(-2.9635f, -2.5486f, 0.0f, 5.927f, 5.0973f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.07f, 0.0f, 0.0f));
        p127.addOrReplaceChild("tspk3", CubeListBuilder.create().texOffs(143, 204).addBox(-0.61f, -2.96f, -0.61f, 1.22f, 2.96f, 1.22f).texOffs(200, 209).addBox(-0.3904f, -4.058f, -0.3904f, 0.7808f, 1.464f, 0.7808f),
                PartPose.offsetAndRotation(0.0f, -2.5486f, 2.4f, -0.7f, 0.0f, 0.0f));
        p127.addOrReplaceChild("tspkb3", CubeListBuilder.create().texOffs(40, 209).addBox(-0.56f, -2.56f, -0.56f, 1.12f, 2.56f, 1.12f).texOffs(3, 213).addBox(-0.3584f, -3.568f, -0.3584f, 0.7168f, 1.344f, 0.7168f),
                PartPose.offsetAndRotation(0.0f, -2.5486f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p130 = p127.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(30, 146).addBox(-2.4894f, -2.1408f, 0.0f, 4.9787f, 4.2817f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, 0.04f, 0.0f, 0.0f));
        p130.addOrReplaceChild("tspk4", CubeListBuilder.create().texOffs(45, 209).addBox(-0.58f, -2.68f, -0.58f, 1.16f, 2.68f, 1.16f).texOffs(6, 213).addBox(-0.3712f, -3.724f, -0.3712f, 0.7424f, 1.392f, 0.7424f),
                PartPose.offsetAndRotation(0.0f, -2.1408f, 2.4f, -0.7f, 0.0f, 0.0f));
        p130.addOrReplaceChild("tspkb4", CubeListBuilder.create().texOffs(50, 209).addBox(-0.53f, -2.28f, -0.53f, 1.06f, 2.28f, 1.06f).texOffs(12, 213).addBox(-0.3392f, -3.234f, -0.3392f, 0.6784f, 1.272f, 0.6784f),
                PartPose.offsetAndRotation(0.0f, -2.1408f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p133 = p130.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(122, 146).addBox(-2.0911f, -1.7983f, 0.0f, 4.1821f, 3.5966f, 9.1f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        p133.addOrReplaceChild("tspk5", CubeListBuilder.create().texOffs(55, 209).addBox(-0.55f, -2.4f, -0.55f, 1.1f, 2.4f, 1.1f).texOffs(9, 213).addBox(-0.352f, -3.39f, -0.352f, 0.704f, 1.32f, 0.704f),
                PartPose.offsetAndRotation(0.0f, -1.7983f, 2.4f, -0.7f, 0.0f, 0.0f));
        p133.addOrReplaceChild("tspkb5", CubeListBuilder.create().texOffs(204, 209).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f).texOffs(15, 213).addBox(-0.32f, -2.9f, -0.32f, 0.64f, 1.2f, 0.64f),
                PartPose.offsetAndRotation(0.0f, -1.7983f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p136 = p133.addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(149, 146).addBox(-1.7565f, -1.5106f, 0.0f, 3.513f, 3.0212f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, -0.05f, 0.0f, 0.0f));
        p136.addOrReplaceChild("tspk6", CubeListBuilder.create().texOffs(60, 209).addBox(-0.52f, -2.12f, -0.52f, 1.04f, 2.12f, 1.04f).texOffs(18, 213).addBox(-0.3328f, -3.056f, -0.3328f, 0.6656f, 1.248f, 0.6656f),
                PartPose.offsetAndRotation(0.0f, -1.5106f, 2.4f, -0.7f, 0.0f, 0.0f));
        p136.addOrReplaceChild("tspkb6", CubeListBuilder.create().texOffs(208, 209).addBox(-0.47f, -1.72f, -0.47f, 0.94f, 1.72f, 0.94f).texOffs(21, 213).addBox(-0.3008f, -2.566f, -0.3008f, 0.6016f, 1.128f, 0.6016f),
                PartPose.offsetAndRotation(0.0f, -1.5106f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p139 = p136.addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(75, 160).addBox(-1.4755f, -1.2689f, 0.0f, 2.9509f, 2.5378f, 9.1f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 8.0f, -0.08f, 0.0f, 0.0f));
        p139.addOrReplaceChild("tspk7", CubeListBuilder.create().texOffs(212, 209).addBox(-0.49f, -1.84f, -0.49f, 0.98f, 1.84f, 0.98f).texOffs(24, 213).addBox(-0.3136f, -2.722f, -0.3136f, 0.6272f, 1.176f, 0.6272f),
                PartPose.offsetAndRotation(0.0f, -1.2689f, 2.4f, -0.7f, 0.0f, 0.0f));
        p139.addOrReplaceChild("tspkb7", CubeListBuilder.create().texOffs(216, 209).addBox(-0.44f, -1.44f, -0.44f, 0.88f, 1.44f, 0.88f).texOffs(27, 213).addBox(-0.2816f, -2.232f, -0.2816f, 0.5632f, 1.056f, 0.5632f),
                PartPose.offsetAndRotation(0.0f, -1.2689f, 6.4f, -0.7f, 0.0f, 0.0f));
        PartDefinition p142 = p139.addOrReplaceChild("mace", CubeListBuilder.create().texOffs(180, 172).addBox(-1.7f, -1.7f, 0.0f, 3.4f, 3.4f, 5.6f).texOffs(32, 190).addBox(-0.8f, -0.8f, 5.0f, 1.6f, 1.6f, 6.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        p142.addOrReplaceChild("mspk0", CubeListBuilder.create().texOffs(225, 190).addBox(-0.6f, -5.0f, -0.6f, 1.2f, 5.2f, 1.2f),
                PartPose.offsetAndRotation(0.9242f, 0.9143f, 2.4f, 0.0f, 0.0f, 2.3508f));
        p142.addOrReplaceChild("mspk1", CubeListBuilder.create().texOffs(230, 190).addBox(-0.6f, -5.0f, -0.6f, 1.2f, 5.2f, 1.2f),
                PartPose.offsetAndRotation(-0.9143f, 0.9242f, 2.4f, 0.0f, 0.0f, 3.9216f));
        p142.addOrReplaceChild("mspk2", CubeListBuilder.create().texOffs(235, 190).addBox(-0.6f, -5.0f, -0.6f, 1.2f, 5.2f, 1.2f),
                PartPose.offsetAndRotation(-0.9242f, -0.9143f, 2.4f, 0.0f, 0.0f, 5.4924f));
        p142.addOrReplaceChild("mspk3", CubeListBuilder.create().texOffs(240, 190).addBox(-0.6f, -5.0f, -0.6f, 1.2f, 5.2f, 1.2f),
                PartPose.offsetAndRotation(0.9143f, -0.9242f, 2.4f, 0.0f, 0.0f, 7.0632f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    /** 부위 이름 → 뿌리에서의 길. */
    static final String NIDHOGG_PATHS = "body=body;rib0_r=body/rib0_r;rib1_r=body/rib1_r;rib2_r=body/rib2_r;shoulder_r=body/shoulder_r;rib0_l=body/rib0_l;rib1_l=body/rib1_l;rib2_l=body/rib2_l;shoulder_l=body/shoulder_l;neck0=body/neck0;neck1=body/neck0/neck1;neck2=body/neck0/neck1/neck2;neck3=body/neck0/neck1/neck2/neck3;neck4=body/neck0/neck1/neck2/neck3/neck4;head=body/neck0/neck1/neck2/neck3/neck4/head;jaw=body/neck0/neck1/neck2/neck3/neck4/head/jaw;chin=body/neck0/neck1/neck2/neck3/neck4/head/jaw/chin;eye_r=body/neck0/neck1/neck2/neck3/neck4/head/eye_r;nose_r=body/neck0/neck1/neck2/neck3/neck4/head/nose_r;r_arm=body/r_arm;r_arm1=body/r_arm/r_arm1;r_arm2=body/r_arm/r_arm1/r_arm2;r_armc0=body/r_arm/r_arm1/r_arm2/r_armc0;r_armc1=body/r_arm/r_arm1/r_arm2/r_armc1;r_armc2=body/r_arm/r_arm1/r_arm2/r_armc2;r_armc3=body/r_arm/r_arm1/r_arm2/r_armc3;r_leg=body/r_leg;r_leg1=body/r_leg/r_leg1;r_leg2=body/r_leg/r_leg1/r_leg2;r_legc0=body/r_leg/r_leg1/r_leg2/r_legc0;r_legc1=body/r_leg/r_leg1/r_leg2/r_legc1;r_legc2=body/r_leg/r_leg1/r_leg2/r_legc2;r_legc3=body/r_leg/r_leg1/r_leg2/r_legc3;r_wing=body/r_wing;r_tip=body/r_wing/r_tip;r_thumb=body/r_wing/r_tip/r_thumb;r_end=body/r_wing/r_tip/r_end;r_fing0=body/r_wing/r_fing0;r_fing1=body/r_wing/r_tip/r_fing1;r_fing2=body/r_wing/r_tip/r_fing2;r_fing3=body/r_wing/r_tip/r_end/r_fing3;eye_l=body/neck0/neck1/neck2/neck3/neck4/head/eye_l;nose_l=body/neck0/neck1/neck2/neck3/neck4/head/nose_l;l_arm=body/l_arm;l_arm1=body/l_arm/l_arm1;l_arm2=body/l_arm/l_arm1/l_arm2;l_armc0=body/l_arm/l_arm1/l_arm2/l_armc0;l_armc1=body/l_arm/l_arm1/l_arm2/l_armc1;l_armc2=body/l_arm/l_arm1/l_arm2/l_armc2;l_armc3=body/l_arm/l_arm1/l_arm2/l_armc3;l_leg=body/l_leg;l_leg1=body/l_leg/l_leg1;l_leg2=body/l_leg/l_leg1/l_leg2;l_legc0=body/l_leg/l_leg1/l_leg2/l_legc0;l_legc1=body/l_leg/l_leg1/l_leg2/l_legc1;l_legc2=body/l_leg/l_leg1/l_leg2/l_legc2;l_legc3=body/l_leg/l_leg1/l_leg2/l_legc3;l_wing=body/l_wing;l_tip=body/l_wing/l_tip;l_thumb=body/l_wing/l_tip/l_thumb;l_end=body/l_wing/l_tip/l_end;l_fing0=body/l_wing/l_fing0;l_fing1=body/l_wing/l_tip/l_fing1;l_fing2=body/l_wing/l_tip/l_fing2;l_fing3=body/l_wing/l_tip/l_end/l_fing3;tail0=body/tail0;tail1=body/tail0/tail1;tail2=body/tail0/tail1/tail2;tail3=body/tail0/tail1/tail2/tail3;tail4=body/tail0/tail1/tail2/tail3/tail4;tail5=body/tail0/tail1/tail2/tail3/tail4/tail5;tail6=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6;tail7=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7;mace=body/tail0/tail1/tail2/tail3/tail4/tail5/tail6/tail7/mace";
}
