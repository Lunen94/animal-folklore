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
 * 순임금 모델 (텍스처 128x64, 렌더 1.9배 → 키 약 4.3블록): 면류관(평평한 판에 앞뒤로 구슬 줄)을 쓰고 긴 수염을 기른 임금.
 * 누런 곤룡포에 넓은 소매, 바닥까지 끌리는 치맛자락, 오른손에 옥홀을 단 홀. 남풍가 땐 두 팔을 앞으로 모아 금을 타고,
 * 유배를 내릴 땐 두 팔을 넓게 벌린다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class ShunModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("shun"), "main");

    private final ModelPart body, head, skirt, rightArm, leftArm, scepter;

    public ShunModel(ModelPart root) {
        super(root);
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.scepter = this.rightArm.getChild("scepter");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(32, 16).addBox(-6.0f, 0.0f, -4.0f, 12.0f, 12.0f, 8.0f), PartPose.offset(0.0f, 12.0f, 0.0f));
        root.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(88, 28).addBox(-2.0f, 0.0f, -4.0f, 4.0f, 2.0f, 5.0f), PartPose.offset(-3.0f, 22.0f, -1.0f));
        root.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(88, 28).mirror().addBox(-2.0f, 0.0f, -4.0f, 4.0f, 2.0f, 5.0f), PartPose.offset(3.0f, 22.0f, -1.0f));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0f, -12.0f, -3.0f, 10.0f, 12.0f, 6.0f),
                PartPose.offset(0.0f, 12.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offset(0.0f, -12.0f, 0.0f));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(112, 0).addBox(-2.0f, 0.0f, -0.5f, 4.0f, 5.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -4.2f, 0.12f, 0.0f, 0.0f));
        head.addOrReplaceChild("cap", CubeListBuilder.create().texOffs(84, 0).addBox(-3.0f, -4.0f, -3.0f, 6.0f, 4.0f, 6.0f), PartPose.offset(0.0f, -8.0f, 0.0f));
        PartDefinition board = head.addOrReplaceChild("board", CubeListBuilder.create().texOffs(32, 0).addBox(-6.0f, -1.0f, -7.0f, 12.0f, 1.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, 0.0f, 0.06f, 0.0f, 0.0f));
        for (int i = 0; i < 4; i++) {
            float x = -4.5f + i * 3.0f;
            board.addOrReplaceChild("bead_f" + i, CubeListBuilder.create().texOffs(108, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 5.0f, 1.0f), PartPose.offset(x, 0.0f, -6.5f));
            board.addOrReplaceChild("bead_b" + i, CubeListBuilder.create().texOffs(108, 0).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 5.0f, 1.0f), PartPose.offset(x, 0.0f, 6.5f));
        }
        PartDefinition ra = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(72, 16).addBox(-2.0f, -1.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                        .texOffs(88, 16).addBox(-3.0f, 6.0f, -3.0f, 6.0f, 6.0f, 6.0f),
                PartPose.offset(-7.0f, -11.0f, 0.0f));
        PartDefinition scepter = ra.addOrReplaceChild("scepter", CubeListBuilder.create().texOffs(0, 36).addBox(-1.0f, -14.0f, -1.0f, 2.0f, 24.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 11.0f, -3.0f, 0.3f, 0.0f, 0.0f));
        scepter.addOrReplaceChild("tablet", CubeListBuilder.create().texOffs(8, 36).addBox(-2.0f, -6.0f, -0.5f, 4.0f, 6.0f, 1.0f), PartPose.offset(0.0f, -14.0f, 0.0f));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(72, 16).mirror().addBox(-2.0f, -1.0f, -2.0f, 4.0f, 12.0f, 4.0f)
                        .texOffs(88, 16).mirror().addBox(-3.0f, 6.0f, -3.0f, 6.0f, 6.0f, 6.0f),
                PartPose.offset(7.0f, -11.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float pos = s.walkAnimationPos, spd = s.walkAnimationSpeed, age = s.ageInTicks;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.skirt.zRot = Mth.cos(pos * 0.6f) * 0.04f * spd;
        this.body.y = 12.0f + Mth.sin(age * 0.06f) * 0.3f;
        float swing = Mth.cos(pos * 0.6f) * 0.35f * spd;
        this.rightArm.xRot = -0.35f + swing;
        this.leftArm.xRot = -swing * 0.8f;
        this.rightArm.zRot = 0.08f;
        this.leftArm.zRot = -0.08f;
        this.scepter.xRot = 0.3f + 0.35f;
        if (s.mode == 1) {
            // 남풍가: 두 팔을 앞으로 모아 오현금을 탄다
            float pluck = Mth.sin(age * 0.9f) * 0.12f;
            this.rightArm.xRot = -1.2f + pluck;
            this.leftArm.xRot = -1.2f - pluck;
            this.rightArm.zRot = -0.35f;
            this.leftArm.zRot = 0.35f;
        } else if (s.mode == 2) {
            // 사방 유배: 두 팔을 넓게 벌려 든다
            this.rightArm.xRot = -0.4f;
            this.leftArm.xRot = -0.4f;
            this.rightArm.zRot = 1.3f;
            this.leftArm.zRot = -1.3f;
        }
        float a = Mth.sin(s.attackTime * Mth.PI);
        if (a > 0.0f) {
            this.rightArm.xRot = -0.35f - a * 2.2f;
        }
    }
}
