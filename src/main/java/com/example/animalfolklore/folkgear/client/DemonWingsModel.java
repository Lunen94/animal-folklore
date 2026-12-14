package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

/**
 * 포포바와 날개 장식: 등에 붙는 악마(박쥐·용) 날개 한 쌍 (64x32). 날개 하나 = 뼈대 굵은 줄 + 막 판 한 장 (막 아래 가장자리는 텍스처 투명으로 물결 모양).
 * body 부분은 착용자 몸의 자세를 그대로 받고(레이어가 복사), 날개만 천천히 접었다 편다.
 */
public class DemonWingsModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("popobawa_wings"), "main");
    final ModelPart body;
    private final ModelPart right, left;

    public DemonWingsModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.right = this.body.getChild("right_wing");
        this.left = this.body.getChild("left_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        // 오른쪽 날개: 어깨에서 바깥(-x)·위로 뻗는 뼈 + 막 (막은 날개 판, 두께 0)
        PartDefinition r = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20.0f, -10.0f, 0.0f, 20, 18, 0)
                .texOffs(0, 20).addBox(-20.0f, -11.0f, -0.5f, 20, 1, 1), PartPose.offsetAndRotation(-1.5f, 5.0f, 2.2f, 0, 0.55f, 0.38f));
        PartDefinition l = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(0.0f, -10.0f, 0.0f, 20, 18, 0)
                .texOffs(0, 20).mirror().addBox(0.0f, -11.0f, -0.5f, 20, 1, 1), PartPose.offsetAndRotation(1.5f, 5.0f, 2.2f, 0, -0.55f, -0.38f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(HumanoidRenderState s) {
        float t = s.ageInTicks;
        float flap = Mth.sin(t * 0.08f) * 0.2f;                     // 숨 쉬듯 천천히
        float fold = s.isCrouching ? 0.35f : 0.0f;                    // 웅크리면 조금 접는다
        this.right.yRot = 0.55f + flap + fold;
        this.left.yRot = -0.55f - flap - fold;
        this.right.zRot = 0.38f;                                       // 날개 끝이 위로 솟는다
        this.left.zRot = -0.38f;
    }
}
