package com.example.animalfolklore.beast.client;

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

/**
 * 로크 모델 (텍스처 128x64, 렌더 2배 → 날개 폭 약 7블록): 모랫빛 깃털의 거대한 맹금. 갈고리 부리, 두 마디 날개, 부채꼴 꽁지,
 * 커다란 발톱. 움켜쥘 때는 발톱을 앞으로 내민다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class RocModel extends EntityModel<BeastRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("roc"), "main");

    private final ModelPart body, head, rightWing, leftWing, rightOuter, leftOuter, tail, rightLeg, leftLeg;

    public RocModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("right_wing_outer");
        this.leftOuter = this.leftWing.getChild("left_wing_outer");
        this.tail = this.body.getChild("tail");
        this.rightLeg = this.body.getChild("right_leg");
        this.leftLeg = this.body.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -8.0f, 8.0f, 8.0f, 16.0f),
                PartPose.offset(0.0f, 14.0f, 0.0f));
        body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-2.5f, -3.0f, -6.0f, 5.0f, 5.0f, 6.0f)
                        .texOffs(102, 0).addBox(-1.5f, -1.5f, -10.0f, 3.0f, 3.0f, 5.0f),
                PartPose.offset(0.0f, -2.0f, -8.0f));
        PartDefinition rw = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 24).addBox(-14.0f, -0.5f, -4.0f, 14.0f, 1.0f, 10.0f),
                PartPose.offset(-4.0f, -3.0f, -2.0f));
        rw.addOrReplaceChild("right_wing_outer", CubeListBuilder.create().texOffs(0, 35).addBox(-14.0f, -0.5f, -4.0f, 14.0f, 1.0f, 9.0f),
                PartPose.offset(-14.0f, 0.0f, 0.0f));
        PartDefinition lw = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0.0f, -0.5f, -4.0f, 14.0f, 1.0f, 10.0f),
                PartPose.offset(4.0f, -3.0f, -2.0f));
        lw.addOrReplaceChild("left_wing_outer", CubeListBuilder.create().texOffs(0, 35).mirror().addBox(0.0f, -0.5f, -4.0f, 14.0f, 1.0f, 9.0f),
                PartPose.offset(14.0f, 0.0f, 0.0f));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 0).addBox(-4.0f, -0.5f, 0.0f, 8.0f, 1.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 8.0f, -0.1f, 0.0f, 0.0f));
        PartDefinition rl = body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(48, 24).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offsetAndRotation(-2.5f, 4.0f, 2.0f, 0.6f, 0.0f, 0.0f));
        rl.addOrReplaceChild("right_talon", CubeListBuilder.create().texOffs(56, 24).addBox(-1.5f, 0.0f, -2.5f, 3.0f, 1.0f, 4.0f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        PartDefinition ll = body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 24).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offsetAndRotation(2.5f, 4.0f, 2.0f, 0.6f, 0.0f, 0.0f));
        ll.addOrReplaceChild("left_talon", CubeListBuilder.create().texOffs(56, 24).mirror().addBox(-1.5f, 0.0f, -2.5f, 3.0f, 1.0f, 4.0f),
                PartPose.offset(0.0f, 6.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BeastRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        // 크고 느린 날갯짓
        float flap = Mth.sin(age * 0.25f);
        this.rightWing.zRot = flap * 0.45f;
        this.leftWing.zRot = -flap * 0.45f;
        this.rightOuter.zRot = flap * 0.35f;
        this.leftOuter.zRot = -flap * 0.35f;
        this.body.y = 14.0f + Mth.cos(age * 0.25f) * 1.2f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.tail.yRot = Mth.sin(age * 0.07f) * 0.1f;
        float a = Math.max(Mth.sin(s.attackTime * Mth.PI), s.carrying ? 1.0f : 0.0f);
        this.rightLeg.xRot = 0.6f - a * 1.4f;
        this.leftLeg.xRot = 0.6f - a * 1.4f;
    }
}
