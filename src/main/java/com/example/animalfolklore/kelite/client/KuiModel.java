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

/** 기 (128x64): 푸른 잿빛 소의 몸, 뿔 없는 머리, 몸 한가운데 굵은 다리 하나. 울 때 머리를 치켜든다. */
public class KuiModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kui"), "main");
    private final ModelPart body, head, leg, tail;

    public KuiModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leg = root.getChild("leg");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -7, -10, 14, 12, 20), PartPose.offset(0, 9, 0));
        body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-5, -5, -8, 10, 9, 8).texOffs(36, 32).addBox(-3, 0, -11, 6, 4, 3), PartPose.offset(0, -3, -10));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(54, 32).addBox(-1, 0, -1, 2, 10, 2), PartPose.offsetAndRotation(0, -5, 10, 0.3f, 0, 0));
        root.addOrReplaceChild("leg", CubeListBuilder.create().texOffs(64, 32).addBox(-3, 0, -3, 6, 10, 6), PartPose.offset(0, 14, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float hop = Math.abs(Mth.sin(s.walkAnimationPos * 0.4f)) * s.walkAnimationSpeed;
        this.body.y = 9.0f - hop * 2.0f;
        this.leg.yScale = 1.0f - hop * 0.15f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD - (s.hunting ? Math.max(0, Mth.sin(s.ageInTicks * 0.05f)) * 0.6f : 0) - Mth.sin(s.attackTime * Mth.PI) * 0.5f;
        this.tail.zRot = Mth.sin(s.ageInTicks * 0.12f) * 0.2f;
    }
}
