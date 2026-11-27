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
 * 큰 개 (64x64): 삽살개 · 블랙 샥 · 스콜 · 하티가 같이 쓴다. 굵은 몸, 갈기(털 뭉치), 늘어진 귀, 굵은 꼬리.
 * 앉으면 뒷다리를 접는다.
 */
public class BigDogModel extends EntityModel<EliteRenderState> {
    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(AnimalFolklore.id(name), "main");
    }

    private final ModelPart body, head, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public BigDogModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = this.body.getChild("tail");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, -8, 8, 8, 16), PartPose.offset(0, 13, 0));
        body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 24).addBox(-5, -5, -1, 10, 3, 2), PartPose.offset(0, 0, -7));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5f, 0, -1.5f, 3, 10, 3), PartPose.offsetAndRotation(0, -3, 8, 0.7f, 0, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5f, -3.5f, -4, 7, 7, 4)
                .texOffs(22, 32).addBox(-2, -1, -7, 4, 4, 3), PartPose.offset(0, 11, -8));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(36, 32).addBox(-1, 0, -1, 2, 4, 2), PartPose.offsetAndRotation(-3, -3, -2, 0, 0, 0.5f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(36, 32).addBox(-1, 0, -1, 2, 4, 2), PartPose.offsetAndRotation(3, -3, -2, 0, 0, -0.5f));
        float[][] at = {{-2.5f, -6}, {2.5f, -6}, {-2.5f, 6}, {2.5f, 6}};
        for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(46, 16).addBox(-1.5f, 0, -1.5f, 3, 7, 3), PartPose.offset(at[i][0], 17, at[i][1]));
        return LayerDefinition.create(mesh, 64, 64);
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
