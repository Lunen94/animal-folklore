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
 * 트롤 모델 (텍스처 128x64, 렌더 1.6배): 불룩한 배에 이끼 낀 굽은 등, 작은 머리에 큰 감자코와 아래 엄니, 땅에 끌리는 긴 팔,
 * 오른손엔 통나무 몽둥이. 굳어 갈수록 움직임이 굳는다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class TrollModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("troll"), "main");
    private static final float LEAN = 0.3f;

    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg;

    public TrollModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -14.0f, -5.0f, 14.0f, 14.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 14.0f, 0.0f, LEAN, 0.0f, 0.0f));
        body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(60, 24).addBox(-6.0f, -4.0f, 0.0f, 12.0f, 5.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, 3.0f, 0.3f, 0.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-4.0f, -7.0f, -6.0f, 8.0f, 7.0f, 7.0f)
                        .texOffs(78, 0).addBox(-1.0f, -4.0f, -8.5f, 2.0f, 5.0f, 3.0f)   /* 코: 머리 속으로 반 칸 박아 앞면 겹침(깜빡임) 없앰 */,
                PartPose.offsetAndRotation(0.0f, -13.0f, -3.0f, -LEAN, 0.0f, 0.0f));
        head.addOrReplaceChild("right_tusk", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offset(-2.5f, 0.0f, -5.5f));
        head.addOrReplaceChild("left_tusk", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offset(2.5f, 0.0f, -5.5f));
        PartDefinition ra = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 24).addBox(-2.5f, -1.0f, -2.5f, 5.0f, 20.0f, 5.0f),
                PartPose.offsetAndRotation(-9.0f, -12.0f, 0.0f, -LEAN, 0.0f, 0.1f));
        // 통나무 몽둥이
        ra.addOrReplaceChild("club", CubeListBuilder.create().texOffs(44, 24).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 14.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 18.0f, -1.0f, -1.3f, 0.0f, 0.0f));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-2.5f, -1.0f, -2.5f, 5.0f, 20.0f, 5.0f),
                PartPose.offsetAndRotation(9.0f, -12.0f, 0.0f, -LEAN, 0.0f, -0.1f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(20, 24).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f),
                PartPose.offset(-4.0f, 14.0f, 0.0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(20, 24).mirror().addBox(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f),
                PartPose.offset(4.0f, 14.0f, 0.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        float free = 1.0f - Math.min(1.0f, s.stone * 1.6f);       // 굳을수록 움직임이 준다
        float swing = Mth.cos(s.walkAnimationPos * 0.5f) * s.walkAnimationSpeed * free;
        this.rightLeg.xRot = swing * 0.9f;
        this.leftLeg.xRot = -swing * 0.9f;
        this.rightArm.xRot = -LEAN - swing * 0.5f;
        this.leftArm.xRot = -LEAN + swing * 0.5f;
        this.body.zRot = Mth.sin(s.walkAnimationPos * 0.5f) * s.walkAnimationSpeed * 0.06f * free;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * free;
        this.head.xRot = -LEAN + s.xRot * Mth.DEG_TO_RAD * free;
        float a = Mth.sin(s.attackTime * Mth.PI) * free;
        // 몽둥이를 머리 위로 들었다 내리친다
        this.rightArm.xRot -= a * 2.2f;
        this.body.xRot = LEAN - a * 0.25f;
        if (s.stone > 0.0f) {
            // 햇빛을 가리려는 듯 왼팔을 얼굴로
            this.leftArm.xRot = -LEAN - 1.8f * Math.min(1.0f, s.stone * 2.0f);
            this.leftArm.yRot = 0.5f * Math.min(1.0f, s.stone * 2.0f);
        }
    }
}
