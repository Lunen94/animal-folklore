package com.example.animalfolklore.kfolk.client;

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
 * 장승 (128x256, 키 64px = 4칸): 통나무 기둥 위에 부릅뜬 눈·주먹코·드러난 이빨의 얼굴, 머리에 둥근 갓.
 * 천하대장군·지하여장군(엘리트)도 이 모델에 텍스처만 다르게 쓸 수 있게 갓은 따로 둔다.
 */
public class JangseungModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jangseung"), "main");
    private final ModelPart head, rightEye, leftEye, plate;

    public JangseungModel(ModelPart root) {
        super(root);
        this.head = root.getChild("pole").getChild("head");
        this.rightEye = this.head.getChild("right_eye");
        this.leftEye = this.head.getChild("left_eye");
        this.plate = root.getChild("pole").getChild("plate");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition pole = mesh.getRoot().addOrReplaceChild("pole", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -40.0f, -5.0f, 10.0f, 40.0f, 10.0f), PartPose.offset(0, 24.0f, 0));
        PartDefinition head = pole.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 50).addBox(-6.0f, -16.0f, -6.0f, 12.0f, 16.0f, 12.0f), PartPose.offset(0, -40.0f, 0));
        head.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(48, 50).addBox(-1.5f, -1.5f, -1.0f, 3.0f, 3.0f, 1.0f), PartPose.offset(-3.0f, -10.0f, -6.0f));
        head.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(48, 50).addBox(-1.5f, -1.5f, -1.0f, 3.0f, 3.0f, 1.0f), PartPose.offset(3.0f, -10.0f, -6.0f));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(56, 50).addBox(-1.5f, -2.0f, -2.0f, 3.0f, 4.0f, 2.0f), PartPose.offset(0, -6.5f, -6.0f));
        PartDefinition brim = head.addOrReplaceChild("brim", CubeListBuilder.create().texOffs(0, 78).addBox(-9.0f, -1.0f, -9.0f, 18.0f, 1.0f, 18.0f), PartPose.offset(0, -16.0f, 0));
        // 글씨판: 기둥 앞에 붙은 얇은 판 (16x76을 0.5배로 그려 글씨를 곱게). 일반 장승 텍스처에선 비어 있어 안 보인다.
        pole.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 128).addBox(-8.0f, -76.0f, -1.0f, 16.0f, 76.0f, 1.0f), PartPose.offset(0, -1.0f, -4.6f));
        brim.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(72, 78).addBox(-4.0f, -7.0f, -4.0f, 8.0f, 7.0f, 8.0f), PartPose.offset(0, -1.0f, 0));
        return LayerDefinition.create(mesh, 128, 256);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        this.plate.xScale = this.plate.yScale = this.plate.zScale = 0.5f;
        this.head.yRot = Mth.clamp(s.yRot, -25.0f, 25.0f) * Mth.DEG_TO_RAD;
        float glare = s.hunting ? 1.0f + Math.max(0, Mth.sin(s.ageInTicks * 0.2f)) * 0.35f : 1.0f;
        this.rightEye.xScale = this.rightEye.yScale = glare;
        this.leftEye.xScale = this.leftEye.yScale = glare;
    }
}
