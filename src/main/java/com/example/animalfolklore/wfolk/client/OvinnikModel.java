package com.example.animalfolklore.wfolk.client;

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

/** 오빈닉 (64x32): 몸집 큰 검은 고양이 — 둥근 머리, 쫑긋한 귀, 불씨처럼 빛나는 눈, 긴 꼬리. */
public class OvinnikModel extends EntityModel<WfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ovinnik"), "main");
    private final ModelPart head, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public OvinnikModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.tail = root.getChild("body").getChild("tail");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -6, -6, 6, 6, 12), PartPose.offset(0, 19, 0));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(8, 18).addBox(-1, -1, 0, 2, 2, 10), PartPose.offsetAndRotation(0, -5, 6, -0.9f, 0, 0));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-3, -3, -5, 6, 5, 5)
                .texOffs(58, 0).addBox(-2.5f, -5, -2.5f, 1, 2, 1).texOffs(58, 0).addBox(1.5f, -5, -2.5f, 1, 2, 1), PartPose.offset(0, 14, -6));
        float[][] at = {{-2, -4.5f}, {2, -4.5f}, {-2, 4.5f}, {2, 4.5f}};
        for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 18).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(at[i][0], 19, at[i][1]));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(WfolkRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(s.walkAnimationPos * 0.9f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.1f;
        this.tail.yRot = Mth.sin(s.ageInTicks * (s.hunting ? 0.5f : 0.1f)) * (s.hunting ? 0.6f : 0.3f);
    }
}
