package com.example.animalfolklore.peril.client;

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
 * 가루다 모델 (텍스처 128x64, 렌더 1.6배 → 키 약 3블록): 금빛 관을 쓴 독수리 머리와 갈고리 부리, 붉은 옷을 두른 사람 몸,
 * 등 뒤로 크게 펼친 금빛 날개 한 쌍, 발톱 달린 새 다리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class GarudaModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("garuda"), "main");

    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg, rightWing, leftWing;

    public GarudaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 14).addBox(-4.0f, -12.0f, -2.5f, 8.0f, 12.0f, 5.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0f, -7.0f, -3.5f, 6.0f, 7.0f, 7.0f)
                        .texOffs(26, 0).addBox(-1.0f, -4.0f, -6.5f, 2.0f, 3.0f, 3.0f),
                PartPose.offset(0.0f, -12.0f, 0.0f));
        head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(36, 0).addBox(-3.5f, -2.0f, -3.5f, 7.0f, 2.0f, 7.0f),
                PartPose.offset(0.0f, -7.0f, 0.0f));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(26, 14).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offsetAndRotation(-5.5f, -11.0f, 0.0f, 0.0f, 0.0f, 0.1f));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(26, 14).mirror().addBox(-1.5f, -1.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offsetAndRotation(5.5f, -11.0f, 0.0f, 0.0f, 0.0f, -0.1f));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 31).addBox(-16.0f, -10.0f, -0.5f, 16.0f, 20.0f, 1.0f),
                PartPose.offsetAndRotation(-2.0f, -9.0f, 3.0f, 0.0f, 0.4f, -0.3f));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 31).mirror().addBox(0.0f, -10.0f, -0.5f, 16.0f, 20.0f, 1.0f),
                PartPose.offsetAndRotation(2.0f, -9.0f, 3.0f, 0.0f, -0.4f, 0.3f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(38, 14).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(-2.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(38, 14).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
                PartPose.offset(2.0f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        float flap = Mth.sin(age * 0.35f);
        this.rightWing.yRot = 0.4f + flap * 0.5f;
        this.leftWing.yRot = -0.4f - flap * 0.5f;
        this.body.y = 12.0f + Mth.cos(age * 0.35f) * 1.0f;
        // 날 때는 다리를 모으고 발톱을 세운다
        this.rightLeg.xRot = 0.3f + Mth.sin(age * 0.1f) * 0.05f;
        this.leftLeg.xRot = 0.35f - Mth.sin(age * 0.1f) * 0.05f;
        this.rightArm.xRot = -0.2f + Mth.sin(age * 0.08f) * 0.05f;
        this.leftArm.xRot = -0.2f - Mth.sin(age * 0.08f) * 0.05f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightLeg.xRot -= a * 1.4f;
        this.leftLeg.xRot -= a * 1.4f;
        this.rightArm.xRot -= a * 1.2f;
    }
}
