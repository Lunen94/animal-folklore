package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * 장산범 모델 (텍스처 64x64): 길고 가는 네 다리, 몸과 머리를 덮어 늘어진 긴 흰 털 (끝은 들쭉날쭉 투명).
 * 털 사이로 창백한 얼굴과 검은 눈이 언뜻 보인다.
 */
public class JangsanbeomModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jangsanbeom"), "main");

    private final ModelPart body, head;
    private final ModelPart[] legs = new ModelPart[4];

    public JangsanbeomModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = root.getChild("leg_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0f, -3.0f, -6.0f, 6.0f, 6.0f, 12.0f)
                        .texOffs(0, 18).addBox(-3.5f, -3.5f, -6.5f, 7.0f, 9.0f, 13.0f),     // 늘어진 털
                PartPose.offset(0.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-3.0f, -3.0f, -6.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(0, 40).addBox(-3.5f, -3.8f, -6.5f, 7.0f, 9.0f, 7.0f),      // 머리를 덮은 털
                PartPose.offset(0.0f, 10.0f, -6.0f));
        float[][] p = {{-2.5f, -4.5f}, {2.5f, -4.5f}, {-2.5f, 4.5f}, {2.5f, 4.5f}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("leg_" + i,
                    CubeListBuilder.create().texOffs(40, 18).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 11.0f, 2.0f),
                    PartPose.offset(p[i][0], 13.0f, p[i][1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD + 0.25f;   // 고개를 늘 조금 숙이고 있다
        // 기어가듯 낮게, 대각선 다리가 함께 (빠르면 크게 휘젓는다)
        float swing = Mth.cos(pos * 0.9f) * 1.1f * speed;
        this.legs[0].xRot = swing;
        this.legs[3].xRot = swing;
        this.legs[1].xRot = -swing;
        this.legs[2].xRot = -swing;
        this.body.y = 12.0f + Math.abs(Mth.sin(pos * 0.9f)) * speed;
        this.head.zRot = Mth.sin(state.ageInTicks * 0.05f) * 0.15f;   // 고개를 갸웃거린다
    }
}
