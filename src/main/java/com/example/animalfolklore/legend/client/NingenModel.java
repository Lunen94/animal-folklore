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
 * 닌겐 모델 (텍스처 64x64, 렌더 2.5배 → 키 약 5블록): 빙산처럼 하얗고 매끈한 몸. 둥근 머리에 새까만 눈 둘과 가는 입, 긴 두 팔,
 * 아랫몸은 물속으로 사라진다. 잠든 동안은 눈을 감는다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class NingenModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ningen"), "main");

    private final ModelPart torso, head, lids, rightArm, leftArm;

    public NingenModel(ModelPart root) {
        super(root);
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.lids = this.head.getChild("lids");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("lower", CubeListBuilder.create().texOffs(0, 42).addBox(-5.0f, 0.0f, -3.5f, 10.0f, 8.0f, 7.0f),
                PartPose.offset(0.0f, 16.0f, 0.0f));
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -14.0f, -4.0f, 12.0f, 14.0f, 8.0f),
                PartPose.offset(0.0f, 16.0f, 0.0f));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-5.0f, -10.0f, -5.0f, 10.0f, 10.0f, 10.0f),
                PartPose.offset(0.0f, -14.0f, 0.0f));
        head.addOrReplaceChild("lids", CubeListBuilder.create().texOffs(40, 20).addBox(-4.0f, -7.0f, -5.3f, 8.0f, 2.0f, 1.0f),
                PartPose.ZERO);
        torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-2.0f, -1.0f, -2.0f, 4.0f, 16.0f, 4.0f),
                PartPose.offsetAndRotation(-8.0f, -12.0f, 0.0f, 0.0f, 0.0f, 0.15f));
        torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 0).mirror().addBox(-2.0f, -1.0f, -2.0f, 4.0f, 16.0f, 4.0f),
                PartPose.offsetAndRotation(8.0f, -12.0f, 0.0f, 0.0f, 0.0f, -0.15f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        this.lids.visible = !s.awake;
        this.head.yRot = s.awake ? s.yRot * Mth.DEG_TO_RAD : 0.0f;
        this.head.xRot = s.awake ? s.xRot * Mth.DEG_TO_RAD * 0.5f : 0.1f;
        // 물결 따라 흔들린다
        this.torso.zRot = Mth.sin(age * 0.04f) * 0.04f;
        this.torso.xRot = Mth.sin(age * 0.03f) * 0.03f;
        float reach = s.hunting && s.awake ? 0.6f : 0.0f;
        this.rightArm.xRot = -reach + Mth.sin(age * 0.06f) * 0.08f;
        this.leftArm.xRot = -reach - Mth.sin(age * 0.06f) * 0.08f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.rightArm.xRot -= a * 1.8f;
        this.leftArm.xRot -= a * 1.8f;
    }
}
