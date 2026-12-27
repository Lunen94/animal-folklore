package com.example.animalfolklore.client.geo;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** dokkaebi_fire (tools/boss3d 가 만든 파일. 손으로 고치지 말고 설계를 고친 뒤 다시 만든다.) */
public final class DokkaebiFireGeo {
    private DokkaebiFireGeo() {}

    /** 부위 이름 → 뿌리에서의 길. */
    public static final String PATHS = "core=core;flare_r=core/flare_r;flare_l=core/flare_l;shell=shell;lick0=shell/lick0;lick1=shell/lick1;lick2=shell/lick2;lick3=shell/lick3;lick4=shell/lick4;lick5=shell/lick5;lick6=shell/lick6;lap0=core/lap0;lap1=core/lap1;lap2=core/lap2;lap3=core/lap3;orbit=orbit;spark0=orbit/spark0;spark1=orbit/spark1;spark2=orbit/spark2";

    public static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(14, 0).addBox(-4.0f, -3.7f, -4.6f, 8.0f, 7.4f, 9.2f).texOffs(160, 0).addBox(-4.9f, -3.0f, -3.4f, 9.8f, 6.0f, 6.8f).texOffs(49, 0).addBox(-3.2f, -4.9f, -3.3f, 6.4f, 9.8f, 6.6f).texOffs(50, 20).addBox(-1.9f, 4.6f, -1.8f, 3.8f, 1.5f, 3.6f).texOffs(93, 20).addBox(-0.9f, 5.8f, -0.9f, 1.8f, 1.5f, 1.8f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        p0.addOrReplaceChild("flare_r", CubeListBuilder.create().texOffs(65, 20).addBox(-1.1f, -4.4f, 0.0f, 2.2f, 5.4f, 0.0f).texOffs(40, 20).addBox(0.0f, -4.4f, -1.1f, 0.0f, 5.4f, 2.2f),
                PartPose.offsetAndRotation(-2.6f, -4.0f, -3.0f, 0.1f, 0.0f, -0.4f));
        p0.addOrReplaceChild("flare_l", CubeListBuilder.create().texOffs(70, 20).addBox(-1.1f, -4.4f, 0.0f, 2.2f, 5.4f, 0.0f).texOffs(45, 20).addBox(0.0f, -4.4f, -1.1f, 0.0f, 5.4f, 2.2f),
                PartPose.offsetAndRotation(2.6f, -4.0f, -3.0f, 0.1f, 0.0f, 0.4f));
        PartDefinition p3 = root.addOrReplaceChild("shell", CubeListBuilder.create(),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        p3.addOrReplaceChild("lick0", CubeListBuilder.create().texOffs(220, 0).addBox(-3.2f, -10.5f, 0.0f, 6.4f, 11.5f, 0.0f),
                PartPose.offsetAndRotation(-5.0799f, 5.6f, -1.5115f, 0.0f, 1.2816f, 0.0f));
        p3.addOrReplaceChild("lick1", CubeListBuilder.create().texOffs(194, 0).addBox(-3.2f, -12.0f, 0.0f, 6.4f, 13.0f, 0.0f),
                PartPose.offsetAndRotation(-5.0127f, 5.6f, 1.7214f, 0.0f, 1.9016f, 0.0f));
        p3.addOrReplaceChild("lick2", CubeListBuilder.create().texOffs(100, 0).addBox(-3.2f, -13.5f, 0.0f, 6.4f, 14.5f, 0.0f),
                PartPose.offsetAndRotation(-3.0795f, 5.6f, 4.3136f, 0.0f, 2.5216f, 0.0f));
        p3.addOrReplaceChild("lick3", CubeListBuilder.create().texOffs(75, 0).addBox(-3.2f, -15.0f, 0.0f, 6.4f, 16.0f, 0.0f),
                PartPose.offsetAndRotation(-0.0f, 5.6f, 5.3f, 0.0f, 3.1416f, 0.0f));
        p3.addOrReplaceChild("lick4", CubeListBuilder.create().texOffs(113, 0).addBox(-3.2f, -13.5f, 0.0f, 6.4f, 14.5f, 0.0f),
                PartPose.offsetAndRotation(3.0795f, 5.6f, 4.3136f, 0.0f, 3.7616f, 0.0f));
        p3.addOrReplaceChild("lick5", CubeListBuilder.create().texOffs(207, 0).addBox(-3.2f, -12.0f, 0.0f, 6.4f, 13.0f, 0.0f),
                PartPose.offsetAndRotation(5.0127f, 5.6f, 1.7214f, 0.0f, 4.3816f, 0.0f));
        p3.addOrReplaceChild("lick6", CubeListBuilder.create().texOffs(233, 0).addBox(-3.2f, -10.5f, 0.0f, 6.4f, 11.5f, 0.0f),
                PartPose.offsetAndRotation(5.0799f, 5.6f, -1.5115f, 0.0f, 5.0016f, 0.0f));
        p0.addOrReplaceChild("lap0", CubeListBuilder.create().texOffs(146, 0).addBox(-3.5f, -12.5f, 0.0f, 7.0f, 13.9f, 0.0f).texOffs(0, 0).addBox(0.0f, -10.625f, -3.5f, 0.0f, 12.025f, 7.0f),
                PartPose.offset(0.0f, -3.6f, 0.6f));
        p0.addOrReplaceChild("lap1", CubeListBuilder.create().texOffs(12, 20).addBox(-2.5f, -9.0f, 0.0f, 5.0f, 10.4f, 0.0f).texOffs(126, 0).addBox(0.0f, -7.65f, -2.5f, 0.0f, 9.05f, 5.0f),
                PartPose.offsetAndRotation(-2.4f, -3.6f, 2.0f, 0.0f, 0.7f, 0.0f));
        p0.addOrReplaceChild("lap2", CubeListBuilder.create().texOffs(246, 0).addBox(-2.5f, -10.0f, 0.0f, 5.0f, 11.4f, 0.0f).texOffs(136, 0).addBox(0.0f, -8.5f, -2.5f, 0.0f, 9.9f, 5.0f),
                PartPose.offsetAndRotation(2.6f, -3.6f, 1.4f, 0.0f, 1.4f, 0.0f));
        p0.addOrReplaceChild("lap3", CubeListBuilder.create().texOffs(0, 20).addBox(-3.0f, -9.0f, 0.0f, 6.0f, 10.4f, 0.0f).texOffs(88, 0).addBox(0.0f, -7.65f, -3.0f, 0.0f, 9.05f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -3.6f, 3.6f, 0.0f, 2.1f, 0.0f));
        PartDefinition p15 = root.addOrReplaceChild("orbit", CubeListBuilder.create(),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        p15.addOrReplaceChild("spark0", CubeListBuilder.create().texOffs(101, 20).addBox(-0.9f, -0.9f, -0.9f, 1.8f, 1.8f, 1.8f).texOffs(75, 20).addBox(-1.5f, -4.0f, 0.0f, 3.0f, 4.8f, 0.0f).texOffs(22, 20).addBox(0.0f, -4.0f, -1.5f, 0.0f, 4.8f, 3.0f),
                PartPose.offset(0.0f, -3.0f, 10.5f));
        p15.addOrReplaceChild("spark1", CubeListBuilder.create().texOffs(109, 20).addBox(-0.9f, -0.9f, -0.9f, 1.8f, 1.8f, 1.8f).texOffs(81, 20).addBox(-1.5f, -4.0f, 0.0f, 3.0f, 4.8f, 0.0f).texOffs(28, 20).addBox(0.0f, -4.0f, -1.5f, 0.0f, 4.8f, 3.0f),
                PartPose.offset(9.0933f, 2.5f, -5.25f));
        p15.addOrReplaceChild("spark2", CubeListBuilder.create().texOffs(117, 20).addBox(-0.9f, -0.9f, -0.9f, 1.8f, 1.8f, 1.8f).texOffs(87, 20).addBox(-1.5f, -4.0f, 0.0f, 3.0f, 4.8f, 0.0f).texOffs(34, 20).addBox(0.0f, -4.0f, -1.5f, 0.0f, 4.8f, 3.0f),
                PartPose.offset(-9.0933f, -0.5f, -5.25f));
        return LayerDefinition.create(mesh, 256, 128);
    }
}
