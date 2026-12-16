package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** 머리 뒤 광배: 머리 중심 뒤에 뜬 16×16 원반 한 장 (머리 자세를 그대로 따른다). */
public class HaloModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("cheonsang_halo"), "main");
    public final ModelPart head;

    public HaloModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("disc", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -12, 0, 16, 16, 0), PartPose.offset(0, 0, 5.5f));
        return LayerDefinition.create(mesh, 32, 16);
    }
}
