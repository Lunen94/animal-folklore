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

/** 거대 나방 (64x64): 털 많은 몸, 깃털 더듬이, 넓은 앞날개 한 쌍(천천히 펄럭인다). */
public class MothModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_moth"), "main");
    private final ModelPart body, rightWing, leftWing;

    public MothModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -1.5f, -4.0f, 3, 3, 8), PartPose.offset(0, 16.0f, 0));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 12).addBox(-1.5f, -1.5f, -2.0f, 3, 3, 2), PartPose.offset(0, 0, -4.0f));
        head.addOrReplaceChild("right_antenna", CubeListBuilder.create().texOffs(12, 12).addBox(-1.0f, -4.0f, 0, 2, 4, 0), PartPose.offsetAndRotation(-0.8f, -1.0f, -1.5f, -0.6f, 0, -0.4f));
        head.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(12, 12).addBox(-1.0f, -4.0f, 0, 2, 4, 0), PartPose.offsetAndRotation(0.8f, -1.0f, -1.5f, -0.6f, 0, 0.4f));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 20).addBox(-12.0f, 0, -4.0f, 12, 0, 10), PartPose.offset(-1.5f, -1.5f, -2.0f));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 20).mirror().addBox(0, 0, -4.0f, 12, 0, 10), PartPose.offset(1.5f, -1.5f, -2.0f));
        for (int i = 0; i < 6; i++) {
            boolean right = i < 3;
            body.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(24, 0).addBox(-0.5f, 0, -0.5f, 1, 3, 1),
                    PartPose.offsetAndRotation(right ? -1.0f : 1.0f, 1.5f, -2.5f + (i % 3) * 1.5f, 0.4f, 0, right ? 0.5f : -0.5f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float flap = Mth.sin(t * 0.55f) * 0.75f;
        this.rightWing.zRot = 0.15f + flap;
        this.leftWing.zRot = -0.15f - flap;
        this.body.y = 16.0f + Mth.sin(t * 0.55f + 1.2f) * 1.2f;   // 날갯짓에 맞춰 오르내린다
    }
}
