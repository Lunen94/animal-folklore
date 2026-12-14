package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** 거대 말벌 (64x64): 검은 가슴·머리, 누런 배와 검은 배 끝, 독침, 투명한 날개 한 쌍(빠르게 떤다), 다리 세 쌍. */
public class WaspModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_wasp"), "main");
    private final ModelPart thorax, abdomen, rightWing, leftWing;
    private final ModelPart[] legs = new ModelPart[6];

    public WaspModel(ModelPart root) {
        super(root);
        this.thorax = root.getChild("thorax");
        this.abdomen = this.thorax.getChild("abdomen");
        this.rightWing = this.thorax.getChild("right_wing");
        this.leftWing = this.thorax.getChild("left_wing");
        for (int i = 0; i < 6; i++) this.legs[i] = this.thorax.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -2.5f, -3.0f, 5, 5, 6), PartPose.offset(0, 16.0f, 0));
        PartDefinition head = thorax.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 12).addBox(-2.0f, -2.0f, -3.0f, 4, 4, 3), PartPose.offset(0, -0.5f, -3.0f));
        head.addOrReplaceChild("right_antenna", CubeListBuilder.create().texOffs(30, 12).addBox(-0.5f, -4.0f, 0, 1, 4, 0), PartPose.offsetAndRotation(-1.0f, -1.5f, -2.0f, -0.5f, 0, -0.3f));
        head.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(30, 12).addBox(-0.5f, -4.0f, 0, 1, 4, 0), PartPose.offsetAndRotation(1.0f, -1.5f, -2.0f, -0.5f, 0, 0.3f));
        PartDefinition ab = thorax.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 20).addBox(-3.0f, -3.0f, 0, 6, 6, 8), PartPose.offsetAndRotation(0, 0.5f, 3.0f, -0.35f, 0, 0));
        ab.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(28, 20).addBox(-0.5f, -0.5f, 0, 1, 1, 3), PartPose.offset(0, 1.0f, 8.0f));
        thorax.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 36).addBox(-10.0f, 0, -1.0f, 10, 0, 5), PartPose.offset(-1.5f, -2.5f, -1.0f));
        thorax.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 36).mirror().addBox(0, 0, -1.0f, 10, 0, 5), PartPose.offset(1.5f, -2.5f, -1.0f));
        for (int i = 0; i < 6; i++) {
            boolean right = i < 3;
            float z = -2.0f + (i % 3) * 2.0f;
            thorax.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, 0, -0.5f, 1, 5, 1),
                    PartPose.offsetAndRotation(right ? -2.0f : 2.0f, 2.0f, z, 0.3f, 0, right ? 0.6f : -0.6f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float buzz = Mth.cos(t * 2.6f) * 0.6f;
        this.rightWing.zRot = 0.25f + buzz;
        this.leftWing.zRot = -0.25f - buzz;
        this.thorax.y = 16.0f + Mth.sin(t * 0.25f) * 0.8f;
        this.thorax.xRot = s.hunting ? 0.15f : 0.0f;
        this.abdomen.xRot = -0.35f - Mth.sin(s.attackTime * Mth.PI) * 0.9f;   // 쏠 때 배를 앞으로 말아 찌른다
        for (int i = 0; i < 6; i++) this.legs[i].xRot = 0.3f + Mth.sin(t * 0.2f + i) * 0.1f;
    }
}
