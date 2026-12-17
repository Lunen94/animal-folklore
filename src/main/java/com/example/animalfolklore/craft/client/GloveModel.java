package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** 아마로크 발톱 장갑: 두 팔 아래쪽을 감싸는 털 장갑 + 손끝에 휜 발톱 셋 (64×64, 팔 40,16 · 발톱 0,32). */
public final class GloveModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("amarok_claw_gloves"), "main");

    private GloveModel() {}

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(0.35f), 0.0f);
        PartDefinition right = mesh.getRoot().getChild("right_arm");
        PartDefinition left = mesh.getRoot().getChild("left_arm");
        CubeListBuilder r = CubeListBuilder.create();
        CubeListBuilder l = CubeListBuilder.create();
        for (int i = 0; i < 3; i++) {
            r.texOffs(i * 4, 32).addBox(-2.6f + i * 1.3f, 9.6f, -2.8f, 1, 4, 1);
            l.texOffs(i * 4, 32).addBox(-0.4f + i * 1.3f, 9.6f, -2.8f, 1, 4, 1);
        }
        right.addOrReplaceChild("claws", r, PartPose.rotation(-0.35f, 0, 0));
        left.addOrReplaceChild("claws", l, PartPose.rotation(-0.35f, 0, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
