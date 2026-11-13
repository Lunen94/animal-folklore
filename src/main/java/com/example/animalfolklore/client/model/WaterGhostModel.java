package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.WaterGhostRenderState;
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
 * 물귀신 모델 (텍스처 128x64).
 * 흰 소복(발끝까지 덮는 치마, 긴 소매), 등과 얼굴 앞으로 늘어진 젖은 검은 머리. 다리는 치마에 가려 보이지 않는다.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class WaterGhostModel extends EntityModel<WaterGhostRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("water_ghost"), "main");

    private final ModelPart head;
    private final ModelPart hairBack;
    private final ModelPart skirt;
    private final ModelPart rightArm;
    private final ModelPart leftArm;

    public WaterGhostModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.hairBack = this.head.getChild("hair_back");
        this.skirt = root.getChild("skirt");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(0, 16).addBox(-4.5f, -8.5f, -4.5f, 9.0f, 9.0f, 9.0f)       // 머리카락 (얼굴 앞은 비어 있다)
                        .texOffs(32, 0).addBox(-4.5f, -8.0f, -4.7f, 9.0f, 12.0f, 0.0f),     // 얼굴 앞으로 늘어진 머리채
                PartPose.ZERO);
        head.addOrReplaceChild("hair_back",
                CubeListBuilder.create().texOffs(36, 16).addBox(-4.5f, 0.0f, 0.0f, 9.0f, 14.0f, 1.0f),
                PartPose.offset(0.0f, 0.0f, 3.6f));

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 34).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO);
        root.addOrReplaceChild("skirt",
                CubeListBuilder.create().texOffs(24, 34).addBox(-5.0f, 0.0f, -3.0f, 10.0f, 12.0f, 6.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));

        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(56, 16).addBox(-2.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                        .texOffs(72, 16).addBox(-1.5f, 10.0f, -1.5f, 3.0f, 3.0f, 3.0f),   // 창백한 손
                PartPose.offset(-6.0f, 2.0f, 0.0f));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(56, 16).mirror().addBox(-2.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                        .texOffs(72, 16).mirror().addBox(-1.5f, 10.0f, -1.5f, 3.0f, 3.0f, 3.0f),
                PartPose.offset(6.0f, 2.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(WaterGhostRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        // 고개를 조금 숙이고 갸웃
        this.head.xRot = 0.25f + Mth.clamp(state.xRot, -20.0f, 20.0f) * Mth.DEG_TO_RAD * 0.3f;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6f;
        this.head.zRot = 0.12f + Mth.sin(t * 0.03f) * 0.05f;
        this.hairBack.xRot = 0.08f + Mth.sin(t * 0.06f) * 0.05f;
        // 치맛자락이 물결처럼
        this.skirt.xRot = Mth.sin(t * 0.08f) * 0.05f + Math.min(state.walkAnimationSpeed, 1.0f) * 0.15f;
        this.skirt.zRot = Mth.cos(t * 0.06f) * 0.03f;

        if (state.clinging) {
            // 상대를 껴안듯 두 팔로 감싼다
            this.rightArm.xRot = -1.55f;
            this.leftArm.xRot = -1.55f;
            this.rightArm.yRot = -0.45f;
            this.leftArm.yRot = 0.45f;
            this.head.xRot = 0.5f;
        } else if (state.chasing) {
            // 두 팔을 앞으로 뻗고 손끝이 떨린다
            float shiver = Mth.sin(t * 0.9f) * 0.03f;
            this.rightArm.xRot = -1.35f + shiver;
            this.leftArm.xRot = -1.35f - shiver;
            this.rightArm.zRot = 0.05f;
            this.leftArm.zRot = -0.05f;
        } else {
            // 팔을 축 늘어뜨리고 미세하게 흔들린다
            this.rightArm.xRot = Mth.sin(t * 0.05f) * 0.05f;
            this.leftArm.xRot = -Mth.sin(t * 0.05f) * 0.05f;
            this.rightArm.zRot = 0.06f;
            this.leftArm.zRot = -0.06f;
        }
    }
}
