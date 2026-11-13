package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.HarpyRenderState;
import com.example.animalfolklore.entity.HarpyEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 하피 모델 (텍스처 128x64): 사람의 머리와 깃털 덮인 몸, 팔 대신 두 마디 날개, 새의 다리와 발톱, 꽁지깃.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class HarpyModel extends EntityModel<HarpyRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("harpy"), "main");

    private final ModelPart head, body, tail;
    private final ModelPart rightWing, rightWingTip, leftWing, leftWingTip;
    private final ModelPart rightLeg, leftLeg;

    public HarpyModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.rightWing = root.getChild("right_wing");
        this.rightWingTip = this.rightWing.getChild("tip");
        this.leftWing = root.getChild("left_wing");
        this.leftWingTip = this.leftWing.getChild("tip");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    private static void wing(PartDefinition root, String name, float side) {
        boolean m = side > 0;
        PartDefinition wing = root.addOrReplaceChild(name,
                CubeListBuilder.create()
                        .texOffs(40, 14).mirror(m).addBox(m ? 0.0f : -10.0f, -1.0f, -1.0f, 10.0f, 2.0f, 2.0f)
                        .texOffs(64, 0).mirror(m).addBox(m ? 0.0f : -10.0f, 0.5f, 0.0f, 10.0f, 9.0f, 0.0f),
                PartPose.offset(3.0f * side, 7.0f, 0.5f));
        wing.addOrReplaceChild("tip",
                CubeListBuilder.create()
                        .texOffs(40, 18).mirror(m).addBox(m ? 0.0f : -8.0f, -1.0f, -1.0f, 8.0f, 2.0f, 2.0f)
                        .texOffs(84, 0).mirror(m).addBox(m ? 0.0f : -9.0f, 0.5f, 0.0f, 9.0f, 11.0f, 0.0f),
                PartPose.offset(10.0f * side, 0.0f, 0.0f));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0f, -6.0f, -3.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(24, 0).addBox(-3.5f, -6.5f, -3.5f, 7.0f, 7.0f, 7.0f),   // 헝클어진 머리카락
                PartPose.offset(0.0f, 6.0f, 0.0f));
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(52, 0).addBox(-3.5f, 0.0f, 0.0f, 7.0f, 10.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 3.0f, 0.15f, 0.0f, 0.0f));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-3.0f, 0.0f, -1.5f, 6.0f, 8.0f, 3.0f)
                        .texOffs(18, 14).addBox(-3.5f, 7.0f, -2.0f, 7.0f, 4.0f, 4.0f),   // 깃털 덮인 엉덩이
                PartPose.offset(0.0f, 6.0f, 0.0f));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 25).addBox(-3.0f, 0.0f, 0.0f, 6.0f, 0.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 10.0f, 1.5f, 0.5f, 0.0f, 0.0f));
        wing(root, "right_wing", -1.0f);
        wing(root, "left_wing", 1.0f);
        for (float side : new float[] {-1.0f, 1.0f}) {
            boolean m = side > 0;
            PartDefinition leg = root.addOrReplaceChild(m ? "left_leg" : "right_leg",
                    CubeListBuilder.create()
                            .texOffs(0, 25).mirror(m).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f)
                            .texOffs(8, 25).mirror(m).addBox(-0.5f, 4.5f, -0.5f, 1.0f, 5.0f, 1.0f)
                            .texOffs(12, 25).mirror(m).addBox(-1.5f, 9.0f, -2.0f, 3.0f, 1.0f, 3.0f),  // 발톱
                    PartPose.offset(1.6f * side, 14.0f, 0.0f));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(HarpyRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float flap = Mth.sin(t * (state.state == HarpyEntity.GUST ? 0.9f : 0.45f));
        float lag = Mth.sin(t * (state.state == HarpyEntity.GUST ? 0.9f : 0.45f) - 0.8f);
        // 날갯짓: 안쪽 마디가 위아래로, 바깥 마디가 한 박자 늦게
        this.rightWing.zRot = flap * 0.6f;
        this.leftWing.zRot = -flap * 0.6f;
        this.rightWingTip.zRot = lag * 0.4f;
        this.leftWingTip.zRot = -lag * 0.4f;
        this.rightWing.yRot = 0.0f;
        this.leftWing.yRot = 0.0f;
        this.body.xRot = 0.15f;
        this.tail.xRot = 0.5f + Mth.sin(t * 0.2f) * 0.08f;
        this.rightLeg.xRot = 0.25f + Mth.sin(t * 0.1f) * 0.05f;
        this.leftLeg.xRot = 0.25f - Mth.sin(t * 0.1f) * 0.05f;
        if (state.state == HarpyEntity.DIVE) {
            // 날개를 뒤로 접고 발톱을 앞으로
            this.rightWing.zRot = 0.2f;
            this.leftWing.zRot = -0.2f;
            this.rightWing.yRot = 0.9f;
            this.leftWing.yRot = -0.9f;
            this.rightWingTip.zRot = 0.0f;
            this.leftWingTip.zRot = 0.0f;
            this.rightLeg.xRot = -1.1f;
            this.leftLeg.xRot = -1.1f;
            this.body.xRot = 0.6f;
        } else if (state.state == HarpyEntity.GUST) {
            this.body.xRot = -0.1f;   // 몸을 세우고 힘차게 바람을 일으킨다
        }
    }
}
