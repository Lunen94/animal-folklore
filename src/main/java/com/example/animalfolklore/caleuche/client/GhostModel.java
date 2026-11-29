package com.example.animalfolklore.caleuche.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.util.Mth;

/**
 * 유령 선원·망자 선장 (64x64): 사람 윗몸에 다리 대신 가늘어지며 흩날리는 연기 꼬리 세 마디.
 * 해골 모델을 이어받아 칼 든 팔 동작·옷(갑옷 층)은 그대로 쓴다.
 */
public class GhostModel extends SkeletonModel<SkeletonRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ghost_crew"), "main");
    private final ModelPart tail1, tail2, tail3;

    public GhostModel(ModelPart root) {
        super(root);
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.ZERO);
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5f, 0, -2, 7, 4, 4), PartPose.offset(0, 12, 0));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 40).addBox(-3, 0, -1.5f, 6, 4, 3), PartPose.offset(0, 4, 0));
        t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 48).addBox(-2, 0, -1, 4, 4, 2), PartPose.offset(0, 4, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, 4, 12, 4), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SkeletonRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.tail1.xRot = 0.12f + Mth.sin(t * 0.1f) * 0.08f + s.walkAnimationSpeed * 0.5f;
        this.tail1.zRot = Mth.sin(t * 0.07f) * 0.06f;
        this.tail2.xRot = Mth.sin(t * 0.1f + 1.0f) * 0.12f + s.walkAnimationSpeed * 0.3f;
        this.tail3.xRot = Mth.sin(t * 0.1f + 2.0f) * 0.16f + s.walkAnimationSpeed * 0.3f;
    }
}
