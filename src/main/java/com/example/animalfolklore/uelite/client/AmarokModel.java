package com.example.animalfolklore.uelite.client;

import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 아마로크 (64x64): 보통 늑대를 그대로 키운 듯한 거대한 늑대. 어깨를 두른 두툼한 갈기털, 곧게 선 귀, 굵은 꼬리.
 * 얼굴에는 가면 같은 문양(검정 테두리, 붉은빛·청록빛)이 그려져 있다 (그림으로).
 */
public class AmarokModel extends EntityModel<EliteRenderState> {
    private final ModelPart head, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public AmarokModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.tail = root.getChild("body").getChild("waist").getChild("tail");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4.5f, -5, 8, 9, 8), PartPose.offset(0, 9, -4));
        PartDefinition waist = body.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(32, 0).addBox(-3.5f, -3.5f, 0, 7, 7, 9), PartPose.offset(0, -0.5f, 3));
        waist.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(42, 42).addBox(-2, 0, -2, 4, 11, 4), PartPose.offsetAndRotation(0, -2.5f, 8.5f, 0.5f, 0, 0));
        body.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(0, 17).addBox(-4.5f, -4, -2, 9, 10, 3), PartPose.offset(0, -0.5f, -4.5f));   // 어깨를 두른 갈기털
        body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(24, 17).addBox(-3, -3, -5, 6, 6, 5), PartPose.offsetAndRotation(0, -2, -5, -0.3f, 0, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 30).addBox(-3.5f, -3.5f, -5, 7, 7, 5)
                .texOffs(24, 30).addBox(-2, -0.5f, -10, 4, 4, 5), PartPose.offset(0, 5.5f, -13));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(42, 30).addBox(-1.5f, -4, -0.5f, 3, 4, 1), PartPose.offsetAndRotation(-2.2f, -3.5f, -2, -0.1f, 0, -0.12f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(42, 30).addBox(-1.5f, -4, -0.5f, 3, 4, 1), PartPose.offsetAndRotation(2.2f, -3.5f, -2, -0.1f, 0, 0.12f));
        float[][] at = {{-2.5f, -6}, {2.5f, -6}, {-2.5f, 9}, {2.5f, 9}};
        for (int i = 0; i < 4; i++) {
            PartDefinition leg = root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(i < 2 ? 0 : 12, 42).addBox(-1.5f, 0, -1.5f, 3, 11, 3), PartPose.offset(at[i][0], 13, at[i][1]));
            if (i >= 2) leg.addOrReplaceChild("thigh", CubeListBuilder.create().texOffs(24, 42).addBox(-2, -1, -2.5f, 4, 6, 5), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.3f;
        this.head.xRot -= Mth.sin(s.attackTime * Mth.PI) * 0.5f;
        this.tail.xRot = s.hunting ? 1.0f : 0.5f;
        this.tail.yRot = Mth.sin(s.ageInTicks * (s.hunting ? 0.25f : 0.1f)) * 0.25f;
    }
}
