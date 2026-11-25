package com.example.animalfolklore.legend.client;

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
 * 아난시 모델 (텍스처 64x64): 켄테 천처럼 금·초록·붉은 줄무늬가 든 큰 배, 가슴, 나무 탈 같은 얼굴을 한 머리, 두 마디로 굽은 다리 여덟.
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class AnansiModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("anansi"), "main");
    private static final float[] LEG_YAW = {0.7f, 0.25f, -0.25f, -0.7f};

    private final ModelPart body, head, abdomen;
    private final ModelPart[] legs = new ModelPart[8];

    public AnansiModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.abdomen = this.body.getChild("abdomen");
        for (int i = 0; i < 8; i++) this.legs[i] = this.body.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(34, 0).addBox(-3.0f, -2.5f, -2.5f, 6.0f, 5.0f, 5.0f),
                PartPose.offset(0.0f, 17.0f, 0.0f));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, 0.0f, 8.0f, 7.0f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -0.5f, 2.0f, -0.25f, 0.0f, 0.0f));
        body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 10).addBox(-3.0f, -5.0f, -5.0f, 6.0f, 6.0f, 5.0f),
                PartPose.offset(0.0f, -1.0f, -2.5f));
        for (int i = 0; i < 8; i++) {
            int side = i < 4 ? -1 : 1;
            float yaw = LEG_YAW[i % 4];
            PartDefinition upper = body.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 16).mirror(side > 0)
                            .addBox(side < 0 ? -7.0f : 0.0f, -0.5f, -0.5f, 7.0f, 1.0f, 1.0f),
                    PartPose.offsetAndRotation(2.8f * side, 0.0f, -1.5f + (i % 4) * 1.2f, 0.0f, side * yaw, side * -0.6f));
            upper.addOrReplaceChild("leg" + i + "_lower", CubeListBuilder.create().texOffs(0, 18).mirror(side > 0)
                            .addBox(side < 0 ? -8.0f : 0.0f, -0.5f, -0.5f, 8.0f, 1.0f, 1.0f),
                    PartPose.offsetAndRotation(7.0f * side, 0.0f, 0.0f, 0.0f, 0.0f, side * 1.5f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float pos = s.walkAnimationPos * 0.9f, sp = s.walkAnimationSpeed;
        for (int i = 0; i < 8; i++) {
            int side = i < 4 ? -1 : 1;
            float phase = (i % 2 == 0 ? 0 : Mth.PI) + (i >= 4 ? Mth.PI : 0);
            this.legs[i].yRot = side * LEG_YAW[i % 4] + Mth.cos(pos + phase) * 0.4f * sp;
            this.legs[i].zRot = side * -0.6f + Math.abs(Mth.sin(pos + phase)) * 0.4f * sp * side;
        }
        this.abdomen.xRot = -0.25f + Mth.sin(s.ageInTicks * 0.1f) * 0.04f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.legs[0].yRot -= a * 0.8f;
        this.legs[4].yRot += a * 0.8f;
        this.head.xRot -= a * 0.4f;
    }
}
