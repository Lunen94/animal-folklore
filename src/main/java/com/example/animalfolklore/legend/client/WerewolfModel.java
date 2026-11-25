package com.example.animalfolklore.legend.client;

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
 * 늑대인간 모델 (텍스처 64x64): 털북숭이 상체를 숙인 두 발 늑대. 긴 주둥이와 쫑긋한 귀, 발톱 달린 긴 팔,
 * 짐승처럼 꺾인 뒷다리, 덥수룩한 꼬리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class WerewolfModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("werewolf"), "main");
    private static final float LEAN = 0.45f;

    private final ModelPart torso, head, jaw, rightArm, leftArm, rightLeg, leftLeg, tail;

    public WerewolfModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.tail = root.getChild("tail");
    }

    private static void leg(PartDefinition root, String name, int side) {
        boolean m = side > 0;
        PartDefinition thigh = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(12, 18).mirror(m).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f),
                PartPose.offsetAndRotation(2.5f * side, 11.0f, 1.0f, -0.5f, 0.0f, 0.0f));
        PartDefinition shin = thigh.addOrReplaceChild(name + "_shin", CubeListBuilder.create().texOffs(28, 18).mirror(m).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 5.5f, 0.0f, 1.1f, 0.0f, 0.0f));
        shin.addOrReplaceChild(name + "_foot", CubeListBuilder.create().texOffs(36, 18).mirror(m).addBox(-1.5f, 0.0f, -3.0f, 3.0f, 1.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, -0.6f, 0.0f, 0.0f));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5f, -12.0f, -3.0f, 9.0f, 12.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 11.0f, 1.0f, LEAN, 0.0f, 0.0f));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-3.0f, -5.0f, -5.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(30, 12).addBox(-1.5f, -3.0f, -9.0f, 3.0f, 2.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, -1.0f, -LEAN, 0.0f, 0.0f));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(30, 12).addBox(-1.5f, 0.0f, -4.0f, 3.0f, 1.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -5.0f, 0.15f, 0.0f, 0.0f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(44, 12).addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-2.0f, -5.0f, -1.0f, 0.0f, 0.0f, -0.2f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(44, 12).mirror().addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(2.0f, -5.0f, -1.0f, 0.0f, 0.0f, 0.2f));
        PartDefinition ra = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 18).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 14.0f, 3.0f),
                PartPose.offsetAndRotation(-6.0f, -11.0f, 0.0f, -LEAN - 0.2f, 0.0f, 0.1f));
        ra.addOrReplaceChild("right_claws", CubeListBuilder.create().texOffs(50, 18).addBox(-1.5f, 0.0f, -1.0f, 3.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 13.0f, -0.5f, -0.4f, 0.0f, 0.0f));
        PartDefinition la = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 18).mirror().addBox(-1.5f, -1.0f, -1.5f, 3.0f, 14.0f, 3.0f),
                PartPose.offsetAndRotation(6.0f, -11.0f, 0.0f, -LEAN - 0.2f, 0.0f, -0.1f));
        la.addOrReplaceChild("left_claws", CubeListBuilder.create().texOffs(50, 18).mirror().addBox(-1.5f, 0.0f, -1.0f, 3.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 13.0f, -0.5f, -0.4f, 0.0f, 0.0f));
        leg(root, "right_leg", -1);
        leg(root, "left_leg", 1);
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 35).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 10.0f, 3.5f, 0.8f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = -0.5f + swing * 0.9f;
        this.leftLeg.xRot = -0.5f - swing * 0.9f;
        this.rightArm.xRot = -LEAN - 0.2f - swing * 0.7f;
        this.leftArm.xRot = -LEAN - 0.2f + swing * 0.7f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = -LEAN + s.xRot * Mth.DEG_TO_RAD;
        this.tail.yRot = Mth.sin(s.ageInTicks * 0.2f) * 0.3f;
        this.jaw.xRot = 0.15f + (s.hunting ? 0.25f + Mth.sin(s.ageInTicks * 0.3f) * 0.05f : 0.0f);
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightArm.xRot -= a * 1.6f;
        this.leftArm.xRot -= a * 1.0f;
        this.jaw.xRot += a * 0.4f;
    }
}
