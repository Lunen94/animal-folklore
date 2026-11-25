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
 * 웬디고 모델 (텍스처 64x64): 갈비뼈가 드러난 깡마른 키 큰 몸, 무릎까지 닿는 긴 팔과 손톱, 사슴 두개골 같은 머리에
 * 가지 친 뿔. 약간 앞으로 숙였다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class WendigoModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("wendigo"), "main");

    private static final float LEAN = 0.25f;
    private final ModelPart torso, head, rightArm, leftArm, rightLeg, leftLeg;

    public WendigoModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    private static void antler(PartDefinition head, String name, int side) {
        boolean m = side > 0;
        PartDefinition beam = head.addOrReplaceChild(name, CubeListBuilder.create().texOffs(48, 8).mirror(m).addBox(-0.5f, -8.0f, -0.5f, 1.0f, 8.0f, 1.0f),
                PartPose.offsetAndRotation(2.2f * side, -5.5f, -1.0f, -0.25f, 0.0f, 0.45f * side));
        beam.addOrReplaceChild(name + "_tine1", CubeListBuilder.create().texOffs(52, 8).addBox(-0.5f, -5.0f, -0.5f, 1.0f, 5.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 0.0f, 0.0f, 0.0f, -0.8f * side));
        beam.addOrReplaceChild(name + "_tine2", CubeListBuilder.create().texOffs(52, 8).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -6.0f, 0.0f, -0.6f, 0.0f, 0.4f * side));
        beam.addOrReplaceChild(name + "_tine3", CubeListBuilder.create().texOffs(52, 8).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -8.0f, 0.0f, 0.3f, 0.0f, -0.5f * side));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 8.0f, 0.0f, LEAN, 0.0f, 0.0f));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-3.0f, -6.0f, -4.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(48, 0).addBox(-2.0f, -3.5f, -8.0f, 4.0f, 3.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, -0.5f, -LEAN, 0.0f, 0.0f));
        antler(head, "right_antler", -1);
        antler(head, "left_antler", 1);
        PartDefinition ra = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 18.0f, 2.0f),
                PartPose.offsetAndRotation(-5.0f, -11.0f, 0.0f, -LEAN, 0.0f, 0.08f));
        ra.addOrReplaceChild("right_claws", CubeListBuilder.create().texOffs(20, 16).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 17.0f, 0.0f, -0.4f, 0.0f, 0.0f));
        PartDefinition la = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0f, -1.0f, -1.0f, 2.0f, 18.0f, 2.0f),
                PartPose.offsetAndRotation(5.0f, -11.0f, 0.0f, -LEAN, 0.0f, -0.08f));
        la.addOrReplaceChild("left_claws", CubeListBuilder.create().texOffs(20, 16).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 17.0f, 0.0f, -0.4f, 0.0f, 0.0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(8, 16).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 16.0f, 3.0f),
                PartPose.offset(-2.0f, 8.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 16).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 16.0f, 3.0f),
                PartPose.offset(2.0f, 8.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        this.rightLeg.xRot = swing * 1.1f;
        this.leftLeg.xRot = -swing * 1.1f;
        this.rightArm.xRot = -LEAN - swing * 0.6f;
        this.leftArm.xRot = -LEAN + swing * 0.6f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = -LEAN + s.xRot * Mth.DEG_TO_RAD;
        this.head.zRot = Mth.sin(s.ageInTicks * 0.04f) * 0.08f;          // 고개를 기우뚱
        if (s.hunting) {
            this.rightArm.xRot -= 0.5f;
            this.leftArm.xRot -= 0.5f;
            this.torso.xRot = LEAN + 0.2f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightArm.xRot -= a * 1.6f;
        this.leftArm.xRot -= a * 0.9f;
    }
}
