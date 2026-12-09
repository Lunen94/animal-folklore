package com.example.animalfolklore.uelite.client;

import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 가름 (64x64): 굶주려 홀쭉한 검은 잿빛 늑대. 깊은 가슴에 갈비뼈가 비치고 허리는 말려 들어갔다.
 * 어깨털이 곤두서 있고, 머리를 어깨보다 낮게 내린 채 이빨을 드러낸다. 목에는 붉은 목줄과 끊어진 사슬.
 */
public class GarmModel extends EntityModel<EliteRenderState> {
    private final ModelPart body, head, jaw, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public GarmModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.body.getChild("waist").getChild("tail");
        for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 깊은 가슴 (갈비뼈는 그림으로)
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -4, -5, 7, 9, 8), PartPose.offset(0, 10, -3));
        // 말려 들어간 허리
        PartDefinition waist = body.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(30, 0).addBox(-2.5f, -3.5f, 0, 5, 5, 9), PartPose.offset(0, -0.5f, 3));
        waist.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(28, 34).addBox(-1, 0, -1, 2, 10, 2), PartPose.offsetAndRotation(0, -2.5f, 8.5f, 0.35f, 0, 0));
        // 곤두선 어깨털
        float[][] hackles = {{-6.5f, -0.5f}, {-4.5f, -0.6f}, {-2.5f, -0.7f}, {-0.5f, -0.8f}, {1.5f, -0.9f}};
        for (int i = 0; i < hackles.length; i++) {
            body.addOrReplaceChild("hackle" + i, CubeListBuilder.create().texOffs(58, 0).addBox(-0.5f, -3, -1, 1, 3, 2), PartPose.offsetAndRotation(0, -3.5f, hackles[i][0] + 3, hackles[i][1], 0, 0));
            body.addOrReplaceChild("hackle_l" + i, CubeListBuilder.create().texOffs(58, 0).addBox(-0.5f, -2, -1, 1, 2, 2), PartPose.offsetAndRotation(2, -3.5f, hackles[i][0] + 3, hackles[i][1], 0, 0.5f));
            body.addOrReplaceChild("hackle_r" + i, CubeListBuilder.create().texOffs(58, 0).addBox(-0.5f, -2, -1, 1, 2, 2), PartPose.offsetAndRotation(-2, -3.5f, hackles[i][0] + 3, hackles[i][1], 0, -0.5f));
        }
        // 낮게 내린 목, 붉은 목줄과 끊어진 사슬
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 17).addBox(-2.5f, -2.5f, -5, 5, 5, 5), PartPose.offsetAndRotation(0, -1, -4.5f, 0.55f, 0, 0));
        neck.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(26, 28).addBox(-3, -3, -1, 6, 6, 2), PartPose.offset(0, 0, -3));
        PartDefinition link = neck.addOrReplaceChild("chain0", CubeListBuilder.create().texOffs(42, 25).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offsetAndRotation(0.5f, 3, -2.5f, -0.55f, 0, 0.1f));
        for (int i = 1; i < 4; i++) link = link.addOrReplaceChild("chain" + i, CubeListBuilder.create().texOffs(42, 25).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offsetAndRotation(0, 1.8f, 0, 0.15f, i % 2 == 0 ? 0 : Mth.HALF_PI, 0));
        // 머리: 길고 좁은 주둥이, 벌린 아래턱, 송곳니, 뒤로 젖힌 뾰족한 귀
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(20, 17).addBox(-3, -3, -5, 6, 6, 5)
                .texOffs(42, 17).addBox(-2, -1.5f, -10, 4, 3, 5), PartPose.offset(0, 11, -11));
        head.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(16, 27).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offset(-1.4f, 1.5f, -9.3f));
        head.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(16, 27).addBox(-0.5f, 0, -0.5f, 1, 2, 1), PartPose.offset(1.4f, 1.5f, -9.3f));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 27).addBox(-1.5f, 0, -5, 3, 2, 5), PartPose.offsetAndRotation(0, 1.5f, -4.5f, 0.35f, 0, 0));
        jaw.addOrReplaceChild("low_fang_r", CubeListBuilder.create().texOffs(16, 27).addBox(-0.5f, -1, -0.5f, 1, 1, 1), PartPose.offset(-1, 0, -4.3f));
        jaw.addOrReplaceChild("low_fang_l", CubeListBuilder.create().texOffs(16, 27).addBox(-0.5f, -1, -0.5f, 1, 1, 1), PartPose.offset(1, 0, -4.3f));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(20, 28).addBox(-1, -3, -0.5f, 2, 3, 1), PartPose.offsetAndRotation(-2, -3, -1.5f, -0.45f, 0, -0.15f));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(20, 28).addBox(-1, -3, -0.5f, 2, 3, 1), PartPose.offsetAndRotation(2, -3, -1.5f, -0.45f, 0, 0.15f));
        // 길고 가는 다리 (앞다리는 피에 젖었다)
        for (int i = 0; i < 2; i++) {
            PartDefinition leg = root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 34).addBox(-1, 0, -1, 2, 11, 2), PartPose.offset(i == 0 ? -2.2f : 2.2f, 13, -6));
            leg.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(16, 34).addBox(-1.5f, 0, -2, 3, 2, 3), PartPose.offset(0, 9, 0));
        }
        for (int i = 2; i < 4; i++) {
            PartDefinition leg = root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(8, 34).addBox(-1, 0, -1, 2, 14, 2), PartPose.offset(i == 2 ? -1.8f : 1.8f, 10, 9));
            leg.addOrReplaceChild("thigh", CubeListBuilder.create().texOffs(36, 34).addBox(-1.5f, -1, -2, 3, 5, 4), PartPose.ZERO);
            leg.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(16, 34).addBox(-1.5f, 0, -2, 3, 2, 3), PartPose.offset(0, 12, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.8f;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5f + 0.15f;   // 늘 고개를 숙이고 노려본다
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) this.legs[i].xRot = ((i == 0 || i == 3) ? swing : -swing) * 1.2f;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.jaw.xRot = (s.hunting ? 0.45f : 0.3f) + Mth.sin(s.ageInTicks * 0.15f) * 0.05f + bite * 0.5f;   // 헐떡이며 벌린 입
        this.head.xRot -= bite * 0.4f;
        this.tail.xRot = s.hunting ? 0.55f : 0.3f;
        this.tail.yRot = Mth.sin(s.ageInTicks * 0.08f) * 0.15f;
    }
}
