package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/** 몸 장신구 겉옷: 갑옷보다 조금 큰 몸통·팔 + 목둘레 깃 (64×64, 몸통 16,16 · 팔 40,16 · 깃 0,32). */
public final class WornTopModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("worn_top"), "main");

    private WornTopModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.15f), 0.0f);
        mesh.getRoot().getChild("body").addOrReplaceChild("collar",
                CubeListBuilder.create().texOffs(0, 32).addBox(-5.5f, -2.5f, -3.5f, 11, 3, 7, new CubeDeformation(0.4f)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
