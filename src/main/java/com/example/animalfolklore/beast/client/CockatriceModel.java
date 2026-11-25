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
 * 코카트리스 모델 (텍스처 64x64): 수탉의 머리·볏·부리·육수에 비늘 돋은 몸, 박쥐 같은 용의 날개, 닭 다리, 끝이 화살촉인 두 마디 뱀 꼬리.
 * 좌표계: Y=24 지면, 앞 -Z.
 */
public class CockatriceModel extends EntityModel<BeastRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("cockatrice"), "main");

    private final ModelPart body, head, rightWing, leftWing, rightLeg, leftLeg, tail1, tail2;

    public CockatriceModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -4.0f, -4.0f, 6.0f, 7.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 14.0f, 0.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.0f, -6.0f, -2.0f, 4.0f, 6.0f, 4.0f)
                        .texOffs(44, 0).addBox(-1.0f, -4.5f, -5.0f, 2.0f, 2.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, -3.5f, 0.2f, 0.0f, 0.0f));
        head.addOrReplaceChild("comb", CubeListBuilder.create().texOffs(44, 5).addBox(-0.5f, -3.0f, -2.0f, 1.0f, 3.0f, 4.0f),
                PartPose.offset(0.0f, -6.0f, 0.0f));
        head.addOrReplaceChild("wattle", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                PartPose.offset(0.0f, -2.5f, -2.5f));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 15).addBox(-8.0f, -0.5f, -3.0f, 8.0f, 1.0f, 7.0f),
                PartPose.offsetAndRotation(-3.0f, -3.0f, 0.0f, 0.0f, 0.0f, 0.5f));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 15).mirror().addBox(0.0f, -0.5f, -3.0f, 8.0f, 1.0f, 7.0f),
                PartPose.offsetAndRotation(3.0f, -3.0f, 0.0f, 0.0f, 0.0f, -0.5f));
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(38, 15).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 4.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(38, 15).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.0f, -0.6f, 0.0f, 0.0f));
        t2.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(54, 15).addBox(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, 6.0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(30, 15).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(-1.5f, 17.0f, 1.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(30, 15).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(1.5f, 17.0f, 1.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BeastRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float swing = Mth.cos(s.walkAnimationPos * 0.8f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = swing * 1.3f;
        this.leftLeg.xRot = -swing * 1.3f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = 0.2f + s.xRot * Mth.DEG_TO_RAD;
        // 수탉처럼 고개를 까딱
        this.head.z = -3.5f - Math.abs(Mth.sin(s.walkAnimationPos * 0.8f)) * s.walkAnimationSpeed * 1.5f;
        boolean flapping = s.hunting || s.afraid;
        float flap = flapping ? Mth.sin(age * 1.2f) * 0.7f : Mth.sin(age * 0.1f) * 0.05f;
        this.rightWing.zRot = 0.5f + flap;
        this.leftWing.zRot = -0.5f - flap;
        this.tail1.yRot = Mth.sin(age * 0.12f) * 0.3f;
        this.tail2.yRot = Mth.sin(age * 0.12f - 0.8f) * 0.4f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.head.xRot += a * 1.0f;            // 쪼기
        this.body.xRot = -0.2f + a * 0.3f;
        if (s.afraid) this.body.xRot = -0.5f;   // 닭 울음에 움츠러든다
    }
}
