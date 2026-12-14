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

/** 거대 독거미 (64x64): 털 많은 머리가슴, 큰 독니, 둥근 배, 굵은 다리 네 쌍. */
public class VenomSpiderModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_venom_spider"), "main");
    private final ModelPart head, abdomen, rightFang, leftFang;
    private final ModelPart[] rLegs = new ModelPart[4], lLegs = new ModelPart[4];

    public VenomSpiderModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.abdomen = root.getChild("abdomen");
        this.rightFang = this.head.getChild("right_fang");
        this.leftFang = this.head.getChild("left_fang");
        for (int i = 0; i < 4; i++) {
            this.rLegs[i] = root.getChild("right_leg" + i);
            this.lLegs[i] = root.getChild("left_leg" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(0, 20).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6), PartPose.offset(0, 16.0f, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 20).addBox(-3.0f, -3.0f, -5.0f, 6, 5, 5), PartPose.offset(0, 16.0f, -3.0f));
        head.addOrReplaceChild("right_fang", CubeListBuilder.create().texOffs(48, 20).addBox(-0.5f, 0, -1.0f, 1, 2, 1), PartPose.offset(-1.5f, 1.0f, -5.0f));
        head.addOrReplaceChild("left_fang", CubeListBuilder.create().texOffs(48, 20).addBox(-0.5f, 0, -1.0f, 1, 2, 1), PartPose.offset(1.5f, 1.0f, -5.0f));
        root.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -4.0f, 0, 10, 8, 11), PartPose.offsetAndRotation(0, 15.0f, 3.0f, 0.15f, 0, 0));
        for (int i = 0; i < 4; i++) {
            float z = -1.5f + i * 1.0f;
            float yr = (i - 1.5f) * 0.45f;
            root.addOrReplaceChild("right_leg" + i, CubeListBuilder.create().texOffs(0, 34).addBox(-14.0f, -1.0f, -1.0f, 14, 2, 2), PartPose.offsetAndRotation(-3.0f, 16.0f, z, 0, yr, -0.65f));
            root.addOrReplaceChild("left_leg" + i, CubeListBuilder.create().texOffs(0, 34).mirror().addBox(0, -1.0f, -1.0f, 14, 2, 2), PartPose.offsetAndRotation(3.0f, 16.0f, z, 0, -yr, 0.65f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float pos = s.walkAnimationPos, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f);
        this.head.yRot = Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.rightFang.xRot = bite * 0.8f;
        this.leftFang.xRot = bite * 0.8f;
        this.abdomen.xRot = 0.15f + Mth.sin(s.ageInTicks * 0.08f) * 0.03f;
        for (int i = 0; i < 4; i++) {
            float yr = (i - 1.5f) * 0.45f;
            float a = Mth.cos(pos * 1.3f + i * Mth.PI * 0.5f) * 0.35f * move;
            float b = Math.abs(Mth.sin(pos * 0.65f + i * Mth.PI * 0.5f)) * 0.3f * move;
            this.rLegs[i].yRot = yr + a;
            this.lLegs[i].yRot = -yr - a;
            this.rLegs[i].zRot = -0.65f + b;
            this.lLegs[i].zRot = 0.65f - b;
        }
    }
}
