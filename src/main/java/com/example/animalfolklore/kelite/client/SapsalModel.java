package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 삽살개 (128x128): 온몸이 긴 털로 덮인 큰 개. 등과 옆구리로 늘어진 털옷, 가슴 털 목도리, 눈을 가린 앞머리(틈으로 눈이 비친다),
 * 턱수염, 보송한 다리와 굵은 꼬리. 앉으면 뒷다리를 접는다.
 */
public class SapsalModel extends EntityModel<EliteRenderState> {
    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(AnimalFolklore.id(name), "main");
    }

    private final ModelPart body, head, tail, skirt, rightEar, leftEar;
    private final ModelPart[] legs = new ModelPart[4];

    public SapsalModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = this.body.getChild("tail");
        this.skirt = this.body.getChild("skirt");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer(net.minecraft.client.model.geom.builders.CubeDeformation.NONE);
    }

    /** 갑옷 겹: 같은 모양을 조금 부풀린 것 (삽살개 갑옷·늑대 갑옷 그림, 128×128 같은 UV). */
    public static LayerDefinition createArmorLayer() {
        return createLayer(new net.minecraft.client.model.geom.builders.CubeDeformation(0.45f));
    }

    private static LayerDefinition createLayer(net.minecraft.client.model.geom.builders.CubeDeformation d) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -8, 8, 8, 16, d), PartPose.offset(0, 13, 0));
        body.addOrReplaceChild("coat", CubeListBuilder.create().texOffs(0, 24).addBox(-5, -5, -7.5f, 10, 4, 16, d), PartPose.ZERO);
        body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 44).addBox(-5, 0, -7, 10, 5, 14, d), PartPose.ZERO);
        body.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(0, 64).addBox(-5.5f, -5.5f, -10, 11, 10, 5, d), PartPose.ZERO);
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(96, 10).addBox(-2, 0, -2, 4, 9, 4, d), PartPose.offsetAndRotation(0, -3, 8, 0.7f, 0, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0).addBox(-3.5f, -3.5f, -5, 7, 7, 5, d)
                .texOffs(64, 12).addBox(-2, -1, -8, 4, 3, 3, d)
                .texOffs(64, 18).addBox(-4.5f, -4.5f, -6, 9, 5, 7, d)
                .texOffs(64, 30).addBox(-3, 2, -7, 6, 3, 3, d), PartPose.offset(0, 11, -8));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(96, 0).addBox(-1.5f, 0, -1, 3, 5, 2, d), PartPose.offsetAndRotation(-4.5f, -3, -2, 0, 0, 0.35f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-1.5f, 0, -1, 3, 5, 2, d), PartPose.offsetAndRotation(4.5f, -3, -2, 0, 0, -0.35f));
        float[][] at = {{-2.5f, -6}, {2.5f, -6}, {-2.5f, 6}, {2.5f, 6}};
        for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(64, 40).addBox(-2, 0, -2, 4, 7, 4, d), PartPose.offset(at[i][0], 17, at[i][1]));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.4f;
        this.tail.xRot = s.hunting ? 1.3f : 0.7f;
        this.tail.yRot = Mth.sin(s.ageInTicks * (s.hunting ? 0.2f : 0.5f)) * 0.4f;
        this.head.xRot -= Mth.sin(s.attackTime * Mth.PI) * 0.5f;
        this.rightEar.zRot = 0.35f + Mth.sin(s.ageInTicks * 0.1f) * 0.05f + swing * 0.2f;
        this.leftEar.zRot = -0.35f - Mth.sin(s.ageInTicks * 0.1f) * 0.05f - swing * 0.2f;
        this.skirt.zRot = Mth.sin(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed * 0.06f;
        if (s.sitting) {
            this.body.xRot = -0.6f;
            this.body.y = 15.0f;
            this.legs[2].xRot = this.legs[3].xRot = -1.5f;
            this.legs[2].y = this.legs[3].y = 22.0f;
            this.legs[2].z = this.legs[3].z = 3.0f;
            this.head.y = 9.0f;
        }
    }
}
