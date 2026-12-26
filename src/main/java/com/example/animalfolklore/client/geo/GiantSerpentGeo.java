package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** giant_serpent (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class GiantSerpentGeo {
    private GiantSerpentGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "mid=mid;bk0=mid/bk0;bk1=mid/bk0/bk1;bk2=mid/bk0/bk1/bk2;bk3=mid/bk0/bk1/bk2/bk3;bk4=mid/bk0/bk1/bk2/bk3/bk4;bk5=mid/bk0/bk1/bk2/bk3/bk4/bk5;bk6=mid/bk0/bk1/bk2/bk3/bk4/bk5/bk6;tipt=mid/bk0/bk1/bk2/bk3/bk4/bk5/bk6/tipt;fr0=mid/fr0;fr1=mid/fr0/fr1;fr2=mid/fr0/fr1/fr2;fr3=mid/fr0/fr1/fr2/fr3;head=mid/fr0/fr1/fr2/fr3/head;jaw=mid/fr0/fr1/fr2/fr3/head/jaw;eyes_r=mid/fr0/fr1/fr2/fr3/head/eyes_r;eyes_l=mid/fr0/fr1/fr2/fr3/head/eyes_l;tongue=mid/fr0/fr1/fr2/fr3/head/tongue";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("mid", CubeListBuilder.create(),
                PartPose.offset(0.0f, 24.0f, 2.0f));
        PartDefinition p1 = p0.addOrReplaceChild("bk0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -6.02f, 0.0f, 7.0f, 6.02f, 6.4f).texOffs(90, 13).addBox(-2.6f, -6.57f, 0.2f, 5.2f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.55f, 0.0f));
        PartDefinition p2 = p1.addOrReplaceChild("bk1", CubeListBuilder.create().texOffs(27, 0).addBox(-3.5f, -6.02f, 0.0f, 7.0f, 6.02f, 6.4f).texOffs(113, 13).addBox(-2.6f, -6.57f, 0.2f, 5.2f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, -0.5f, 0.0f));
        PartDefinition p3 = p2.addOrReplaceChild("bk2", CubeListBuilder.create().texOffs(54, 0).addBox(-3.3f, -5.676f, 0.0f, 6.6f, 5.676f, 6.4f).texOffs(159, 13).addBox(-2.4f, -6.226f, 0.2f, 4.8f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, -0.65f, 0.0f));
        PartDefinition p4 = p3.addOrReplaceChild("bk3", CubeListBuilder.create().texOffs(80, 0).addBox(-3.0f, -5.16f, 0.0f, 6.0f, 5.16f, 6.4f).texOffs(181, 13).addBox(-2.1f, -5.71f, 0.2f, 4.2f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, -0.45f, 0.0f));
        PartDefinition p5 = p4.addOrReplaceChild("bk4", CubeListBuilder.create().texOffs(154, 0).addBox(-2.5f, -4.3f, 0.0f, 5.0f, 4.3f, 6.4f).texOffs(202, 13).addBox(-1.6f, -4.85f, 0.2f, 3.2f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, 0.5f, 0.0f));
        PartDefinition p6 = p5.addOrReplaceChild("bk5", CubeListBuilder.create().texOffs(222, 0).addBox(-1.9f, -3.268f, 0.0f, 3.8f, 3.268f, 6.4f).texOffs(240, 13).addBox(-1.0f, -3.818f, 0.2f, 2.0f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, 0.6f, 0.0f));
        PartDefinition p7 = p6.addOrReplaceChild("bk6", CubeListBuilder.create().texOffs(26, 13).addBox(-1.3f, -2.236f, 0.0f, 2.6f, 2.236f, 6.4f).texOffs(0, 22).addBox(-0.4f, -2.786f, 0.2f, 0.8f, 0.7f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, 0.0f, 0.5f, 0.0f));
        p7.addOrReplaceChild("tipt", CubeListBuilder.create().texOffs(14, 22).addBox(-0.8f, -1.4f, 0.0f, 1.6f, 1.4f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -0.4f, 6.0f, 0.0f, 0.3f, 0.0f));
        PartDefinition p9 = p0.addOrReplaceChild("fr0", CubeListBuilder.create().texOffs(105, 0).addBox(-3.5f, -6.02f, -5.2f, 7.0f, 6.02f, 5.2f).texOffs(28, 22).addBox(-2.6f, -6.57f, -5.0f, 5.2f, 0.7f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.4f, -0.35f, 0.0f, 0.0f));
        PartDefinition p10 = p9.addOrReplaceChild("fr1", CubeListBuilder.create().texOffs(130, 0).addBox(-3.3f, -5.676f, -5.2f, 6.6f, 5.676f, 5.2f).texOffs(48, 22).addBox(-2.4f, -6.226f, -5.0f, 4.8f, 0.7f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.8f, -0.5f, 0.0f, 0.0f));
        PartDefinition p11 = p10.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(177, 0).addBox(-3.0f, -5.16f, -5.2f, 6.0f, 5.16f, 5.2f).texOffs(68, 22).addBox(-2.1f, -5.71f, -5.0f, 4.2f, 0.7f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.8f, 0.15f, 0.0f, 0.0f));
        PartDefinition p12 = p11.addOrReplaceChild("fr3", CubeListBuilder.create().texOffs(200, 0).addBox(-2.7f, -4.644f, -5.2f, 5.4f, 4.644f, 5.2f).texOffs(86, 22).addBox(-1.8f, -5.194f, -5.0f, 3.6f, 0.7f, 4.8f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -4.8f, 0.45f, 0.0f, 0.0f));
        PartDefinition p13 = p12.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.6f, -2.5f, -5.0f, 7.2f, 3.4f, 5.6f).texOffs(221, 13).addBox(-2.7f, -2.0f, -8.4f, 5.4f, 2.6f, 3.8f).texOffs(44, 13).addBox(-2.3f, 0.5f, -8.0f, 4.6f, 0.3f, 7.0f).texOffs(103, 22).addBox(-3.2f, -3.0f, -4.4f, 6.4f, 0.8f, 3.4f),
                PartPose.offsetAndRotation(0.0f, -2.4f, -4.6f, 0.25f, 0.0f, 0.0f));
        p13.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(136, 13).addBox(-3.1f, 0.0f, -5.0f, 6.2f, 1.5f, 5.0f).texOffs(123, 22).addBox(-2.3f, 0.0f, -8.0f, 4.6f, 1.2f, 3.2f).texOffs(68, 13).addBox(-2.0f, -0.2f, -7.6f, 4.0f, 0.3f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.8f, 0.2f, 0.06f, 0.0f, 0.0f));
        p13.addOrReplaceChild("eyes_r", CubeListBuilder.create().texOffs(168, 22).addBox(-0.8f, -0.9f, -0.9f, 1.6f, 1.7f, 1.8f).texOffs(150, 22).addBox(-1.0f, -1.5f, -1.2f, 2.0f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(-3.1f, -1.5f, -4.2f, 0.0f, 0.3f, 0.0f));
        p13.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(182, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(-1.7f, 0.6f, -7.4f, 0.12f, 0.0f, 0.0f));
        p13.addOrReplaceChild("eyes_l", CubeListBuilder.create().texOffs(175, 22).addBox(-0.8f, -0.9f, -0.9f, 1.6f, 1.7f, 1.8f).texOffs(159, 22).addBox(-1.0f, -1.5f, -1.2f, 2.0f, 0.8f, 2.4f),
                PartPose.offsetAndRotation(3.1f, -1.5f, -4.2f, 0.0f, -0.3f, 0.0f));
        p13.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(185, 22).addBox(-0.35f, 0.0f, -0.35f, 0.7f, 2.6f, 0.7f),
                PartPose.offsetAndRotation(1.7f, 0.6f, -7.4f, 0.12f, 0.0f, 0.0f));
        p13.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(139, 22).addBox(-0.4f, 0.0f, -4.0f, 0.8f, 0.25f, 4.4f).texOffs(188, 22).addBox(-0.9f, 0.0f, -5.6f, 0.5f, 0.25f, 1.9f).texOffs(193, 22).addBox(0.4f, 0.0f, -5.6f, 0.5f, 0.25f, 1.9f),
                PartPose.offsetAndRotation(0.0f, 0.7f, -7.6f, 0.05f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
