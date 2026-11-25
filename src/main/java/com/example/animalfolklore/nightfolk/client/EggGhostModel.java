package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 달걀귀신 모델 (텍스처 64x64): 흰 소복 차림, 허리까지 늘어진 검은 머리, 발은 치맛자락에 가려 땅에서 살짝 떠 있다.
 * 얼굴은 눈·코·입 없이 달걀처럼 매끈하다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class EggGhostModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("egg_ghost"), "main");

    private final ModelPart all, head, rightArm, leftArm, skirt;

    public EggGhostModel(ModelPart root) {
        super(root);
        this.all = root.getChild("all");
        this.head = this.all.getChild("head");
        this.rightArm = this.all.getChild("right_arm");
        this.leftArm = this.all.getChild("left_arm");
        this.skirt = this.all.getChild("skirt");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition all = root.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition head = all.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
                        .texOffs(32, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, new CubeDeformation(0.4f)),
                PartPose.ZERO);
        // 허리까지 늘어진 뒷머리
        head.addOrReplaceChild("hair_back", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 14.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 3.8f, 0.08f, 0.0f, 0.0f));
        all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(18, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.ZERO);
        all.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0f, 0.0f, -3.0f, 10.0f, 10.0f, 6.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        all.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(42, 16).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(-5.5f, 1.0f, 0.0f));
        all.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(42, 16).mirror().addBox(-1.5f, -1.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(5.5f, 1.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        // 땅에서 살짝 떠서 오르내린다
        this.all.y = 0.5f + Mth.sin(age * 0.08f) * 0.8f;
        this.skirt.xRot = Mth.sin(s.walkAnimationPos * 0.5f) * s.walkAnimationSpeed * 0.15f;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        if (!s.turned) {
            // 고개를 숙이고 두 손으로 얼굴을 가린 채 어깨를 들썩이며 흐느낀다
            this.head.xRot = 0.35f;
            float sob = Mth.sin(age * 0.5f) * 0.05f;
            this.rightArm.xRot = -2.0f + sob;
            this.leftArm.xRot = -2.0f - sob;
            this.rightArm.yRot = -0.5f;
            this.leftArm.yRot = 0.5f;
        } else {
            // 돌아본 뒤: 두 팔을 앞으로 뻗어 다가온다
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot = -1.45f + Mth.sin(age * 0.1f) * 0.05f - a * 0.4f;
            this.leftArm.xRot = -1.45f - Mth.sin(age * 0.1f) * 0.05f - a * 0.4f;
            this.head.zRot = Mth.sin(age * 0.05f) * 0.12f;      // 고개를 갸웃
        }
    }
}
