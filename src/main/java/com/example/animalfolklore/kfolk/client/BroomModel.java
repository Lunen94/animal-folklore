package com.example.animalfolklore.kfolk.client;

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

/** 빗자루 도깨비 (64x32): 닳은 손잡이, 새끼로 묶은 띠, 수숫대 빗자루 술. 낮에는 옆으로 쓰러져 있다. */
public class BroomModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("broom_dokkaebi"), "main");
    private final ModelPart all, bristles;

    public BroomModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        this.bristles = this.all.getChild("bristles");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24.0f, 0));
        all.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -20.0f, -1.0f, 2.0f, 12.0f, 2.0f), PartPose.ZERO);
        all.addOrReplaceChild("band", CubeListBuilder.create().texOffs(8, 0).addBox(-2.5f, -9.5f, -2.0f, 5.0f, 2.0f, 4.0f), PartPose.ZERO);
        all.addOrReplaceChild("bristles", CubeListBuilder.create().texOffs(0, 14).addBox(-3.0f, -8.0f, -2.5f, 6.0f, 8.0f, 5.0f), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        if (s.lying) {
            this.all.xRot = Mth.HALF_PI;
            this.all.y = 21.5f;
            return;
        }
        float hop = Math.abs(Mth.sin(s.walkAnimationPos * 0.5f)) * s.walkAnimationSpeed;
        this.all.y = 24.0f - hop * 3.0f;
        this.bristles.xScale = this.bristles.zScale = 1.0f + hop * 0.25f;
        this.bristles.yScale = 1.0f - hop * 0.15f;
        this.all.zRot = Mth.sin(s.ageInTicks * 0.15f) * 0.06f;
        this.all.xRot = -Mth.sin(s.attackTime * Mth.PI) * 0.9f;
    }
}
