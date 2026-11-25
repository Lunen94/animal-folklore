package com.example.animalfolklore.nightfolk.client;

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
 * 포포바와 모델 (텍스처 64x64): 웅크린 작은 몸에 머리 한가운데 커다란 외눈, 뾰족한 귀, 두 마디로 접히는 박쥐 날개,
 * 갈고리 발톱 달린 다리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class PopobawaModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("popobawa"), "main");

    private final ModelPart body, head, rightWing, leftWing, rightOuter, leftOuter, rightLeg, leftLeg;

    public PopobawaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("right_wing_outer");
        this.leftOuter = this.leftWing.getChild("left_wing_outer");
        this.rightLeg = this.body.getChild("right_leg");
        this.leftLeg = this.body.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, 0.0f, -2.0f, 5.0f, 6.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 12.0f, 0.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 0).addBox(-3.0f, -5.0f, -3.0f, 6.0f, 5.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 0.5f, -0.5f, -0.3f, 0.0f, 0.0f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(-2.2f, -5.0f, 0.0f, 0.0f, 0.0f, -0.3f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(40, 0).mirror().addBox(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(2.2f, -5.0f, 0.0f, 0.0f, 0.0f, 0.3f));
        PartDefinition rw = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 16).addBox(-7.0f, -0.5f, -1.0f, 7.0f, 1.0f, 7.0f),
                PartPose.offset(-2.5f, 1.0f, 0.0f));
        rw.addOrReplaceChild("right_wing_outer", CubeListBuilder.create().texOffs(0, 24).addBox(-7.0f, -0.5f, -1.0f, 7.0f, 1.0f, 6.0f),
                PartPose.offset(-7.0f, 0.0f, 0.0f));
        PartDefinition lw = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(0.0f, -0.5f, -1.0f, 7.0f, 1.0f, 7.0f),
                PartPose.offset(2.5f, 1.0f, 0.0f));
        lw.addOrReplaceChild("left_wing_outer", CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0.0f, -0.5f, -1.0f, 7.0f, 1.0f, 6.0f),
                PartPose.offset(7.0f, 0.0f, 0.0f));
        body.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offset(-1.5f, 6.0f, 0.5f));
        body.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(44, 0).mirror().addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offset(1.5f, 6.0f, 0.5f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float flap = Mth.sin(age * 0.9f);
        this.rightWing.zRot = flap * 0.7f;
        this.leftWing.zRot = -flap * 0.7f;
        this.rightOuter.zRot = flap * 0.5f;
        this.leftOuter.zRot = -flap * 0.5f;
        this.body.y = 12.0f + Mth.cos(age * 0.9f) * 1.0f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = -0.3f + s.xRot * Mth.DEG_TO_RAD;
        // 내리꽂을 때 발톱을 앞으로
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightLeg.xRot = -0.3f - a * 1.2f;
        this.leftLeg.xRot = -0.3f - a * 1.2f;
        this.body.xRot = 0.3f + a * 0.5f;
    }
}
